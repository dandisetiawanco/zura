package com.ngoprek.zura.ui.components

import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import android.os.Build
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.geometry.isUnspecified
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.ui.graphics.Brush
import dev.chrisbanes.haze.HazeInputScale
import dev.chrisbanes.haze.HazeProgressive
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import com.ngoprek.zura.ui.theme.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.ngoprek.zura.ui.theme.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.colorControls
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.highlight.HighlightStyle
import com.kyant.backdrop.shadow.Shadow
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.lerp
import com.ngoprek.zura.data.settings.AppSettings
import com.ngoprek.zura.ui.theme.LocalZuraColors
import com.ngoprek.zura.ui.theme.ZuraPalette
import com.ngoprek.zura.ui.theme.ZuraSemanticColors
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import androidx.compose.ui.res.vectorResource
import com.ngoprek.zura.ui.theme.AppIcons
import com.ngoprek.zura.ui.pageBleed
import com.ngoprek.zura.ui.pageBleedPadding

/** The content layer that floating glass blurs, provided by the app shell. */
val LocalHazeState = staticCompositionLocalOf<HazeState?> { null }

/**
 * A tinted page's wash: its colour at the top, the background its gradient
 * eases toward, and the cover's second colour glowing in from the side.
 * Provided by the page's tint wrapper, so a bar frosted over the page can
 * paint the same backdrop instead of guessing from one flat colour.
 */
data class PageWash(val tint: Color, val base: Color, val glow: Color)

val LocalPageWash = staticCompositionLocalOf<PageWash?> { null }

/**
 * The layer the optical glass refracts. Only glass drawn outside that layer gets
 * one (the nav pill, mini player, player slab, and page header buttons): glass
 * inside the layer it samples would sample itself.
 */
val LocalBackdrop = staticCompositionLocalOf<com.kyant.backdrop.Backdrop?> { null }

/** Lens refraction needs runtime shaders, which arrived in Android 13. */
val liquidGlassSupported: Boolean get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

/** Blurring a recorded layer needs RenderEffect, which arrived in Android 12. */
val backdropBlurSupported: Boolean get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

/**
 * Automatically selects the optical rendering tier without user-facing glass modes:
 * battery saver / thermal / slow frames degrade LENS → FROST to preserve visual identity.
 */
@Composable
private fun glassRenderer(reduceBlur: Boolean = AppSettings.ui.collectAsState().value.reduceBlur): GlassRenderer {
    return renderer(
        api = Build.VERSION.SDK_INT,
        accelerated = androidx.compose.ui.platform.LocalView.current.isHardwareAccelerated &&
            !Build.FINGERPRINT.contains("robolectric", ignoreCase = true),
        reduceBlur = reduceBlur || GlassPerformance.systemReduceTransparency,
        refraction = !GlassPerformance.lite,
    )
}

@Composable
fun backdropBlurOn(): Boolean = glassRenderer() != GlassRenderer.SOLID

@Composable
fun liquidGlassOn(): Boolean = glassRenderer() == GlassRenderer.LENS

/** Saturation boost for FROST fallback surfaces. */
private const val FROST_SATURATION = 1.35f

private fun ZuraSemanticColors.roleFilm(role: GlassRole): Color = when (role) {
    GlassRole.CRYSTAL -> glassFilmCrystal
    GlassRole.PORCELAIN -> glassFilmPorcelain
    GlassRole.SAPPHIRE -> glassFilmSapphire
    GlassRole.FROST -> glassFilmFrost
    GlassRole.LENS -> glassFilmLens
    GlassRole.OPTICAL_SLAB -> Color(0x4703163B)
    GlassRole.ICE -> glassFilmIce
    GlassRole.AZURE -> glassFilmAzure
    GlassRole.MIDNIGHT -> glassFilmMidnight
}

/**
 * Draws deep diffused Sapphire optical depth for Queue, Liquid Lyrics, and sapphire slabs.
 * Guarantees crisp white typography over refractive optical backdrops.
 */
private fun DrawScope.drawSapphireSlabOverlay() {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return
    drawRect(
        Brush.verticalGradient(
            0f to Color(0x52041940),
            0.35f to Color(0x66031434),
            0.75f to Color(0x78020F29),
            1f to Color(0x88020B20),
        ),
    )
    drawRect(
        Brush.radialGradient(
            0f to Color.White.copy(alpha = 0.22f),
            0.46f to ZuraPalette.iceBlue.copy(alpha = 0.10f),
            1f to Color.Transparent,
            center = Offset(w * 0.20f, -h * 0.08f),
            radius = maxOf(w, h) * 0.68f,
        ),
    )
    drawRect(
        Brush.radialGradient(
            0f to ZuraPalette.crystalCyan.copy(alpha = 0.14f),
            1f to Color.Transparent,
            center = Offset(w * 0.88f, h * 0.96f),
            radius = maxOf(w, h) * 0.52f,
        ),
    )
    drawRect(
        Brush.verticalGradient(
            0f to Color.White.copy(alpha = 0.18f),
            0.06f to Color.Transparent,
            0.92f to Color.Transparent,
            1f to ZuraPalette.iceBlue.copy(alpha = 0.12f),
        ),
    )
}

/**
 * Draws sculptural optical glass depth, curved specular highlights, and a bottom
 * sapphire contrast veil for the unified Now Playing slab (works across LENS, FROST, SOLID).
 */
private fun DrawScope.drawOpticalSlabOverlay() {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return
    // Controlled vertical sapphire body depth: clear luminous upper half, deeper navy lower half
    // so pure white track title, seekbar, and controls always hold crisp readability over bright ridges.
    drawRect(
        Brush.verticalGradient(
            0f to Color(0x22062458),
            0.38f to Color(0x1E041940),
            0.66f to Color(0x46031433),
            1f to Color(0x66020E26),
        ),
    )
    // Upper curved optical specular reflection catch.
    drawRect(
        Brush.radialGradient(
            0f to Color.White.copy(alpha = 0.34f),
            0.44f to ZuraPalette.iceBlue.copy(alpha = 0.14f),
            1f to Color.Transparent,
            center = Offset(w * 0.22f, -h * 0.12f),
            radius = maxOf(w, h) * 0.72f,
        ),
    )
    // Subtle cyan optical caustic along lower-right curve.
    drawRect(
        Brush.radialGradient(
            0f to ZuraPalette.crystalCyan.copy(alpha = 0.18f),
            1f to Color.Transparent,
            center = Offset(w * 0.86f, h * 0.94f),
            radius = maxOf(w, h) * 0.56f,
        ),
    )
    // Top and bottom internal rim luminance.
    drawRect(
        Brush.verticalGradient(
            0f to Color.White.copy(alpha = 0.24f),
            0.08f to Color.Transparent,
            0.88f to Color.Transparent,
            1f to ZuraPalette.iceBlue.copy(alpha = 0.16f),
        ),
    )
}

/**
 * Draws the curved top specular reflection, bottom optical caustic band,
 * and optional touch-following light pool over a glass surface.
 */
private fun DrawScope.drawOpticalSheen(
    dark: Boolean,
    causticTint: Boolean,
    touch: LiquidTouch? = null,
    press: Float = 0f,
) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return
    drawRect(
        Brush.radialGradient(
            0f to Color.White.copy(alpha = if (dark) 0.24f else 0.42f),
            1f to Color.Transparent,
            center = Offset(w * 0.28f, -h * 0.35f),
            radius = maxOf(w, h) * 0.95f,
        ),
    )
    drawRect(
        Brush.verticalGradient(
            0.84f to Color.Transparent,
            1f to Color.White.copy(alpha = if (dark) 0.08f else 0.14f),
        ),
    )
    if (causticTint && dark) {
        drawRect(
            Brush.verticalGradient(
                0.86f to Color.Transparent,
                1f to ZuraPalette.opticalCyan.copy(alpha = 0.10f),
            ),
        )
    }
    if (touch != null) touchLight(touch, press, dark)
}

/**
 * Applies ZURA's single signature optical glass material.
 * Refraction, blur, and chromatic dispersion apply only to sampled backdrop pixels;
 * foreground typography, icons, album artwork, and touch targets remain razor sharp.
 */
@Composable
fun Modifier.glass(
    shape: Shape,
    tint: Color = Color.Unspecified,
    touchResponse: Boolean = true,
    swell: Boolean = true,
    role: GlassRole = GlassRole.ICE,
    artworkTint: Color? = null,
): Modifier {
    val ui by AppSettings.ui.collectAsState()
    val zura = LocalZuraColors.current
    val renderer = glassRenderer(ui.reduceBlur)
    val liquidOn = renderer == GlassRenderer.LENS && role.usesLens
    val sample = renderer != GlassRenderer.SOLID
    val haze = LocalHazeState.current
    val backdrop = LocalBackdrop.current
    val dark = zura.isDark
    val dense = ui.reduceBlur || GlassPerformance.systemReduceTransparency

    val baseRoleFilm = zura.roleFilm(role)
    val explicitTint = tint != Color.Unspecified
    val resolvedBase = if (explicitTint && tint.alpha < 1f) tint else baseRoleFilm
    val faceColor = if (artworkTint != null && role != GlassRole.MIDNIGHT && role != GlassRole.PORCELAIN) {
        val blend = when (role) {
            GlassRole.OPTICAL_SLAB, GlassRole.SAPPHIRE -> 0.42f
            else -> if (dark) 0.18f else 0.12f
        }
        lerp(resolvedBase.copy(alpha = 1f), artworkTint.copy(alpha = 1f), blend)
            .copy(alpha = resolvedBase.alpha)
    } else resolvedBase
    val filmAlpha = if (explicitTint && tint.alpha < 1f) {
        role.filmAlpha(tint.alpha, dense)
    } else if (dense) {
        baseRoleFilm.alpha + (1f - baseRoleFilm.alpha) * 0.52f
    } else {
        baseRoleFilm.alpha
    }
    val frostFilm = faceColor.copy(alpha = filmAlpha)

    val lite = GlassPerformance.lite || androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp >= 840
    val hairline = remember(zura) {
        Brush.linearGradient(
            0f to Color.White.copy(alpha = 0.55f),
            0.5f to Color.White.copy(alpha = 0.08f),
            1f to Color.White.copy(alpha = 0.25f),
        )
    }
    val lightHairlineColor = zura.glassBorder.copy(alpha = 0.10f)
    val touch = remember { LiquidTouch() }
    var boxWidthPx by remember { mutableFloatStateOf(0f) }
    val liquid = backdrop != null && liquidOn
    val live = liquid && !GlassPerformance.lite && !ui.reduceAnimation && touchResponse && android.animation.ValueAnimator.areAnimatorsEnabled()
    val press by animateFloatAsState(
        if (live && touch.down) 1f else 0f,
        spring(dampingRatio = 0.84f, stiffness = 400f),
        label = "liquidPress",
    )
    val body = (if (live) this.liquidTouch(touch, swell) { press } else this)
        .onSizeChanged { boxWidthPx = it.width.toFloat() }
    if (liquid) {
        androidx.compose.runtime.DisposableEffect(Unit) {
            GlassPerformance.glassShowing++
            onDispose { GlassPerformance.glassShowing-- }
        }
    }
    val shadowColor = if (dark || role == GlassRole.OPTICAL_SLAB || role == GlassRole.SAPPHIRE) ZuraPalette.opticalNavy else ZuraPalette.deepCobalt
    val shadowAlpha = when {
        role == GlassRole.OPTICAL_SLAB -> 0.54f
        role == GlassRole.SAPPHIRE -> 0.46f
        dark -> 0.40f
        else -> 0.14f
    }
    val shadowRadius = when {
        (role == GlassRole.OPTICAL_SLAB || role == GlassRole.SAPPHIRE) && !lite -> 28.dp
        lite -> 12.dp
        else -> 22.dp
    }
    val causticTint = role == GlassRole.CRYSTAL || role == GlassRole.AZURE || role == GlassRole.OPTICAL_SLAB || role == GlassRole.SAPPHIRE || role == GlassRole.LENS
    val crystalRim = remember(dark) {
        if (dark) {
            Brush.linearGradient(
                0f to Color.White.copy(alpha = 0.68f),
                0.35f to ZuraPalette.iceBlue.copy(alpha = 0.30f),
                0.70f to ZuraPalette.crystalCyan.copy(alpha = 0.22f),
                1f to Color.White.copy(alpha = 0.45f),
            )
        } else {
            Brush.linearGradient(
                0f to Color.White.copy(alpha = 0.96f),
                0.32f to ZuraPalette.iceBlue.copy(alpha = 0.55f),
                0.68f to ZuraPalette.signatureBlue.copy(alpha = 0.22f),
                1f to Color.White.copy(alpha = 0.84f),
            )
        }
    }
    val slabRim = remember {
        Brush.linearGradient(
            0f to Color.White.copy(alpha = 0.90f),
            0.26f to ZuraPalette.iceBlue.copy(alpha = 0.48f),
            0.54f to ZuraPalette.crystalCyan.copy(alpha = 0.34f),
            0.80f to Color.White.copy(alpha = 0.24f),
            1f to Color.White.copy(alpha = 0.78f),
        )
    }

    if (backdrop != null && liquidOn) {
        val useInnerShadow = (role == GlassRole.CRYSTAL || role == GlassRole.AZURE || role == GlassRole.OPTICAL_SLAB || role == GlassRole.SAPPHIRE || role == GlassRole.LENS) && !lite
        val styled = body.drawBackdrop(
            backdrop = backdrop,
            shape = { shape },
            effects = {
                vibrancy()
                when (role) {
                    GlassRole.AZURE -> colorControls(saturation = 1.5f)
                    GlassRole.OPTICAL_SLAB -> colorControls(saturation = 1.26f)
                    GlassRole.SAPPHIRE -> colorControls(saturation = 1.20f)
                    GlassRole.CRYSTAL, GlassRole.LENS -> colorControls(saturation = if (dark) 1.24f else 1.18f)
                    else -> Unit
                }
                blur(role.blur.dp.toPx())
                val shortSide = size.minDimension
                val depth = lensDepth(role.depth.dp.toPx(), shortSide)
                val amount = minOf(depth * role.amountFactor, shortSide * 0.55f)
                lens(
                    refractionHeight = depth,
                    refractionAmount = amount,
                    depthEffect = true,
                    chromaticAberration = role.chroma && !lite,
                )
            },
            highlight = {
                val widthPx = touch.at.x
                val tilt = if (live && touch.at.isSpecified && boxWidthPx > 0f) {
                    ((widthPx / boxWidthPx) - 0.5f) * 24f * press
                } else 0f
                Highlight(
                    width = role.highlightWidthDp.dp,
                    blurRadius = (role.highlightWidthDp * 1.5f).dp,
                    alpha = role.highlightAlpha,
                    style = HighlightStyle.Default(
                        color = Color.White,
                        blendMode = BlendMode.Plus,
                        angle = 45f + tilt,
                        falloff = 1.5f,
                    ),
                )
            },
            shadow = {
                Shadow(
                    radius = shadowRadius,
                    offset = DpOffset(0.dp, if (role == GlassRole.OPTICAL_SLAB || role == GlassRole.SAPPHIRE) 12.dp else 8.dp),
                    color = shadowColor,
                    alpha = shadowAlpha,
                )
            },
            innerShadow = if (useInnerShadow) ({
                InnerShadow(
                    radius = if (role == GlassRole.OPTICAL_SLAB || role == GlassRole.SAPPHIRE) 18.dp else 12.dp,
                    offset = DpOffset(0.dp, 4.dp),
                    color = ZuraPalette.opticalNavy,
                    alpha = when {
                        role == GlassRole.OPTICAL_SLAB || role == GlassRole.SAPPHIRE -> 0.36f
                        dark -> 0.30f
                        else -> 0.10f
                    },
                )
            }) else null,
            onDrawSurface = {
                drawRect(frostFilm)
                when (role) {
                    GlassRole.OPTICAL_SLAB -> drawOpticalSlabOverlay()
                    GlassRole.SAPPHIRE -> drawSapphireSlabOverlay()
                    else -> {
                        if (!dark && (role == GlassRole.ICE || role == GlassRole.CRYSTAL || role == GlassRole.LENS || role == GlassRole.PORCELAIN)) {
                            drawRect(ZuraPalette.iceBlue.copy(alpha = 0.10f))
                        }
                        drawOpticalSheen(dark = dark, causticTint = causticTint, touch = touch, press = press)
                    }
                }
            },
        )
        return when (role) {
            GlassRole.OPTICAL_SLAB, GlassRole.SAPPHIRE -> styled.border(1.2.dp, slabRim, shape)
            GlassRole.CRYSTAL, GlassRole.LENS, GlassRole.PORCELAIN -> styled.border(0.95.dp, crystalRim, shape)
            GlassRole.ICE, GlassRole.FROST -> styled.border(0.75.dp, if (dark) hairline else crystalRim, shape)
            else -> styled
        }
    }
    if (backdrop != null && sample) {
        val frostBlur = maxOf(role.blur, 8).dp
        return this.drawBackdrop(
            backdrop = backdrop,
            shape = { shape },
            effects = {
                colorControls(saturation = FROST_SATURATION)
                blur(frostBlur.toPx())
            },
            shadow = {
                Shadow(
                    radius = shadowRadius,
                    offset = DpOffset(0.dp, if (role == GlassRole.OPTICAL_SLAB || role == GlassRole.SAPPHIRE) 12.dp else 8.dp),
                    color = shadowColor,
                    alpha = shadowAlpha,
                )
            },
            onDrawSurface = {
                drawRect(frostFilm)
                when (role) {
                    GlassRole.OPTICAL_SLAB -> drawOpticalSlabOverlay()
                    GlassRole.SAPPHIRE -> drawSapphireSlabOverlay()
                    else -> {
                        if (!dark && (role == GlassRole.ICE || role == GlassRole.CRYSTAL || role == GlassRole.LENS || role == GlassRole.PORCELAIN)) {
                            drawRect(ZuraPalette.iceBlue.copy(alpha = 0.10f))
                        }
                        drawOpticalSheen(dark = dark, causticTint = causticTint)
                    }
                }
            },
        ).border(
            if (role == GlassRole.OPTICAL_SLAB || role == GlassRole.SAPPHIRE) 1.2.dp else 0.9.dp,
            if (role == GlassRole.OPTICAL_SLAB || role == GlassRole.SAPPHIRE) slabRim else crystalRim,
            shape,
        )
    }
    val base = this.clip(shape)
    val filled = if (haze == null || !sample) {
        val solidBack = when (role) {
            GlassRole.OPTICAL_SLAB -> if (artworkTint != null) lerp(Color(0xFF061B44), artworkTint.copy(alpha = 1f), 0.45f).copy(alpha = 0.64f) else Color(0x9E061B44)
            GlassRole.SAPPHIRE -> if (artworkTint != null) lerp(Color(0xFF05173B), artworkTint.copy(alpha = 1f), 0.42f).copy(alpha = 0.78f) else Color(0xC905173B)
            GlassRole.CRYSTAL, GlassRole.LENS -> if (dark) Color(0xDF07193B) else Color(0xEAF5F9FF)
            GlassRole.FROST, GlassRole.PORCELAIN -> if (dark) Color(0xD6081834) else Color(0xE0F6FAFF)
            else -> MaterialTheme.colorScheme.surfaceContainerHigh
        }
        val face = if (role == GlassRole.OPTICAL_SLAB || role == GlassRole.SAPPHIRE || role == GlassRole.CRYSTAL || role == GlassRole.LENS || role == GlassRole.FROST || role == GlassRole.PORCELAIN) solidBack
            else if (frostFilm.alpha < 1f) lerp(solidBack, faceColor.copy(alpha = 1f), frostFilm.alpha)
            else faceColor
        base.background(face).drawWithContent {
            when (role) {
                GlassRole.OPTICAL_SLAB -> drawOpticalSlabOverlay()
                GlassRole.SAPPHIRE -> drawSapphireSlabOverlay()
                else -> if (!ui.materialLook) drawOpticalSheen(dark = dark, causticTint = causticTint)
            }
            drawContent()
        }
    } else {
        val frostBlur = maxOf(role.blur, 8).dp
        base.hazeEffect(
            state = haze,
            style = HazeStyle(
                backgroundColor = MaterialTheme.colorScheme.background,
                tint = HazeTint(frostFilm),
                blurRadius = frostBlur,
                noiseFactor = 0f,
            ),
        ).drawWithContent {
            when (role) {
                GlassRole.OPTICAL_SLAB -> drawOpticalSlabOverlay()
                GlassRole.SAPPHIRE -> drawSapphireSlabOverlay()
                else -> drawOpticalSheen(dark = dark, causticTint = causticTint)
            }
            drawContent()
        }
    }
    if (ui.materialLook && (haze == null || !sample)) return filled
    val fallbackBorder = when (role) {
        GlassRole.OPTICAL_SLAB, GlassRole.SAPPHIRE -> slabRim
        GlassRole.CRYSTAL, GlassRole.LENS, GlassRole.PORCELAIN, GlassRole.FROST -> crystalRim
        else -> if (!dark && role == GlassRole.ICE) crystalRim else hairline
    }
    return filled.border(if (role == GlassRole.OPTICAL_SLAB || role == GlassRole.SAPPHIRE) 1.25.dp else 0.9.dp, fallbackBorder, shape)
}

/**
 * A page whose [overlay] (a top bar, floating buttons) is glass over the
 * page's own [content]. Glass drawn inside the layer it samples gets nothing
 * to blur, so the content is recorded here on its own and the overlay,
 * outside that recording, blurs and bends it.
 */
@Composable
fun GlassPage(modifier: Modifier = Modifier, overlay: @Composable BoxScope.() -> Unit, content: @Composable BoxScope.() -> Unit) {
    val haze = rememberHazeState()
    val backdrop = rememberLayerBackdrop()
    val sampled = backdropBlurOn()
    val bleed = com.ngoprek.zura.ui.LocalPageBleed.current
    Box(modifier) {
        Box(
            Modifier.fillMaxSize()
                .pageBleed(bleed)
                .then(if (sampled) Modifier.layerBackdrop(backdrop) else Modifier)
                .background(MaterialTheme.colorScheme.background)
                .then(if (sampled) Modifier.hazeSource(haze) else Modifier),
        ) {
            Box(Modifier.fillMaxSize().pageBleedPadding(bleed), content = content)
        }
        CompositionLocalProvider(
            LocalHazeState provides haze.takeIf { sampled },
            LocalBackdrop provides backdrop.takeIf { sampled },
        ) {
            TopEdgeFrost(Modifier.align(Alignment.TopCenter).pageBleed(bleed))
            com.ngoprek.zura.ui.theme.SystemBarBackdrops(top = true, bottom = false, modifier = Modifier.pageBleed(bleed))
            overlay()
        }
    }
}

/** Where a finger is on optical glass, and whether it's down. */
@Stable
internal class LiquidTouch {
    var down by mutableStateOf(false)
    var at by mutableStateOf(Offset.Unspecified)
}

private fun Modifier.liquidTouch(touch: LiquidTouch, swell: Boolean, press: () -> Float): Modifier {
    val tracked = this.pointerInput(touch) {
        awaitEachGesture {
            val first = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull { it.pressed } ?: return@awaitEachGesture
            touch.at = first.position
            touch.down = true
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val still = event.changes.firstOrNull { it.pressed }
                if (still == null) break
                touch.at = still.position
            }
            touch.down = false
        }
    }
    if (!swell) return tracked
    return tracked.graphicsLayer {
        val p = press()
        if (p == 0f || size.width <= 0f || size.height <= 0f) return@graphicsLayer
        scaleX = 1f + minOf(LIQUID_SWELL, 8.dp.toPx() / size.width) * p
        scaleY = 1f + minOf(LIQUID_SWELL, 5.dp.toPx() / size.height) * p
        val at = touch.at
        if (at.isSpecified) transformOrigin = TransformOrigin(1f - (at.x / size.width).coerceIn(0f, 1f), 1f - (at.y / size.height).coerceIn(0f, 1f))
    }
}

private const val LIQUID_SWELL = 0.05f

private fun DrawScope.touchLight(touch: LiquidTouch, press: Float, dark: Boolean) {
    val at = touch.at
    val strength = press.coerceIn(0f, 1f)
    if (strength < 0.01f || at.isUnspecified) return
    drawRect(
        Brush.radialGradient(
            0f to Color.White.copy(alpha = (if (dark) 0.28f else 0.40f) * strength),
            1f to Color.Transparent,
            center = at,
            radius = maxOf(size.width, size.height) * 0.62f,
        ),
    )
}

/** How deep a lens may bend at the edge: [wanted], kept well under half the shape's short side. */
private fun lensDepth(wanted: Float, shortSide: Float): Float = minOf(wanted, shortSide * 0.29f).coerceAtLeast(0f)

/**
 * A strip under the status bar where pages blur and fade out as they scroll beneath it.
 */
@Composable
fun TopEdgeFrost(modifier: Modifier = Modifier) {
    val ui by AppSettings.ui.collectAsState()
    if (!ui.frostedTopEdge) return
    val haze = LocalHazeState.current
    val page = MaterialTheme.colorScheme.background
    val edge = LocalPageWash.current?.tint ?: page
    val height = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 28.dp
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .then(
                if (haze == null || !backdropBlurOn()) Modifier else Modifier.hazeEffect(haze) {
                    backgroundColor = edge
                    tints = emptyList()
                    blurRadius = 20.dp
                    noiseFactor = 0f
                    inputScale = HazeInputScale.Fixed(0.5f)
                    progressive = HazeProgressive.verticalGradient(easing = EaseOutCubic, startIntensity = 1f, endIntensity = 0f)
                },
            )
            .background(Brush.verticalGradient(0f to edge.copy(alpha = 0.6f), 0.55f to edge.copy(alpha = 0.25f), 1f to edge.copy(alpha = 0f))),
    )
}

/** A round glass button holding one icon, as used for back, menu and search. */
@Composable
fun GlassIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    content: (@Composable () -> Unit)? = null,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = modifier.size(size).then(if (posterLayout()) Modifier.posterGlass(CircleShape) else Modifier.glass(CircleShape, role = GlassRole.ICE)),
    ) {
        val named = if (content != null && contentDescription != null) {
            val said = com.ngoprek.zura.i18n.Tr.t(contentDescription)
            Modifier.clearAndSetSemantics { this.contentDescription = said }
        } else Modifier
        Box(named, contentAlignment = Alignment.Center) {
            if (content != null) content() else Icon(icon, contentDescription, Modifier.size(size * 0.46f))
        }
    }
}

@Composable
fun GlassBackButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    GlassIconButton(ImageVector.vectorResource(AppIcons.ArrowBack), "Back", onClick, modifier)
}

/** Top-right glass action pill (48dp tall). */
@Composable
fun GlassPill(modifier: Modifier = Modifier, content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit) {
    androidx.compose.foundation.layout.Row(
        modifier.height(48.dp).glass(androidx.compose.foundation.shape.CircleShape, role = GlassRole.ICE).padding(horizontal = 2.dp),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
        content = content,
    )
}

/** A page's top: optional glass back button and a large title. Draws under the status bar inset. */
@Composable
fun PageHeader(title: String, onBack: (() -> Unit)? = null, actions: (@Composable () -> Unit)? = null) {
    Column(
        Modifier
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(top = 8.dp),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onBack != null) GlassBackButton(onBack) else Box(Modifier.size(56.dp))
            Box(Modifier.weight(1f))
            actions?.invoke()
        }
        Text(
            title,
            style = if (posterLayout()) MaterialTheme.typography.displaySmall.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Black, letterSpacing = (-0.5).sp)
            else MaterialTheme.typography.displaySmall,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 8.dp),
        )
    }
}

/** Only the page is sampled. Recording the dock here would bend its icons. */
@Composable
fun rememberLensSource(): com.kyant.backdrop.Backdrop? =
    if (liquidGlassOn()) LocalBackdrop.current else null

/**
 * A raised piece of clear optical glass in [shape] for the hopping navigation lens.
 */
fun Modifier.raisedLens(source: com.kyant.backdrop.Backdrop?, shape: Shape, dark: Boolean): Modifier =
    if (source != null) this.drawBackdrop(
        backdrop = source,
        shape = { shape },
        effects = {
            val d = size.minDimension
            lens(
                refractionHeight = d * 0.26f,
                refractionAmount = d * 0.42f,
                depthEffect = true,
                chromaticAberration = !GlassPerformance.lite,
            )
        },
        highlight = {
            Highlight(
                width = 1.dp,
                blurRadius = 1.5.dp,
                alpha = 0.95f,
                style = HighlightStyle.Default(
                    color = Color.White,
                    blendMode = BlendMode.Plus,
                    angle = 45f,
                    falloff = 1.5f,
                ),
            )
        },
        onDrawSurface = {
            drawRect(Color.White.copy(alpha = if (dark) 0.04f else 0.12f))
            drawRect(Brush.verticalGradient(0f to Color.White.copy(alpha = if (dark) 0.22f else 0.38f), 0.45f to Color.Transparent))
        },
    ) else this.clip(shape).background(
        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.14f), Color.White.copy(alpha = 0.03f), Color.White.copy(alpha = 0.07f))),
    )
