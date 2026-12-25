package com.ngoprek.zura.ui.theme

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import com.ngoprek.zura.R
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.materialkolor.PaletteStyle
import com.materialkolor.rememberDynamicColorScheme
import com.ngoprek.zura.data.settings.PaletteStyleOption
import com.ngoprek.zura.data.settings.ThemeMode
import com.ngoprek.zura.data.settings.ThemeSettings

@Composable
fun ThemeSettings.isDark(): Boolean = when (mode) {
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
}

fun PaletteStyleOption.toPaletteStyle(): PaletteStyle = PaletteStyle.valueOf(name)

/**
 * The app theme. The scheme comes from, in order: the playing track's artwork
 * (when that option is on and a color has been read from it), Material You
 * wallpaper colors (Android 12+), or the chosen accent. Color changes animate,
 * so a new track's colors ease in rather than snap.
 */
/** The colour read from the playing song's cover, or null with nothing playing; set whatever the theme follows. */
val LocalArtworkSeed = compositionLocalOf<Color?> { null }

/**
 * The playing song's own accent pair (primary, tertiary) from a scheme seeded
 * by its cover, for small touches that follow the music even when the app's
 * theme doesn't; the theme's own when nothing is playing. Eases between songs.
 */
@Composable
fun songAccents(): Pair<Color, Color> {
    val themeSettings by com.ngoprek.zura.data.settings.AppSettings.theme.collectAsState()
    val seed = LocalArtworkSeed.current?.takeIf { themeSettings.colorFromArtwork }
    val theme = MaterialTheme.colorScheme
    if (seed == null) return ZuraPalette.signatureBlue to ZuraPalette.crystalCyan
    val scheme = rememberDynamicColorScheme(
        seedColor = seed,
        isDark = theme.background.red + theme.background.green + theme.background.blue < 1.5f,
        isAmoled = false,
        style = PaletteStyle.Vibrant,
    )
    val primary by animateColorAsState(scheme.primary, tween(600), label = "songPrimary")
    val tertiary by animateColorAsState(scheme.tertiary, tween(600), label = "songTertiary")
    return primary to tertiary
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun OpenTuneTheme(
    settings: ThemeSettings,
    artworkSeed: Color? = null,
    content: @Composable () -> Unit,
) {
    val dark = settings.isDark()
    val seed = artworkSeed?.takeIf { settings.colorFromArtwork }
    val useWallpaper = seed == null && settings.dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    // The Material look (Material 3 Expressive) takes its hue from the same place, the wallpaper
    // or the chosen colour, but lays it out its own way (see [expressiveScheme]): graphite
    // surfaces with only a trace of the hue, and a clear, saturated accent. The wallpaper's own
    // scheme tints every surface, which a warm wallpaper turns brown. Rounder shapes and springy
    // motion come with it.
    val expressive = expressiveLook()
    val context = LocalContext.current

    val generated = rememberDynamicColorScheme(
        seedColor = seed ?: Color(settings.seedColor),
        isDark = dark,
        isAmoled = settings.pureBlack,
        style = settings.paletteStyle.toPaletteStyle(),
    )
    val wallpaper = if (useWallpaper) wallpaperScheme(context, dark) else null
    val accentSeed = seed ?: wallpaper?.primary ?: Color(settings.seedColor)
    val isZuraBrandScheme = seed == null && wallpaper == null && !expressive &&
        settings.seedColor == 0xFF0866FF.toInt() && settings.paletteStyle == PaletteStyleOption.TonalSpot
    val base = when {
        expressive -> remember(generated, accentSeed, dark) { expressiveScheme(generated, accentSeed, dark) }
        wallpaper != null -> wallpaper
        isZuraBrandScheme -> remember(generated, dark) { generated.zura(dark) }
        else -> generated
    }
    val scheme = when {
        dark && settings.pureBlack && isZuraBrandScheme -> base.zuraAmoled()
        dark && settings.pureBlack -> base.toPureBlack()
        else -> base
    }
    val zuraColors = remember(dark, settings.pureBlack, scheme.primary) {
        when {
            !dark -> zuraLightColors(scheme.primary)
            settings.pureBlack -> zuraAmoledColors(scheme.primary)
            else -> zuraDarkColors(scheme.primary)
        }
    }
    val shapes = shapesFor(expressive)

    MaterialTheme(
        colorScheme = scheme.animated(),
        motionScheme = motionFor(expressive),
        typography = rememberAppTypography(settings),
        shapes = shapes,
    ) {
        CompositionLocalProvider(
            LocalArtworkSeed provides artworkSeed,
            LocalZuraColors provides zuraColors,
            LocalAppShapes provides shapes,
            com.ngoprek.zura.ui.components.LocalFocusRingColor provides MaterialTheme.colorScheme.primary,
            content = content,
        )
    }
}

/**
 * A dark scheme seeded from artwork, for the full player: it always reads as
 * a dark, immersive surface whatever the app theme is.
 */
@OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PlayerTheme(seed: Color?, settings: ThemeSettings, neutral: Boolean = false, active: Boolean = true, content: @Composable () -> Unit) {
    val expressive = expressiveLook()
    val amoled = settings.playerBackground == com.ngoprek.zura.data.settings.PlayerBackground.AMOLED
    val optical = settings.playerBackground == com.ngoprek.zura.data.settings.PlayerBackground.OPTICAL
    val useArtworkPalette = settings.colorFromArtwork && !optical && seed != null
    val scheme = if (useArtworkPalette) {
        rememberDynamicColorScheme(
            seedColor = seed!!,
            isDark = true,
            isAmoled = settings.pureBlack,
            style = if (expressive) PaletteStyle.Content else PaletteStyle.Vibrant,
        )
    } else {
        androidx.compose.material3.darkColorScheme().zura(dark = true)
    }
    val playerScheme = if (neutral) scheme.copy(
        primary = Color.White, onPrimary = Color.Black, secondary = Color.White, tertiary = Color.White,
        background = Color(0xFF202023), surface = Color(0xFF202023), onSurface = Color.White,
        onBackground = Color.White, onSurfaceVariant = Color(0xFFCACACE),
        surfaceContainer = Color(0xFF2B2B2E), surfaceContainerHigh = Color(0xFF36363A),
    ) else scheme.copy(
        primary = Color.White,
        onPrimary = ZuraPalette.opticalNavy,
        primaryContainer = if (useArtworkPalette) scheme.primaryContainer else Color(0xFF0A3A8C),
        onPrimaryContainer = Color.White,
        secondary = if (useArtworkPalette) scheme.secondary else ZuraPalette.iceBlue,
        tertiary = if (useArtworkPalette) scheme.tertiary else ZuraPalette.crystalCyan,
        background = if (amoled) Color.Black else ZuraPalette.opticalNavy,
        surface = if (amoled) Color.Black else ZuraPalette.midnightBlue,
        onSurface = Color.White,
        onBackground = Color.White,
        onSurfaceVariant = ZuraPalette.iceBlue.copy(alpha = 0.84f),
        surfaceContainer = Color(0xFF0A1F4A),
        surfaceContainerHigh = Color(0xFF0E2A5C),
        surfaceContainerHighest = Color(0xFF153875),
    )
    val playerZura = remember(amoled) {
        if (amoled) zuraAmoledColors(ZuraPalette.signatureBlue) else zuraDarkColors(ZuraPalette.signatureBlue)
    }
    MaterialTheme(
        colorScheme = if (!active) MaterialTheme.colorScheme else if (amoled) rememberSteadyScheme(playerScheme.zuraAmoled().copy(primary = Color.White, onPrimary = Color.Black)) else playerScheme.animated(),
        motionScheme = motionFor(expressive),
        typography = rememberAppTypography(settings),
        shapes = shapesFor(expressive),
    ) {
        CompositionLocalProvider(
            LocalAppShapes provides shapesFor(expressive),
            LocalZuraColors provides playerZura,
            content = content,
        )
    }
}

/**
 * Black backgrounds with neutral gray cards, so color comes only from the
 * accent and the artwork, never from tinted surfaces.
 */
private fun ColorScheme.toPureBlack(): ColorScheme = copy(
    background = Color.Black,
    surface = Color.Black,
    surfaceVariant = Color(0xFF242426),
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF0E0E0F),
    surfaceContainer = Color(0xFF1B1B1D),
    surfaceContainerHigh = Color(0xFF232325),
    surfaceContainerHighest = Color(0xFF2D2D30),
    onSurface = Color(0xFFF2F2F3),
    onBackground = Color(0xFFF2F2F3),
    onSurfaceVariant = Color(0xFF9A9AA0),
    outline = Color(0xFF4A4A4F),
    outlineVariant = Color(0xFF2E2E32),
)

/**
 * The scheme with every colour easing to its new value, so a change of seed fades rather than snaps.
 *
 * Material's scheme is one fixed object handed down to everything under the theme, and any new
 * one makes all of it compose again, skipping nothing (the whole app under [OpenTuneTheme], the
 * whole player under [PlayerTheme]). So the same object is handed down for as long as the
 * colours stay the same ([rememberSteadyScheme]); a fresh copy on every pass had the whole player
 * built again at each play, pause or buffering change, and the whole app at each new song.
 * While the colours fade it is still a new scheme every frame, for [SCHEME_FADE_MS]; where
 * frames are short of time ([schemeFades]) the colours change at once instead.
 */
@Composable
internal fun ColorScheme.animated(fade: Boolean = schemeFades()): ColorScheme {
    if (!fade) return rememberSteadyScheme(this)
    val spec = tween<Color>(durationMillis = SCHEME_FADE_MS)
    @Composable
    fun Color.a() = animateColorAsState(this, spec, label = "scheme").value
    return rememberSteadyScheme(copy(
        primary = primary.a(),
        onPrimary = onPrimary.a(),
        primaryContainer = primaryContainer.a(),
        onPrimaryContainer = onPrimaryContainer.a(),
        secondary = secondary.a(),
        onSecondary = onSecondary.a(),
        secondaryContainer = secondaryContainer.a(),
        onSecondaryContainer = onSecondaryContainer.a(),
        tertiary = tertiary.a(),
        tertiaryContainer = tertiaryContainer.a(),
        onTertiaryContainer = onTertiaryContainer.a(),
        background = background.a(),
        onBackground = onBackground.a(),
        surface = surface.a(),
        onSurface = onSurface.a(),
        surfaceVariant = surfaceVariant.a(),
        onSurfaceVariant = onSurfaceVariant.a(),
        surfaceContainerLowest = surfaceContainerLowest.a(),
        surfaceContainerLow = surfaceContainerLow.a(),
        surfaceContainer = surfaceContainer.a(),
        surfaceContainerHigh = surfaceContainerHigh.a(),
        surfaceContainerHighest = surfaceContainerHighest.a(),
        outline = outline.a(),
        outlineVariant = outlineVariant.a(),
    ))
}

/** How long a scheme takes to fade to a new song's colours. */
internal const val SCHEME_FADE_MS = 600

/**
 * Whether a theme's colours fade between songs, or change at once: at once with motion
 * reduced, in Lite mode, on Battery saver, and on a phone whose frames ran late under glass,
 * as each frame of the fade builds everything under the theme again.
 */
@Composable
internal fun schemeFades(): Boolean {
    val ui = com.ngoprek.zura.data.settings.AppSettings.ui.collectAsState().value
    return !ui.reduceAnimation && !ui.liteMode &&
        ui.performanceProfile != com.ngoprek.zura.data.settings.PerformanceProfile.BATTERY_SAVER &&
        !com.ngoprek.zura.ui.components.GlassPerformance.lite
}

/**
 * [scheme], or the one returned last time when every colour in it is the same: Material
 * hands its scheme down as one fixed object compared by identity, so an equal copy would
 * still rebuild everything under the theme. Plain memory, not state.
 */
@Composable
internal fun rememberSteadyScheme(scheme: ColorScheme): ColorScheme {
    val last = remember { arrayOfNulls<ColorScheme>(1) }
    val kept = last[0]
    if (kept != null && kept.sameColorsAs(scheme)) return kept
    last[0] = scheme
    return scheme
}

/** Whether every colour of the two schemes is the same. */
internal fun ColorScheme.sameColorsAs(other: ColorScheme): Boolean = this === other || (
    primary == other.primary && onPrimary == other.onPrimary && primaryContainer == other.primaryContainer &&
        onPrimaryContainer == other.onPrimaryContainer && inversePrimary == other.inversePrimary &&
        secondary == other.secondary && onSecondary == other.onSecondary && secondaryContainer == other.secondaryContainer &&
        onSecondaryContainer == other.onSecondaryContainer && tertiary == other.tertiary && onTertiary == other.onTertiary &&
        tertiaryContainer == other.tertiaryContainer && onTertiaryContainer == other.onTertiaryContainer &&
        background == other.background && onBackground == other.onBackground && surface == other.surface &&
        onSurface == other.onSurface && surfaceVariant == other.surfaceVariant && onSurfaceVariant == other.onSurfaceVariant &&
        surfaceTint == other.surfaceTint && inverseSurface == other.inverseSurface && inverseOnSurface == other.inverseOnSurface &&
        error == other.error && onError == other.onError && errorContainer == other.errorContainer &&
        onErrorContainer == other.onErrorContainer && outline == other.outline && outlineVariant == other.outlineVariant &&
        scrim == other.scrim && surfaceBright == other.surfaceBright && surfaceDim == other.surfaceDim &&
        surfaceContainer == other.surfaceContainer && surfaceContainerHigh == other.surfaceContainerHigh &&
        surfaceContainerHighest == other.surfaceContainerHighest && surfaceContainerLow == other.surfaceContainerLow &&
        surfaceContainerLowest == other.surfaceContainerLowest &&
        primaryFixed == other.primaryFixed && primaryFixedDim == other.primaryFixedDim && onPrimaryFixed == other.onPrimaryFixed &&
        onPrimaryFixedVariant == other.onPrimaryFixedVariant && secondaryFixed == other.secondaryFixed &&
        secondaryFixedDim == other.secondaryFixedDim && onSecondaryFixed == other.onSecondaryFixed &&
        onSecondaryFixedVariant == other.onSecondaryFixedVariant && tertiaryFixed == other.tertiaryFixed &&
        tertiaryFixedDim == other.tertiaryFixedDim && onTertiaryFixed == other.onTertiaryFixed &&
        onTertiaryFixedVariant == other.onTertiaryFixedVariant
    )

/**
 * Outfit, ZURA's contemporary geometric sans-serif (SIL Open Font License 1.1; see third_party/outfit).
 * Bundled as dedicated static TrueType weight files (400/500/600/700) so OEM font engines
 * (such as Xiaomi HyperOS) never fall back to a variable font's weight-100 thin master.
 */
val Outfit = FontFamily(
    Font(R.font.outfit_regular, FontWeight.Light),
    Font(R.font.outfit_regular, FontWeight.Normal),
    Font(R.font.outfit_medium, FontWeight.Medium),
    Font(R.font.outfit_semibold, FontWeight.SemiBold),
    Font(R.font.outfit_bold, FontWeight.Bold),
    Font(R.font.outfit_bold, FontWeight.ExtraBold),
)

val AppTypography = Typography(
    displayLarge = TextStyle(fontFamily = Outfit, fontWeight = FontWeight.SemiBold, fontSize = 38.sp, lineHeight = 44.sp, letterSpacing = (-0.6).sp),
    displayMedium = TextStyle(fontFamily = Outfit, fontWeight = FontWeight.SemiBold, fontSize = 36.sp, lineHeight = 42.sp, letterSpacing = (-0.5).sp),
    displaySmall = TextStyle(fontFamily = Outfit, fontWeight = FontWeight.SemiBold, fontSize = 34.sp, lineHeight = 40.sp, letterSpacing = (-0.5).sp),
    headlineLarge = TextStyle(fontFamily = Outfit, fontWeight = FontWeight.SemiBold, fontSize = 32.sp, lineHeight = 38.sp, letterSpacing = (-0.45).sp),
    headlineMedium = TextStyle(fontFamily = Outfit, fontWeight = FontWeight.SemiBold, fontSize = 28.sp, lineHeight = 34.sp, letterSpacing = (-0.35).sp),
    headlineSmall = TextStyle(fontFamily = Outfit, fontWeight = FontWeight.SemiBold, fontSize = 24.sp, lineHeight = 30.sp, letterSpacing = (-0.25).sp),
    titleLarge = TextStyle(fontFamily = Outfit, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 28.sp, letterSpacing = (-0.2).sp),
    titleMedium = TextStyle(fontFamily = Outfit, fontWeight = FontWeight.Medium, fontSize = 17.sp, lineHeight = 23.sp, letterSpacing = (-0.1).sp),
    titleSmall = TextStyle(fontFamily = Outfit, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 20.sp, letterSpacing = 0.sp),
    bodyLarge = TextStyle(fontFamily = Outfit, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 22.sp, letterSpacing = 0.sp),
    bodyMedium = TextStyle(fontFamily = Outfit, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 21.sp, letterSpacing = 0.sp),
    bodySmall = TextStyle(fontFamily = Outfit, fontWeight = FontWeight.Normal, fontSize = 13.5.sp, lineHeight = 18.sp, letterSpacing = 0.sp),
    labelLarge = TextStyle(fontFamily = Outfit, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 19.sp, letterSpacing = 0.sp),
    labelMedium = TextStyle(fontFamily = Outfit, fontWeight = FontWeight.Medium, fontSize = 13.sp, lineHeight = 17.sp, letterSpacing = 0.sp),
    labelSmall = TextStyle(fontFamily = Outfit, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.1.sp),
)

/** Explicit ZURA Optical semantic type roles shared across flagship surfaces. */
object ZuraTypography {
    val heroHeading = AppTypography.displaySmall
    val sectionHeading = AppTypography.headlineSmall
    val trackTitle = AppTypography.titleMedium
    val playerTitle = AppTypography.headlineMedium
    val artistName = AppTypography.bodyMedium
    val metadata = AppTypography.labelMedium
}

/** Expressive, highly legible active lyric line (30–36sp, SemiBold). */
val LyricsTextStyle = TextStyle(
    fontFamily = Outfit,
    fontSize = 32.sp,
    lineHeight = 42.sp,
    fontWeight = FontWeight.SemiBold,
    letterSpacing = (-0.45).sp,
)

/** Figures of one width, for numbers that change while they're on screen (times, percentages), so they don't jiggle. */
val TextStyle.tabular: TextStyle get() = copy(fontFeatureSettings = "tnum")

@Composable
fun rememberSeedSwatches(colors: List<Int>): List<Color> = remember(colors) { colors.map { Color(it) } }

/** Static Outfit avoids thin OEM variable-font rendering; imported files fall back safely if removed. */
@Composable
internal fun rememberAppFont(settings: ThemeSettings): FontFamily {
    val context = LocalContext.current
    return remember(settings.font, settings.customFontId) {
        when (settings.font) {
            com.ngoprek.zura.data.settings.AppFont.SYSTEM -> FontFamily.SansSerif
            com.ngoprek.zura.data.settings.AppFont.OUTFIT -> Outfit
            com.ngoprek.zura.data.settings.AppFont.SERIF -> FontFamily.Serif
            com.ngoprek.zura.data.settings.AppFont.MONO -> FontFamily.Monospace
            com.ngoprek.zura.data.settings.AppFont.CUSTOM -> runCatching {
                val file = requireNotNull(ImportedFonts.file(context, settings.customFontId))
                FontFamily(requireNotNull(android.graphics.Typeface.Builder(file).build()))
            }.getOrDefault(Outfit)
        }
    }
}

@Composable
private fun rememberAppTypography(settings: ThemeSettings): Typography {
    val family = rememberAppFont(settings)
    return remember(family, settings.textWeight) {
        fun TextStyle.readable() = copy(fontFamily = family,
            fontWeight = FontWeight(maxOf(fontWeight?.weight ?: 400, settings.textWeight.minimum)))
        AppTypography.run { copy(
            displayLarge = displayLarge.readable(), displayMedium = displayMedium.readable(), displaySmall = displaySmall.readable(),
            headlineLarge = headlineLarge.readable(), headlineMedium = headlineMedium.readable(), headlineSmall = headlineSmall.readable(),
            titleLarge = titleLarge.readable(), titleMedium = titleMedium.readable(), titleSmall = titleSmall.readable(),
            bodyLarge = bodyLarge.readable(), bodyMedium = bodyMedium.readable(), bodySmall = bodySmall.readable(),
            labelLarge = labelLarge.readable(), labelMedium = labelMedium.readable(), labelSmall = labelSmall.readable(),
        ) }
    }
}

/**
 * The wallpaper's colours, on Android 12 and later; null before. The check is here beside the
 * calls because lint under Kotlin 2.4 doesn't follow a check made in the caller.
 */
@android.annotation.SuppressLint("NewApi")
private fun wallpaperScheme(context: android.content.Context, dark: Boolean): androidx.compose.material3.ColorScheme? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null
    return if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
}
