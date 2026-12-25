package com.opentune.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.opentune.R
import com.opentune.ui.components.Dither.drawDither
import com.opentune.ui.theme.ZuraPalette

/**
 * Optical environment variants matching ZURA's sculptural optical identity.
 * Player and Lyrics use cached WebP sculptural glass renders; Home/Search
 * headers use subtle radial optical illumination with zero flat vector waves.
 */
enum class OpticalVariant {
    PLAYER,
    LYRICS,
    DARK_HEADER,
    LIGHT_HEADER,
    DARK_CANVAS,
    LIGHT_CANVAS,
    AMOLED,
}

@Composable
fun OpticalEnvironment(
    variant: OpticalVariant,
    modifier: Modifier = Modifier,
    ambient: () -> Color? = { null },
) {
    when (variant) {
        OpticalVariant.PLAYER, OpticalVariant.LYRICS -> {
            Crossfade(
                targetState = variant,
                animationSpec = tween(360),
                modifier = modifier,
                label = "opticalEnvironment",
            ) { active ->
                SculpturalOpticalBackdrop(active, Modifier.fillMaxSize())
            }
        }
        OpticalVariant.AMOLED -> {
            Box(
                modifier.drawWithCache {
                    onDrawBehind { drawRect(ZuraPalette.amoledSurface) }
                },
            )
        }
        OpticalVariant.LIGHT_HEADER, OpticalVariant.DARK_HEADER -> {
            HeaderOpticalGlow(variant, modifier)
        }
        OpticalVariant.LIGHT_CANVAS, OpticalVariant.DARK_CANVAS -> {
            ContinuousOpticalCanvas(dark = variant == OpticalVariant.DARK_CANVAS, modifier = modifier)
        }
    }
}

@Composable
private fun SculpturalOpticalBackdrop(variant: OpticalVariant, modifier: Modifier) {
    val isLyrics = variant == OpticalVariant.LYRICS
    val drawableRes = if (isLyrics) R.drawable.zura_optical_lyrics_bg else R.drawable.zura_optical_player_bg
    Box(modifier) {
        Image(
            painter = painterResource(drawableRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            Modifier.fillMaxSize().drawWithCache {
                val w = size.width
                val h = size.height
                if (w <= 0f || h <= 0f) return@drawWithCache onDrawBehind {}
                val scrim = if (isLyrics) {
                    // Calm, contrast-calibrated deep navy glaze so bright white lyrics lead effortlessly.
                    Brush.verticalGradient(
                        0f to ZuraPalette.opticalNavy.copy(alpha = 0.42f),
                        0.45f to Color(0xFF040F26).copy(alpha = 0.34f),
                        1f to ZuraPalette.nearBlack.copy(alpha = 0.56f),
                    )
                } else {
                    // Subtle optical edge vignette framing the floating refractive glass player slab.
                    Brush.radialGradient(
                        0f to Color.Transparent,
                        0.72f to ZuraPalette.opticalNavy.copy(alpha = 0.14f),
                        1f to ZuraPalette.nearBlack.copy(alpha = 0.44f),
                        center = Offset(w * 0.5f, h * 0.48f),
                        radius = maxOf(w, h) * 0.78f,
                    )
                }
                val topEdge = Brush.verticalGradient(
                    0f to ZuraPalette.nearBlack.copy(alpha = if (isLyrics) 0.36f else 0.24f),
                    0.18f to Color.Transparent,
                )
                val bottomEdge = Brush.verticalGradient(
                    0.78f to Color.Transparent,
                    1f to ZuraPalette.nearBlack.copy(alpha = if (isLyrics) 0.44f else 0.34f),
                )
                onDrawBehind {
                    drawRect(scrim)
                    drawRect(topEdge)
                    drawRect(bottomEdge)
                    drawDither(0.025f)
                }
            },
        )
    }
}

@Composable
private fun HeaderOpticalGlow(variant: OpticalVariant, modifier: Modifier) {
    val dark = variant == OpticalVariant.DARK_HEADER
    Box(
        modifier
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithCache {
                val w = size.width
                val h = size.height
                if (w <= 0f || h <= 0f) return@drawWithCache onDrawBehind {}
                val base = if (dark) {
                    Brush.verticalGradient(
                        0f to ZuraPalette.midnightBlue.copy(alpha = 0.76f),
                        0.55f to ZuraPalette.nearBlack.copy(alpha = 0.45f),
                        1f to ZuraPalette.nearBlack,
                    )
                } else {
                    Brush.verticalGradient(
                        0f to Color(0xFFECF3FF),
                        0.58f to ZuraPalette.porcelain,
                        1f to ZuraPalette.porcelain,
                    )
                }
                val primaryGlow = Brush.radialGradient(
                    0f to (if (dark) ZuraPalette.signatureBlue.copy(alpha = 0.24f) else ZuraPalette.signatureBlue.copy(alpha = 0.085f)),
                    0.6f to (if (dark) ZuraPalette.deepCobalt.copy(alpha = 0.10f) else ZuraPalette.electricBlue.copy(alpha = 0.035f)),
                    1f to Color.Transparent,
                    center = Offset(w * 0.86f, h * 0.08f),
                    radius = maxOf(w * 0.85f, 1f),
                )
                val cyanWash = Brush.radialGradient(
                    0f to (if (dark) ZuraPalette.crystalCyan.copy(alpha = 0.12f) else ZuraPalette.crystalCyan.copy(alpha = 0.07f)),
                    1f to Color.Transparent,
                    center = Offset(w * 0.12f, h * 0.24f),
                    radius = maxOf(w * 0.68f, 1f),
                )
                val fade = Brush.verticalGradient(
                    0.68f to Color.Black,
                    1f to Color.Transparent,
                )
                onDrawBehind {
                    drawRect(base)
                    drawRect(primaryGlow)
                    drawRect(cyanWash)
                    drawDither(0.02f)
                    drawRect(fade, blendMode = BlendMode.DstIn)
                }
            },
    )
}

/**
 * Full-viewport continuous optical atmosphere for ZURA V3 Home, Library, Search, and Settings.
 * Light mode radiates Crystal White with flowing Meta Blue and Cyan optical caustics;
 * Dark mode creates an OLED-friendly Deep Sapphire optical field for refractive glass panels.
 */
@Composable
private fun ContinuousOpticalCanvas(dark: Boolean, modifier: Modifier) {
    Box(
        modifier.drawWithCache {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@drawWithCache onDrawBehind {}
            val base = if (dark) {
                Brush.verticalGradient(
                    0f to Color(0xFF071633),
                    0.35f to Color(0xFF050C1B),
                    0.72f to Color(0xFF040914),
                    1f to Color(0xFF061126),
                )
            } else {
                Brush.verticalGradient(
                    0f to Color(0xFFE7F0FF),
                    0.34f to Color(0xFFF3F8FF),
                    0.70f to Color(0xFFEBF3FF),
                    1f to Color(0xFFE3EEFF),
                )
            }
            val topRightCobalt = Brush.radialGradient(
                0f to (if (dark) ZuraPalette.signatureBlue.copy(alpha = 0.34f) else ZuraPalette.signatureBlue.copy(alpha = 0.16f)),
                0.55f to (if (dark) ZuraPalette.deepCobalt.copy(alpha = 0.14f) else ZuraPalette.electricBlue.copy(alpha = 0.07f)),
                1f to Color.Transparent,
                center = Offset(w * 0.88f, h * 0.08f),
                radius = maxOf(w, h) * 0.62f,
            )
            val midLeftCyan = Brush.radialGradient(
                0f to (if (dark) ZuraPalette.crystalCyan.copy(alpha = 0.16f) else ZuraPalette.crystalCyan.copy(alpha = 0.14f)),
                0.55f to (if (dark) ZuraPalette.signatureBlue.copy(alpha = 0.08f) else ZuraPalette.iceBlue.copy(alpha = 0.12f)),
                1f to Color.Transparent,
                center = Offset(w * 0.10f, h * 0.36f),
                radius = maxOf(w, h) * 0.56f,
            )
            val lowerRightSapphire = Brush.radialGradient(
                0f to (if (dark) ZuraPalette.electricBlue.copy(alpha = 0.22f) else ZuraPalette.signatureBlue.copy(alpha = 0.13f)),
                0.58f to (if (dark) ZuraPalette.opticalNavy.copy(alpha = 0.16f) else ZuraPalette.iceBlue.copy(alpha = 0.09f)),
                1f to Color.Transparent,
                center = Offset(w * 0.90f, h * 0.78f),
                radius = maxOf(w, h) * 0.58f,
            )
            val bottomLeftGlow = Brush.radialGradient(
                0f to (if (dark) ZuraPalette.crystalCyan.copy(alpha = 0.12f) else ZuraPalette.crystalCyan.copy(alpha = 0.10f)),
                1f to Color.Transparent,
                center = Offset(w * 0.18f, h * 0.92f),
                radius = maxOf(w, h) * 0.44f,
            )
            onDrawBehind {
                drawRect(base)
                drawRect(topRightCobalt)
                drawRect(midLeftCyan)
                drawRect(lowerRightSapphire)
                drawRect(bottomLeftGlow)
                drawDither(0.018f)
            }
        },
    )
}
