package com.opentune.ui.components

enum class GlassQuality(val label: String, val description: String) {
    PERFORMANCE("Performance", "Solid surfaces with a fine edge"),
    BALANCED("Balanced", "Soft blur and adaptive lens detail"),
    ULTRA("Ultra", "Full lens depth and spectral highlights"),
}

internal enum class GlassRenderer { SOLID, FROST, LENS }

internal fun GlassQuality.renderer(api: Int, accelerated: Boolean, reduceBlur: Boolean, refraction: Boolean): GlassRenderer =
    when {
        this == GlassQuality.PERFORMANCE || !accelerated || reduceBlur || api < 31 -> GlassRenderer.SOLID
        api < 33 || !refraction -> GlassRenderer.FROST
        else -> GlassRenderer.LENS
    }

/** Surface opacity and optical depth in dp. Only one backdrop pass per surface. */
enum class GlassRole(val opacity: Float, val depth: Int, val blur: Int) {
    CLEAR(0.15f, 12, 5),
    TINTED(0.45f, 18, 10),
    FROSTED(0.65f, 20, 18),
    FLOATING(0.76f, 24, 14),
    INTERACTIVE(0.58f, 16, 9),
    ELEVATED(0.86f, 22, 16),
    MIDNIGHT(0.72f, 20, 12);

    fun filmAlpha(requested: Float, dense: Boolean): Float {
        val base = if (requested < 1f) requested.coerceIn(0f, 1f) else opacity
        return if (dense) base + (1f - base) * 0.52f else base
    }
}
