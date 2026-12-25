package com.opentune.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.opentune.ui.components.GlassRenderer
import com.opentune.ui.components.renderer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Verifies ZURA 2.0 semantic contrast ratios (WCAG AA/AAA) and optical glass fallback rules. */
class ZuraDesignTest {

    private fun contrast(fg: Color, bg: Color): Float {
        val l1 = maxOf(fg.luminance(), bg.luminance())
        val l2 = minOf(fg.luminance(), bg.luminance())
        return (l1 + 0.05f) / (l2 + 0.05f)
    }

    @Test fun lightThemeMeetsWcagContrast() {
        val zura = zuraLightColors()
        val scheme = lightColorScheme().zura(dark = false)
        assertTrue("Light primary text contrast", contrast(zura.textPrimary, zura.canvas) >= 7.0f)
        assertTrue("Light secondary text contrast", contrast(zura.textSecondary, zura.canvas) >= 4.5f)
        assertTrue("Light accent text contrast", contrast(zura.accentText, zura.canvas) >= 4.5f)
        assertTrue("Light active nav contrast", contrast(zura.navActive, zura.canvas) >= 3.0f)
        assertTrue("Light primary CTA contrast", contrast(zura.onActionPrimary, zura.actionPrimary) >= 4.5f)
        assertTrue("Light scheme onSurface contrast", contrast(scheme.onSurface, scheme.surface) >= 7.0f)
        assertTrue("Light scheme onPrimary contrast", contrast(scheme.onPrimary, scheme.primary) >= 4.5f)
        assertTrue("Light scheme primary UI contrast", contrast(scheme.primary, scheme.background) >= 3.0f)
    }

    @Test fun darkAndAmoledThemesMeetWcagContrast() {
        for (colors in listOf(zuraDarkColors(), zuraAmoledColors())) {
            assertTrue("Dark primary text contrast", contrast(colors.textPrimary, colors.canvas) >= 7.0f)
            assertTrue("Dark secondary text contrast", contrast(colors.textSecondary, colors.canvas) >= 4.5f)
            assertTrue("Dark accent text contrast", contrast(colors.accentText, colors.canvas) >= 4.5f)
            assertTrue("Dark card text contrast", contrast(colors.textPrimary, colors.surfaceCard) >= 7.0f)
            assertTrue("Dark active nav contrast", contrast(colors.navActive, colors.navActiveContainer) >= 4.5f)
            assertTrue("Dark primary CTA contrast", contrast(colors.onActionPrimary, colors.actionPrimary) >= 4.5f)
            assertTrue("Dark primary UI contrast", contrast(colors.actionPrimary, colors.canvas) >= 3.0f)
        }
        val amoled = darkColorScheme().zura(dark = true).zuraAmoled()
        assertEquals(Color.Black, amoled.background)
        assertEquals(Color.Black, amoled.surface)
        assertTrue("AMOLED onSurface contrast", contrast(amoled.onSurface, amoled.background) >= 12.0f)
        assertTrue("AMOLED onSurfaceVariant contrast", contrast(amoled.onSurfaceVariant, amoled.background) >= 7.0f)
    }

    @Test fun glassRendererGracefullyDegradesAcrossDevicesAndModes() {
        assertEquals(GlassRenderer.SOLID, renderer(api = 35, accelerated = false, reduceBlur = false, refraction = true))
        assertEquals(GlassRenderer.SOLID, renderer(api = 35, accelerated = true, reduceBlur = true, refraction = true))
        assertEquals(GlassRenderer.SOLID, renderer(api = 30, accelerated = true, reduceBlur = false, refraction = true))
        assertEquals(GlassRenderer.FROST, renderer(api = 31, accelerated = true, reduceBlur = false, refraction = true))
        assertEquals(GlassRenderer.FROST, renderer(api = 35, accelerated = true, reduceBlur = false, refraction = false))
        assertEquals(GlassRenderer.LENS, renderer(api = 35, accelerated = true, reduceBlur = false, refraction = true))
        assertEquals(GlassRenderer.LENS, renderer(api = 35, accelerated = true, reduceBlur = false, refraction = true))
    }
}
