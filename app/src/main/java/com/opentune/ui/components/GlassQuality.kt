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
