package com.opentune.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.opentune.ui.components.Dither.drawDither
import com.opentune.ui.theme.ZuraPalette

/**
 * Optical environment variants matching ZURA's semantic theme surfaces.
 * Static, cached geometry — rebuilt only when size or variant changes.
 */
enum class OpticalVariant {
    PLAYER,
    DARK_HEADER,
    LIGHT_HEADER,
    AMOLED,
}

private data class RibbonGeometry(
    val fill: Path,
    val topEdge: Path,
    val bottomEdge: Path,
    val p0: Offset,
    val p1: Offset,
    val p2: Offset,
    val p3: Offset,
)

private fun buildRibbon(
    w: Float,
    h: Float,
    x0: Float,
    y0: Float,
    cx1: Float,
    cy1: Float,
    cx2: Float,
    cy2: Float,
    x3: Float,
    y3: Float,
    halfThickness: Float,
): RibbonGeometry {
    val p0 = Offset(x0 * w, y0 * h)
    val c1 = Offset(cx1 * w, cy1 * h)
    val c2 = Offset(cx2 * w, cy2 * h)
    val p3 = Offset(x3 * w, y3 * h)
    val ht = halfThickness * h
    val topEdge = Path().apply {
        moveTo(p0.x, p0.y - ht)
        cubicTo(c1.x, c1.y - ht, c2.x, c2.y - ht, p3.x, p3.y - ht)
    }
    val bottomEdge = Path().apply {
        moveTo(p0.x, p0.y + ht)
        cubicTo(c1.x, c1.y + ht, c2.x, c2.y + ht, p3.x, p3.y + ht)
    }
    val fill = Path().apply {
        moveTo(p0.x, p0.y - ht)
        cubicTo(c1.x, c1.y - ht, c2.x, c2.y - ht, p3.x, p3.y - ht)
        lineTo(p3.x, p3.y + ht)
        cubicTo(c2.x, c2.y + ht, c1.x, c1.y + ht, p0.x, p0.y + ht)
        close()
    }
    return RibbonGeometry(fill, topEdge, bottomEdge, p0, c1, c2, p3)
}

/**
 * Sculptural ZURA Optical Blue environment with curved, tube-shaded light ribbons,
 * crisp white edge highlights, subtle cyan caustics, and optional artwork-derived
 * ambient light. Designed so floating Crystal/Ice glass visibly bends real contrast.
 */
@Composable
fun OpticalEnvironment(
    variant: OpticalVariant,
    modifier: Modifier = Modifier,
    ambient: () -> Color? = { null },
) {
    val isHeader = variant == OpticalVariant.LIGHT_HEADER || variant == OpticalVariant.DARK_HEADER
    val cacheModifier = if (isHeader) {
        modifier.graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    } else {
        modifier
    }
    Box(
        cacheModifier.drawWithCache {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@drawWithCache onDrawBehind {}

            val ribbonA = buildRibbon(
                w, h,
                x0 = -0.10f, y0 = 0.18f,
                cx1 = 0.36f, cy1 = 0.04f,
                cx2 = 0.70f, cy2 = 0.46f,
                x3 = 1.12f, y3 = 0.34f,
                halfThickness = 0.085f,
            )
            // Ribbon B deliberately sweeps across the lower player control zone so Crystal glass bends it.
            val ribbonB = buildRibbon(
                w, h,
                x0 = -0.12f, y0 = 0.80f,
                cx1 = 0.34f, cy1 = 0.67f,
                cx2 = 0.66f, cy2 = 0.87f,
                x3 = 1.12f, y3 = 0.61f,
                halfThickness = 0.068f,
            )
            val ribbonC = buildRibbon(
                w, h,
                x0 = 0.12f, y0 = 1.04f,
                cx1 = 0.45f, cy1 = 0.90f,
                cx2 = 0.80f, cy2 = 0.82f,
                x3 = 1.12f, y3 = 0.70f,
                halfThickness = 0.018f,
            )

            val topStroke = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
            val softStroke = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
            val bottomStroke = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)

            val baseBrush = when (variant) {
                OpticalVariant.PLAYER, OpticalVariant.DARK_HEADER -> Brush.linearGradient(
                    0f to ZuraPalette.ocean,
                    0.44f to ZuraPalette.deepBlue,
                    0.76f to ZuraPalette.primaryBlue,
                    1f to Color(0xFF002A73),
                    start = Offset.Zero,
                    end = Offset(w * 0.42f, h),
                )
                OpticalVariant.LIGHT_HEADER -> Brush.linearGradient(
                    0f to Color(0xFFDCF0FF),
                    0.52f to ZuraPalette.porcelain,
                    1f to ZuraPalette.pureWhite,
                    start = Offset.Zero,
                    end = Offset(w * 0.3f, h),
                )
                OpticalVariant.AMOLED -> Brush.verticalGradient(
                    0f to Color.Black,
                    1f to Color.Black,
                )
            }

            val ribbonAFill = when (variant) {
                OpticalVariant.LIGHT_HEADER -> Brush.linearGradient(
                    0f to ZuraPalette.electricBlue.copy(alpha = 0.36f),
                    0.48f to ZuraPalette.ice.copy(alpha = 0.48f),
                    1f to ZuraPalette.primaryBlue.copy(alpha = 0.16f),
                    start = Offset(0f, 0.06f * h),
                    end = Offset(w * 0.25f, 0.48f * h),
                )
                OpticalVariant.AMOLED -> Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
                else -> Brush.linearGradient(
                    0f to ZuraPalette.electricBlue.copy(alpha = 0.90f),
                    0.48f to ZuraPalette.primaryBlue.copy(alpha = 0.78f),
                    1f to ZuraPalette.deepBlue.copy(alpha = 0.62f),
                    start = Offset(0f, 0.02f * h),
                    end = Offset(w * 0.28f, 0.50f * h),
                )
            }

            val ribbonBFill = when (variant) {
                OpticalVariant.LIGHT_HEADER -> Brush.linearGradient(
                    0f to ZuraPalette.ice.copy(alpha = 0.45f),
                    0.5f to ZuraPalette.electricBlue.copy(alpha = 0.28f),
                    1f to Color.Transparent,
                    start = Offset(0f, 0.62f * h),
                    end = Offset(0f, 0.94f * h),
                )
                OpticalVariant.AMOLED -> Brush.linearGradient(
                    0f to ZuraPalette.electricBlue.copy(alpha = 0.40f),
                    0.5f to ZuraPalette.primaryBlue.copy(alpha = 0.32f),
                    1f to ZuraPalette.deepBlue.copy(alpha = 0.20f),
                    start = Offset(0f, 0.62f * h),
                    end = Offset(0f, 0.94f * h),
                )
                else -> Brush.linearGradient(
                    0f to ZuraPalette.primaryBlue.copy(alpha = 0.85f),
                    0.5f to ZuraPalette.deepBlue.copy(alpha = 0.72f),
                    1f to ZuraPalette.ocean.copy(alpha = 0.58f),
                    start = Offset(0f, 0.60f * h),
                    end = Offset(0f, 0.96f * h),
                )
            }

            val ribbonCFill = Brush.linearGradient(
                0f to ZuraPalette.ice.copy(alpha = if (variant == OpticalVariant.AMOLED) 0.24f else 0.56f),
                0.55f to ZuraPalette.pureWhite.copy(alpha = if (variant == OpticalVariant.AMOLED) 0.28f else 0.62f),
                1f to ZuraPalette.opticalCyan.copy(alpha = 0.28f),
                start = Offset(0.12f * w, h),
                end = Offset(w, 0.68f * h),
            )

            val topHighlightBrush = Brush.horizontalGradient(
                0f to Color.White.copy(alpha = 0.12f),
                0.35f to Color.White.copy(alpha = if (variant == OpticalVariant.LIGHT_HEADER) 0.78f else 0.58f),
                0.78f to Color.White.copy(alpha = if (variant == OpticalVariant.LIGHT_HEADER) 0.52f else 0.38f),
                1f to Color.White.copy(alpha = 0.08f),
            )

            val softHighlightBrush = Brush.horizontalGradient(
                0f to Color.White.copy(alpha = 0.02f),
                0.45f to Color.White.copy(alpha = if (variant == OpticalVariant.LIGHT_HEADER) 0.22f else 0.10f),
                1f to Color.White.copy(alpha = 0.02f),
            )

            val bottomCyanBrush = Brush.horizontalGradient(
                0f to ZuraPalette.opticalCyan.copy(alpha = 0.08f),
                0.5f to ZuraPalette.opticalCyan.copy(alpha = if (variant == OpticalVariant.AMOLED) 0.24f else 0.38f),
                1f to ZuraPalette.opticalCyan.copy(alpha = 0.10f),
            )

            val topPool = Brush.radialGradient(
                0f to ZuraPalette.ice.copy(alpha = if (variant == OpticalVariant.LIGHT_HEADER) 0.44f else 0.22f),
                1f to Color.Transparent,
                center = Offset(w * 0.15f, h * 0.10f),
                radius = maxOf(w * 0.62f, 1f),
            )
            val bottomPool = Brush.radialGradient(
                0f to ZuraPalette.opticalCyan.copy(alpha = if (variant == OpticalVariant.LIGHT_HEADER) 0.18f else 0.18f),
                1f to Color.Transparent,
                center = Offset(w * 0.94f, h * 0.88f),
                radius = maxOf(w * 0.72f, 1f),
            )
            val headerFade = Brush.verticalGradient(
                0.68f to Color.Black,
                1f to Color.Transparent,
            )

            fun DrawScope.drawRibbon(g: RibbonGeometry, fill: Brush, edgeAlpha: Float) {
                drawPath(g.fill, fill)
                drawPath(g.topEdge, softHighlightBrush, alpha = edgeAlpha, style = softStroke)
                drawPath(g.topEdge, topHighlightBrush, alpha = edgeAlpha, style = topStroke)
                drawPath(g.bottomEdge, bottomCyanBrush, alpha = edgeAlpha, style = bottomStroke)
            }

            onDrawBehind {
                drawRect(baseBrush)
                when (variant) {
                    OpticalVariant.AMOLED -> {
                        drawRibbon(ribbonB, ribbonBFill, edgeAlpha = 0.48f)
                    }
                    OpticalVariant.LIGHT_HEADER -> {
                        drawRibbon(ribbonA, ribbonAFill, edgeAlpha = 0.78f)
                        drawRibbon(ribbonB, ribbonBFill, edgeAlpha = 0.52f)
                        drawRect(topPool)
                    }
                    OpticalVariant.PLAYER, OpticalVariant.DARK_HEADER -> {
                        drawRibbon(ribbonA, ribbonAFill, edgeAlpha = 1f)
                        drawRibbon(ribbonB, ribbonBFill, edgeAlpha = 0.96f)
                        drawPath(ribbonC.fill, ribbonCFill)
                        drawRect(topPool)
                        drawRect(bottomPool)
                        val seed = ambient()
                        if (seed != null) {
                            drawRect(
                                Brush.radialGradient(
                                    0f to seed.copy(alpha = 0.28f),
                                    1f to Color.Transparent,
                                    center = Offset(w * 0.50f, h * 0.32f),
                                    radius = maxOf(w * 0.78f, 1f),
                                ),
                            )
                        }
                    }
                }
                if (variant != OpticalVariant.AMOLED) {
                    drawDither(0.04f)
                }
                if (isHeader) {
                    drawRect(headerFade, blendMode = BlendMode.DstIn)
                }
            }
        },
    )
}
