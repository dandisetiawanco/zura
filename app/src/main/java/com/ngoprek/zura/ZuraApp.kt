package com.ngoprek.zura

import android.app.Application
import androidx.work.Configuration
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.disk.DiskCache
import coil3.memory.MemoryCache
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.request.crossfade
import com.ngoprek.zura.data.Http
import com.ngoprek.zura.data.MusicRepository
import com.ngoprek.zura.data.subsonic.Subsonic
import com.ngoprek.zura.ui.ScreenCache
import okio.Path.Companion.toOkioPath

class ZuraApp : Application(), SingletonImageLoader.Factory, Configuration.Provider {
    /**
     * Remaps WorkManager worker classes persisted under the legacy `com.opentune.*`
     * package before upgrading to `com.ngoprek.zura.*` so background jobs stay intact.
     */
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(object : WorkerFactory() {
                override fun createWorker(
                    appContext: android.content.Context,
                    workerClassName: String,
                    workerParameters: WorkerParameters,
                ): ListenableWorker? {
                    if (!workerClassName.startsWith("com.opentune.")) return null
                    val migrated = "com.ngoprek.zura." + workerClassName.removePrefix("com.opentune.")
                    return runCatching {
                        Class.forName(migrated)
                            .asSubclass(ListenableWorker::class.java)
                            .getDeclaredConstructor(android.content.Context::class.java, WorkerParameters::class.java)
                            .newInstance(appContext, workerParameters)
                    }.getOrNull()
                }
            })
            .build()
    /**
     * Artwork on the app's shared HTTP client (warm connections to Google's
     * image hosts), a fifth of memory for decoded images and 100 MB on disk,
     * with a short cross-fade as each one lands.
     */
    override fun newImageLoader(context: PlatformContext): ImageLoader =
        ImageLoader.Builder(context)
            .components {
                // The same picture asked for several times at once is downloaded once.
                add(com.ngoprek.zura.ui.components.OneFetchPerImage())
                add(OkHttpNetworkFetcherFactory(callFactory = { Http.client }))
                add(coil3.svg.SvgDecoder.Factory())
                add(coil3.map.Mapper<String, String> { data, _ -> com.ngoprek.zura.data.library.LibraryArtwork.local(data) })
                // A cover on your own server is stored without credentials; sign it here.
                add(coil3.map.Mapper<String, String> { data, _ -> if (Subsonic.isCoverRef(data)) Subsonic.resolveCover(data) else null })
            }
            .memoryCache { MemoryCache.Builder().maxSizePercent(context, 0.2).build() }
            .diskCache {
                DiskCache.Builder()
                    .directory(context.cacheDir.resolve("image_cache").toOkioPath())
                    .maxSizeBytes(100L * 1024 * 1024)
                    .build()
            }
            .crossfade(200)
            .build()

    override fun onCreate() {
        super.onCreate()
        // First, so a crash anywhere after this is kept for Export diagnostics.
        com.ngoprek.zura.data.CrashLog.install(this)
        // The listener's country for YouTube's suggestions, also when the app starts from
        // Android Auto or the widget and the activity (which sets it again) never opens.
        com.ngoprek.zura.data.innertube.Innertube.regionOverride = com.ngoprek.zura.data.UserCountry.quick(this)
        // The home-screen widget follows the shared player service.
        com.ngoprek.zura.data.AppHooks.onPlayerChanged = { context, player ->
            com.ngoprek.zura.widget.NowPlayingWidget.refresh(context, player)
            com.ngoprek.zura.lyrics.LyricsOutside.onPlayer(player)
        }
        // The notification's covers through the app's image cache, shared with the player's.
        com.ngoprek.zura.playback.PlaybackHooks.sessionArtwork = { SessionArtwork(it) }
        com.ngoprek.zura.data.AppHooks.onPlayerStopped = { context ->
            com.ngoprek.zura.widget.NowPlayingWidget.stopped(context)
            com.ngoprek.zura.lyrics.LyricsOutside.onPlayer(null)
        }
        java.util.Locale.setDefault(com.ngoprek.zura.ui.theme.AppLanguages.wrap(this).resources.configuration.locales[0])
        // The words on every screen, in the chosen language (the phone's own when none is chosen).
        com.ngoprek.zura.i18n.Tr.use(this, com.ngoprek.zura.ui.theme.AppLanguages.selected(this).tag)
        // Telegram as a music source runs on TDLib, which only the phone app carries, and only a
        // build with the library in it (see third_party/tdlib): without it Telegram shows as unavailable.
        if (com.ngoprek.zura.telegram.TdlibPresence.packaged(this)) {
            com.ngoprek.zura.data.telegram.Telegram.clientFactory = { com.ngoprek.zura.telegram.TdlTelegramClient() }
        }
        com.ngoprek.zura.data.Core.init(this)
        // Tips at first use: which were seen, and none while the welcome is up.
        com.ngoprek.zura.data.tips.Tips.init(this)
        com.ngoprek.zura.data.tips.Tips.welcoming = {
            com.ngoprek.zura.data.settings.AppSettings.ui.value.welcome == com.ngoprek.zura.data.settings.WelcomeState.DUE
        }
        // Settings › Equalizer › Each output its own: follows the output from now on.
        com.ngoprek.zura.playback.OutputEqualizer.start(this)
        // A launcher icon that's no longer offered (Kitty, Chef, Ember) becomes Classic.
        com.ngoprek.zura.ui.settings.retireAppIcons(this)
        // The icon's long-press shortcuts, published again only for a new version or language.
        com.ngoprek.zura.ui.LauncherShortcuts.update(this)
        // The "What's this song?" widget's tap: the card over other apps, or the app, as allowed now.
        com.ngoprek.zura.widget.RecognizeWidget.refresh(this)
        // Lyrics on widgets and floating over other apps; each does nothing until turned on.
        com.ngoprek.zura.lyrics.FloatingLyrics.install(this)
        com.ngoprek.zura.lyrics.LyricsOutside.install(this, com.ngoprek.zura.widget.WidgetLyrics, com.ngoprek.zura.lyrics.FloatingLyrics)
        // Spotify's personal song radio, when Spotify is connected; the cookie stays with the WebView.
        com.ngoprek.zura.data.spotify.SpotifyWebPlayer.account = {
            if (com.ngoprek.zura.ui.spotify.SpotifyConnection.connected.value) com.ngoprek.zura.ui.spotify.SpotifyConnection.cookie() else null
        }
        // Last session's Home, shown at once and refreshed in the background.
        // Kept under the country and language it was made for: opened somewhere else, Home is fetched afresh.
        MusicRepository.init(this)?.let { saved ->
            ScreenCache.put(com.ngoprek.zura.ui.home.homeCacheKey(locale = MusicRepository.savedHomeLocale ?: MusicRepository.homeLocale()), saved, at = MusicRepository.homeSavedAt)
        }
        // After history, library, downloads and account: they tell an existing user from a new one.
        com.ngoprek.zura.data.Welcome.settle(this)
    }

    override fun onConfigurationChanged(newConfig: android.content.res.Configuration) {
        super.onConfigurationChanged(newConfig)
        // The phone's language changed: follow it, when the app is set to.
        com.ngoprek.zura.i18n.Tr.use(this, com.ngoprek.zura.ui.theme.AppLanguages.selected(this).tag)
        com.ngoprek.zura.ui.LauncherShortcuts.update(this)
    }
}
