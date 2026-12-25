package com.ngoprek.zura.ui.home

import android.graphics.Bitmap
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.ngoprek.zura.data.model.HomeShelf
import com.ngoprek.zura.data.model.ShelfItem
import com.ngoprek.zura.ui.ScreenCache
import com.ngoprek.zura.ui.browse.SongActions
import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h800dp-xhdpi", application = android.app.Application::class)
class HomePicksTest {
    @get:Rule val compose = createAndroidComposeRule<androidx.activity.ComponentActivity>()
    @Test fun picksLeadHomeAndHistoryIsOneTapAway() {
        val picks = HomeShelf("Recommended for you", (1..8).map { ShelfItem("Song $it", "Artist", null, "id$it", null) })
        ScreenCache.put(homeCacheKey(), listOf(picks))
        compose.setContent {
            MaterialTheme(darkColorScheme()) {
                Surface {
                    HomeScreen(PaddingValues(), SongActions(null, false, { _, _, _, _ -> }, {}, {}), {}, {}, {})
                }
            }
        }
        compose.onNodeWithText("Quick picks").assertExists()
        assertTrue(compose.onAllNodesWithText("Song 1").fetchSemanticsNodes().isNotEmpty())
        compose.waitForIdle()
        val heading = compose.onNodeWithText("Quick picks").fetchSemanticsNode().boundsInRoot
        val historyNodes = compose.onAllNodesWithContentDescription("Recently played").fetchSemanticsNodes()
        assertTrue("Recently played action must exist", historyNodes.isNotEmpty())
        val history = historyNodes.minBy { kotlin.math.abs(it.boundsInRoot.center.y - heading.center.y) }.boundsInRoot
        val recognize = compose.onNodeWithContentDescription("Name a song playing nearby").fetchSemanticsNode().boundsInRoot
        val account = compose.onNodeWithContentDescription("Settings").fetchSemanticsNode().boundsInRoot
        assertTrue("History must align with Quick picks", kotlin.math.abs(heading.center.y - history.center.y) < 2f)
        assertTrue("Top actions must be separated", recognize.right < account.left)
        assertTrue("History must be below the top actions", history.top > recognize.bottom)
        val view = compose.activity.window.decorView
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(android.graphics.Canvas(bitmap))
        File("build/screenshots/home/quick-picks.png").apply { parentFile!!.mkdirs() }.outputStream().use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
        compose.onAllNodesWithContentDescription("Recently played").onFirst().performClick()
        compose.onNodeWithText("Your recently played songs will appear here").assertExists()
    }
}
