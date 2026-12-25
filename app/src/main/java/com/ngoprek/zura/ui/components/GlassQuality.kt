package com.ngoprek.zura.ui.components

internal enum class GlassRenderer { SOLID, FROST, LENS }

internal fun renderer(api: Int, accelerated: Boolean, reduceBlur: Boolean, refraction: Boolean): GlassRenderer =
    when {
        !accelerated || reduceBlur || api < 31 -> GlassRenderer.SOLID
        api < 33 || !refraction -> GlassRenderer.FROST
        else -> GlassRenderer.LENS
    }

/**
 * Internal semantic optical material roles for ZURA Signature V3 (not user-selectable).
 * Six core roles: CRYSTAL, PORCELAIN, SAPPHIRE, FROST, LENS, OPTICAL_SLAB
 * (with ICE, AZURE, MIDNIGHT retained as compatible aliases for existing call sites).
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
    /** Clear optical glass: floating mini player, navigation chrome, refractive framing. */
    CRYSTAL(
        opacity = 0.24f,
        depth = 26,
        blur = 3,
        amountFactor = 1.95f,
        chroma = true,
        highlightWidthDp = 1.25f,
        highlightAlpha = 1.0f,
        usesLens = true,
    ),
    /** Luminous white glass in Light mode / translucent sapphire crystal in Dark mode. */
    PORCELAIN(
        opacity = 0.68f,
        depth = 14,
        blur = 14,
        amountFactor = 1.35f,
        chroma = false,
        highlightWidthDp = 0.9f,
        highlightAlpha = 0.82f,
        usesLens = true,
    ),
    /** Deep blue transparent optical glass: Optical Queue, Liquid Lyrics, sapphire spotlight. */
    SAPPHIRE(
        opacity = 0.44f,
        depth = 22,
        blur = 10,
        amountFactor = 1.80f,
        chroma = true,
        highlightWidthDp = 1.25f,
        highlightAlpha = 0.95f,
        usesLens = true,
    ),
    /** Readable diffusion glass: grouped Settings surfaces, dialogs, search/library panels. */
    FROST(
        opacity = 0.62f,
        depth = 12,
        blur = 16,
        amountFactor = 1.20f,
        chroma = false,
        highlightWidthDp = 0.8f,
        highlightAlpha = 0.74f,
        usesLens = false,
    ),
    /** Interactive refractive controls: quick-access rail, play lens, search action. */
    LENS(
        opacity = 0.34f,
        depth = 22,
        blur = 4,
        amountFactor = 1.85f,
        chroma = true,
        highlightWidthDp = 1.15f,
        highlightAlpha = 0.95f,
        usesLens = true,
    ),
    /** Large unified flagship optical surface: Now Playing slab. */
    OPTICAL_SLAB(
        opacity = 0.28f,
        depth = 28,
        blur = 5,
        amountFactor = 2.0f,
        chroma = true,
        highlightWidthDp = 1.65f,
        highlightAlpha = 1.0f,
        usesLens = true,
    ),
    ICE(
        opacity = 0.42f,
        depth = 16,
        blur = 6,
        amountFactor = 1.55f,
        chroma = false,
        highlightWidthDp = 0.85f,
        highlightAlpha = 0.85f,
        usesLens = true,
    ),
    AZURE(
        opacity = 0.50f,
        depth = 18,
        blur = 4,
        amountFactor = 1.65f,
        chroma = true,
        highlightWidthDp = 1.05f,
        highlightAlpha = 0.90f,
        usesLens = true,
    ),
    MIDNIGHT(
        opacity = 0.54f,
        depth = 16,
        blur = 9,
        amountFactor = 1.45f,
        chroma = false,
        highlightWidthDp = 0.8f,
        highlightAlpha = 0.65f,
        usesLens = true,
    );

    fun filmAlpha(requested: Float, dense: Boolean): Float {
        val base = if (requested < 1f) requested.coerceIn(0f, 1f) else opacity
        return if (dense) base + (1f - base) * 0.52f else base
    }
}
