package com.ngoprek.zura.ui.welcome

import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.ngoprek.zura.data.settings.AppSettings
import com.ngoprek.zura.data.settings.ThemeSettings
import com.ngoprek.zura.data.settings.WelcomeState
import com.ngoprek.zura.ui.theme.OpenTuneTheme
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Verifies ZURA V4's single compact Liquid Glass welcome overlay replaces the legacy
 * multi-step onboarding wizard (no YouTube Music sign-in or appearance picker on first launch).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h740dp-xxhdpi", application = android.app.Application::class)
class WelcomeScreenTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private var done = 0

    @Before fun setUp() {
        AppSettings.init(compose.activity)
        AppSettings.updateUi { it.copy(reduceAnimation = true, openingAnimation = false, welcome = WelcomeState.DUE) }
        done = 0
    }

    @Test fun singleOverlayShowsZuraBrandAndDismissesIntoHome() {
        compose.setContent {
            OpenTuneTheme(com.ngoprek.zura.data.settings.ThemeSettings()) {
                WelcomeScreen(onDone = { done++ })
            }
        }
        compose.waitForIdle()
        compose.onNodeWithText("Welcome to ZURA").assertIsDisplayed()
        compose.onNodeWithText("Your music, in a new light.").assertIsDisplayed()
        compose.onNodeWithText("By Ngoprek Digital").assertIsDisplayed()
        compose.onNodeWithText("Explore ZURA").assertIsDisplayed()
        // Legacy multi-step wizard prompts are completely removed.
        compose.onNodeWithText("Sign in to YouTube Music").assertDoesNotExist()
        compose.onNodeWithText("Make it yours").assertDoesNotExist()
        compose.onNodeWithText("AMOLED black").assertDoesNotExist()

        compose.onNodeWithText("Explore ZURA").performClick()
        compose.waitForIdle()
        assertEquals(1, done)
        assertEquals(WelcomeState.SEEN, AppSettings.ui.value.welcome)
    }

    @Test fun backPressDismissesWelcomeOverlay() {
        compose.setContent {
            OpenTuneTheme(com.ngoprek.zura.data.settings.ThemeSettings()) {
                WelcomeScreen(onDone = { done++ })
            }
        }
        compose.waitForIdle()
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()
        assertEquals(1, done)
        assertEquals(WelcomeState.SEEN, AppSettings.ui.value.welcome)
    }
}
