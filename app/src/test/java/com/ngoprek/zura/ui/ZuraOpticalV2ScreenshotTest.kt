package com.ngoprek.zura.ui

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.graphics.drawable.BitmapDrawable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import androidx.test.core.app.ApplicationProvider
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.asImage
import coil3.test.FakeImageLoaderEngine
import com.ngoprek.zura.data.history.History
import com.ngoprek.zura.data.lyrics.LyricLine
import com.ngoprek.zura.data.lyrics.Lyrics
import com.ngoprek.zura.data.library.LibraryStore
import com.ngoprek.zura.data.model.Song
import com.ngoprek.zura.data.settings.AppSettings
import com.ngoprek.zura.data.settings.InterfaceSettings
import com.ngoprek.zura.data.settings.PlayerBackground
import com.ngoprek.zura.data.settings.PlayerStyle
import com.ngoprek.zura.data.settings.SoundSettings
import com.ngoprek.zura.data.settings.ThemeMode
import com.ngoprek.zura.data.settings.ThemeSettings
import com.ngoprek.zura.ui.browse.SongActions
import com.ngoprek.zura.ui.components.PlayerMorph
import com.ngoprek.zura.ui.home.HomeScreen
import com.ngoprek.zura.ui.player.PlayerActions
import com.ngoprek.zura.ui.player.PlayerLayout
import com.ngoprek.zura.ui.player.PlayerUiState
import com.ngoprek.zura.ui.theme.OpenTuneTheme
import java.io.File
import kotlinx.coroutines.Dispatchers
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Renders actual ZURA Optical V2 Compose screens (Home Light/Dark, Flagship Now Playing, Pure Lyrics)
 * and verifies V2 composition invariants (unified controls, zero comments, pure lyrics simplicity).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi", application = Application::class)
class ZuraOpticalV2ScreenshotTest {
    @get:Rule val compose = createAndroidComposeRule<androidx.activity.ComponentActivity>()

    private val sampleSongs = listOf(
        Song("s1", "Separuh Aku", "NOAH", "https://covers.invalid/1.jpg", "4:28"),
        Song("s2", "Rahasia Hati", "Element", "https://covers.invalid/2.jpg", "4:12"),
        Song("s3", "Demi Cinta", "Kerispatih", "https://covers.invalid/3.jpg", "4:45"),
        Song("s4", "Dunia Yang Hilang", "Raim Laode", "https://covers.invalid/4.jpg", "3:51"),
        Song("s5", "Biarkan Berlalu", "Hello", "https://covers.invalid/5.jpg", "4:04"),
    )

    private val sampleLyrics = LyricsState.Found(
        Lyrics.Synced(
            listOf(
                LyricLine(0, 12_000, "Dan terjadi lagi", emptyList(), false),
                LyricLine(12_000, 26_000, "Kisah lama yang terulang kembali", emptyList(), false),
                LyricLine(26_000, 42_000, "Kau terluka lagi", emptyList(), false),
                LyricLine(42_000, 58_000, "Dari cinta rumit yang kau jalani", emptyList(), false),
                LyricLine(58_000, 74_000, "Semua lukamu telah menjadi lirihku", emptyList(), false),
                LyricLine(74_000, 92_000, "Karena separuh aku dirimu", emptyList(), false),
                LyricLine(92_000, 112_000, "Dengar laraku suara hati ini memanggil namamu", emptyList(), false),
            ),
            source = "lrc.red",
        ),
    )

    @Before fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        AppSettings.init(context)
        LibraryStore.init(context)
        History.init(context)
        PlayerMorph.playerCover = null
        PlayerMorph.lastPlayerCover = null
        PlayerMorph.flying = false
        val art = sampleArtwork()
        SingletonImageLoader.setUnsafe(
            ImageLoader.Builder(context)
                .components {
                    add(FakeImageLoaderEngine.Builder().default(BitmapDrawable(context.resources, art).asImage()).build())
                }
                .coroutineContext(Dispatchers.Unconfined)
                .build(),
        )
    }

    @After fun tearDown() {
        History.clear()
    }

    @Test fun renderFlagshipOpticalNowPlaying() {
        val song = sampleSongs.first()
        val state = PlayerUiState(
            song = song,
            isPlaying = true,
            isSounding = true,
            isBuffering = false,
            hasNext = true,
            shuffle = false,
            repeatMode = Player.REPEAT_MODE_ONE,
            durationMs = 263_000,
            lyrics = sampleLyrics,
            queue = sampleSongs,
            currentIndex = 0,
            upNext = listOf(1, 2, 3, 4),
            sound = SoundSettings(),
            theme = ThemeSettings(mode = ThemeMode.DARK, playerBackground = PlayerBackground.OPTICAL),
            ui = InterfaceSettings(playerStyle = PlayerStyle.CLASSIC, reduceAnimation = true),
        )
        compose.setContent {
            OpenTuneTheme(state.theme) {
                PlayerLayout(state, { 115_000L }, { 210_000L }, PlayerActions({}, {}, {}, {}, {}, {}, {}, {}, {}))
            }
        }
        compose.mainClock.advanceTimeBy(1_500)
        compose.waitForIdle()
        compose.onNodeWithText("Now Playing").assertExists()
        assertTrue(compose.onAllNodesWithText("Separuh Aku").fetchSemanticsNodes().isNotEmpty())
        assertTrue(compose.onAllNodesWithText("NOAH").fetchSemanticsNodes().isNotEmpty())
        compose.onNodeWithContentDescription("Shuffle").assertExists()
        compose.onNodeWithContentDescription("Previous").assertExists()
        compose.onNodeWithContentDescription("Pause").assertExists()
        compose.onNodeWithContentDescription("Next").assertExists()
        compose.onNodeWithContentDescription("Repeat one").assertExists()
        compose.onNodeWithContentDescription("Lyrics").assertExists()
        compose.onNodeWithContentDescription("Queue").assertExists()
        assertTrue(compose.onAllNodesWithContentDescription("Comments").fetchSemanticsNodes().isEmpty())
        assertTrue(compose.onAllNodesWithContentDescription("Media volume").fetchSemanticsNodes().isEmpty())
        save("v2-now-playing")
    }

    @Test fun renderPureLyrics() {
        val song = sampleSongs.first()
        val state = PlayerUiState(
            song = song,
            isPlaying = true,
            isSounding = true,
            isBuffering = false,
            hasNext = true,
            shuffle = false,
            repeatMode = Player.REPEAT_MODE_OFF,
            durationMs = 263_000,
            lyrics = sampleLyrics,
            queue = sampleSongs,
            currentIndex = 0,
            upNext = listOf(1, 2, 3, 4),
            sound = SoundSettings(),
            theme = ThemeSettings(mode = ThemeMode.DARK, playerBackground = PlayerBackground.OPTICAL),
            ui = InterfaceSettings(playerStyle = PlayerStyle.CLASSIC, reduceAnimation = true),
        )
        compose.setContent {
            OpenTuneTheme(state.theme) {
                PlayerLayout(
                    state,
                    { 62_000L },
                    { 210_000L },
                    PlayerActions({}, {}, {}, {}, {}, {}, {}, {}, {}),
                    initialLyrics = true,
                )
            }
        }
        compose.mainClock.advanceTimeBy(1_500)
        compose.waitForIdle()
        compose.onNodeWithText("Semua lukamu telah menjadi lirihku").assertExists()
        compose.onNodeWithContentDescription("Lyrics options").assertExists()
        // Pure Lyrics removes bottom deck clutter (no playback buttons, volume slider, or comments).
        assertTrue(compose.onAllNodesWithContentDescription("Comments").fetchSemanticsNodes().isEmpty())
        assertTrue(compose.onAllNodesWithContentDescription("Media volume").fetchSemanticsNodes().isEmpty())
        assertTrue(compose.onAllNodesWithContentDescription("Previous").fetchSemanticsNodes().isEmpty())
        save("v2-pure-lyrics")
    }

    @Test fun renderEditorialHomeLight() = renderEditorialHome(ThemeMode.LIGHT, "v2-home-light")

    @Test fun renderEditorialHomeDark() = renderEditorialHome(ThemeMode.DARK, "v2-home-dark")

    private fun renderEditorialHome(mode: ThemeMode, name: String) {
        sampleSongs.asReversed().forEach { History.record(it, 60_000L) }
        val actions = SongActions(
            currentVideoId = "s1",
            isPlaying = true,
            playSong = { _, _ -> },
            playAll = { _, _, _, _ -> },
            playNext = {},
            addToQueue = {},
        )
        compose.setContent {
            OpenTuneTheme(ThemeSettings(mode = mode)) {
                Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
                    Box(Modifier.fillMaxSize()) {
                        HomeScreen(
                            contentPadding = PaddingValues(bottom = 148.dp),
                            actions = actions,
                            onItemClick = {},
                            onOpenSettings = {},
                            onRecognize = {},
                            onOpenLiked = {},
                            onOpenDownloads = {},
                            onOpenRadio = {},
                        )
                    }
                }
            }
        }
        compose.mainClock.advanceTimeBy(1_200)
        compose.waitForIdle()
        compose.onNodeWithText("Recent listening").assertExists()
        compose.onNodeWithContentDescription("Recently played").assertExists()
        compose.onNodeWithText("Liked").assertExists()
        compose.onNodeWithText("Downloads").assertExists()
        save(name)
    }

    private fun sampleArtwork(): Bitmap {
        val s = 320
        val b = Bitmap.createBitmap(s, s, Bitmap.Config.ARGB_8888)
        val c = Canvas(b)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.shader = LinearGradient(0f, 0f, s.toFloat(), s.toFloat(), 0xFF00CFFF.toInt(), 0xFF0045D8.toInt(), Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, s.toFloat(), s.toFloat(), p)
        p.shader = null
        p.color = 0xFF080C14.toInt()
        c.drawCircle(s * 0.5f, s * 0.28f, s * 0.14f, p)
        c.drawRect(s * 0.22f, s * 0.45f, s * 0.78f, s * 0.55f, p)
        c.drawCircle(s * 0.5f, s * 0.72f, s * 0.14f, p)
        return b
    }

    private fun save(name: String) {
        val view = compose.activity.window.decorView
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        val file = File("build/screenshots/v2/$name.png").apply { parentFile!!.mkdirs() }
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
