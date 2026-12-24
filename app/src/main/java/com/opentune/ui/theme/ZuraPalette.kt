package com.opentune.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * ZURA 2.0 core brand tokens (Ngoprek Digital).
 *
 * Brand blues establish navigation, focus, and primary action identity while
 * keeping album artwork and lyrics free of artificial tinting.
 */
object ZuraPalette {
    val primaryBlue = Color(0xFF0866FF)
    val electricBlue = Color(0xFF0095FF)
    val opticalCyan = Color(0xFF00CFFF)
    val ice = Color(0xFFB9E8FF)
    val ocean = Color(0xFF001A4D)
    val deepBlue = Color(0xFF0045D8)
    val glacierSurface = Color(0xFFF4F8FF)
    val midnightSurface = Color(0xFF080C14)
    val amoledSurface = Color(0xFF000000)

    // Backwards-compatible aliases used across ZURA components.
    val blue = primaryBlue
    val azure = electricBlue
    val cyan = opticalCyan
    val cobalt = deepBlue
    val glacier = glacierSurface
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
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val glassSurface: Color,
    val glassSurfaceDense: Color,
    val glassBorder: Color,
    val glassSpecularTop: Color,
    val glassSpecularBottom: Color,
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
    canvas = ZuraPalette.glacierSurface,
    surfaceElevated = Color.White,
    surfaceCard = Color(0xFFFFFFFF),
    surfaceSubtle = Color(0xFFE9F0FC),
    actionPrimary = accent,
    onActionPrimary = Color.White,
    actionSecondary = Color(0xFFE0ECFF),
    onActionSecondary = ZuraPalette.deepBlue,
    textPrimary = ZuraPalette.midnightSurface,
    textSecondary = Color(0xFF334155),
    textMuted = Color(0xFF52627A),
    glassSurface = Color(0xD6ECF8FF),
    glassSurfaceDense = Color(0xF0FFFFFF),
    glassBorder = Color(0x2E080C14),
    glassSpecularTop = Color(0xE0FFFFFF),
    glassSpecularBottom = Color(0x52FFFFFF),
    navActive = ZuraPalette.deepBlue,
    navActiveContainer = Color(0xFFD8EAFF),
    navInactive = Color(0xFF475569),
    selectionFill = Color(0x1F0866FF),
    selectionBorder = ZuraPalette.primaryBlue,
    progressTrack = Color(0x26080C14),
    progressFill = accent,
    progressAccent = ZuraPalette.electricBlue,
    success = ZuraPalette.success,
    warning = ZuraPalette.warning,
    error = ZuraPalette.error,
    disabledContainer = Color(0xFFE2E8F0),
    disabledContent = Color(0xFF64748B),
    divider = Color(0xFFD5E0F0),
)

fun zuraDarkColors(accent: Color = Color(0xFF3888FF)): ZuraSemanticColors = ZuraSemanticColors(
    isDark = true,
    isAmoled = false,
    canvas = ZuraPalette.midnightSurface,
    surfaceElevated = Color(0xFF0F172A),
    surfaceCard = Color(0xFF111B2E),
    surfaceSubtle = Color(0xFF162033),
    actionPrimary = accent,
    onActionPrimary = Color(0xFF050A14),
    actionSecondary = Color(0xFF122645),
    onActionSecondary = ZuraPalette.opticalCyan,
    textPrimary = Color.White,
    textSecondary = Color(0xFFA8B8D0),
    textMuted = Color(0xFF7D90AD),
    glassSurface = Color(0xBF001A4D),
    glassSurfaceDense = Color(0xE80E1626),
    glassBorder = Color(0x2E9BC3FF),
    glassSpecularTop = Color.White,
    glassSpecularBottom = ZuraPalette.ice,
    navActive = ZuraPalette.opticalCyan,
    navActiveContainer = Color(0xFF102A4F),
    navInactive = Color(0xFF9FB2CC),
    selectionFill = Color(0x2B0095FF),
    selectionBorder = ZuraPalette.opticalCyan,
    progressTrack = Color(0x33F4F8FF),
    progressFill = accent,
    progressAccent = ZuraPalette.opticalCyan,
    success = ZuraPalette.successDark,
    warning = ZuraPalette.warningDark,
    error = ZuraPalette.errorDark,
    disabledContainer = Color(0xFF182234),
    disabledContent = Color(0xFF64748B),
    divider = Color(0xFF1E293B),
)

fun zuraAmoledColors(accent: Color = Color(0xFF3888FF)): ZuraSemanticColors = zuraDarkColors(accent).copy(
    isAmoled = true,
    canvas = ZuraPalette.amoledSurface,
    surfaceElevated = Color(0xFF0A0F1A),
    surfaceCard = Color(0xFF0C121F),
    surfaceSubtle = Color(0xFF131C2E),
    glassSurface = Color(0xC9060910),
    glassSurfaceDense = Color(0xEE0A0F1A),
    glassBorder = Color(0x3370B5FF),
    navActiveContainer = Color(0xFF0E2547),
    divider = Color(0xFF192438),
)

val LocalZuraColors = staticCompositionLocalOf { zuraDarkColors() }

internal fun ColorScheme.zura(dark: Boolean): ColorScheme = with(ZuraPalette) {
    val canvas = if (dark) midnightSurface else glacierSurface
    val ink = if (dark) glacierSurface else midnightSurface
    val card = if (dark) Color(0xFF0F172A) else Color.White
    val lifted = if (dark) Color(0xFF162033) else Color(0xFFE9F0FC)
    val accent = if (dark) Color(0xFF3888FF) else primaryBlue
    copy(
        background = canvas,
        onBackground = ink,
        surface = canvas,
        onSurface = ink,
        surfaceContainerLowest = if (dark) Color(0xFF050810) else Color.White,
        surfaceContainerLow = card,
        surfaceContainer = card,
        surfaceContainerHigh = lifted,
        surfaceContainerHighest = if (dark) Color(0xFF202E47) else Color(0xFFDCE8F9),
        onSurfaceVariant = if (dark) Color(0xFFA8B8D0) else Color(0xFF334155),
        outline = if (dark) Color(0xFF8DA2C0) else Color(0xFF475569),
        outlineVariant = if (dark) Color(0xFF1E293B) else Color(0xFFD5E0F0),
        primary = accent,
        onPrimary = if (dark) Color(0xFF050A14) else Color.White,
        primaryContainer = if (dark) Color(0xFF102D57) else Color(0xFFD8EAFF),
        onPrimaryContainer = if (dark) opticalCyan else deepBlue,
        secondary = if (dark) Color(0xFFA8B8D0) else Color(0xFF334155),
        onSecondary = if (dark) midnightSurface else Color.White,
        secondaryContainer = if (dark) Color(0xFF132238) else Color(0xFFE1ECFC),
        onSecondaryContainer = if (dark) glacierSurface else midnightSurface,
        tertiary = if (dark) opticalCyan else deepBlue,
        onTertiary = if (dark) midnightSurface else Color.White,
        tertiaryContainer = if (dark) Color(0xFF082E42) else Color(0xFFD2F3FF),
        onTertiaryContainer = if (dark) Color(0xFFB5F2FF) else Color(0xFF003B52),
        error = if (dark) Color(0xFFFFB4AB) else ZuraPalette.error,
        surfaceTint = accent,
    )
}

/** True black AMOLED surface hierarchy with midnight-blue elevation and ZURA accent contrast. */
internal fun ColorScheme.zuraAmoled(): ColorScheme = copy(
    background = ZuraPalette.amoledSurface,
    surface = ZuraPalette.amoledSurface,
    surfaceVariant = Color(0xFF131C2E),
    surfaceContainerLowest = ZuraPalette.amoledSurface,
    surfaceContainerLow = Color(0xFF090E18),
    surfaceContainer = Color(0xFF0E1524),
    surfaceContainerHigh = Color(0xFF152035),
    surfaceContainerHighest = Color(0xFF1D2B45),
    onSurface = ZuraPalette.glacierSurface,
    onBackground = ZuraPalette.glacierSurface,
    onSurfaceVariant = Color(0xFFA8B8D0),
    outline = Color(0xFF6B81A3),
    outlineVariant = Color(0xFF1B273D),
)
