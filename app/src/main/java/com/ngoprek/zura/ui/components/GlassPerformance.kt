package com.ngoprek.zura.ui.components

import android.app.Activity
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.provider.Settings
import android.view.FrameMetrics
import android.view.Window
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** The pressure signal is session-local so a hot device can recover. */
object GlassPerformance {
    private var constrained by mutableStateOf(false)
    private var slow by mutableStateOf(false)
    /** Best-effort Android proxy for system reduce-transparency accessibility preference. */
    var systemReduceTransparency by mutableStateOf(false)
        private set
    val lite get() = constrained || slow
    @Volatile var glassShowing = 0

    private var powerObserver: android.content.BroadcastReceiver? = null
    private var stopThermal: (() -> Unit)? = null

    fun init(context: Context) {
        val power = context.getSystemService(android.os.PowerManager::class.java)
        constrained = power.isPowerSaveMode || context.getSystemService(android.app.ActivityManager::class.java).isLowRamDevice
        systemReduceTransparency = runCatching {
            Settings.Secure.getInt(context.contentResolver, "high_text_contrast_enabled", 0) == 1
        }.getOrDefault(false)
    }

    private var thread: HandlerThread? = null
    private var listener: Window.OnFrameMetricsAvailableListener? = null

    /** Starts watching [activity]'s frames; stop with [unwatch]. */
    fun watch(activity: Activity) {
        if (powerObserver != null) return
        val power = activity.getSystemService(android.os.PowerManager::class.java)
        fun refresh() {
            init(activity)
            if (Build.VERSION.SDK_INT >= 29 && power.currentThermalStatus >= android.os.PowerManager.THERMAL_STATUS_MODERATE) {
                constrained = true
            }
        }
        refresh()
        powerObserver = object : android.content.BroadcastReceiver() {
            override fun onReceive(context: Context, intent: android.content.Intent) = refresh()
        }.also { activity.registerReceiver(it, android.content.IntentFilter(android.os.PowerManager.ACTION_POWER_SAVE_MODE_CHANGED)) }
        if (Build.VERSION.SDK_INT >= 29) {
            val observer = android.os.PowerManager.OnThermalStatusChangedListener { refresh() }
            power.addThermalStatusListener(observer)
            stopThermal = { power.removeThermalStatusListener(observer) }
        }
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
                slow = true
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
        powerObserver?.let { activity.unregisterReceiver(it) }
        powerObserver = null
        stopThermal?.invoke()
        stopThermal = null
        slow = false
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
