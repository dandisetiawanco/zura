package com.opentune.ui.components

internal enum class GlassRenderer { SOLID, FROST, LENS }

internal fun renderer(api: Int, accelerated: Boolean, reduceBlur: Boolean, refraction: Boolean): GlassRenderer =
    when {
        !accelerated || reduceBlur || api < 31 -> GlassRenderer.SOLID
        api < 33 || !refraction -> GlassRenderer.FROST
        else -> GlassRenderer.LENS
    }

/** Surface opacity and optical depth in dp. Only one backdrop pass per surface. */
enum class GlassRole(val opacity: Float, val depth: Int, val blur: Int) {
    CRYSTAL(0.34f, 22, 4),
    ICE(0.62f, 14, 8),
    AZURE(0.72f, 12, 6),
    PORCELAIN(0.91f, 8, 10),
    MIDNIGHT(0.74f, 14, 8);

    fun filmAlpha(requested: Float, dense: Boolean): Float {
        val base = if (requested < 1f) requested.coerceIn(0f, 1f) else opacity
        return if (dense) base + (1f - base) * 0.52f else base
    }
}
