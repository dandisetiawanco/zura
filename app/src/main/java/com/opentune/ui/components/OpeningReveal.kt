package com.opentune.ui.components

import android.graphics.drawable.AdaptiveIconDrawable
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.opentune.ui.theme.ZuraPalette

/** Plays once per cold launch of the app, never delaying warm launches or recreations. */
object Opening {
    var played = false
}

/** Midnight launch field matching values/colors.xml opening_field. */
val OPENING_FIELD = Color(0xFF060E1F)

/**
 * ZURA Optical Reveal (650ms total):
 * Phase 1 (0..150ms): The approved ZURA mark settles inside a compact luminous optical lens
 * matching system Light (Crystal White) or Dark (Deep Sapphire) appearance.
 * Phase 2 (150..400ms): A controlled refractive specular highlight sweeps across the mark
 * while the optical surface gently expands with a subtle cobalt-cyan caustic glow.
 * Phase 3 (400..650ms): The optical surface expands and dissolves cleanly into Home's
 * optical environment while [onDive] (0..1) eases the Home canvas into place.
 */
@Composable
internal fun OpeningReveal(onDive: (Float) -> Unit, onDone: () -> Unit, icon: com.opentune.ui.settings.AppIcon? = null) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val dark = isSystemInDarkTheme()
    val mark = remember { markPath() }
    val look = remember(icon) {
        val chosen = icon ?: runCatching { com.opentune.ui.settings.AppIcon.selected(context) }.getOrDefault(com.opentune.ui.settings.AppIcon.Classic)
        runCatching { openingLook(context, chosen, with(density) { 168.dp.roundToPx() }) }.getOrNull()
    }
    val progress = remember { Animatable(0f) }
    val done by rememberUpdatedState(onDone)
    val report by rememberUpdatedState(onDive)

    LaunchedEffect(Unit) {
        runPhase(progress, TOTAL_MS, CubicBezierEasing(0.22f, 0.0f, 0.18f, 1.0f)) { t ->
            // Report settle-in progress during Phase 3 (400..650ms -> t in 0.615..1.0).
            val settleOut = smooth(PHASE_DISSOLVE_START, 1f, t)
            report(settleOut)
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

        // Phase weights:
        // p1: 0..150ms (0.00..0.23) mark + lens appear
        // p2: 150..400ms (0.23..0.62) specular sweep + subtle expansion
        // p3: 400..650ms (0.62..1.00) optical surface dissolves into Home
        val p1 = smooth(0f, 0.23f, t)
        val p2 = smooth(0.23f, PHASE_DISSOLVE_START, t)
        val p3 = smooth(PHASE_DISSOLVE_START, 1f, t)

        val fieldAlpha = 1f - p3
        if (fieldAlpha <= 0.001f) return@Canvas

        // Continuous optical backdrop matching system appearance so zero black/white flash occurs.
        val backdropBrush = if (dark) {
            Brush.verticalGradient(
                0f to Color(0xFF071633),
                0.5f to Color(0xFF050C1B),
                1f to Color(0xFF061126),
            )
        } else {
            Brush.verticalGradient(
                0f to Color(0xFFE7F0FF),
                0.5f to Color(0xFFF3F8FF),
                1f to Color(0xFFE5EFFD),
            )
        }
        drawRect(backdropBrush, alpha = fieldAlpha)

        // Controlled optical cobalt/cyan bloom breathing behind the central glass lens.
        val haloRadius = minOf(w, h) * (0.34f + 0.26f * p2 + 0.30f * p3)
        val haloAlpha = (0.22f + 0.20f * p2) * (1f - p3)
        drawCircle(
            brush = Brush.radialGradient(
                0f to ZuraPalette.signatureBlue.copy(alpha = haloAlpha),
                0.52f to ZuraPalette.crystalCyan.copy(alpha = haloAlpha * 0.55f),
                1f to Color.Transparent,
                center = center,
                radius = haloRadius,
            ),
            radius = haloRadius,
            center = center,
        )

        // Central luminous optical glass squircle holding the ZURA mark.
        val lensScale = (0.94f + 0.06f * p1) * (1f + 0.14f * p2 + 0.34f * p3)
        val lensSide = 124.dp.toPx() * lensScale
        val lensCorner = CornerRadius(34.dp.toPx() * lensScale, 34.dp.toPx() * lensScale)
        val lensTopLeft = Offset(center.x - lensSide / 2f, center.y - lensSide / 2f)
        val lensAlpha = (0.85f + 0.15f * p1) * (1f - p3)

        val glassFill = if (dark) {
            Brush.linearGradient(
                0f to Color(0xCC0A224F),
                0.55f to Color(0xB3061738),
                1f to Color(0xCC09204A),
                start = lensTopLeft,
                end = Offset(lensTopLeft.x + lensSide, lensTopLeft.y + lensSide),
            )
        } else {
            Brush.linearGradient(
                0f to Color(0xF2FFFFFF),
                0.55f to Color(0xD9EDF5FF),
                1f to Color(0xE6F8FBFF),
                start = lensTopLeft,
                end = Offset(lensTopLeft.x + lensSide, lensTopLeft.y + lensSide),
            )
        }
        drawRoundRect(
            brush = glassFill,
            topLeft = lensTopLeft,
            size = Size(lensSide, lensSide),
            cornerRadius = lensCorner,
            alpha = lensAlpha,
        )

        // Specular bevel rim around the optical lens.
        val rimBrush = Brush.linearGradient(
            0f to Color.White.copy(alpha = if (dark) 0.85f else 0.98f),
            0.45f to ZuraPalette.iceBlue.copy(alpha = if (dark) 0.45f else 0.65f),
            0.78f to ZuraPalette.crystalCyan.copy(alpha = 0.38f),
            1f to Color.White.copy(alpha = 0.72f),
            start = lensTopLeft,
            end = Offset(lensTopLeft.x + lensSide, lensTopLeft.y + lensSide),
        )
        drawRoundRect(
            brush = rimBrush,
            topLeft = lensTopLeft,
            size = Size(lensSide, lensSide),
            cornerRadius = lensCorner,
            alpha = lensAlpha,
            style = Stroke(width = 1.4.dp.toPx()),
        )

        // Approved ZURA mark centered inside the optical lens.
        val markScale = (lensSide * 0.82f) / MARK_VIEWPORT
        val markAlpha = (0.90f + 0.10f * p1) * (1f - smooth(0.58f, 0.92f, t))
        if (markAlpha > 0.001f) {
            translate(center.x - MARK_VIEWPORT / 2f * markScale, center.y - MARK_VIEWPORT / 2f * markScale) {
                scale(markScale, markScale, pivot = Offset.Zero) {
                    val fg = look?.foreground
                    if (fg != null) {
                        val full = IntSize(MARK_VIEWPORT.toInt(), MARK_VIEWPORT.toInt())
                        drawImage(fg, dstSize = full, alpha = markAlpha, filterQuality = FilterQuality.Medium)
                    } else {
                        drawPath(mark, if (dark) Color.White else ZuraPalette.signatureBlue, alpha = markAlpha)
                    }
                    // Phase 2 diagonal refractive light sweep across the mark.
                    if (p2 in 0.02f..0.98f) {
                        val sweepX = -26f + 162f * p2
                        clipPath(mark) {
                            drawRect(
                                brush = Brush.linearGradient(
                                    0f to Color.Transparent,
                                    0.5f to Color.White.copy(alpha = 0.82f * markAlpha),
                                    1f to Color.Transparent,
                                    start = Offset(sweepX - 20f, 18f),
                                    end = Offset(sweepX + 20f, 92f),
                                ),
                                topLeft = Offset(0f, 0f),
                                size = Size(MARK_VIEWPORT, MARK_VIEWPORT),
                                blendMode = BlendMode.Plus,
                            )
                        }
                    }
                }
            }
        }
    }
}

private class OpeningLook(
    val foreground: ImageBitmap?,
)

private fun openingLook(context: android.content.Context, icon: com.opentune.ui.settings.AppIcon, px: Int): OpeningLook? {
    val adaptive = context.resources.getDrawable(icon.resource, context.theme) as? AdaptiveIconDrawable ?: return null
    val d = adaptive.foreground ?: return null
    val bitmap = android.graphics.Bitmap.createBitmap(px, px, android.graphics.Bitmap.Config.ARGB_8888)
    d.setBounds(0, 0, px, px)
    d.draw(android.graphics.Canvas(bitmap))
    return OpeningLook(bitmap.asImageBitmap())
}

/**
 * Advances [target] over [ms] of frame time, capping late frames so startup never freezes or skips abruptly.
 */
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

private const val TOTAL_MS = 650
private const val PHASE_DISSOLVE_START = 0.615f
