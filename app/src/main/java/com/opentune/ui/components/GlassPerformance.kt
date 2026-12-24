package com.opentune.ui.components

import android.app.Activity
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.view.FrameMetrics
import android.view.Window
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Balanced drops refraction after sustained late frames. Explicit quality choices take priority. */
object GlassPerformance {
    var quality by mutableStateOf(GlassQuality.BALANCED)
        private set
    var dense by mutableStateOf(false)
        private set

    fun reduceTransparency(value: Boolean) {
        dense = value
        prefs?.edit()?.putBoolean("dense", value)?.apply()
    }

    var refraction by mutableStateOf(true)
        private set

    fun allowRefraction(enabled: Boolean) {
        refraction = enabled
        prefs?.edit()?.putBoolean("refraction", enabled)?.apply()
    }

    fun select(value: GlassQuality) {
        quality = value
        chosen = value != GlassQuality.BALANCED
        lite = value == GlassQuality.PERFORMANCE
        prefs?.edit()?.putString("quality", value.name)?.putBoolean("lite", lite)?.putBoolean("chosen", chosen)?.apply()
    }

    /** The lens has been disabled by policy or sustained slow frames. */
    var lite by mutableStateOf(false)
        private set

    /** Whether [lite] was set by hand in Settings, after which frame times no longer change it. */
    private var chosen = false
    private var prefs: android.content.SharedPreferences? = null

    /** Something drawing Liquid Glass is on screen; only then do slow frames count against it. */
    @Volatile var glassShowing = 0

    fun init(context: Context) {
        val p = context.getSharedPreferences("glass", Context.MODE_PRIVATE)
        prefs = p
        quality = GlassQuality.entries.firstOrNull { it.name == p.getString("quality", null) } ?: GlassQuality.BALANCED
        dense = p.getBoolean("dense", false)
        refraction = p.getBoolean("refraction", true)
        lite = p.getBoolean("lite", false)
        chosen = p.getBoolean("chosen", false)
    }

    /** From Settings: [on] is kept whatever the frame times say. */
    fun choose(on: Boolean) {
        select(if (on) GlassQuality.PERFORMANCE else GlassQuality.ULTRA)
    }

    private fun becomeLite() {
        if (lite || chosen) return
        lite = true
        prefs?.edit()?.putBoolean("lite", true)?.apply()
    }

    private var thread: HandlerThread? = null
    private var listener: Window.OnFrameMetricsAvailableListener? = null

    /** Starts watching [activity]'s frames; stop with [unwatch]. */
    fun watch(activity: Activity) {
        if (lite || chosen || listener != null) return
        val t = thread ?: HandlerThread("glass-frames").also { it.start(); thread = it }
        val handler = Handler(t.looper)
        @Suppress("DEPRECATION")
        val hz = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) activity.display?.refreshRate else activity.windowManager.defaultDisplay.refreshRate
        }.getOrNull()?.takeIf { it > 1f } ?: 60f
        // A frame more than half again its budget was a dropped one; clamp at 10 ms minimum
        // so 120 Hz panels don't falsely downgrade on normal transient composition spikes.
        val lateNs = (1_000_000_000L / hz * 1.5f).toLong().coerceAtLeast(10_000_000L)
        val window = FrameWindow(SAMPLE, SLOW_SHARE)
        var badWindows = 0
        val l = Window.OnFrameMetricsAvailableListener { _, metrics, _ ->
            if (glassShowing <= 0) return@OnFrameMetricsAvailableListener
            // The first frame after a pause or a new screen is always slow; it says nothing.
            if (metrics.getMetric(FrameMetrics.FIRST_DRAW_FRAME) == 1L) return@OnFrameMetricsAvailableListener
            val verdict = window.add(metrics.getMetric(FrameMetrics.TOTAL_DURATION) > lateNs) ?: return@OnFrameMetricsAvailableListener
            badWindows = if (verdict) badWindows + 1 else 0
            if (badWindows >= WINDOWS) activity.runOnUiThread {
                becomeLite()
                unwatch(activity)
            }
        }
        listener = l
        runCatching { activity.window.addOnFrameMetricsAvailableListener(l, handler) }.onFailure {
            listener = null
            thread = null
            t.quitSafely()
        }
    }

    fun unwatch(activity: Activity) {
        val l = listener ?: return
        listener = null
        runCatching { activity.window.removeOnFrameMetricsAvailableListener(l) }
        thread?.quitSafely()
        thread = null
    }

    /** Frames in runs of [size]: each full run says whether more than [share] of it was late. */
    internal class FrameWindow(private val size: Int, private val share: Float) {
        private var count = 0
        private var late = 0

        /** Null until a run is full; then whether that run was a slow one. */
        fun add(wasLate: Boolean): Boolean? {
            count++
            if (wasLate) late++
            if (count < size) return null
            val slow = late > size * share
            count = 0
            late = 0
            return slow
        }
    }

    /** Frames looked at together. */
    private const val SAMPLE = 90
    /** More than this share of a run late, and the run was slow. */
    private const val SLOW_SHARE = 0.25f
    /** Slow runs in a row before glass turns lite: a moment's stutter (a page opening) isn't enough. */
    private const val WINDOWS = 3
}
