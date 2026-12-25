package com.ngoprek.zura.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * ZURA Optical Blue core brand tokens (Ngoprek Digital).
 *
 * Saturated Meta-inspired blue establishes identity across navigation, focus,
 * primary actions, and optical environments while preserving natural album artwork
 * and crisp white typography/highlights.
 */
object ZuraPalette {
    val signatureBlue = Color(0xFF0866FF)
    val electricBlue = Color(0xFF007BFF)
    val deepCobalt = Color(0xFF0045D8)
    val opticalNavy = Color(0xFF001A4D)
    val midnightBlue = Color(0xFF071C3D)
    val crystalCyan = Color(0xFF00CFFF)
    val iceBlue = Color(0xFFB9E8FF)
    val pureWhite = Color(0xFFFFFFFF)
    val porcelain = Color(0xFFF7F9FC)
    val nearBlack = Color(0xFF080C14)
    val amoledSurface = Color(0xFF000000)

    // Semantic aliases preserved for ZURA components and shared multiplatform tokens.
    val primaryBlue = signatureBlue
    val opticalCyan = crystalCyan
    val ice = iceBlue
    val ocean = opticalNavy
    val deepBlue = deepCobalt
    val glacierSurface = porcelain
    val midnightSurface = nearBlack
    val blue = signatureBlue
    val azure = electricBlue
    val cyan = crystalCyan
    val cobalt = deepCobalt
    val glacier = porcelain
    val midnight = nearBlack

    val success = Color(0xFF0E9F6E)
    val successDark = Color(0xFF34D399)
    val warning = Color(0xFFD97706)
    val warningDark = Color(0xFFFBBF24)
    val error = Color(0xFFDC2626)
    val errorDark = Color(0xFFF87171)
}

/**
 * Complete semantic color contract for ZURA across Light, Dark, AMOLED,
 * System, and Adaptive Artwork modes.
 */
@Immutable
data class ZuraSemanticColors(
    val isDark: Boolean,
    val isAmoled: Boolean,
    val canvas: Color,
    val surfaceElevated: Color,
    val surfaceCard: Color,
    val surfaceSubtle: Color,
    val actionPrimary: Color,
    val onActionPrimary: Color,
    val actionSecondary: Color,
    val onActionSecondary: Color,
    val accentText: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val glassSurface: Color,
    val glassSurfaceDense: Color,
    val glassBorder: Color,
    val glassSpecularTop: Color,
    val glassSpecularBottom: Color,
    val glassFilmCrystal: Color,
    val glassFilmIce: Color,
    val glassFilmAzure: Color,
    val glassFilmMidnight: Color,
    val glassFilmPorcelain: Color,
    val glassFilmSapphire: Color,
    val glassFilmFrost: Color,
    val glassFilmLens: Color,
    val opticalShadow: Color,
    val navActive: Color,
    val navActiveContainer: Color,
    val navInactive: Color,
    val selectionFill: Color,
    val selectionBorder: Color,
    val progressTrack: Color,
    val progressFill: Color,
    val progressAccent: Color,
    val success: Color,
    val warning: Color,
    val error: Color,
    val disabledContainer: Color,
    val disabledContent: Color,
    val divider: Color,
)

fun zuraLightColors(accent: Color = ZuraPalette.signatureBlue): ZuraSemanticColors = ZuraSemanticColors(
    isDark = false,
    isAmoled = false,
    canvas = ZuraPalette.porcelain,
    surfaceElevated = ZuraPalette.pureWhite,
    surfaceCard = ZuraPalette.pureWhite,
    surfaceSubtle = Color(0xFFECF2FA),
    actionPrimary = accent,
    onActionPrimary = ZuraPalette.pureWhite,
    actionSecondary = Color(0xFFE1EDFF),
    onActionSecondary = ZuraPalette.deepCobalt,
    accentText = ZuraPalette.deepCobalt,
    textPrimary = ZuraPalette.nearBlack,
    textSecondary = Color(0xFF2D3C54),
    textMuted = Color(0xFF4F607A),
    glassSurface = Color(0xA6FFFFFF),
    glassSurfaceDense = Color(0xDBFFFFFF),
    glassBorder = Color(0x280866FF),
    glassSpecularTop = ZuraPalette.pureWhite,
    glassSpecularBottom = Color(0xCCFFFFFF),
    glassFilmCrystal = Color(0x40FFFFFF),
    glassFilmIce = Color(0x66F4F8FF),
    glassFilmAzure = Color(0x8A0866FF),
    glassFilmMidnight = Color(0xA6071C3D),
    glassFilmPorcelain = Color(0x7AF8FBFF),
    glassFilmSapphire = Color(0xBF061C45),
    glassFilmFrost = Color(0x70F7FAFF),
    glassFilmLens = Color(0x52FFFFFF),
    opticalShadow = ZuraPalette.opticalNavy.copy(alpha = 0.14f),
    navActive = ZuraPalette.signatureBlue,
    navActiveContainer = Color(0x1F0866FF),
    navInactive = Color(0xFF3B4D68),
    selectionFill = Color(0x1A0866FF),
    selectionBorder = ZuraPalette.signatureBlue,
    progressTrack = Color(0x24080C14),
    progressFill = accent,
    progressAccent = ZuraPalette.signatureBlue,
    success = ZuraPalette.success,
    warning = ZuraPalette.warning,
    error = ZuraPalette.error,
    disabledContainer = Color(0xFFE4ECF7),
    disabledContent = Color(0xFF5D708C),
    divider = Color(0xFFD6E2F2),
)

fun zuraDarkColors(accent: Color = ZuraPalette.signatureBlue): ZuraSemanticColors = ZuraSemanticColors(
    isDark = true,
    isAmoled = false,
    canvas = ZuraPalette.nearBlack,
    surfaceElevated = Color(0xFF0D1B33),
    surfaceCard = Color(0xFF0A1426),
    surfaceSubtle = ZuraPalette.midnightBlue,
    actionPrimary = accent,
    onActionPrimary = ZuraPalette.pureWhite,
    actionSecondary = Color(0xFF0B3782),
    onActionSecondary = ZuraPalette.pureWhite,
    accentText = Color(0xFF66B5FF),
    textPrimary = ZuraPalette.pureWhite,
    textSecondary = Color(0xFFBACCE6),
    textMuted = Color(0xFF8AA2C7),
    glassSurface = Color(0x7A071C3D),
    glassSurfaceDense = Color(0xD90A162B),
    glassBorder = Color(0x3DB9E8FF),
    glassSpecularTop = ZuraPalette.pureWhite,
    glassSpecularBottom = ZuraPalette.iceBlue,
    glassFilmCrystal = Color(0x42071E4A),
    glassFilmIce = Color(0x66071C3D),
    glassFilmAzure = Color(0x780866FF),
    glassFilmMidnight = Color(0x9E080C14),
    glassFilmPorcelain = Color(0x820A1A36),
    glassFilmSapphire = Color(0xA305183B),
    glassFilmFrost = Color(0x80091730),
    glassFilmLens = Color(0x540A224F),
    opticalShadow = ZuraPalette.opticalNavy.copy(alpha = 0.48f),
    navActive = ZuraPalette.pureWhite,
    navActiveContainer = Color(0xFF0B3782),
    navInactive = Color(0xFFA6BEDF),
    selectionFill = Color(0x330866FF),
    selectionBorder = ZuraPalette.crystalCyan,
    progressTrack = Color(0x3DFFFFFF),
    progressFill = ZuraPalette.pureWhite,
    progressAccent = ZuraPalette.crystalCyan,
    success = ZuraPalette.successDark,
    warning = ZuraPalette.warningDark,
    error = ZuraPalette.errorDark,
    disabledContainer = Color(0xFF10203A),
    disabledContent = Color(0xFF6E86AC),
    divider = Color(0xFF172742),
)

fun zuraAmoledColors(accent: Color = ZuraPalette.primaryBlue): ZuraSemanticColors = zuraDarkColors(accent).copy(
    isAmoled = true,
    canvas = ZuraPalette.amoledSurface,
    surfaceElevated = Color(0xFF0A101C),
    surfaceCard = Color(0xFF05080F),
    surfaceSubtle = Color(0xFF0F1828),
    glassSurface = Color(0x66000000),
    glassSurfaceDense = Color(0xE605080F),
    glassBorder = Color(0x2E70B5FF),
    glassFilmCrystal = Color(0x5C000000),
    glassFilmIce = Color(0x66000000),
    glassFilmMidnight = Color(0xA6000000),
    glassFilmPorcelain = Color(0xBD081020),
    glassFilmSapphire = Color(0xB5041433),
    glassFilmFrost = Color(0xC2070E1C),
    glassFilmLens = Color(0x66061838),
    opticalShadow = Color(0x66001A4D),
    navActiveContainer = Color(0xFF0A3A8C),
    divider = Color(0xFF141E30),
)

val LocalZuraColors = staticCompositionLocalOf { zuraDarkColors() }

internal fun ColorScheme.zura(dark: Boolean): ColorScheme = with(ZuraPalette) {
    val canvas = if (dark) midnightSurface else porcelain
    val ink = if (dark) pureWhite else midnightSurface
    val card = if (dark) Color(0xFF0B1424) else pureWhite
    val lifted = if (dark) Color(0xFF13223B) else Color(0xFFE9F1FF)
    val accent = primaryBlue
    copy(
        background = canvas,
        onBackground = ink,
        surface = canvas,
        onSurface = ink,
        surfaceContainerLowest = if (dark) Color(0xFF05080F) else pureWhite,
        surfaceContainerLow = card,
        surfaceContainer = if (dark) Color(0xFF0E1A2E) else pureWhite,
        surfaceContainerHigh = lifted,
        surfaceContainerHighest = if (dark) Color(0xFF1A2D4D) else Color(0xFFDCE9FC),
        onSurfaceVariant = if (dark) Color(0xFFB3C7E6) else Color(0xFF2E3D55),
        outline = if (dark) Color(0xFF829BC2) else Color(0xFF43556F),
        outlineVariant = if (dark) Color(0xFF16243A) else Color(0xFFD3E1F5),
        primary = accent,
        onPrimary = pureWhite,
        primaryContainer = if (dark) Color(0xFF0A3A8C) else Color(0xFFD8EAFF),
        onPrimaryContainer = if (dark) pureWhite else deepBlue,
        secondary = if (dark) Color(0xFFB3C7E6) else Color(0xFF2E3D55),
        onSecondary = if (dark) midnightSurface else pureWhite,
        secondaryContainer = if (dark) Color(0xFF13223B) else Color(0xFFE1ECFC),
        onSecondaryContainer = if (dark) porcelain else midnightSurface,
        tertiary = if (dark) opticalCyan else deepBlue,
        onTertiary = if (dark) midnightSurface else pureWhite,
        tertiaryContainer = if (dark) Color(0xFF082E42) else Color(0xFFD2F3FF),
        onTertiaryContainer = if (dark) ice else Color(0xFF003B52),
        error = if (dark) Color(0xFFFFB4AB) else ZuraPalette.error,
        surfaceTint = accent,
    )
}

/** True black AMOLED surface hierarchy with deep optical-blue elevation and Meta Blue primary. */
internal fun ColorScheme.zuraAmoled(): ColorScheme = copy(
    background = ZuraPalette.amoledSurface,
    surface = ZuraPalette.amoledSurface,
    surfaceVariant = Color(0xFF0F1828),
    surfaceContainerLowest = ZuraPalette.amoledSurface,
    surfaceContainerLow = Color(0xFF05080F),
    surfaceContainer = Color(0xFF0A101C),
    surfaceContainerHigh = Color(0xFF0F1828),
    surfaceContainerHighest = Color(0xFF152238),
    onSurface = ZuraPalette.pureWhite,
    onBackground = ZuraPalette.pureWhite,
    onSurfaceVariant = Color(0xFFB3C7E6),
    outline = Color(0xFF728CB5),
    outlineVariant = Color(0xFF141E30),
    primary = ZuraPalette.primaryBlue,
    onPrimary = ZuraPalette.pureWhite,
    primaryContainer = Color(0xFF0A3A8C),
    onPrimaryContainer = ZuraPalette.pureWhite,
)
