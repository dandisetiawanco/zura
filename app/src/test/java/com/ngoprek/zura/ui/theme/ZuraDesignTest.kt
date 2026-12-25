package com.ngoprek.zura.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.ngoprek.zura.ui.components.GlassRenderer
import com.ngoprek.zura.ui.components.renderer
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
    }

    @Test fun opticalV2PaletteTypographyAndMigrationAreConsistent() {
        assertEquals(Color(0xFF0866FF), ZuraPalette.signatureBlue)
        assertEquals(Color(0xFF007BFF), ZuraPalette.electricBlue)
        assertEquals(Color(0xFF0045D8), ZuraPalette.deepCobalt)
        assertEquals(Color(0xFF001A4D), ZuraPalette.opticalNavy)
        assertEquals(Color(0xFF071C3D), ZuraPalette.midnightBlue)
        assertEquals(Color(0xFF00CFFF), ZuraPalette.crystalCyan)
        assertEquals(Color(0xFFB9E8FF), ZuraPalette.iceBlue)
        assertEquals(Color(0xFFF7F9FC), ZuraPalette.porcelain)
        assertEquals(Color(0xFF080C14), ZuraPalette.nearBlack)
        assertEquals(Color(0xFF000000), ZuraPalette.amoledSurface)

        assertTrue(ZuraTypography.heroHeading.fontSize.value in 32f..38f)
        assertTrue(ZuraTypography.sectionHeading.fontSize.value in 22f..26f)
        assertTrue(ZuraTypography.trackTitle.fontSize.value in 16f..18f)
        assertTrue(ZuraTypography.playerTitle.fontSize.value in 26f..30f)
        assertTrue(ZuraTypography.artistName.fontSize.value in 14f..17f)
        assertTrue(LyricsTextStyle.fontSize.value in 30f..36f)
        assertTrue(ZuraTypography.metadata.fontSize.value in 12f..14f)

        val legacy = com.ngoprek.zura.data.settings.AppSettings.json.parseToJsonElement(
            """{"theme":{"dynamicColor":true,"colorFromArtwork":true,"seedColor":-9614271,"playerBackground":"BLUR"},"ui":{"wavySeekbar":true,"seekbarWaveform":true,"seekbarColor":"GRADIENT","commentsButton":true,"hideVolumeBar":false,"hideOutputDevice":false}}""",
        )
        val migrated = com.ngoprek.zura.data.settings.AppSettings.json.decodeFromJsonElement(
            com.ngoprek.zura.data.settings.SettingsState.serializer(),
            com.ngoprek.zura.data.settings.migrateZuraOpticalV2(legacy),
        )
        assertEquals(false, migrated.theme.dynamicColor)
        assertEquals(false, migrated.theme.colorFromArtwork)
        assertEquals(0xFF0866FF.toInt(), migrated.theme.seedColor)
        assertEquals(com.ngoprek.zura.data.settings.PlayerBackground.OPTICAL, migrated.theme.playerBackground)
        assertEquals(com.ngoprek.zura.data.settings.SeekbarColor.PLAIN, migrated.ui.seekbarColor)
        assertEquals(false, migrated.ui.wavySeekbar)
        assertEquals(false, migrated.ui.seekbarWaveform)
        assertEquals(false, migrated.ui.commentsButton)
        assertEquals(true, migrated.ui.hideVolumeBar)
        assertEquals(true, migrated.ui.hideOutputDevice)

        val v2Custom = com.ngoprek.zura.data.settings.AppSettings.json.parseToJsonElement(
            """{"theme":{"mode":"DARK","pureBlack":true,"dynamicColor":true,"colorFromArtwork":true,"playerBackground":"BLUR"},"ui":{"materialLook":true,"playerStyle":"APPLE_MUSIC","artistPageTint":true,"solidSystemBars":true}}""",
        )
        val migratedV3 = com.ngoprek.zura.data.settings.AppSettings.json.decodeFromJsonElement(
            com.ngoprek.zura.data.settings.SettingsState.serializer(),
            com.ngoprek.zura.data.settings.migrateZuraOpticalV3(v2Custom),
        )
        assertEquals(com.ngoprek.zura.data.settings.ThemeMode.SYSTEM, migratedV3.theme.mode)
        assertEquals(false, migratedV3.theme.pureBlack)
        assertEquals(false, migratedV3.theme.dynamicColor)
        assertEquals(false, migratedV3.theme.colorFromArtwork)
        assertEquals(com.ngoprek.zura.data.settings.PlayerBackground.OPTICAL, migratedV3.theme.playerBackground)
        assertEquals(false, migratedV3.ui.materialLook)
        assertEquals(com.ngoprek.zura.data.settings.PlayerStyle.CLASSIC, migratedV3.ui.playerStyle)
        assertEquals(false, migratedV3.ui.artistPageTint)
        assertEquals(false, migratedV3.ui.solidSystemBars)
    }

    @Test fun zuraFlowV4MigrationAndAdaptiveOpticalPaletteWorkCorrectly() {
        val v3Saved = com.ngoprek.zura.data.settings.AppSettings.json.parseToJsonElement(
            """{"theme":{"zuraOpticalV3":true},"ui":{"radioTab":true,"podcasts":true,"countUsage":true,"welcome":"SEEN"}}""",
        )
        val migratedV4 = com.ngoprek.zura.data.settings.AppSettings.json.decodeFromJsonElement(
            com.ngoprek.zura.data.settings.SettingsState.serializer(),
            com.ngoprek.zura.data.settings.migrateZuraFlowV4(v3Saved),
        )
        assertEquals(true, migratedV4.theme.zuraFlowV4)
        assertEquals(false, migratedV4.ui.radioTab)
        assertEquals(true, migratedV4.ui.podcasts)
        assertEquals(false, migratedV4.ui.countUsage)
        assertEquals(com.ngoprek.zura.data.settings.WelcomeState.SEEN, migratedV4.ui.welcome)

        // Crimson artwork produces deep burgundy optical tones (red channel leads blue channel).
        val red = com.ngoprek.zura.ui.components.adaptiveOpticalPalette(listOf(Color(0xFFC61A2C), Color(0xFFF2B63D)))
        assertTrue("Crimson album dominant should be reddish", red.dominant.red > red.dominant.blue)
        assertEquals(false, red.isNeutral)

        // Emerald artwork produces green optical tones.
        val green = com.ngoprek.zura.ui.components.adaptiveOpticalPalette(listOf(Color(0xFF0E9F6E), Color(0xFF34D399)))
        assertTrue("Emerald album dominant should be greenish", green.dominant.green > green.dominant.red)
        assertEquals(false, green.isNeutral)

        // Grayscale/neutral artwork falls back gracefully to refined neutral/sapphire tones.
        val neutral = com.ngoprek.zura.ui.components.adaptiveOpticalPalette(listOf(Color(0xFF606060), Color(0xFFA0A0A0)))
        assertEquals(true, neutral.isNeutral)
    }
}
