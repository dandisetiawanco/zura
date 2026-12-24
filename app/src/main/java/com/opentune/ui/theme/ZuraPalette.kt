package com.opentune.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color

/** FigCraft Core 1.0. Keep artwork and wallpaper schemes independent. */
internal object ZuraPalette {
    val blue = Color(0xFF0866FF)
    val azure = Color(0xFF0095FF)
    val cyan = Color(0xFF00D5FF)
    val cobalt = Color(0xFF0045D8)
    val glacier = Color(0xFFF4F8FF)
    val midnight = Color(0xFF080C14)
    val success = Color(0xFF0E9F6E)
    val warning = Color(0xFFD97706)
    val error = Color(0xFFDC2626)
}

internal fun ColorScheme.zura(dark: Boolean): ColorScheme = with(ZuraPalette) {
    val canvas = if (dark) midnight else glacier
    val ink = if (dark) glacier else midnight
    val card = if (dark) Color(0xFF0F172A) else Color.White
    val lifted = if (dark) Color(0xFF162033) else Color(0xFFE9F0FC)
    val accent = if (dark) Color(0xFF3888FF) else blue
    copy(
        background = canvas, onBackground = ink, surface = canvas, onSurface = ink,
        surfaceContainerLowest = if (dark) Color(0xFF050810) else Color.White,
        surfaceContainerLow = card, surfaceContainer = card, surfaceContainerHigh = lifted,
        surfaceContainerHighest = if (dark) Color(0xFF202E47) else Color(0xFFDCE8F9),
        onSurfaceVariant = if (dark) Color(0xFFA8B8D0) else Color(0xFF334155),
        outline = if (dark) Color(0xFF8DA2C0) else Color(0xFF475569),
        outlineVariant = if (dark) Color(0xFF1E293B) else Color(0xFFD5E0F0),
        primary = accent, onPrimary = if (dark) midnight else Color.White,
        primaryContainer = if (dark) Color(0xFF102D57) else Color(0xFFD8EAFF),
        onPrimaryContainer = if (dark) cyan else cobalt,
        secondary = if (dark) Color(0xFFA8B8D0) else Color(0xFF334155),
        onSecondary = if (dark) midnight else Color.White,
        tertiary = if (dark) cyan else cobalt, onTertiary = if (dark) midnight else Color.White,
        error = if (dark) Color(0xFFFFB4AB) else ZuraPalette.error,
        surfaceTint = accent,
    )
}
