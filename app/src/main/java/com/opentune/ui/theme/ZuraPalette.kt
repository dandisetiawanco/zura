package com.opentune.ui.theme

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
    val primaryBlue = Color(0xFF0866FF)
    val electricBlue = Color(0xFF0095FF)
    val opticalCyan = Color(0xFF00CFFF)
    val ice = Color(0xFFB9E8FF)
    val ocean = Color(0xFF001A4D)
    val deepBlue = Color(0xFF0045D8)
    val porcelain = Color(0xFFF4F8FF)
    val pureWhite = Color(0xFFFFFFFF)
    val glacierSurface = porcelain
    val midnightSurface = Color(0xFF080C14)
    val amoledSurface = Color(0xFF000000)

    // Backwards-compatible aliases used across ZURA components.
    val blue = primaryBlue
    val azure = electricBlue
    val cyan = opticalCyan
    val cobalt = deepBlue
    val glacier = porcelain
    val midnight = midnightSurface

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

fun zuraLightColors(accent: Color = ZuraPalette.primaryBlue): ZuraSemanticColors = ZuraSemanticColors(
    isDark = false,
    isAmoled = false,
    canvas = ZuraPalette.porcelain,
    surfaceElevated = ZuraPalette.pureWhite,
    surfaceCard = ZuraPalette.pureWhite,
    surfaceSubtle = Color(0xFFE9F1FF),
    actionPrimary = accent,
    onActionPrimary = ZuraPalette.pureWhite,
    actionSecondary = Color(0xFFDCEBFF),
    onActionSecondary = ZuraPalette.deepBlue,
    accentText = ZuraPalette.deepBlue,
    textPrimary = ZuraPalette.midnightSurface,
    textSecondary = Color(0xFF2E3D55),
    textMuted = Color(0xFF4E617D),
    glassSurface = Color(0x75FFFFFF),
    glassSurfaceDense = Color(0xE6FFFFFF),
    glassBorder = Color(0x1A080C14),
    glassSpecularTop = ZuraPalette.pureWhite,
    glassSpecularBottom = Color(0x99FFFFFF),
    glassFilmCrystal = Color(0x29FFFFFF),
    glassFilmIce = Color(0x75FFFFFF),
    glassFilmAzure = Color(0x850866FF),
    glassFilmMidnight = Color(0x80080C14),
    glassFilmPorcelain = Color(0xE6FFFFFF),
    opticalShadow = ZuraPalette.deepBlue.copy(alpha = 0.14f),
    navActive = ZuraPalette.primaryBlue,
    navActiveContainer = Color(0x1F0866FF),
    navInactive = Color(0xFF43556F),
    selectionFill = Color(0x1F0866FF),
    selectionBorder = ZuraPalette.primaryBlue,
    progressTrack = Color(0x24080C14),
    progressFill = accent,
    progressAccent = ZuraPalette.primaryBlue,
    success = ZuraPalette.success,
    warning = ZuraPalette.warning,
    error = ZuraPalette.error,
    disabledContainer = Color(0xFFE2EBF8),
    disabledContent = Color(0xFF64748B),
    divider = Color(0xFFD3E1F5),
)

fun zuraDarkColors(accent: Color = ZuraPalette.primaryBlue): ZuraSemanticColors = ZuraSemanticColors(
    isDark = true,
    isAmoled = false,
    canvas = ZuraPalette.midnightSurface,
    surfaceElevated = Color(0xFF0E1A2E),
    surfaceCard = Color(0xFF0B1424),
    surfaceSubtle = Color(0xFF13223B),
    actionPrimary = accent,
    onActionPrimary = ZuraPalette.pureWhite,
    actionSecondary = Color(0xFF0A3A8C),
    onActionSecondary = ZuraPalette.pureWhite,
    accentText = Color(0xFF5AAEFF),
    textPrimary = ZuraPalette.pureWhite,
    textSecondary = Color(0xFFB3C7E6),
    textMuted = Color(0xFF829BC2),
    glassSurface = Color(0x610E2A5C),
    glassSurfaceDense = Color(0xE00E1A2E),
    glassBorder = Color(0x2EB9E8FF),
    glassSpecularTop = ZuraPalette.pureWhite,
    glassSpecularBottom = ZuraPalette.ice,
    glassFilmCrystal = Color(0x420A1F4A),
    glassFilmIce = Color(0x610E2A5C),
    glassFilmAzure = Color(0x700866FF),
    glassFilmMidnight = Color(0x8F080C14),
    glassFilmPorcelain = Color(0xE00E1A2E),
    opticalShadow = ZuraPalette.ocean.copy(alpha = 0.40f),
    navActive = ZuraPalette.pureWhite,
    navActiveContainer = Color(0xFF0A3A8C),
    navInactive = Color(0xFF9EB7DA),
    selectionFill = Color(0x330866FF),
    selectionBorder = ZuraPalette.opticalCyan,
    progressTrack = Color(0x38FFFFFF),
    progressFill = ZuraPalette.pureWhite,
    progressAccent = ZuraPalette.opticalCyan,
    success = ZuraPalette.successDark,
    warning = ZuraPalette.warningDark,
    error = ZuraPalette.errorDark,
    disabledContainer = Color(0xFF13223B),
    disabledContent = Color(0xFF6B84AB),
    divider = Color(0xFF16243A),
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
    glassFilmCrystal = Color(0x66000000),
    glassFilmIce = Color(0x66000000),
    glassFilmMidnight = Color(0xA6000000),
    glassFilmPorcelain = Color(0xE60A101C),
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
