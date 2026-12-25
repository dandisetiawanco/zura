package com.ngoprek.zura.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.materialkolor.hct.Hct
import com.ngoprek.zura.R
import com.ngoprek.zura.ui.components.Dither.drawDither
import com.ngoprek.zura.ui.theme.ZuraPalette

/**
 * Optical environment variants matching ZURA Flow's sculptural optical identity.
 * Player, Queue, and Lyrics share the adaptive album-driven sculptural glass field
 * with distinct diffusion depth per screen; Home, Library, Search, and Settings use
 * ZURA's Crystal White / Deep Sapphire brand optical canvas.
 */
enum class OpticalVariant {
    PLAYER,
    QUEUE,
    LYRICS,
    DARK_HEADER,
    LIGHT_HEADER,
    DARK_CANVAS,
    LIGHT_CANVAS,
    AMOLED,
}

/**
 * Contrast-calibrated chromatic lighting palette derived from downsampled album artwork.
 * Falls back gracefully to ZURA's signature cobalt/sapphire tones for grayscale or missing art.
 */
@Immutable
data class AdaptiveOpticalPalette(
    val foundation: Color,
    val dominant: Color,
    val secondary: Color,
    val accent: Color,
    val highlight: Color,
    val isNeutral: Boolean = false,
) {
    companion object {
        val DefaultBlue = AdaptiveOpticalPalette(
            foundation = Color(0xFF040D22),
            dominant = Color(0xFF08358A),
            secondary = Color(0xFF071E4A),
            accent = Color(0xFF0A66FF),
            highlight = Color(0xFF66D4FF),
            isNeutral = true,
        )
    }
}

/**
 * Extracts a harmonious 5-stop optical glass palette from [artworkPalette] using HCT perceptual
 * color space: rejects muddy/washed-out luminance, preserves authentic album hue (crimson ->
 * burgundy crystal, green -> emerald glass, violet -> midnight amethyst, blue -> sapphire),
 * and keeps neutral artwork refined in signature ZURA sapphire/graphite glass.
 */
fun adaptiveOpticalPalette(artworkPalette: List<Color>): AdaptiveOpticalPalette {
    if (artworkPalette.isEmpty()) return AdaptiveOpticalPalette.DefaultBlue
    val hcts = artworkPalette.map { Hct.fromInt(it.toArgb()) }
    val chromatic = hcts.filter { it.chroma >= 16.0 }
    if (chromatic.isEmpty()) {
        // Grayscale / monochrome album art: subtle graphite-silver infused with ZURA deep sapphire.
        return AdaptiveOpticalPalette(
            foundation = Color(0xFF070C17),
            dominant = Color(0xFF142748),
            secondary = Color(0xFF101929),
            accent = Color(0xFF2F64B8),
            highlight = Color(0xFFB5D2F5),
            isNeutral = true,
        )
    }
    val lead = chromatic[0]
    val pair = chromatic.firstOrNull { kotlin.math.abs(it.hue - lead.hue) > 18.0 }
        ?: Hct.from((lead.hue + 26.0) % 360.0, lead.chroma * 0.85, lead.tone)

    fun hctColor(hue: Double, chroma: Double, tone: Double): Color =
        Color(Hct.from(hue, chroma.coerceIn(0.0, 88.0), tone.coerceIn(4.0, 92.0)).toInt())

    val cLead = lead.chroma.coerceIn(28.0, 74.0)
    val cPair = pair.chroma.coerceIn(22.0, 68.0)

    return AdaptiveOpticalPalette(
        foundation = hctColor(lead.hue, cLead * 0.42, 9.0),
        dominant = hctColor(lead.hue, cLead * 0.92, 31.0),
        secondary = hctColor(pair.hue, cPair * 0.82, 22.0),
        accent = hctColor(lead.hue, (cLead * 1.08).coerceAtMost(84.0), 54.0),
        highlight = hctColor(pair.hue, (cPair * 0.72).coerceAtMost(64.0), 78.0),
        isNeutral = false,
    )
}

/** Smoothly crossfading adaptive palette read during draw phase (zero recomposition per frame). */
@Stable
class FadingAdaptiveOpticalPalette(
    val target: AdaptiveOpticalPalette,
    private val foundation: State<Color>,
    private val dominant: State<Color>,
    private val secondary: State<Color>,
    private val accent: State<Color>,
    private val highlight: State<Color>,
) {
    fun now(): AdaptiveOpticalPalette = AdaptiveOpticalPalette(
        foundation = foundation.value,
        dominant = dominant.value,
        secondary = secondary.value,
        accent = accent.value,
        highlight = highlight.value,
        isNeutral = target.isNeutral,
    )
}

/**
 * Remembers and smoothly crossfades (580ms) the album-driven optical palette for [artworkUrl].
 * Reuses cached downsampled palette extraction from [com.ngoprek.zura.ui.theme.rememberArtworkPalette]
 * with keepLast = true to prevent white flashes or abrupt color jumps between tracks.
 */
@Composable
fun rememberAdaptiveOpticalPalette(artworkUrl: String?): FadingAdaptiveOpticalPalette {
    val extracted = com.ngoprek.zura.ui.theme.rememberArtworkPalette(artworkUrl, keepLast = true)
    val target = remember(extracted) { adaptiveOpticalPalette(extracted) }
    val spec = tween<Color>(durationMillis = 580)
    val foundation = animateColorAsState(target.foundation, spec, label = "optFoundation")
    val dominant = animateColorAsState(target.dominant, spec, label = "optDominant")
    val secondary = animateColorAsState(target.secondary, spec, label = "optSecondary")
    val accent = animateColorAsState(target.accent, spec, label = "optAccent")
    val highlight = animateColorAsState(target.highlight, spec, label = "optHighlight")
    return remember(target) {
        FadingAdaptiveOpticalPalette(target, foundation, dominant, secondary, accent, highlight)
    }
}

@Composable
fun OpticalEnvironment(
    variant: OpticalVariant,
    modifier: Modifier = Modifier,
    ambient: () -> Color? = { null },
    adaptive: FadingAdaptiveOpticalPalette? = null,
) {
    when (variant) {
        OpticalVariant.PLAYER, OpticalVariant.QUEUE, OpticalVariant.LYRICS -> {
            Crossfade(
                targetState = variant,
                animationSpec = tween(360),
                modifier = modifier,
                label = "opticalEnvironment",
            ) { active ->
                SculpturalOpticalBackdrop(active, adaptive, Modifier.fillMaxSize())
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

/**
 * Maps luminance from the monochrome sculptural liquid-glass WebP asset into the current
 * album's [foundation -> dominant -> highlight] optical color ramp via a single GPU ColorMatrix,
 * keeping 100% of the curved 3D glass folds without allocating per-track bitmaps.
 */
private fun opticalRelightMatrix(p: AdaptiveOpticalPalette): ColorMatrix {
    val f = p.foundation
    val h = lerp(p.accent, p.highlight, 0.52f)
    // Luminance coefficients (Rec. 709) mapped across [foundation .. bright crystal highlight].
    val lr = 0.2126f
    val lg = 0.7152f
    val lb = 0.0722f
    val dr = (h.red - f.red) * 1.18f
    val dg = (h.green - f.green) * 1.18f
    val db = (h.blue - f.blue) * 1.18f
    return ColorMatrix(
        floatArrayOf(
            lr * dr, lg * dr, lb * dr, 0f, f.red * 255f,
            lr * dg, lg * dg, lb * dg, 0f, f.green * 255f,
            lr * db, lg * db, lb * db, 0f, f.blue * 255f,
            0f, 0f, 0f, 1f, 0f,
        ),
    )
}

@Composable
private fun SculpturalOpticalBackdrop(
    variant: OpticalVariant,
    adaptive: FadingAdaptiveOpticalPalette?,
    modifier: Modifier,
) {
    val isLyrics = variant == OpticalVariant.LYRICS
    val isQueue = variant == OpticalVariant.QUEUE
    val drawableRes = if (isLyrics) R.drawable.zura_optical_lyrics_bg else R.drawable.zura_optical_player_bg
    Box(modifier) {
        // 1. Deep album-driven ambient tonal base so zero flash occurs before/during transitions.
        Box(
            Modifier.fillMaxSize().drawBehind {
                val p = adaptive?.now() ?: AdaptiveOpticalPalette.DefaultBlue
                drawRect(
                    Brush.verticalGradient(
                        0f to p.dominant,
                        0.52f to p.secondary,
                        1f to p.foundation,
                    ),
                )
            },
        )
        // 2. Cached 3D sculptural liquid-glass texture dynamically relit in the album's optical hues.
        val currentPalette = adaptive?.now() ?: AdaptiveOpticalPalette.DefaultBlue
        val colorFilter = remember(currentPalette.foundation, currentPalette.accent, currentPalette.highlight, currentPalette.isNeutral) {
            if (adaptive == null || currentPalette == AdaptiveOpticalPalette.DefaultBlue) null
            else ColorFilter.colorMatrix(opticalRelightMatrix(currentPalette))
        }
        Image(
            painter = painterResource(drawableRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            colorFilter = colorFilter,
            alpha = when {
                isLyrics -> 0.58f
                isQueue -> 0.84f
                else -> 1f
            },
            modifier = Modifier.fillMaxSize(),
        )
        // 3. Album-derived optical caustic light pools + tailored contrast veil per screen.
        Box(
            Modifier.fillMaxSize().drawBehind {
                val w = size.width
                val h = size.height
                if (w <= 0f || h <= 0f) return@drawBehind
                val p = adaptive?.now() ?: AdaptiveOpticalPalette.DefaultBlue

                // Soft chromatic illumination pools responding naturally to the album cover.
                drawRect(
                    Brush.radialGradient(
                        0f to p.accent.copy(alpha = if (isLyrics) 0.28f else if (isQueue) 0.24f else 0.34f),
                        0.55f to p.dominant.copy(alpha = if (isLyrics) 0.14f else 0.16f),
                        1f to Color.Transparent,
                        center = Offset(w * 0.16f, h * 0.18f),
                        radius = maxOf(w, h) * 0.68f,
                    ),
                )
                drawRect(
                    Brush.radialGradient(
                        0f to p.highlight.copy(alpha = if (isLyrics) 0.14f else if (isQueue) 0.12f else 0.22f),
                        0.48f to p.secondary.copy(alpha = 0.14f),
                        1f to Color.Transparent,
                        center = Offset(w * 0.86f, h * 0.78f),
                        radius = maxOf(w, h) * 0.62f,
                    ),
                )

                // Screen-specific optical diffusion & contrast protection:
                // Lyrics: calm borderless deep diffusion; Queue: strong legible diffusion; Player: crisp edge vignette.
                val scrim = when {
                    isLyrics -> Brush.verticalGradient(
                        0f to p.foundation.copy(alpha = 0.64f),
                        0.42f to p.foundation.copy(alpha = 0.56f),
                        0.82f to p.foundation.copy(alpha = 0.66f),
                        1f to Color(0xFF040812).copy(alpha = 0.80f),
                    )
                    isQueue -> Brush.verticalGradient(
                        0f to p.foundation.copy(alpha = 0.52f),
                        0.5f to p.foundation.copy(alpha = 0.46f),
                        1f to Color(0xFF040812).copy(alpha = 0.68f),
                    )
                    else -> Brush.radialGradient(
                        0f to Color.Transparent,
                        0.72f to p.foundation.copy(alpha = 0.18f),
                        1f to Color(0xFF040812).copy(alpha = 0.46f),
                        center = Offset(w * 0.5f, h * 0.48f),
                        radius = maxOf(w, h) * 0.78f,
                    )
                }
                drawRect(scrim)
                drawRect(
                    Brush.verticalGradient(
                        0f to Color(0xFF040812).copy(alpha = if (isLyrics) 0.40f else 0.24f),
                        0.18f to Color.Transparent,
                    ),
                )
                drawRect(
                    Brush.verticalGradient(
                        0.78f to Color.Transparent,
                        1f to Color(0xFF040812).copy(alpha = if (isLyrics) 0.48f else 0.34f),
                    ),
                )
                drawDither(0.025f)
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
 * Full-viewport continuous optical atmosphere for ZURA Flow Home, Library, Search, and Settings.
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
