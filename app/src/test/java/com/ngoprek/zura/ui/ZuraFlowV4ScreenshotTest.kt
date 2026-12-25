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
import com.ngoprek.zura.ui.player.MiniPlayer
import com.ngoprek.zura.ui.player.PlayerActions
import com.ngoprek.zura.ui.player.PlayerLayout
import com.ngoprek.zura.ui.player.PlayerUiState
import com.ngoprek.zura.ui.settings.SettingsScreen
import com.ngoprek.zura.ui.theme.AppIcons
import com.ngoprek.zura.ui.theme.OpenTuneTheme
import com.ngoprek.zura.ui.welcome.ZuraWelcomeOverlay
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
 * Software-rendered Robolectric screenshot suite for ZURA V4 (ZURA Flow):
 * Welcome overlay on live Home, ZURA Flow Home Light/Dark (no Radio), Adaptive Crimson & Emerald
 * Now Playing, borderless Liquid Lyrics Flow with slim bottom mini player, Adaptive Optical Queue,
 * Translucent Light Settings, and independent Ngoprek Digital About ZURA.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi", application = Application::class)
class ZuraFlowV4ScreenshotTest {
    @get:Rule val compose = createAndroidComposeRule<androidx.activity.ComponentActivity>()

    private val crimsonSong = Song("s_red", "Negoro Angin", "Denny Caknan", "https://covers.invalid/crimson.jpg", "4:12")
    private val emeraldSong = Song("s_green", "Sesi Potret", "enau & Ari Lesmana", "https://covers.invalid/emerald.jpg", "3:56")
    private val blueSong = Song("s_blue", "Biarkan Berlalu", "Hello", "https://covers.invalid/blue.jpg", "4:44")
    private val sampleSongs = listOf(
        crimsonSong,
        emeraldSong,
        blueSong,
        Song("s4", "Koyo Jogja Istimewa", "Ndarboy Genk", "https://covers.invalid/blue.jpg", "4:05"),
        Song("s5", "Separuh Aku", "NOAH", "https://covers.invalid/emerald.jpg", "4:28"),
        Song("s6", "Jangan Paksa Rindu", "Ifan Seventeen", "https://covers.invalid/crimson.jpg", "4:18"),
    )

    private val sampleLyrics = LyricsState.Found(
        Lyrics.Synced(
            listOf(
                LyricLine(0, 12_000, "Tak tempuh sewelas sewu kilometer", emptyList(), false),
                LyricLine(12_000, 26_000, "Nyusul awakmu sing nate", emptyList(), false),
                LyricLine(26_000, 42_000, "Janji mulih ning aku", emptyList(), false),
                LyricLine(42_000, 58_000, "Sakwise ngrampungke urusanmu", emptyList(), false),
                LyricLine(58_000, 74_000, "Tak tekad-tekadke", emptyList(), false),
                LyricLine(74_000, 92_000, "Masiya ora tau ngalami adhem mines siji", emptyList(), false),
            ),
            source = "LRCLIB",
        ),
    )

    private val songActions = SongActions(
        currentVideoId = "s_red",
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

        val crimsonBmp = sampleArtwork(0xFFD61F3C.toInt(), 0xFF6B091B.toInt(), 0xFFF5C451.toInt())
        val emeraldBmp = sampleArtwork(0xFF10B981.toInt(), 0xFF064E3B.toInt(), 0xFFA7F3D0.toInt())
        val blueBmp = sampleArtwork(0xFF00CFFF.toInt(), 0xFF0045D8.toInt(), 0xFF080C14.toInt())

        SingletonImageLoader.setUnsafe(
            ImageLoader.Builder(context)
                .components {
                    add(
                        FakeImageLoaderEngine.Builder()
                            .intercept({ it is String && it.contains("crimson") }, BitmapDrawable(context.resources, crimsonBmp).asImage())
                            .intercept({ it is String && it.contains("emerald") }, BitmapDrawable(context.resources, emeraldBmp).asImage())
                            .default(BitmapDrawable(context.resources, blueBmp).asImage())
                            .build(),
                    )
                }
                .coroutineContext(Dispatchers.Unconfined)
                .build(),
        )
    }

    @After fun tearDown() {
        History.clear()
    }

    private fun playerState(song: Song = crimsonSong) = PlayerUiState(
        song = song,
        isPlaying = true,
        isSounding = true,
        isBuffering = false,
        hasNext = true,
        shuffle = false,
        repeatMode = Player.REPEAT_MODE_ALL,
        durationMs = 252_000,
        lyrics = sampleLyrics,
        queue = sampleSongs,
        currentIndex = sampleSongs.indexOfFirst { it.videoId == song.videoId }.coerceAtLeast(0),
        upNext = listOf(1, 2, 3, 4, 5),
        sound = SoundSettings(),
        theme = ThemeSettings(mode = ThemeMode.DARK, playerBackground = PlayerBackground.OPTICAL),
        ui = InterfaceSettings(playerStyle = PlayerStyle.CLASSIC, reduceAnimation = true),
    )

    @Test fun v4WelcomeOverlayOverHome() {
        sampleSongs.asReversed().forEach { History.record(it, 60_000L) }
        compose.setContent {
            OpenTuneTheme(ThemeSettings(mode = ThemeMode.LIGHT)) {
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
                            onOpenRadio = null,
                        )
                        ZuraWelcomeOverlay(onDismiss = {}, reduceMotion = true)
                    }
                }
            }
        }
        compose.mainClock.advanceTimeBy(800)
        compose.waitForIdle()
        compose.onNodeWithText("Welcome to ZURA").assertExists()
        compose.onNodeWithText("Explore ZURA").assertExists()
        save("v4-welcome-overlay")
    }

    @Test fun v4HomeLightFlow() = renderHomeWithChrome(ThemeMode.LIGHT, "v4-home-light")

    @Test fun v4HomeDarkFlow() = renderHomeWithChrome(ThemeMode.DARK, "v4-home-dark")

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
                            onOpenRadio = null,
                        )
                        // V4 primary navigation: Home | Podcasts | Library (no Radio).
                        val tabs = listOf(
                            ChromeTab("Home", ImageVector.vectorResource(AppIcons.Home), ImageVector.vectorResource(AppIcons.Home)),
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
                                    song = crimsonSong,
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
        compose.onNodeWithText("Radio").assertDoesNotExist()
        save(name)
    }

    @Test fun v4NowPlayingAdaptiveCrimson() {
        val state = playerState(crimsonSong)
        compose.setContent {
            OpenTuneTheme(state.theme) {
                PlayerLayout(state, { 64_000L }, { 252_000L }, PlayerActions({}, {}, {}, {}, {}, {}, {}, {}, {}))
            }
        }
        compose.mainClock.advanceTimeBy(1_200)
        compose.waitForIdle()
        compose.onNodeWithText("Now Playing").assertExists()
        save("v4-now-playing-crimson")
    }

    @Test fun v4NowPlayingAdaptiveEmerald() {
        val state = playerState(emeraldSong)
        compose.setContent {
            OpenTuneTheme(state.theme) {
                PlayerLayout(state, { 54_000L }, { 236_000L }, PlayerActions({}, {}, {}, {}, {}, {}, {}, {}, {}))
            }
        }
        compose.mainClock.advanceTimeBy(1_200)
        compose.waitForIdle()
        compose.onNodeWithText("Now Playing").assertExists()
        save("v4-now-playing-emerald")
    }

    @Test fun v4LiquidLyricsFlow() {
        val state = playerState(crimsonSong)
        compose.setContent {
            OpenTuneTheme(state.theme) {
                PlayerLayout(state, { 18_000L }, { 252_000L }, PlayerActions({}, {}, {}, {}, {}, {}, {}, {}, {}), initialLyrics = true)
            }
        }
        compose.mainClock.advanceTimeBy(1_200)
        compose.waitForIdle()
        compose.onNodeWithText("Nyusul awakmu sing nate").assertExists()
        compose.onNodeWithContentDescription("Lyrics options").assertExists()
        compose.onNodeWithContentDescription("Next track").assertExists()
        assertTrue(compose.onAllNodesWithContentDescription("Comments").fetchSemanticsNodes().isEmpty())
        save("v4-liquid-lyrics-flow")
    }

    @Test fun v4AdaptiveOpticalQueue() {
        val state = playerState(crimsonSong)
        compose.setContent {
            OpenTuneTheme(state.theme) {
                PlayerLayout(state, { 64_000L }, { 252_000L }, PlayerActions({}, {}, {}, {}, {}, {}, {}, {}, {}))
            }
        }
        compose.mainClock.advanceTimeBy(800)
        compose.onNodeWithContentDescription("Queue").performClick()
        compose.mainClock.advanceTimeBy(1_200)
        compose.waitForIdle()
        compose.onNodeWithText("Up next").assertExists()
        compose.onNodeWithContentDescription("Autoplay").assertExists()
        save("v4-optical-queue")
    }

    @Test fun v4SettingsLightTranslucent() {
        compose.setContent {
            OpenTuneTheme(ThemeSettings(mode = ThemeMode.LIGHT)) {
                Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
                    SettingsScreen(PaddingValues(bottom = 24.dp), onBack = {}, onOpenEqualizer = {}, onOpenReplay = {})
                }
            }
        }
        compose.mainClock.advanceTimeBy(800)
        compose.waitForIdle()
        compose.onNodeWithText("Account & integrations").assertExists()
        compose.onNodeWithText("Appearance").assertDoesNotExist()
        save("v4-settings-light")
    }

    @Test fun v4AboutZuraCleanBranding() {
        compose.setContent {
            OpenTuneTheme(ThemeSettings(mode = ThemeMode.LIGHT)) {
                Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
                    SettingsScreen(
                        contentPadding = PaddingValues(bottom = 24.dp),
                        onBack = {},
                        onOpenEqualizer = {},
                        onOpenReplay = {},
                        startPage = "about",
                    )
                }
            }
        }
        compose.mainClock.advanceTimeBy(800)
        compose.waitForIdle()
        compose.onNodeWithText("By Ngoprek Digital").assertExists()
        compose.onNodeWithText("Official repository").assertExists()
        compose.onNodeWithText("Open source & legal").assertExists()
        compose.onNodeWithText("Technical information").assertExists()
        compose.onNodeWithText("justshivv").assertDoesNotExist()
        compose.onNodeWithText("Count this phone in usage numbers").assertDoesNotExist()
        save("v4-about-zura")
    }

    private fun sampleArtwork(top: Int, bottom: Int, accent: Int): Bitmap {
        val s = 320
        val b = Bitmap.createBitmap(s, s, Bitmap.Config.ARGB_8888)
        val c = Canvas(b)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.shader = LinearGradient(0f, 0f, s.toFloat(), s.toFloat(), top, bottom, Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, s.toFloat(), s.toFloat(), p)
        p.shader = null
        p.color = accent
        c.drawCircle(s * 0.5f, s * 0.34f, s * 0.16f, p)
        c.drawRect(s * 0.24f, s * 0.54f, s * 0.76f, s * 0.64f, p)
        return b
    }

    private fun save(name: String) {
        val view = compose.activity.window.decorView
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        val file = File("build/screenshots/v4/$name.png").apply { parentFile!!.mkdirs() }
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
