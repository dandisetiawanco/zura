package com.ngoprek.zura.ui

import android.graphics.Bitmap
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.test.core.app.ApplicationProvider
import com.ngoprek.zura.data.library.LibraryStore
import com.ngoprek.zura.data.settings.AppSettings
import com.ngoprek.zura.data.settings.ThemeSettings
import com.ngoprek.zura.ui.settings.SettingsScreen
import com.ngoprek.zura.ui.theme.OpenTuneTheme
import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Settings: the main page of categories, one category's page, and search across them. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi", application = android.app.Application::class)
class SettingsScreenshotTest {
    @get:Rule val compose = createAndroidComposeRule<androidx.activity.ComponentActivity>()

    @Before fun setUp() {
        val context = ApplicationProvider.getApplicationContext<android.app.Application>()
        AppSettings.init(context)
        LibraryStore.init(context)
        compose.setContent {
            OpenTuneTheme(ThemeSettings().copy(mode = com.ngoprek.zura.data.settings.ThemeMode.DARK, dynamicColor = false)) {
                Surface(color = MaterialTheme.colorScheme.background) {
                    SettingsScreen(PaddingValues(), onBack = {}, onOpenEqualizer = {}, onOpenReplay = {})
                }
            }
        }
        compose.waitForIdle()
    }

    @Test fun categoriesThenAPage() {
        save("settings-home")
        // ZURA V3 removes redundant manual Appearance/Theme customization pages.
        compose.onNodeWithText("Appearance").assertDoesNotExist()
        list().performScrollToNode(hasText("Accessibility & language"))
        compose.onNodeWithText("Accessibility & language").performClick()
        compose.mainClock.advanceTimeBy(600)
        compose.waitForIdle()
        compose.onNodeWithText("Reduce transparency").assertIsDisplayed()
        list().performScrollToNode(hasText("App language"))
        compose.onNodeWithText("App language").assertExists()
        save("settings-accessibility")
    }

    @Test fun searchFindsAcrossPages() {
        compose.onNodeWithText("Search settings").performTextInput("automix")
        compose.waitForIdle()
        assertTrue(compose.onAllNodesWithText("Automix").fetchSemanticsNodes().isNotEmpty())
        assertTrue(compose.onAllNodesWithText("Playback · Between songs", ignoreCase = true).fetchSemanticsNodes().isNotEmpty())
        // Each setting lives on one page only.
        assertTrue(compose.onAllNodesWithText("Automix").fetchSemanticsNodes().size == 1)
        save("settings-search")
    }

    @Test fun playbackBetweenSongsFoldsUntilSeeMore() {
        list().performScrollToNode(hasText("Playback"))
        compose.onNodeWithText("Playback").performClick()
        compose.mainClock.advanceTimeBy(600)
        compose.waitForIdle()
        list().performScrollToNode(hasText("Automix"))
        compose.onNodeWithText("Automix").assertIsDisplayed()
        compose.onNodeWithText("Skip silence").assertDoesNotExist()
        list().performScrollToNode(hasText("See", substring = true))
        compose.onNode(hasText("See", substring = true)).performClick()
        compose.waitForIdle()
        list().performScrollToNode(hasText("Skip silence"))
        compose.onNodeWithText("Skip silence").assertExists()
        list().performScrollToNode(hasText("See less"))
        compose.onNodeWithText("See less").assertIsDisplayed()
        save("settings-playback")
    }

    @Test fun backFromAPageKeepsTheListWhereItWas() {
        list().performScrollToNode(hasText("About ZURA"))
        compose.onNodeWithText("About ZURA").assertIsDisplayed()
        compose.onNodeWithText("About ZURA").performClick()
        compose.mainClock.advanceTimeBy(600)
        compose.waitForIdle()
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.mainClock.advanceTimeBy(600)
        compose.waitForIdle()
        // Still scrolled down: the last category is in view, not the page title.
        compose.onNodeWithText("About ZURA").assertIsDisplayed()
        compose.onNodeWithText("Search settings").assertIsNotDisplayed()
    }

    @Test fun redundantThemeAndGlassPresetsAreRemoved() {
        compose.onNodeWithText("Search settings").performTextInput("Material You")
        compose.waitForIdle()
        compose.onNodeWithText("No settings match \"Material You\".").assertExists()
    }

    private fun list() = compose.onNode(hasScrollToNodeAction())

    private fun save(name: String) {
        compose.waitForIdle()
        val view = compose.activity.window.decorView
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(android.graphics.Canvas(bitmap))
        val file = File("build/screenshots/$name.png").apply { parentFile!!.mkdirs() }
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
