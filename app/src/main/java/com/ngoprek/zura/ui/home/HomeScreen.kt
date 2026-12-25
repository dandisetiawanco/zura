package com.ngoprek.zura.ui.home

import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.ngoprek.zura.ui.components.glass
import com.ngoprek.zura.ui.theme.AppShapes

import kotlinx.coroutines.launch
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.ui.graphics.luminance
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.layout.Spacer
import com.ngoprek.zura.ui.theme.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import com.ngoprek.zura.ui.theme.Text
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.ngoprek.zura.data.account.AccountStore
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ngoprek.zura.data.MusicRepository
import com.ngoprek.zura.data.ContentFilter
import com.ngoprek.zura.data.history.History
import com.ngoprek.zura.data.model.HomeShelf
import com.ngoprek.zura.data.model.ROW_ART_PX
import com.ngoprek.zura.data.model.ShelfItem
import com.ngoprek.zura.data.model.Song
import com.ngoprek.zura.data.model.UiState
import com.ngoprek.zura.data.model.artworkAt
import com.ngoprek.zura.data.settings.AppSettings
import com.ngoprek.zura.ui.browse.SongActions
import com.ngoprek.zura.ui.components.SongRowPlaceholder
import com.ngoprek.zura.ui.components.Artwork
import com.ngoprek.zura.ui.components.ErrorState
import com.ngoprek.zura.ui.components.GlassIconButton
import com.ngoprek.zura.ui.components.ItemCard
import com.ngoprek.zura.ui.components.SectionHeader
import com.ngoprek.zura.ui.components.Shelf
import com.ngoprek.zura.ui.components.ShelfPlaceholder
import com.ngoprek.zura.ui.components.SongListItem
import com.ngoprek.zura.ui.rememberLoader
import com.ngoprek.zura.ui.opens
import com.ngoprek.zura.ui.toSong
import com.ngoprek.zura.ui.type
import com.ngoprek.zura.ui.cardMenu
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import com.ngoprek.zura.ui.theme.AppIcons

/**
 * Home's [com.ngoprek.zura.ui.ScreenCache] key: one per recommendation engine, and per country
 * and language ([MusicRepository.homeLocale]), so another country's Home is never shown as this one's.
 */
internal fun homeCacheKey(
    recommender: com.ngoprek.zura.data.settings.Recommender = AppSettings.playback.value.recommender,
    locale: String = MusicRepository.homeLocale(),
): String = "home:${recommender.name}:$locale"

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    contentPadding: PaddingValues,
    actions: SongActions,
    onItemClick: (ShelfItem) -> Unit,
    onOpenSettings: () -> Unit,
    /** Opens the page that names a song from what the microphone hears. */
    onRecognize: (() -> Unit)? = null,
    /** The full player is open over the page, so nothing on it needs to move. */
    covered: Boolean = false,
    /** Opens every Speed dial pick on a page of its own. */
    onOpenSpeedDial: () -> Unit = {},
    onOpenLiked: (() -> Unit)? = null,
    onOpenDownloads: (() -> Unit)? = null,
    onOpenRadio: (() -> Unit)? = null,
    onOpenSearch: (() -> Unit)? = null,
) {
    val platform = "android"
    val isZura = androidx.compose.ui.platform.LocalContext.current.packageName == "com.ngoprek.zura"
    val runtime by com.ngoprek.zura.data.config.RemoteConfig.state.collectAsState()
    val closedBanners by com.ngoprek.zura.data.config.HomeDismissals.banners.collectAsState()
    val festival = rememberFestivalPrompt()
    val closedPlaylists by com.ngoprek.zura.data.config.HomeDismissals.playlists.collectAsState()
    val playback by AppSettings.playback.collectAsState()
    val loader = rememberLoader(homeCacheKey(playback.recommender)) { MusicRepository.home() }
    val state by loader.state.collectAsState()
    val refreshing by loader.refreshing.collectAsState()
    // New picks shown as soon as they're made, while the rest of the page reloads. They stay
    // until the next refresh: YouTube Music's own Quick picks, the same every time, showed
    // first and were swapped for these a few seconds later.
    val pickScope = androidx.compose.runtime.rememberCoroutineScope()
    val fresh = remember(pickScope) { FreshPicks(pickScope) }
    val freshPicks = fresh.shelf
    val picksPending = fresh.pending
    // Pulling Home down also shuffles the rows below its top (see HomeLayout).
    var shuffleTurn by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableIntStateOf(0) }
    // [reorder] for a refresh asked for (a pull, Home tapped again); the quiet one after a
    // listen keeps the rows where they are, so they don't move about under the finger.
    val reloadHome: (reorder: Boolean) -> Unit = { reorder ->
        if (reorder) shuffleTurn++
        fresh.refresh(MusicRepository.refreshPicks())
        loader.reload(keepContent = true)
    }
    val refreshHome: () -> Unit = {
        reloadHome(true)
        // A pull also asks the dashboard again, so a banner just published shows at once.
        pickScope.launch { com.ngoprek.zura.data.config.RemoteConfig.refresh(force = true) }
    }
    val moreAll by MusicRepository.homeMore.collectAsState()
    val library by AppSettings.library.collectAsState()
    val hideExplicit = library.hideExplicit
    // What the user hid is taken off every song shelf and out of the mixes.
    val hidden by com.ngoprek.zura.data.library.LibraryStore.hidden.collectAsState()
    val more = remember(moreAll, hideExplicit, hidden) { hidden.shelves(ContentFilter.shelves(moreAll, hideExplicit)) }
    val records by History.records.collectAsState()
    val newestListen = records.firstOrNull()?.playedAt
    var shownListen by remember { mutableStateOf(newestListen) }
    var lastListeningRefresh by remember { mutableStateOf(0L) }
    var lastListeningReload by remember { mutableStateOf(android.os.SystemClock.elapsedRealtime()) }
    LaunchedEffect(newestListen, covered) {
        if (!covered && newestListen != shownListen) {
            val wait = (60_000L - (android.os.SystemClock.elapsedRealtime() - lastListeningRefresh)).coerceAtLeast(0)
            kotlinx.coroutines.delay(wait)
            shownListen = newestListen
            val now = android.os.SystemClock.elapsedRealtime()
            lastListeningRefresh = now
            // While saving data, a listen refreshes the picks only. The whole page, the costly
            // part, waits out its freshness (see ScreenCache); a pull still fetches it at once.
            if (com.ngoprek.zura.data.DataPolicy.saving() && now - lastListeningReload < com.ngoprek.zura.ui.ScreenCache.SAVING_FRESH_MS) {
                fresh.refresh(MusicRepository.refreshPicks())
            } else {
                lastListeningReload = now
                reloadHome(false)
            }
        }
    }
    val recents = rememberHomeDerived("recents", records, hideExplicit, initial = emptyList()) { ContentFilter.songs(History.recents(records, 100), hideExplicit) }
    // Not saved with the page: a page opened from inside it (an artist, from a
    // song's menu) is left with one back press, not one that brings the list up again.
    var historyOpen by remember { mutableStateOf(false) }
    // Kept, not worked out again on every recomposition (a listen, the clock, a scroll's covers):
    // a new list each time also made the arrangement below run again each time.
    val first = remember(state, hidden, hideExplicit) {
        (state as? UiState.Success<List<HomeShelf>>)?.data?.let { hidden.shelves(ContentFilter.shelves(it, hideExplicit)) }.orEmpty()
    }
    // Podcasts turned off in Settings: YouTube Music's podcast rows are left off Home too (issue 65).
    val ui by AppSettings.ui.collectAsState()
    val podcastsOn = ui.podcasts
    val feed = remember(first, more, podcastsOn) {
        val all = arrangeHomeShelves(withoutPodcasts(first + more, !podcastsOn))
        all.copy(quickPicks = arrangeHomeShelves(withoutPodcasts(first, !podcastsOn)).quickPicks ?: all.quickPicks)
    }
    // YouTube Music's own Speed dial when it sends one (signed in), else the songs
    // played most on this phone, with what's hidden or filtered left out.
    val collectionPlays by com.ngoprek.zura.data.history.ListenedCollections.plays.collectAsState()
    val localDial = rememberHomeDerived("speedDial", records, collectionPlays, hidden, hideExplicit, initial = emptyList()) {
        val picks = com.ngoprek.zura.data.history.SpeedDial.fromHistory(records, collections = collectionPlays)
        hidden.shelves(ContentFilter.shelves(listOf(HomeShelf(com.ngoprek.zura.data.history.SpeedDial.TITLE, picks)), hideExplicit))
            .firstOrNull()?.items.orEmpty()
    }
    val speedDial = com.ngoprek.zura.data.history.SpeedDial.personalized(localDial, feed.speedDial?.items.orEmpty())
    androidx.compose.runtime.SideEffect { SpeedDialItems.items = speedDial }
    // With little history, mixes from the followed artists fill in (see HomeSeed);
    // what the user hid stays out of both.
    val seedsAll by MusicRepository.seeds.collectAsState()
    val seeds = remember(seedsAll, hidden) {
        seedsAll.filterNot { hidden.hidesArtist(it.name, it.browseId) }
            .map { it.copy(top = hidden.songs(it.top), radio = hidden.songs(it.radio)) }
    }
    val mixes = rememberHomeDerived("mixes", records, seeds, hidden, initial = emptyList()) {
        com.ngoprek.zura.data.reco.HomeSeed.mixes(com.ngoprek.zura.data.history.DailyMixes.build(records, hidden = hidden), seeds, records.size)
    }
    // One mix for each genre played most, from the artists' genres as they're learnt; the most
    // played artists are looked up first, a few at a time, and kept.
    val artistGenres by com.ngoprek.zura.data.metadata.ArtistGenres.genres.collectAsState()
    // Kept as made for twelve hours (see MixSnapshots): playing a song or coming back to Home
    // shows the same mixes in the same order. Made again once they're older, or when a genre
    // turns up that has no mix yet.
    val savedGenreMixes by com.ngoprek.zura.data.history.MixSnapshots.mixes(com.ngoprek.zura.data.history.MixSnapshots.GENRES).collectAsState()
    LaunchedEffect(records.size / 10, artistGenres.size) {
        val built = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            com.ngoprek.zura.data.history.GenreMixes.build(records, { artistGenres[com.ngoprek.zura.data.metadata.ArtistGenres.key(it)] }, hidden = hidden)
        }
        val key = com.ngoprek.zura.data.history.MixSnapshots.GENRES
        if (built.isNotEmpty() && com.ngoprek.zura.data.history.MixSnapshots.due(key, built.map { it.id })) {
            com.ngoprek.zura.data.history.MixSnapshots.save(key, built)
        }
    }
    // A song or artist hidden since stays out straight away.
    val genreMixes = remember(savedGenreMixes, hidden) {
        savedGenreMixes.mapNotNull { m -> hidden.songs(m.songs).takeIf { it.size >= 6 }?.let { m.copy(songs = it) } }
    }
    // The artists picked at the welcome count too, so a new install has genres from the start.
    val followed by com.ngoprek.zura.data.releases.NewReleases.followed.collectAsState()
    LaunchedEffect(records.size / 25, hidden, followed.size) {
        // Over the whole history, so off the main thread, as the derived rows are.
        val ask = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            val top = hidden.records(records).groupBy { com.ngoprek.zura.data.history.Wrapped.mainArtist(it.artist) }
                .filterKeys { it.isNotBlank() }.toList().sortedByDescending { it.second.size }.take(GENRE_ARTISTS).map { it.first }
            val picked = followed.sortedByDescending { it.followedAt }.map { it.name }.filterNot { hidden.hidesArtist(it) }
            (top + picked).distinct()
        }
        if (ask.isNotEmpty()) com.ngoprek.zura.data.metadata.ArtistGenres.learn(ask)
    }
    // The daylist, turning over with the part of the day: checked every few minutes, rebuilt
    // only when the part changes.
    var daylistPart by remember { mutableStateOf(com.ngoprek.zura.data.history.Daylist.partAt(System.currentTimeMillis())) }
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(5 * 60_000L)
            daylistPart = com.ngoprek.zura.data.history.Daylist.partAt(System.currentTimeMillis())
        }
    }
    val daylist = rememberHomeDerived("daylist", records, artistGenres, hidden, daylistPart, initial = null) {
        com.ngoprek.zura.data.history.Daylist.build(records, { artistGenres[com.ngoprek.zura.data.metadata.ArtistGenres.key(it)] }, hidden = hidden)
    }
    // Discover: songs not played yet from the radios of each genre's favourites, made once a day.
    // While history is short, the welcome's artists' top songs stand in as each genre's favourites.
    val discoverMixes by com.ngoprek.zura.data.reco.GenreDiscover.mixes.collectAsState()
    val discoverSeeds = rememberHomeDerived("discoverSeeds", records, artistGenres, hidden, seeds, initial = LinkedHashMap()) {
        val genreOf = { a: String -> artistGenres[com.ngoprek.zura.data.metadata.ArtistGenres.key(a)] }
        val fromHistory = com.ngoprek.zura.data.history.GenreMixes.favourites(records, genreOf, hidden)
        if (com.ngoprek.zura.data.reco.HomeSeed.isShort(records.size)) {
            seeds.forEach { a ->
                val g = genreOf(a.name) ?: return@forEach
                fromHistory[g] = (fromHistory[g].orEmpty() + a.top).distinctBy { it.videoId }
            }
        }
        fromHistory
    }
    LaunchedEffect(discoverSeeds.keys.toList()) {
        if (discoverSeeds.isEmpty()) return@LaunchedEffect
        val liked = com.ngoprek.zura.data.library.LibraryStore.liked.value
        val (played, known) = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            (records.mapTo(HashSet()) { it.videoId } + liked.map { it.videoId }) to
                (records.mapTo(HashSet()) { com.ngoprek.zura.data.history.Wrapped.mainArtist(it.artist) } + followed.map { it.name })
        }
        com.ngoprek.zura.data.reco.GenreDiscover.refresh(
            discoverSeeds, played, hidden,
            { a -> com.ngoprek.zura.data.metadata.ArtistGenres.genreOf(a) }, known,
        ) { com.ngoprek.zura.data.reco.Recommendations.youtube(it.videoId) }
    }
    val discover = remember(discoverMixes, hidden) {
        discoverMixes.mapNotNull { m -> hidden.songs(m.songs).takeIf { it.size >= 6 }?.let { m.copy(songs = it) } }
    }
    val badges = rememberHomeDerived("badges", records, initial = emptyList()) { com.ngoprek.zura.data.history.Streaks.badges(records) }
    // Spotify's own mixes for the listener, when Spotify is connected (see SpotifySync).
    val spotifyConnected by com.ngoprek.zura.ui.spotify.SpotifyConnection.connected.collectAsState()
    val spotifyMixesAll by com.ngoprek.zura.data.spotify.SpotifySync.mixes.collectAsState()
    val spotifyMixes = remember(spotifyMixesAll, hidden, spotifyConnected, ui.spotifyMixes) {
        if (!spotifyConnected || !ui.spotifyMixes) emptyList()
        else spotifyMixesAll.mapNotNull { m ->
            val songs = hidden.songs(m.songs.map { it.toSong() })
            if (songs.size < 6) null else com.ngoprek.zura.data.history.DailyMixes.Mix("spotify:${m.id}", m.name, m.readableDescription, songs)
        }
    }
    val signedIn by AccountStore.signedIn.collectAsState()
    val account by AccountStore.account.collectAsState()
    val savedAccounts by AccountStore.accounts.collectAsState()
    val listeningAs by AccountStore.listeningAs.collectAsState()
    // Each profile an account listens as (Settings › Listen as) has its own recommendations too.
    val homeAccount = Triple(signedIn, savedAccounts.firstOrNull { it.active }?.id, listeningAs)
    // Switching between two signed-in accounts must refresh recommendations too.
    var seenAccount by remember { mutableStateOf(homeAccount) }
    LaunchedEffect(homeAccount) {
        if (homeAccount != seenAccount) {
            seenAccount = homeAccount
            MusicRepository.refreshHomeRecommendations()
            loader.reload(keepContent = true)
        }
    }

    val page = androidx.lifecycle.compose.LocalLifecycleOwner.current.lifecycle
    val app = LocalActivityLifecycle()
    if (historyOpen) {
        // Going to another page from inside the list closes it at once, rather
        // than leaving it over the new page while Home slides away. The app
        // merely going to the background leaves it open.
        LaunchedEffect(page, app) {
            val resumed = androidx.lifecycle.Lifecycle.State.RESUMED
            combine(page.currentStateFlow, app?.currentStateFlow ?: flowOf(resumed)) { p, a -> a.isAtLeast(resumed) && !p.isAtLeast(resumed) }
                .first { it }
            historyOpen = false
        }
        com.ngoprek.zura.ui.components.FloatingCard(
            onDismiss = { historyOpen = false },
            contentPadding = PaddingValues(0.dp),
            expandable = true,
            fitContent = true,
            fullFraction = 1f,
        ) {
            if (recents.isEmpty()) Text(com.ngoprek.zura.ui.theme.tr("Your recently played songs will appear here"), Modifier.padding(24.dp))
            else Recents(recents, ui.recentsAsGrid, actions) {
                AppSettings.updateUi { it.copy(recentsAsGrid = !it.recentsAsGrid) }
            }
        }
    }

    // One or two of the big cards below move their cover while the page sits still.
    val covers = rememberMovingCovers(LocalLayoutDirection.current == LayoutDirection.Rtl, covered)
    val listState = rememberLazyListState()
    // The recogniser goes in the tab pill, before the account (whose button brings its own menu and update dot).
    val tabPill = com.ngoprek.zura.ui.components.rememberTabPill {
        if (onRecognize != null) {
            IconButton(onClick = onRecognize) {
                Icon(ImageVector.vectorResource(AppIcons.GraphicEq), "Name a song playing nearby")
            }
        }
    }
    LaunchedEffect(listState, covers) {
        snapshotFlow { listState.isScrollInProgress }.collect { covers.pageScrolling = it }
    }
    // Home tapped again: back up to the top, and the page refreshes with its pull mark.
    LaunchedEffect(listState) {
        com.ngoprek.zura.ui.TabEvents.reselected.collect { r ->
            if (r != "home") return@collect
            if (listState.firstVisibleItemIndex > 12) listState.scrollToItem(6)
            listState.animateScrollToItem(0)
            refreshHome()
        }
    }

    // Which rows are on, and the order of the ones below Home's top (see homeOrder).
    val on = runtime.sections.filter { it.enabled }.associateBy { it.id }
    val showsCommunity = "featured-playlists" in on &&
            com.ngoprek.zura.data.config.HomeDismissals.showsPlaylists(runtime.playlists.map { it.id }, closedPlaylists)
    val personal = buildList {
        if ("mixes" in on && mixes.isNotEmpty()) add(com.ngoprek.zura.data.reco.HomeLayout.Personal("mixes", 1.0))
        if ("mixes" in on && genreMixes.isNotEmpty()) add(com.ngoprek.zura.data.reco.HomeLayout.Personal("genres", 0.9))
        if ("mixes" in on && discover.isNotEmpty()) add(com.ngoprek.zura.data.reco.HomeLayout.Personal("discover", 0.8))
        if ("spotify-mixes" in on && spotifyMixes.isNotEmpty()) add(com.ngoprek.zura.data.reco.HomeLayout.Personal("spotify", 0.7))
        if (showsCommunity) add(com.ngoprek.zura.data.reco.HomeLayout.Personal("community", 0.3))
    }
    val shelves = if ("recommendations" in on && state is UiState.Success) (if (ui.liteMode) feed.cards.take(LITE_SHELVES) else feed.cards) else emptyList()
    val order = homeOrder(personal, shelves, shuffleTurn)
    // Shelves without repeats, in the order they're shown: a card already higher up is left off.
    val shownShelves = remember(order, shelves) {
        val ids = order.filter { it.startsWith(SHELF_ID) && shelves.getOrNull(it.removePrefix(SHELF_ID).toIntOrNull() ?: -1) != null }
        val clean = com.ngoprek.zura.data.reco.HomeLayout.withoutRepeats(ids.map { shelves[it.removePrefix(SHELF_ID).toInt()] })
        ids.zip(clean).toMap()
    }
    val zura = com.ngoprek.zura.ui.theme.LocalZuraColors.current
    val homeAmbientBackdrop = rememberLayerBackdrop()
    val backdropActive = com.ngoprek.zura.ui.components.backdropBlurOn()
    com.ngoprek.zura.ui.components.MarkRefreshBox(
        isRefreshing = refreshing,
        onRefresh = refreshHome,
        modifier = Modifier.fillMaxSize(),
    ) {
        // Continuous Crystal White / Deep Sapphire optical canvas recorded once so foreground
        // Home glass modules perform genuine backdrop refraction without per-row blur nesting.
        Box(
            Modifier
                .fillMaxSize()
                .then(if (backdropActive) Modifier.layerBackdrop(homeAmbientBackdrop) else Modifier),
        ) {
            com.ngoprek.zura.ui.components.OpticalEnvironment(
                variant = when {
                    zura.isAmoled -> com.ngoprek.zura.ui.components.OpticalVariant.AMOLED
                    zura.isDark -> com.ngoprek.zura.ui.components.OpticalVariant.DARK_CANVAS
                    else -> com.ngoprek.zura.ui.components.OpticalVariant.LIGHT_CANVAS
                },
                modifier = Modifier.fillMaxSize(),
            )
        }
        androidx.compose.runtime.CompositionLocalProvider(
            com.ngoprek.zura.ui.components.LocalBackdrop provides homeAmbientBackdrop.takeIf { backdropActive },
        ) {
        LazyColumn(state = listState, contentPadding = contentPadding, modifier = Modifier.fillMaxSize().nestedScroll(covers.scrollWatch)) {
            item(key = "top") {
                Column(
                    Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.statusBars)
                        .padding(start = 22.dp, end = 16.dp, top = 10.dp, bottom = 4.dp),
                ) {
                    val darkInk = MaterialTheme.colorScheme.surface.luminance() > 0.45f
                    // Confident minimal ZURA editorial wordmark with integrated optical utility lens (no header card).
                    Row(
                        Modifier.fillMaxWidth().height(46.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        androidx.compose.foundation.Image(
                            androidx.compose.ui.res.painterResource(
                                if (darkInk) com.ngoprek.zura.R.drawable.zura_wordmark_black
                                else com.ngoprek.zura.R.drawable.zura_wordmark_white,
                            ),
                            "ZURA",
                            modifier = Modifier.width(98.dp).height(30.dp),
                        )
                        com.ngoprek.zura.ui.components.TabPillSlot(tabPill, onOpenSettings, buttons = if (onRecognize != null) 1 else 0)
                    }
                }
            }
            if (ui.homeStreaks && badges.isNotEmpty()) item(key = "streaks") { StreakPills(badges) }
            // Upstream festival and NepTune promotional banners are suppressed on ZURA.
            if (!isZura) {
                item(key = "festival") { FestivalCard(festival) }
                val banner = if (festival.showing || !festival.loaded) null
                    else homeBanner(runtime.banners.filter { platform in it.platforms && it.id !in closedBanners }, runtime.discord)
                if (banner != null) item(key = "remote-banner:${banner.id}") { RemoteBannerCard(banner) }
            }
            val distinctRecents = recents.distinctBy { it.videoId }
            val fallbackDiscoverySongs = (freshPicks ?: feed.quickPicks)?.items.orEmpty().mapNotNull { it.toSong() }.take(5)
            val rotationSongs = if (distinctRecents.isNotEmpty()) distinctRecents.take(5) else fallbackDiscoverySongs
            val rotationIsHistory = distinctRecents.isNotEmpty()
            if ("mixes" in on && ui.homeDaylist && daylist != null && distinctRecents.isEmpty()) {
                item(key = "daylist") {
                    DaylistHero(daylist) {
                        com.ngoprek.zura.data.reco.HomeEngagement.record("daylist")
                        actions.playAll(daylist.songs, 0, false, daylist.title)
                    }
                }
            } else if (rotationSongs.isNotEmpty() && !ui.liteMode) {
                item(key = "your-rotation") {
                    ZuraRotationStage(
                        songs = rotationSongs,
                        fromHistory = rotationIsHistory,
                        currentVideoId = actions.currentVideoId,
                        isPlaying = actions.isPlaying,
                        onPlay = { song -> actions.playSong(song, if (rotationIsHistory) "Recents" else "Quick picks") },
                    )
                }
            } else if (rotationSongs.isEmpty() && !refreshing && !picksPending) {
                item(key = "empty-discovery") {
                    ZuraDiscoveryPrompt(onOpenSearch = onOpenSearch)
                }
            }
            // Compact 3-item Personal Music Access rail positioned below Your Rotation (Radio removed in V4).
            item(key = "personal-access") {
                val shortcuts = buildList {
                    if (onOpenLiked != null) add(Triple("Liked", AppIcons.Favorite, onOpenLiked))
                    if (onOpenDownloads != null) add(Triple("Downloads", AppIcons.DownloadDone, onOpenDownloads))
                    add(Triple("Recents", AppIcons.History, { historyOpen = true }))
                }
                if (shortcuts.isNotEmpty()) {
                    HomeQuickAccessRail(shortcuts, Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
                }
            }
            // Curated asymmetric Recent Listening collection: avoids repeating tracks featured up front in Your Rotation.
            if ("quick-picks" in on && distinctRecents.size >= 2 && !ui.liteMode) {
                item(key = "recent-covers", contentType = "recent-covers") {
                    val skipCount = if (distinctRecents.size >= 5) 2 else 1
                    val recentTracks = remember(distinctRecents, skipCount) {
                        distinctRecents.drop(skipCount).take(5)
                    }
                    if (recentTracks.isNotEmpty()) {
                        Column(Modifier.padding(top = 12.dp)) {
                            SectionHeader("Recent listening", rule = false, action = {
                                androidx.compose.material3.TextButton(onClick = { historyOpen = true }) {
                                    Text(
                                        "See all",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                                        color = zura.accentText,
                                    )
                                }
                            })
                            EditorialRecentlyPlayed(recentTracks, actions)
                        }
                    }
                }
            }
            if ("speed-dial" in on && ui.speedDial && speedDial.size >= SPEED_DIAL_MIN) item(key = "speed-dial") {
                SpeedDialSection(speedDial,
                    strapline = feed.speedDial?.subtitle?.takeIf { it.isNotBlank() } ?: account?.name?.substringBefore(' ').orEmpty(),
                    avatarUrl = account?.thumbnailUrl, onItemClick = onItemClick, onOpenAll = onOpenSpeedDial,
                    title = runtime.title("speed-dial", "Speed dial"))
            }
            if ("quick-picks" in on) item(key = "quick-picks") {
                val historyAction: @Composable () -> Unit = {
                    IconButton(onClick = { historyOpen = true }, modifier = Modifier.size(48.dp)) {
                        Icon(ImageVector.vectorResource(AppIcons.History), "Recently played", Modifier.size(22.dp))
                    }
                }
                val title = runtime.title("quick-picks", "Quick picks")
                val picks = freshPicks ?: feed.quickPicks
                // Quick picks sits at Home's top: no Poster hairline above it.
                // A loading row only when there's nothing to show yet: the picks on hand stay up
                // while Home refreshes behind them (on opening, after a listen, on a pull).
                if (picks == null && (refreshing || picksPending)) SongRowPlaceholder()
                else if (picks != null) QuickPicks(picks.copy(title = title, subtitle = ""), onItemClick, if (recents.isEmpty() || ui.liteMode) historyAction else null, rule = false)
                else SectionHeader(title, action = historyAction, rule = false)
            }
            order.forEach { id ->
                when {
                    id == "mixes" -> item(key = "mixes") {
                        val seededOnly = mixes.all { it.id.startsWith("seed:") }
                        MixesShelf(mixes, actions, if (seededOnly) "From the artists you follow, until you've played more" else MIXES_LINE,
                            title = runtime.title("mixes", "Made for you today"), onPlay = { com.ngoprek.zura.data.reco.HomeEngagement.record("mixes") })
                    }
                    id == "genres" -> item(key = "genre-mixes") {
                        MixesShelf(genreMixes, actions, GENRE_MIXES_LINE, title = "Your genres", onPlay = { com.ngoprek.zura.data.reco.HomeEngagement.record("genres") })
                    }
                    id == "discover" -> item(key = "discover-mixes") {
                        MixesShelf(discover, actions, DISCOVER_LINE, title = "Discover by genre", onPlay = { com.ngoprek.zura.data.reco.HomeEngagement.record("discover") })
                    }
                    id == "spotify" -> item(key = "spotifyMixes") {
                        MixesShelf(spotifyMixes, actions, "Spotify's mixes for you, from your likes and listening there",
                            title = runtime.title("spotify-mixes", "Made for you on Spotify"), onPlay = { com.ngoprek.zura.data.reco.HomeEngagement.record("spotify") })
                    }
                    id == "community" -> item(key = "featured-playlists") {
                        HomeShelfView(HomeShelf(runtime.title("featured-playlists", "From the community"), runtime.playlists.map {
                            ShelfItem(it.title, "ZURA picks", it.artwork, null, it.browseId)
                        }), { item -> com.ngoprek.zura.data.reco.HomeEngagement.record("community"); onItemClick(item) },
                            songRows = false, covers = covers, coverKey = "featured-playlists", action = {
                                // Closed until a playlist is added that wasn't there now.
                                IconButton(onClick = { com.ngoprek.zura.data.config.HomeDismissals.dismissPlaylists(runtime.playlists.map { it.id }) }, modifier = Modifier.size(48.dp)) {
                                    Icon(ImageVector.vectorResource(AppIcons.Close), "Dismiss", Modifier.size(22.dp))
                                }
                            })
                    }
                    id.startsWith(SHELF_ID) -> {
                        val i = id.removePrefix(SHELF_ID).toIntOrNull() ?: return@forEach
                        val shelf = shownShelves[id] ?: return@forEach
                        item(key = "shelf:$i:${shelf.title}", contentType = "cards") {
                            HomeShelfView(shelf, { item ->
                                com.ngoprek.zura.data.reco.HomeEngagement.record(com.ngoprek.zura.data.reco.HomeEngagement.shelfKey(shelf.title))
                                onItemClick(item)
                            }, songRows = false, covers = covers, coverKey = "shelf:$i")
                        }
                    }
                }
            }
            if ("recommendations" in on) when (val st = state) {
                is UiState.Loading -> items(3, key = { "loading:$it" }, contentType = { "skeleton" }) { ShelfPlaceholder() }
                is UiState.Success -> if (st.data.isEmpty() && personal.isEmpty() && daylist == null && speedDial.isEmpty()) {
                    item(key = "empty") {
                        HomeStateCard(
                            title = "Your listening feed starts here",
                            message = "Play or search for a track and ZURA will build quick picks and daily mixes around your taste.",
                            primaryLabel = if (onOpenSearch != null) "Search music" else null,
                            onPrimary = onOpenSearch,
                            secondaryLabel = if (onOpenDownloads != null) "Open Downloads" else null,
                            onSecondary = onOpenDownloads,
                        )
                    }
                }
                is UiState.Error -> item(key = "error") {
                    HomeStateCard(
                        title = if (AppSettings.isOnline()) "Couldn't load recommendations" else "You're offline",
                        message = if (AppSettings.isOnline()) st.message else "Connect to the internet for personalized feeds, or listen to your saved offline music.",
                        primaryLabel = "Try again",
                        onPrimary = { loader.reload() },
                        secondaryLabel = if (onOpenDownloads != null) "Open Downloads" else null,
                        onSecondary = onOpenDownloads,
                    )
                }
            }
        }
        }
    }
}

/**
 * Recently played, from this device's history: a paged list four rows deep,
 * or a row of covers. The choice is remembered.
 */
@Composable
private fun Recents(songs: List<Song>, asGrid: Boolean, actions: SongActions, onToggleLayout: () -> Unit) {
    Column {
        SectionHeader("Recents", rule = false, action = {
            IconButton(onClick = onToggleLayout) {
                Icon(
                    if (asGrid) ImageVector.vectorResource(AppIcons.ViewList) else ImageVector.vectorResource(AppIcons.GridView),
                    if (asGrid) "Show as list" else "Show as grid",
                )
            }
        })
        AnimatedContent(asGrid, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "recents") { grid ->
            if (grid) {
                val rowState = rememberLazyListState()
                LazyRow(
                    state = rowState,
                    flingBehavior = rememberSnapFlingBehavior(rowState, snapPosition = SnapPosition.Start),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                ) {
                    itemsIndexed(songs, key = { _, song -> song.videoId }) { _, song ->
                        ItemCard(song.title, song.artist, song.thumbnailUrl, null, onClick = { actions.playSong(song, "Recents") }, explicit = song.isExplicit == true, menu = com.ngoprek.zura.ui.components.CardMenu.ForSong(song))
                    }
                }
            } else {
                val pages = rememberPagerState(pageCount = { (songs.size + 3) / 4 })
                HorizontalPager(
                    state = pages,
                    modifier = Modifier.fillMaxWidth().height(64.dp * 4),
                    verticalAlignment = Alignment.Top,
                    // Leave the next page's covers peeking at the edge, so it reads as scrollable.
                    contentPadding = PaddingValues(end = 40.dp),
                ) { page ->
                    Column(Modifier.fillMaxWidth()) {
                        for (i in page * 4 until minOf(page * 4 + 4, songs.size)) {
                            val song = songs[i]
                            SongListItem(
                                song = song,
                                // The songs around it were only played around the same time: it plays with its radio.
                                onClick = { actions.playSong(song, "Recents") },
                                modifier = Modifier.fillMaxWidth().height(64.dp),
                                isCurrent = song.videoId == actions.currentVideoId,
                                isPlaying = actions.isPlaying,
                                onPlayNext = { actions.playNext(song) },
                                onAddToQueue = { actions.addToQueue(song) },
                                // A sideways drag changes pages; Play next and
                                // Add to queue stay in the long-press menu.
                                swipeToQueue = false,
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * [shelves] without podcasts when [drop]: a row named for podcasts or episodes goes, and so do
 * podcast shows (MPSP… pages) in any other row, a row left empty going with them.
 */
internal fun withoutPodcasts(shelves: List<HomeShelf>, drop: Boolean): List<HomeShelf> {
    if (!drop) return shelves
    return shelves.mapNotNull { shelf ->
        if (PODCAST_WORDS.containsMatchIn(shelf.title)) return@mapNotNull null
        val items = shelf.items.filterNot { it.browseId?.startsWith("MPSP") == true }
        when {
            items.size == shelf.items.size -> shelf
            items.isEmpty() -> null
            else -> shelf.copy(items = items)
        }
    }
}

private val PODCAST_WORDS = Regex("podcast|episode", RegexOption.IGNORE_CASE)

/** Songs-only shelves of four or more are laid out as quick picks. */
private fun HomeShelf.isQuickPicks(): Boolean =
    !videos && items.size >= 4 && items.all { it.videoId != null && it.browseId == null }

/** Home uses a single paged track list followed by collection and track cards. */
internal data class HomeSections(val quickPicks: HomeShelf?, val cards: List<HomeShelf>, val speedDial: HomeShelf? = null)

/** Fewer picks than this and Speed dial isn't shown: there's too little to go on yet. */
private const val SPEED_DIAL_MIN = 3

/**
 * One track list, then collections and varied card shelves. Keep every recommendation.
 * The picks are the followed artists' seed while there's little history (it's
 * only made then), else the radio off the last song, else the first songs shelf.
 */
internal fun arrangeHomeShelves(shelves: List<HomeShelf>): HomeSections {
    val all = shelves.filter { it.items.isNotEmpty() }
    // YouTube Music's Speed dial has its own place at the top, not among the cards.
    // Known by its title in English, or in any language by the account's photo by its heading.
    fun isDial(shelf: HomeShelf) = com.ngoprek.zura.data.history.SpeedDial.isSpeedDial(shelf.title) || shelf.personal
    val speedDial = all.firstOrNull(::isDial)
    val available = all.filterNot(::isDial)
    val pickIndex = listOf(com.ngoprek.zura.data.reco.HomeSeed.TITLE_PREFIX, "Because you played").firstNotNullOfOrNull { prefix ->
        available.indexOfFirst { it.isQuickPicks() && it.title.startsWith(prefix, ignoreCase = true) }.takeIf { it >= 0 }
    } ?: available.indexOfFirst { it.isQuickPicks() }
    val remaining = available.filterIndexed { index, _ -> index != pickIndex }
    val (collections, tracks) = remaining.partition { shelf -> shelf.items.any { it.browseId != null } }
    // Playlist/mix collections first, retaining the provider's order within each kind.
    val orderedCollections = collections.sortedBy { shelf ->
        if (shelf.items.any { it.browseId?.startsWith("VL") == true }) 0 else 1
    }
    val cards = buildList {
        for (index in 0 until maxOf(orderedCollections.size, tracks.size)) {
            orderedCollections.getOrNull(index)?.let(::add)
            tracks.getOrNull(index)?.let(::add)
        }
    }
    return HomeSections(available.getOrNull(pickIndex), cards, speedDial)
}

/**
 * A shelf of cards, or quick picks for a shelf of songs. Given Home's
 * [covers], its song and album cards can move their covers, under [coverKey].
 */
@Composable
fun HomeShelfView(
    shelf: HomeShelf, onItemClick: (ShelfItem) -> Unit, modifier: Modifier = Modifier, songRows: Boolean = true, covers: MovingCovers? = null, coverKey: String = "",
    action: (@Composable () -> Unit)? = null,
) {
    Box(modifier) {
        if (shelf.videos) {
            VideoShelf(shelf, onItemClick, action)
        } else if (songRows && shelf.isQuickPicks()) {
            QuickPicks(shelf, onItemClick)
        } else {
            if (covers == null) {
                Shelf(title = shelf.title, subtitle = shelf.subtitle, items = shelf.items, action = action) { item ->
                    ItemCard(item.title, item.subtitle, item.thumbnailUrl, item.type(), onClick = { onItemClick(item) }, explicit = item.explicit, menu = item.cardMenu(), opens = item.opens())
                }
            } else {
                // By place in the shelf, since a shelf can hold the same item twice.
                val indexed = remember(shelf.items) { shelf.items.withIndex().toList() }
                Shelf(title = shelf.title, subtitle = shelf.subtitle, items = indexed, action = action) { (i, item) ->
                    val type = item.type()
                    val motion = rememberCoverMotion(
                        covers,
                        key = "$coverKey:$i",
                        shelf = coverKey,
                        hasMovingArt = MovingCoverRules.hasMovingArt(isSong = item.videoId != null && item.browseId == null, type = type),
                    )
                    ItemCard(
                        item.title, item.subtitle, item.thumbnailUrl, type,
                        onClick = { onItemClick(item) },
                        modifier = motion.spot,
                        explicit = item.explicit,
                        imageModifier = motion.art,
                        onArtLoaded = motion.onArtLoaded,
                        menu = item.cardMenu(),
                        opens = item.opens(),
                    )
                }
            }
        }
    }
}

/** Editorial music discovery: page 0 opens with an artwork-led feature over hairline-divided tracks. */
@Composable
private fun QuickPicks(shelf: HomeShelf, onItemClick: (ShelfItem) -> Unit, action: (@Composable () -> Unit)? = null, rule: Boolean = true) {
    Column {
        SectionHeader(shelf.title, subtitle = shelf.subtitle, action = action, rule = rule)
        val pages = rememberPagerState(pageCount = { (shelf.items.size + 3) / 4 })
        val spread = com.ngoprek.zura.ui.currentPageSpread() != com.ngoprek.zura.ui.PageSpread.PHONE
        val zura = com.ngoprek.zura.ui.theme.LocalZuraColors.current
        HorizontalPager(
            state = pages,
            modifier = Modifier.fillMaxWidth().height(292.dp),
            verticalAlignment = Alignment.Top,
            contentPadding = PaddingValues(start = 16.dp, end = 34.dp),
            pageSpacing = 12.dp,
            pageSize = if (spread) QUICK_PICKS_COLUMNS else androidx.compose.foundation.pager.PageSize.Fill,
        ) { page ->
            val panelShape = androidx.compose.foundation.shape.RoundedCornerShape(26.dp)
            val pageItems = shelf.items.drop(page * 4).take(4)
            Column(
                Modifier
                    .fillMaxWidth()
                    .glass(
                        panelShape,
                        tint = if (zura.isDark) Color(0x61081834) else Color(0x66F5F9FF),
                        touchResponse = false,
                        role = com.ngoprek.zura.ui.components.GlassRole.FROST,
                    )
                    .padding(vertical = 8.dp),
            ) {
                pageItems.forEachIndexed { idx, item ->
                    if (page == 0 && idx == 0) {
                        // Editorial lead discovery feature: larger sharp artwork + confident play lens.
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable { onItemClick(item) }
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Artwork(
                                item.thumbnailUrl.artworkAt(320),
                                Modifier
                                    .size(72.dp)
                                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(16.dp))
                                    .border(
                                        0.8.dp,
                                        Color.White.copy(alpha = if (zura.isDark) 0.24f else 0.72f),
                                        androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                                    ),
                            )
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    item.title,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold),
                                    color = zura.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                com.ngoprek.zura.ui.components.SubtitleLine(item.subtitle, explicit = item.explicit)
                            }
                            Box(
                                Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(com.ngoprek.zura.ui.theme.ZuraPalette.signatureBlue),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(ImageVector.vectorResource(AppIcons.PlayArrow), "Play", Modifier.size(20.dp), tint = Color.White)
                            }
                        }
                        if (pageItems.size > 1) {
                            Box(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp).height(0.7.dp).background(zura.divider.copy(alpha = 0.55f)))
                        }
                    } else {
                        if (idx > 0 && !(page == 0 && idx == 1)) {
                            Box(Modifier.fillMaxWidth().padding(start = 74.dp, end = 14.dp).height(0.7.dp).background(zura.divider.copy(alpha = 0.55f)))
                        }
                        val song = item.toSong()
                        if (song != null) {
                            SongListItem(
                                song = song,
                                onClick = { onItemClick(item) },
                                modifier = Modifier.fillMaxWidth().height(62.dp),
                                swipeToQueue = false,
                            )
                        } else {
                            Row(
                                Modifier.fillMaxWidth().height(62.dp).clickable { onItemClick(item) }.padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Artwork(item.thumbnailUrl.artworkAt(ROW_ART_PX), Modifier.size(46.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(item.title, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyLarge)
                                    com.ngoprek.zura.ui.components.SubtitleLine(item.subtitle, explicit = item.explicit)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Quick picks' columns on a large screen: as many as are at least [QUICK_PICKS_COLUMN_MIN] wide. */
private val QUICK_PICKS_COLUMN_MIN = 340.dp
private val QUICK_PICKS_COLUMNS = object : androidx.compose.foundation.pager.PageSize {
    override fun androidx.compose.ui.unit.Density.calculateMainAxisPageSize(availableSpace: Int, pageSpacing: Int): Int {
        val columns = (availableSpace / QUICK_PICKS_COLUMN_MIN.toPx()).toInt().coerceAtLeast(1)
        return (availableSpace - pageSpacing * (columns - 1)) / columns
    }
}

private const val MIXES_LINE ="Daily mixes from what you play, new each day"
private const val GENRE_MIXES_LINE = "What you play, sorted by genre, in a new order each day"
private const val DISCOVER_LINE = "Songs you haven't played, from the radios of your favourites in each genre"
/** How many of the most played artists have their genre looked up. */
private const val GENRE_ARTISTS = 40

private const val SHELF_ID = "shelf#"

/**
 * The order of the rows below Home's top, worked out once when Home opens and again at each pull
 * to refresh and each new day, so playing from a row doesn't move rows about under the finger.
 */
@Composable
private fun homeOrder(personal: List<com.ngoprek.zura.data.reco.HomeLayout.Personal>, shelves: List<HomeShelf>, turn: Int): List<String> {
    val day = remember { java.util.Calendar.getInstance().let { it.get(java.util.Calendar.YEAR) * 1000 + it.get(java.util.Calendar.DAY_OF_YEAR) } }
    val ids = personal.map { it.id }
    val titles = shelves.map { it.title }
    return remember(ids, titles, turn, day) {
        val counts = com.ngoprek.zura.data.reco.HomeEngagement.counts.value
        val keyOf = titles.withIndex().associate { (i, t) -> "$SHELF_ID$i" to com.ngoprek.zura.data.reco.HomeEngagement.shelfKey(t) }
        com.ngoprek.zura.data.reco.HomeLayout.arrange(personal, keyOf.keys.toList(), { id ->
            com.ngoprek.zura.data.reco.HomeEngagement.weight(keyOf[id] ?: id, counts)
        }, seed = day * 1000L + turn)
    }
}

/** Daylist rendered as an artwork-led ZURA Optical editorial feature spotlight. */
@Composable
internal fun DaylistHero(mix: com.ngoprek.zura.data.history.DailyMixes.Mix, onPlay: () -> Unit) {
    val covers = mix.covers
    val shape = androidx.compose.foundation.shape.RoundedCornerShape(26.dp)
    val white = androidx.compose.ui.graphics.Color.White
    val lead = covers.firstOrNull()
    Box(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp).clip(shape)
            .background(com.ngoprek.zura.ui.theme.ZuraPalette.opticalNavy)
            .clickable(onClick = onPlay),
    ) {
        if (lead != null) Artwork(
            lead.artworkAt(960),
            Modifier.matchParentSize(),
            androidx.compose.ui.graphics.RectangleShape,
            containerColor = com.ngoprek.zura.ui.theme.ZuraPalette.midnightBlue,
        )
        Box(
            Modifier.matchParentSize().background(
                androidx.compose.ui.graphics.Brush.verticalGradient(
                    0f to com.ngoprek.zura.ui.theme.ZuraPalette.opticalNavy.copy(alpha = 0.16f),
                    0.42f to com.ngoprek.zura.ui.theme.ZuraPalette.opticalNavy.copy(alpha = 0.68f),
                    1f to com.ngoprek.zura.ui.theme.ZuraPalette.nearBlack.copy(alpha = 0.94f),
                ),
            ),
        )
        Column(Modifier.fillMaxWidth().padding(start = 22.dp, end = 22.dp, top = 112.dp, bottom = 22.dp)) {
            Text(
                "Current rotation",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                color = com.ngoprek.zura.ui.theme.ZuraPalette.iceBlue,
            )
            Text(
                mix.title,
                style = MaterialTheme.typography.headlineLarge.copy(fontSize = 30.sp, lineHeight = 36.sp),
                fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                color = white,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 4.dp),
            )
            Row(
                Modifier.fillMaxWidth().padding(top = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    com.ngoprek.zura.i18n.Tr.f("{0} tracks", mix.songs.size),
                    style = MaterialTheme.typography.bodyMedium,
                    color = white.copy(alpha = 0.80f),
                )
                Row(
                    Modifier
                        .height(42.dp)
                        .clip(CircleShape)
                        .background(com.ngoprek.zura.ui.theme.ZuraPalette.signatureBlue)
                        .padding(start = 14.dp, end = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(ImageVector.vectorResource(AppIcons.PlayArrow), null, tint = white, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "Play",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                        color = white,
                    )
                }
            }
        }
    }
}

/** Streaks and milestones, small, in one row under the greeting. */
@Composable
internal fun StreakPills(badges: List<com.ngoprek.zura.data.history.Streaks.Badge>) {
    androidx.compose.foundation.lazy.LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
    ) {
        items(badges.size) { i ->
            val (icon, text) = when (val b = badges[i]) {
                is com.ngoprek.zura.data.history.Streaks.Badge.DayStreak ->
                    ImageVector.vectorResource(AppIcons.LocalFireDepartment) to com.ngoprek.zura.i18n.Tr.f("{0}-day streak", b.days)
                is com.ngoprek.zura.data.history.Streaks.Badge.NewArtists ->
                    ImageVector.vectorResource(AppIcons.AutoAwesome) to com.ngoprek.zura.i18n.Tr.f("{0} new artists this week", b.count)
                is com.ngoprek.zura.data.history.Streaks.Badge.ArtistHours ->
                    ImageVector.vectorResource(AppIcons.Headphones) to (if (b.hours == 1) com.ngoprek.zura.i18n.Tr.f("Your first hour of {0}", b.artist)
                    else com.ngoprek.zura.i18n.Tr.f("{0} hours of {1}", b.hours, b.artist))
            }
            Row(
                Modifier.clip(CircleShape).background(MaterialTheme.colorScheme.surfaceContainerHigh).padding(start = 10.dp, end = 14.dp, top = 7.dp, bottom = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(icon, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(6.dp))
                Text(text, style = MaterialTheme.typography.labelLarge, maxLines = 1)
            }
        }
    }
}

/** Today's mixes from this phone's listening, each a card of four covers. */
@Composable
internal fun MixesShelf(
    mixes: List<com.ngoprek.zura.data.history.DailyMixes.Mix>,
    actions: SongActions,
    line: String = MIXES_LINE,
    title: String = "Made for you today",
    /** A mix started from this row, for Home's order. */
    onPlay: () -> Unit = {},
) {
    Column(Modifier.padding(top = 18.dp)) {
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        Text(
            line,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        androidx.compose.foundation.lazy.LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp),
        ) {
            items(mixes.size, key = { mixes[it].id }) { i ->
                val mix = mixes[i]
                MixCard(mix) { onPlay(); actions.playAll(mix.songs, 0, false, mix.title) }
            }
        }
    }
}

@Composable
private fun MixCard(mix: com.ngoprek.zura.data.history.DailyMixes.Mix, onClick: () -> Unit) {
    // In the Material look the mix is a rounded card with its covers set inside it.
    val card = if (com.ngoprek.zura.ui.theme.expressiveLook()) com.ngoprek.zura.ui.theme.expressiveCard() else null
    val shape = if (card != null) AppShapes.medium else AppShapes.large
    val art = if (card != null) 140.dp else 176.dp
    // Only the art is cut to the rounded shape: cutting the whole card took the corners
    // off the first letters of the artists' second line under it. A tonal card is padded,
    // so its own rounding clears the words.
    Column(
        Modifier.width(if (card != null) 156.dp else art).clip(if (card != null) AppShapes.large else AppShapes.small)
            .then(if (card != null) Modifier.background(card.first) else Modifier)
            .clickable(onClick = onClick)
            .then(if (card != null) Modifier.padding(8.dp) else Modifier),
    ) {
        Box(Modifier.size(art).clip(shape)) {
            val covers = mix.covers
            if (covers.size >= 4) {
                Column {
                    for (row in 0..1) Row {
                        for (col in 0..1) Artwork(covers[row * 2 + col], Modifier.size(art / 2), androidx.compose.ui.graphics.RectangleShape)
                    }
                }
            } else {
                Artwork(covers.firstOrNull(), Modifier.size(art), androidx.compose.ui.graphics.RectangleShape)
            }
            // A band of colour at the foot with the mix's name.
            val accent = card?.first ?: MaterialTheme.colorScheme.primary
            Box(
                Modifier
                    .matchParentSize()
                    .background(
                        androidx.compose.ui.graphics.Brush.verticalGradient(
                            0.45f to androidx.compose.ui.graphics.Color.Transparent,
                            1f to androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.78f),
                        ),
                    ),
            )
            Box(Modifier.align(Alignment.BottomStart).padding(start = 12.dp, bottom = 12.dp).size(width = 28.dp, height = 4.dp).clip(CircleShape).background(accent))
            Text(
                mix.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                color = androidx.compose.ui.graphics.Color.White,
                maxLines = 2,
                modifier = Modifier.align(Alignment.BottomStart).padding(start = 12.dp, end = 12.dp, bottom = 22.dp),
            )
        }
        Text(
            mix.subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = card?.second ?: MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 6.dp, start = 4.dp, end = 4.dp, bottom = 6.dp),
        )
    }
}


/** The activity's own lifecycle, apart from the page's (which also stops when another page covers it). */
@Composable
private fun LocalActivityLifecycle(): androidx.lifecycle.Lifecycle? {
    var c: android.content.Context? = androidx.compose.ui.platform.LocalContext.current
    while (c is android.content.ContextWrapper && c !is androidx.lifecycle.LifecycleOwner) c = c.baseContext
    return (c as? androidx.lifecycle.LifecycleOwner)?.lifecycle
}

/**
 * Compact 3-item Personal Music Access optical rail (Liked, Downloads, Recents; Radio removed).
 * Distinct visual hierarchy with a soft Signature Blue badge on Liked and sheer translucent glass.
 */
@Composable
private fun HomeQuickAccessRail(
    items: List<Triple<String, Int, () -> Unit>>,
    modifier: Modifier = Modifier,
) {
    val zura = com.ngoprek.zura.ui.theme.LocalZuraColors.current
    val shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .glass(
                shape,
                tint = if (zura.isDark) Color(0x52081B3F) else Color(0x59F4F9FF),
                touchResponse = false,
                role = com.ngoprek.zura.ui.components.GlassRole.LENS,
            )
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEachIndexed { index, (label, iconRes, onClick) ->
            if (index > 0) {
                Box(Modifier.width(0.75.dp).height(22.dp).background(zura.divider.copy(alpha = 0.55f)))
            }
            val lead = index == 0
            Row(
                modifier = Modifier
                    .weight(if (lead) 1.12f else 1f)
                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(18.dp))
                    .then(
                        if (label == "Recents") Modifier.semantics { contentDescription = "Recently played" }
                        else Modifier
                    )
                    .clickable(onClick = onClick)
                    .padding(vertical = 10.dp, horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Box(
                    Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(
                            if (lead) com.ngoprek.zura.ui.theme.ZuraPalette.signatureBlue.copy(alpha = if (zura.isDark) 0.34f else 0.14f)
                            else Color.Transparent,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        ImageVector.vectorResource(iconRes),
                        null,
                        Modifier.size(18.dp),
                        tint = if (zura.isDark) com.ngoprek.zura.ui.theme.ZuraPalette.crystalCyan else com.ngoprek.zura.ui.theme.ZuraPalette.signatureBlue,
                    )
                }
                Spacer(Modifier.width(6.dp))
                Text(
                    label,
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                    fontWeight = if (lead) androidx.compose.ui.text.font.FontWeight.SemiBold else androidx.compose.ui.text.font.FontWeight.Medium,
                    color = zura.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * ZURA Flow "Your Rotation": an interactive swipeable layered artwork stage directly on the
 * optical canvas (no rectangular Continue Listening box). The primary album cover commands center
 * focus while adjacent covers sit behind it with perspective depth, paired with integrated
 * editorial typography and a single crisp playback lens.
 */
@Composable
private fun ZuraRotationStage(
    songs: List<Song>,
    fromHistory: Boolean,
    currentVideoId: String?,
    isPlaying: Boolean,
    onPlay: (Song) -> Unit,
) {
    val zura = com.ngoprek.zura.ui.theme.LocalZuraColors.current
    val dark = zura.isDark
    val pager = rememberPagerState(pageCount = { songs.size })
    val active = songs[pager.currentPage.coerceIn(0, songs.lastIndex)]
    val activePlaying = active.videoId == currentVideoId && isPlaying
    val white = Color.White

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Quiet editorial section caption + pager dots.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                if (fromHistory) "Your Rotation" else "Featured Discovery",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 13.sp,
                    letterSpacing = 0.4.sp,
                ),
                fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                color = zura.accentText,
            )
            if (songs.size > 1) {
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                    songs.indices.forEach { i ->
                        val on = i == pager.currentPage
                        Box(
                            Modifier
                                .height(5.dp)
                                .width(if (on) 18.dp else 5.dp)
                                .clip(CircleShape)
                                .background(
                                    if (on) (if (dark) com.ngoprek.zura.ui.theme.ZuraPalette.crystalCyan else com.ngoprek.zura.ui.theme.ZuraPalette.signatureBlue)
                                    else zura.textMuted.copy(alpha = 0.34f),
                                ),
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Layered multi-cover artwork carousel with perspective depth and crisp optical edges.
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val coverSide = (maxWidth * 0.56f).coerceIn(188.dp, 240.dp)
            val horizontalPad = ((maxWidth - coverSide) / 2f).coerceAtLeast(24.dp)
            HorizontalPager(
                state = pager,
                contentPadding = PaddingValues(horizontal = horizontalPad),
                pageSpacing = 10.dp,
                beyondViewportPageCount = 2,
                modifier = Modifier.fillMaxWidth().height(coverSide + 14.dp),
            ) { page ->
                val song = songs[page]
                val offset = ((pager.currentPage - page) + pager.currentPageOffsetFraction).coerceIn(-1.5f, 1.5f)
                val absOffset = kotlin.math.abs(offset)
                val scale = 1f - 0.16f * absOffset.coerceAtMost(1f)
                val cardAlpha = 1f - 0.38f * absOffset.coerceAtMost(1f)
                val artShape = androidx.compose.foundation.shape.RoundedCornerShape(28.dp)

                Box(
                    modifier = Modifier
                        .size(coverSide)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            alpha = cardAlpha
                            translationY = 12.dp.toPx() * absOffset.coerceAtMost(1f)
                            rotationY = (-offset * 10f).coerceIn(-12f, 12f)
                            cameraDistance = 16f * density
                        }
                        .clip(artShape)
                        .border(
                            width = if (absOffset < 0.3f) 1.3.dp else 0.8.dp,
                            brush = androidx.compose.ui.graphics.Brush.linearGradient(
                                0f to white.copy(alpha = if (dark) 0.62f else 0.92f),
                                0.5f to com.ngoprek.zura.ui.theme.ZuraPalette.iceBlue.copy(alpha = if (dark) 0.25f else 0.48f),
                                1f to white.copy(alpha = if (dark) 0.36f else 0.72f),
                            ),
                            shape = artShape,
                        )
                        .clickable { onPlay(song) },
                ) {
                    Artwork(
                        song.thumbnailUrl.artworkAt(540),
                        Modifier.matchParentSize(),
                        androidx.compose.ui.graphics.RectangleShape,
                    )
                    // Subtle optical specular edge catch at the top of the cover without muddying artwork colors.
                    Box(
                        Modifier
                            .matchParentSize()
                            .background(
                                androidx.compose.ui.graphics.Brush.verticalGradient(
                                    0f to white.copy(alpha = 0.16f),
                                    0.18f to Color.Transparent,
                                    0.85f to Color.Transparent,
                                    1f to Color.Black.copy(alpha = 0.18f),
                                ),
                            ),
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Integrated open editorial metadata + single sculptural play action directly on the optical canvas.
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                active.title,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = 23.sp,
                    lineHeight = 28.sp,
                ),
                fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                color = zura.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                active.artist,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.5.sp),
                color = zura.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(
                        androidx.compose.ui.graphics.Brush.horizontalGradient(
                            listOf(
                                com.ngoprek.zura.ui.theme.ZuraPalette.electricBlue,
                                com.ngoprek.zura.ui.theme.ZuraPalette.signatureBlue,
                            ),
                        ),
                    )
                    .border(
                        width = 1.dp,
                        brush = androidx.compose.ui.graphics.Brush.linearGradient(
                            0f to white.copy(alpha = 0.78f),
                            1f to com.ngoprek.zura.ui.theme.ZuraPalette.crystalCyan.copy(alpha = 0.45f),
                        ),
                        shape = CircleShape,
                    )
                    .clickable { onPlay(active) }
                    .padding(horizontal = 24.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    ImageVector.vectorResource(if (activePlaying) AppIcons.GraphicEq else AppIcons.PlayArrow),
                    if (activePlaying) "Playing" else "Play",
                    Modifier.size(20.dp),
                    tint = white,
                )
                Text(
                    if (activePlaying) "Now playing" else "Play",
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
                    fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                    color = white,
                )
            }
        }
    }
}

/** Clean empty-history discovery prompt (zero fabricated listening statistics). */
@Composable
private fun ZuraDiscoveryPrompt(onOpenSearch: (() -> Unit)?) {
    val zura = com.ngoprek.zura.ui.theme.LocalZuraColors.current
    val shape = androidx.compose.foundation.shape.RoundedCornerShape(28.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp)
            .glass(
                shape,
                tint = if (zura.isDark) Color(0x61081834) else Color(0x66F5F9FF),
                touchResponse = false,
                role = com.ngoprek.zura.ui.components.GlassRole.FROST,
            )
            .padding(horizontal = 24.dp, vertical = 26.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            "Start your rotation",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold),
            color = zura.textPrimary,
        )
        Text(
            "Search for an artist, track, or album to shape your listening stage.",
            style = MaterialTheme.typography.bodyMedium,
            color = zura.textSecondary,
        )
        if (onOpenSearch != null) {
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(com.ngoprek.zura.ui.theme.ZuraPalette.signatureBlue)
                    .clickable(onClick = onOpenSearch)
                    .padding(horizontal = 22.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(ImageVector.vectorResource(AppIcons.Search), null, Modifier.size(18.dp), tint = Color.White)
                Text("Explore music", style = MaterialTheme.typography.labelLarge, color = Color.White, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
            }
        }
    }
}

/**
 * Curated asymmetric Recently Played optical collage:
 * Left tall featured artwork frame paired with two stacked optical glass tiles on the right,
 * plus a single shared frosted glass strip for additional recent listens.
 */
@Composable
private fun EditorialRecentlyPlayed(tracks: List<Song>, actions: SongActions) {
    val zura = com.ngoprek.zura.ui.theme.LocalZuraColors.current
    val lead = tracks.firstOrNull() ?: return
    val sidePair = tracks.drop(1).take(2)
    val listRows = tracks.drop(3)
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top,
        ) {
            val leadCurrent = lead.videoId == actions.currentVideoId
            val leadShape = androidx.compose.foundation.shape.RoundedCornerShape(22.dp)
            Box(
                modifier = Modifier
                    .weight(if (sidePair.isNotEmpty()) 1.08f else 1f)
                    .height(if (sidePair.isNotEmpty()) 188.dp else 164.dp)
                    .clip(leadShape)
                    .background(com.ngoprek.zura.ui.theme.ZuraPalette.midnightBlue)
                    .border(0.9.dp, androidx.compose.ui.graphics.Color.White.copy(alpha = if (zura.isDark) 0.24f else 0.72f), leadShape)
                    .clickable { actions.playSong(lead, "Recents") },
            ) {
                Artwork(
                    lead.thumbnailUrl.artworkAt(480),
                    Modifier.matchParentSize(),
                    androidx.compose.ui.graphics.RectangleShape,
                )
                Box(
                    Modifier.matchParentSize().background(
                        androidx.compose.ui.graphics.Brush.verticalGradient(
                            0.28f to androidx.compose.ui.graphics.Color.Transparent,
                            1f to com.ngoprek.zura.ui.theme.ZuraPalette.nearBlack.copy(alpha = 0.88f),
                        ),
                    ),
                )
                if (leadCurrent) {
                    Box(
                        Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(com.ngoprek.zura.ui.theme.ZuraPalette.signatureBlue),
                        contentAlignment = Alignment.Center,
                    ) {
                        com.ngoprek.zura.ui.components.NowPlayingBars(playing = actions.isPlaying, color = androidx.compose.ui.graphics.Color.White)
                    }
                }
                Column(
                    Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(14.dp),
                ) {
                    Text(
                        lead.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.5.sp),
                        fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                        color = androidx.compose.ui.graphics.Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        lead.artist,
                        style = MaterialTheme.typography.bodySmall,
                        color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.80f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (sidePair.isNotEmpty()) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    sidePair.forEach { track ->
                        val isCurrent = track.videoId == actions.currentVideoId
                        val tileShape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(if (sidePair.size == 1) 188.dp else 89.dp)
                                .glass(tileShape, touchResponse = false, role = com.ngoprek.zura.ui.components.GlassRole.PORCELAIN)
                                .clickable { actions.playSong(track, "Recents") }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(Modifier.size(56.dp)) {
                                Artwork(
                                    track.thumbnailUrl.artworkAt(ROW_ART_PX),
                                    Modifier.fillMaxSize(),
                                    androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                                )
                                if (isCurrent) {
                                    Box(
                                        Modifier.fillMaxSize().clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                                            .background(com.ngoprek.zura.ui.theme.ZuraPalette.opticalNavy.copy(alpha = 0.58f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        com.ngoprek.zura.ui.components.NowPlayingBars(playing = actions.isPlaying, color = androidx.compose.ui.graphics.Color.White)
                                    }
                                }
                            }
                            Column(Modifier.weight(1f)) {
                                Text(
                                    track.title,
                                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.5.sp),
                                    fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                                    color = if (isCurrent) zura.accentText else zura.textPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    track.artist,
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                    color = zura.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }
        if (listRows.isNotEmpty()) {
            val stripShape = androidx.compose.foundation.shape.RoundedCornerShape(22.dp)
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .glass(stripShape, touchResponse = false, role = com.ngoprek.zura.ui.components.GlassRole.FROST)
                    .padding(horizontal = 12.dp, vertical = 4.dp),
            ) {
                listRows.forEachIndexed { idx, track ->
                    val isCurrent = track.videoId == actions.currentVideoId
                    if (idx > 0) {
                        Box(Modifier.fillMaxWidth().padding(start = 62.dp).height(0.7.dp).background(zura.divider.copy(alpha = 0.65f)))
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                            .clickable { actions.playSong(track, "Recents") }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(Modifier.size(48.dp)) {
                            Artwork(
                                track.thumbnailUrl.artworkAt(ROW_ART_PX),
                                Modifier.fillMaxSize(),
                                androidx.compose.foundation.shape.RoundedCornerShape(10.dp),
                            )
                            if (isCurrent) {
                                Box(
                                    Modifier.fillMaxSize().clip(androidx.compose.foundation.shape.RoundedCornerShape(10.dp))
                                        .background(com.ngoprek.zura.ui.theme.ZuraPalette.opticalNavy.copy(alpha = 0.56f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    com.ngoprek.zura.ui.components.NowPlayingBars(playing = actions.isPlaying, color = androidx.compose.ui.graphics.Color.White)
                                }
                            }
                        }
                        Column(Modifier.weight(1f)) {
                            Text(
                                track.title,
                                style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.5.sp),
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
                                color = if (isCurrent) zura.accentText else zura.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                track.artist,
                                style = MaterialTheme.typography.bodySmall,
                                color = zura.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Icon(
                            ImageVector.vectorResource(if (isCurrent && actions.isPlaying) AppIcons.GraphicEq else AppIcons.PlayArrow),
                            "Play",
                            Modifier.size(20.dp),
                            tint = if (isCurrent) zura.actionPrimary else zura.textMuted,
                        )
                    }
                }
            }
        }
    }
}

/** Clear, actionable empty and offline/error card with real next actions. */
@Composable
private fun HomeStateCard(
    title: String,
    message: String,
    primaryLabel: String?,
    onPrimary: (() -> Unit)?,
    secondaryLabel: String?,
    onSecondary: (() -> Unit)?,
) {
    val zura = com.ngoprek.zura.ui.theme.LocalZuraColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp)
            .clip(AppShapes.extraLarge)
            .background(zura.surfaceCard)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
            color = zura.textPrimary,
        )
        Text(
            message,
            style = MaterialTheme.typography.bodyMedium,
            color = zura.textSecondary,
        )
        if (primaryLabel != null || secondaryLabel != null) {
            Row(
                modifier = Modifier.padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (primaryLabel != null && onPrimary != null) {
                    androidx.compose.material3.Button(onClick = onPrimary) {
                        Text(primaryLabel)
                    }
                }
                if (secondaryLabel != null && onSecondary != null) {
                    androidx.compose.material3.FilledTonalButton(onClick = onSecondary) {
                        Text(secondaryLabel)
                    }
                }
            }
        }
    }
}

/** Home's recommendation shelves in Lite mode: enough to choose from, few enough to stay quick. */
private const val LITE_SHELVES = 5
