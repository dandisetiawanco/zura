package com.ngoprek.zura.ui

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.graphics.drawable.BitmapDrawable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import androidx.test.core.app.ApplicationProvider
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.asImage
import coil3.test.FakeImageLoaderEngine
import com.ngoprek.zura.data.history.History
import com.ngoprek.zura.data.library.LibraryStore
import com.ngoprek.zura.data.lyrics.LyricLine
import com.ngoprek.zura.data.lyrics.Lyrics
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
import com.ngoprek.zura.ui.library.LibraryNav
import com.ngoprek.zura.ui.library.LibraryScreen
import com.ngoprek.zura.ui.player.MiniPlayer
import com.ngoprek.zura.ui.player.PlayerActions
import com.ngoprek.zura.ui.player.PlayerLayout
import com.ngoprek.zura.ui.player.PlayerUiState
import com.ngoprek.zura.ui.search.SearchScreen
import com.ngoprek.zura.ui.settings.SettingsScreen
import com.ngoprek.zura.ui.theme.AppIcons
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
 * Renders all 8 ZURA Signature V3 screens (software Robolectric Compose rendering):
 * Home Light, Home Dark, Now Playing, Optical Queue, Liquid Lyrics, Settings, Search, Library.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi", application = Application::class)
class ZuraSignatureV3ScreenshotTest {
    @get:Rule val compose = createAndroidComposeRule<androidx.activity.ComponentActivity>()

    private val sampleSongs = listOf(
        Song("s1", "Biarkan Berlalu", "Hello", "https://covers.invalid/1.jpg", "4:44"),
        Song("s2", "Negoro Angin", "Denny Caknan", "https://covers.invalid/2.jpg", "4:12"),
        Song("s3", "Separuh Aku", "NOAH", "https://covers.invalid/3.jpg", "4:28"),
        Song("s4", "Koyo Jogja Istimewa", "Ndarboy Genk", "https://covers.invalid/4.jpg", "4:05"),
        Song("s5", "Sesi Potret", "enau & Ari Lesmana", "https://covers.invalid/5.jpg", "3:56"),
        Song("s6", "Jangan Paksa Rindu", "Ifan Seventeen", "https://covers.invalid/6.jpg", "4:18"),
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

    private val songActions = SongActions(
        currentVideoId = "s1",
        isPlaying = true,
        playSong = { _, _ -> },
        playAll = { _, _, _, _ -> },
        playNext = {},
        addToQueue = {},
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

    private fun playerState() = PlayerUiState(
        song = sampleSongs.first(),
        isPlaying = true,
        isSounding = true,
        isBuffering = false,
        hasNext = true,
        shuffle = false,
        repeatMode = Player.REPEAT_MODE_ONE,
        durationMs = 284_000,
        lyrics = sampleLyrics,
        queue = sampleSongs,
        currentIndex = 0,
        upNext = listOf(1, 2, 3, 4, 5),
        sound = SoundSettings(),
        theme = ThemeSettings(mode = ThemeMode.DARK, playerBackground = PlayerBackground.OPTICAL),
        ui = InterfaceSettings(playerStyle = PlayerStyle.CLASSIC, reduceAnimation = true),
    )

    @Test fun v3HomeLightWithMiniPlayerAndDock() = renderHomeWithChrome(ThemeMode.LIGHT, "v3-home-light")

    @Test fun v3HomeDarkWithMiniPlayerAndDock() = renderHomeWithChrome(ThemeMode.DARK, "v3-home-dark")

    private fun renderHomeWithChrome(mode: ThemeMode, name: String) {
        sampleSongs.asReversed().forEach { History.record(it, 60_000L) }
        compose.setContent {
            OpenTuneTheme(ThemeSettings(mode = mode)) {
                Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
                    Box(Modifier.fillMaxSize()) {
                        HomeScreen(
                            contentPadding = PaddingValues(bottom = 160.dp),
                            actions = songActions,
                            onItemClick = {},
                            onOpenSettings = {},
                            onRecognize = {},
                            onOpenLiked = {},
                            onOpenDownloads = {},
                            onOpenRadio = {},
                        )
                        val tabs = listOf(
                            ChromeTab("Home", ImageVector.vectorResource(AppIcons.Home), ImageVector.vectorResource(AppIcons.Home)),
                            ChromeTab("Radio", ImageVector.vectorResource(AppIcons.Radio), ImageVector.vectorResource(AppIcons.Radio)),
                            ChromeTab("Podcasts", ImageVector.vectorResource(AppIcons.Podcasts), ImageVector.vectorResource(AppIcons.Podcasts)),
                            ChromeTab("Library", ImageVector.vectorResource(AppIcons.LibraryMusic), ImageVector.vectorResource(AppIcons.LibraryMusic)),
                        )
                        BottomChrome(
                            inline = false,
                            tabs = tabs,
                            selected = 0,
                            onSelect = {},
                            onExpand = {},
                            searchSelected = false,
                            onSearch = {},
                            mini = { isInline, mod ->
                                MiniPlayer(
                                    song = sampleSongs.first(),
                                    isPlaying = true,
                                    isBuffering = false,
                                    hasNext = true,
                                    progress = { 0.34f },
                                    onTogglePlay = {},
                                    onNext = {},
                                    onPrevious = {},
                                    onClick = {},
                                    inline = isInline,
                                    modifier = mod,
                                )
                            },
                            modifier = Modifier.align(Alignment.BottomCenter),
                            reduceMotion = true,
                        )
                    }
                }
            }
        }
        compose.mainClock.advanceTimeBy(1_200)
        compose.waitForIdle()
        compose.onNodeWithText("Your Rotation").assertExists()
        save(name)
    }

    @Test fun v3NowPlaying() {
        val state = playerState()
        compose.setContent {
            OpenTuneTheme(state.theme) {
                PlayerLayout(state, { 95_000L }, { 210_000L }, PlayerActions({}, {}, {}, {}, {}, {}, {}, {}, {}))
            }
        }
        compose.mainClock.advanceTimeBy(1_200)
        compose.waitForIdle()
        compose.onNodeWithText("Now Playing").assertExists()
        assertTrue(compose.onAllNodesWithContentDescription("Comments").fetchSemanticsNodes().isEmpty())
        save("v3-now-playing")
    }

    @Test fun v3OpticalQueue() {
        val state = playerState()
        compose.setContent {
            OpenTuneTheme(state.theme) {
                PlayerLayout(state, { 95_000L }, { 210_000L }, PlayerActions({}, {}, {}, {}, {}, {}, {}, {}, {}))
            }
        }
        compose.mainClock.advanceTimeBy(800)
        compose.onNodeWithContentDescription("Queue").performClick()
        compose.mainClock.advanceTimeBy(1_200)
        compose.waitForIdle()
        compose.onNodeWithText("Up next").assertExists()
        assertTrue(compose.onAllNodesWithText("Negoro Angin").fetchSemanticsNodes().isNotEmpty())
        compose.onNodeWithContentDescription("Autoplay").assertExists()
        save("v3-optical-queue")
    }

    @Test fun v3LiquidLyrics() {
        val state = playerState()
        compose.setContent {
            OpenTuneTheme(state.theme) {
                PlayerLayout(state, { 62_000L }, { 210_000L }, PlayerActions({}, {}, {}, {}, {}, {}, {}, {}, {}), initialLyrics = true)
            }
        }
        compose.mainClock.advanceTimeBy(1_200)
        compose.waitForIdle()
        compose.onNodeWithText("Semua lukamu telah menjadi lirihku").assertExists()
        compose.onNodeWithContentDescription("Lyrics options").assertExists()
        assertTrue(compose.onAllNodesWithContentDescription("Comments").fetchSemanticsNodes().isEmpty())
        save("v3-liquid-lyrics")
    }

    @Test fun v3LiquidSettingsDark() {
        compose.setContent {
            OpenTuneTheme(ThemeSettings(mode = ThemeMode.DARK)) {
                Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
                    SettingsScreen(PaddingValues(bottom = 24.dp), onBack = {}, onOpenEqualizer = {}, onOpenReplay = {})
                }
            }
        }
        compose.mainClock.advanceTimeBy(800)
        compose.waitForIdle()
        compose.onNodeWithText("Account & integrations").assertExists()
        compose.onNodeWithText("Appearance").assertDoesNotExist()
        save("v3-settings")
    }

    @Test fun v3OpticalSearch() {
        AppSettings.addRecentSearch("NOAH Separuh Aku")
        AppSettings.addRecentSearch("Denny Caknan")
        compose.setContent {
            OpenTuneTheme(ThemeSettings(mode = ThemeMode.DARK)) {
                Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
                    SearchScreen(
                        contentPadding = PaddingValues(bottom = 24.dp),
                        currentVideoId = "s1",
                        isPlaying = true,
                        onPlay = {},
                        onPlayNext = {},
                        onAddToQueue = {},
                        onBrowse = {},
                        onRecognize = {},
                    )
                }
            }
        }
        compose.mainClock.advanceTimeBy(800)
        compose.waitForIdle()
        save("v3-search")
    }

    @Test fun v3OpticalLibrary() {
        sampleSongs.take(4).forEach { LibraryStore.setLiked(it, true) }
        compose.setContent {
            OpenTuneTheme(ThemeSettings(mode = ThemeMode.DARK)) {
                Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
                    LibraryScreen(
                        contentPadding = PaddingValues(bottom = 24.dp),
                        actions = songActions,
                        nav = LibraryNav({}, {}, {}, {}, {}, {}, {}, {}, {}),
                    )
                }
            }
        }
        compose.mainClock.advanceTimeBy(1_000)
        compose.waitForIdle()
        assertTrue(compose.onAllNodesWithText("Liked Music").fetchSemanticsNodes().isNotEmpty())
        save("v3-library")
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
        val file = File("build/screenshots/v3/$name.png").apply { parentFile!!.mkdirs() }
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
