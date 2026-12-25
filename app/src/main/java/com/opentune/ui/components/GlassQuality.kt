package com.opentune.ui.components

internal enum class GlassRenderer { SOLID, FROST, LENS }

internal fun renderer(api: Int, accelerated: Boolean, reduceBlur: Boolean, refraction: Boolean): GlassRenderer =
    when {
        !accelerated || reduceBlur || api < 31 -> GlassRenderer.SOLID
        api < 33 || !refraction -> GlassRenderer.FROST
        else -> GlassRenderer.LENS
    }

/**
 * Internal semantic optical material roles (not user-selectable glass modes).
 * Only one backdrop pass is performed per surface.
 */
enum class GlassRole(
    val opacity: Float,
    val depth: Int,
    val blur: Int,
    val amountFactor: Float,
    val chroma: Boolean,
    val highlightWidthDp: Float,
    val highlightAlpha: Float,
    val usesLens: Boolean,
) {
    CRYSTAL(
        opacity = 0.26f,
        depth = 26,
        blur = 2,
        amountFactor = 1.9f,
        chroma = true,
        highlightWidthDp = 1.2f,
        highlightAlpha = 1.0f,
        usesLens = true,
    ),
    OPTICAL_SLAB(
        opacity = 0.28f,
        depth = 28,
        blur = 5,
        amountFactor = 2.0f,
        chroma = true,
        highlightWidthDp = 1.6f,
        highlightAlpha = 1.0f,
        usesLens = true,
    ),
    ICE(
        opacity = 0.46f,
        depth = 16,
        blur = 6,
        amountFactor = 1.5f,
        chroma = false,
        highlightWidthDp = 0.8f,
        highlightAlpha = 0.85f,
        usesLens = true,
    ),
    AZURE(
        opacity = 0.52f,
        depth = 18,
        blur = 4,
        amountFactor = 1.6f,
        chroma = true,
        highlightWidthDp = 1.0f,
        highlightAlpha = 0.90f,
        usesLens = true,
    ),
    PORCELAIN(
        opacity = 0.90f,
        depth = 8,
        blur = 16,
        amountFactor = 1.0f,
        chroma = false,
        highlightWidthDp = 0.6f,
        highlightAlpha = 0.60f,
        usesLens = false,
    ),
    MIDNIGHT(
        opacity = 0.56f,
        depth = 14,
        blur = 8,
        amountFactor = 1.4f,
        chroma = false,
        highlightWidthDp = 0.7f,
        highlightAlpha = 0.55f,
        usesLens = true,
    );

    fun filmAlpha(requested: Float, dense: Boolean): Float {
        val base = if (requested < 1f) requested.coerceIn(0f, 1f) else opacity
        return if (dense) base + (1f - base) * 0.52f else base
    }
}
