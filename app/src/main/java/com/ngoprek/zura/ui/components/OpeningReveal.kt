package com.ngoprek.zura.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp
import com.ngoprek.zura.ui.theme.ZuraPalette

/** Plays once per cold launch of the app, never delaying warm launches or recreations. */
object Opening {
    var played = false
}

/** Dark launch field matching values-night/colors.xml opening_field. */
val OPENING_FIELD = Color(0xFF061024)
val OPENING_FIELD_LIGHT = Color(0xFFF1F6FD)

/**
 * ZURA Single-Logo Optical Reveal (520ms):
 * Continues seamlessly from Android's system SplashScreen using the exact same
 * transparent 108dp centered ZURA symbol and system-matched optical field (zero
 * square blue tile, zero second logo jump). A curved refractive highlight sweeps
 * across the mark as an ambient optical halo blooms and dissolves into Home.
 */
@Composable
internal fun OpeningReveal(onDive: (Float) -> Unit, onDone: () -> Unit, icon: com.ngoprek.zura.ui.settings.AppIcon? = null) {
    val dark = isSystemInDarkTheme()
    val (upperPath, lowerPath, combinedPath) = remember { zuraMarkPaths() }
    val progress = remember { Animatable(0f) }
    val done by rememberUpdatedState(onDone)
    val report by rememberUpdatedState(onDive)

    LaunchedEffect(Unit) {
        runPhase(progress, TOTAL_MS, CubicBezierEasing(0.22f, 0.0f, 0.16f, 1.0f)) { t ->
            report(smooth(PHASE_DISSOLVE_START, 1f, t))
        }
        report(1f)
        done()
    }

    Canvas(
        Modifier
            .fillMaxSize()
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen },
    ) {
        val t = progress.value
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        // pSweep: 0..300ms refractive sheen sweeps across the stationary mark from system splash.
        // pDissolve: 280..520ms optical bloom expands and dissolves smoothly into Home.
        val pSweep = smooth(0f, 0.62f, t)
        val pDissolve = smooth(PHASE_DISSOLVE_START, 1f, t)
        val fieldAlpha = 1f - pDissolve
        if (fieldAlpha <= 0.001f) return@Canvas

        // Exact opening_field match at t=0 so handoff from Android SplashScreen has zero flash.
        val baseField = if (dark) OPENING_FIELD else OPENING_FIELD_LIGHT
        drawRect(color = baseField, alpha = fieldAlpha)

        // Subtle expanding optical bloom emerging from behind the ZURA mark.
        val bloomProgress = smooth(0.08f, 0.95f, t)
        val haloRadius = minOf(w, h) * (0.18f + 0.56f * bloomProgress)
        val haloAlpha = (0.16f + 0.18f * pSweep) * (1f - pDissolve)
        drawCircle(
            brush = Brush.radialGradient(
                0f to ZuraPalette.crystalCyan.copy(alpha = haloAlpha * 0.72f),
                0.45f to ZuraPalette.signatureBlue.copy(alpha = haloAlpha),
                1f to Color.Transparent,
                center = center,
                radius = haloRadius,
            ),
            radius = haloRadius,
            center = center,
        )

        // Exact 108dp transparent ZURA Z-mark geometry matching ic_zura_splash_mark at t=0.
        val gentleScale = 1f + 0.10f * pSweep + 0.22f * pDissolve
        val markSidePx = 108.dp.toPx() * gentleScale
        val markScale = markSidePx / ZURA_VIEWPORT
        val markAlpha = 1f - smooth(0.56f, 0.92f, t)
        if (markAlpha > 0.001f) {
            translate(center.x - markSidePx / 2f, center.y - markSidePx / 2f) {
                scale(markScale, markScale, pivot = Offset.Zero) {
                    drawPath(
                        upperPath,
                        brush = Brush.linearGradient(
                            0f to Color(0xFF00D5FF),
                            0.52f to Color(0xFF0095FF),
                            1f to Color(0xFF0866FF),
                            start = Offset(26f, 26f),
                            end = Offset(122f, 153f),
                        ),
                        alpha = markAlpha,
                    )
                    drawPath(
                        lowerPath,
                        brush = Brush.linearGradient(
                            0f to Color(0xFF0866FF),
                            1f to Color(0xFF0045D8),
                            start = Offset(42f, 74f),
                            end = Offset(138f, 200f),
                        ),
                        alpha = markAlpha,
                    )
                    if (pSweep in 0.02f..0.98f) {
                        val sweepX = -45f + 290f * pSweep
                        clipPath(combinedPath) {
                            drawRect(
                                brush = Brush.linearGradient(
                                    0f to Color.Transparent,
                                    0.5f to Color.White.copy(alpha = 0.85f * markAlpha),
                                    1f to Color.Transparent,
                                    start = Offset(sweepX - 34f, 16f),
                                    end = Offset(sweepX + 34f, 184f),
                                ),
                                topLeft = Offset.Zero,
                                size = Size(ZURA_VIEWPORT, ZURA_VIEWPORT),
                                blendMode = BlendMode.Plus,
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun zuraMarkPaths(): Triple<Path, Path, Path> {
    val upper = PathParser().parsePathString(UPPER_Z_DATA).toPath()
    val lower = PathParser().parsePathString(LOWER_Z_DATA).toPath()
    val both = Path().apply {
        addPath(upper)
        addPath(lower)
    }
    return Triple(upper, lower, both)
}

private suspend fun runPhase(target: Animatable<Float, AnimationVector1D>, ms: Int, easing: Easing, onProgress: (Float) -> Unit = {}) {
    var progress = 0f
    var last = -1L
    while (progress < 1f) {
        val t = withFrameNanos { it }
        if (last >= 0) progress += (t - last).coerceAtMost(25_000_000L).toFloat() / (ms * 1_000_000f)
        last = t
        target.snapTo(easing.transform(progress.coerceAtMost(1f)))
        onProgress(target.value)
    }
    target.snapTo(1f)
}

private fun smooth(from: Float, to: Float, x: Float): Float {
    val t = ((x - from) / (to - from)).coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

private const val ZURA_VIEWPORT = 200f
private const val TOTAL_MS = 520
private const val PHASE_DISSOLVE_START = 0.54f
private const val UPPER_Z_DATA =
    "M43,26 L144,26 C163,26 161,30 151,40 L75,116 C67,124 63,126 56,126 L46,126 C33,126 34,122 42,114 L82,74 C93,63 91,60 74,60 L43,60 C33.61,60 26,52.39 26,43 C26,33.61 33.61,26 43,26 Z"
private const val LOWER_Z_DATA =
    "M157,174 L56,174 C37,174 39,170 49,160 L125,84 C133,76 137,74 144,74 L154,74 C167,74 166,78 158,86 L118,126 C107,137 109,140 126,140 L157,140 C166.39,140 174,147.61 174,157 C174,166.39 166.39,174 157,174 Z"
