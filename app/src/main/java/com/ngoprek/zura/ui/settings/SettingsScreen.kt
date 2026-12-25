package com.ngoprek.zura.ui.settings

import com.ngoprek.zura.ui.theme.AppShapes

import android.content.Context
import com.ngoprek.zura.ui.components.launchSafely
import android.content.Intent
import android.media.AudioManager
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.text.format.Formatter
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import com.ngoprek.zura.data.settings.bitPerfectMode
import androidx.compose.material3.FilterChip
import com.ngoprek.zura.ui.theme.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import com.ngoprek.zura.ui.theme.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.focus.focusRequester
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.LifecycleResumeEffect
import coil3.SingletonImageLoader
import com.ngoprek.zura.BuildConfig
import com.ngoprek.zura.data.LogExport
import com.ngoprek.zura.data.account.AccountStore
import com.ngoprek.zura.data.download.DownloadState
import com.ngoprek.zura.data.download.Downloads
import com.ngoprek.zura.data.download.downloadedPlayback
import com.ngoprek.zura.data.download.withDownloadedPlayback
import com.ngoprek.zura.data.history.History
import com.ngoprek.zura.data.lastfm.LastFm
import com.ngoprek.zura.data.library.LibraryStore
import com.ngoprek.zura.data.listenbrainz.ListenBrainz
import com.ngoprek.zura.data.local.LocalMusic
import com.ngoprek.zura.data.releases.NewReleases
import com.ngoprek.zura.data.settings.AppSettings
import com.ngoprek.zura.data.settings.AudioQuality
import com.ngoprek.zura.data.settings.ChoiceMenuStyle
import com.ngoprek.zura.data.settings.ControlStyle
import com.ngoprek.zura.data.settings.CoverChange
import com.ngoprek.zura.data.settings.DockLens
import com.ngoprek.zura.data.settings.DockMotion
import com.ngoprek.zura.data.settings.LyricsAlign
import com.ngoprek.zura.data.settings.LyricsAnimation
import com.ngoprek.zura.data.settings.PageTransition
import com.ngoprek.zura.data.settings.PaletteStyleOption
import com.ngoprek.zura.data.settings.PlayerBackground
import com.ngoprek.zura.data.settings.PlayerStyle
import com.ngoprek.zura.data.settings.Recommender
import com.ngoprek.zura.data.settings.SEED_COLORS
import com.ngoprek.zura.data.settings.ThemeMode
import com.ngoprek.zura.data.settings.VolumeLevel
import com.ngoprek.zura.data.sponsorblock.SponsorBlock
import com.ngoprek.zura.data.subsonic.Subsonic
import com.ngoprek.zura.playback.AudioCache
import com.ngoprek.zura.playback.BitPerfectUsb
import com.ngoprek.zura.ui.components.AppSwitch
import com.ngoprek.zura.ui.components.Artwork
import com.ngoprek.zura.ui.components.ChoiceSheet
import com.ngoprek.zura.ui.components.FloatingDialog
import com.ngoprek.zura.ui.components.GroupCard
import com.ngoprek.zura.ui.components.GroupLabel
import com.ngoprek.zura.ui.components.NavRow
import com.ngoprek.zura.ui.components.PageHeader
import com.ngoprek.zura.ui.components.PillSegmented
import com.ngoprek.zura.ui.components.RowDivider
import com.ngoprek.zura.ui.components.SettingRow
import com.ngoprek.zura.ui.components.SheetButton
import com.ngoprek.zura.ui.components.SheetTone
import com.ngoprek.zura.ui.components.ToggleRow
import com.ngoprek.zura.ui.components.glass
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import com.ngoprek.zura.ui.theme.AppIcons

/** One searchable row: what it's called and the words it can be found by. */
private class Entry(val title: String, val summary: String = "", val content: @Composable () -> Unit)

private class Section(val title: String, val entries: List<Entry>)

/** A setting placed on its page: the category it's on and the subsection under it. */
private class Placed(val entry: Entry, val category: SettingsCategory, val group: String)

/**
 * Settings as a short list of categories, each opening its own page of
 * subsections (see [SETTINGS_CATEGORIES]). Searching from the main page looks
 * through every setting and shows where each one lives.
 */
@Composable
fun SettingsScreen(
    contentPadding: PaddingValues,
    onBack: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenReplay: () -> Unit,
    onOpenWrapped: () -> Unit = {},
    onSignIn: () -> Unit = {},
    onOpenDownloads: () -> Unit = {},
    onOpenSpotify: () -> Unit = {},
    onOpenDevices: () -> Unit = {},
    onOpenDiscord: () -> Unit = {},
    /** Your devices (Connect): the phone, computers and watches that see and control each other. */
    onOpenConnect: () -> Unit = {},
    /** Telegram as a music source: signing in, its chats and its cache. */
    onOpenTelegram: () -> Unit = {},
    /** A page to open on (its key, "account" for Account & integrations); the main list when null. */
    startPage: String? = null,
) {
    val motion by AppSettings.ui.collectAsState()
    var query by rememberSaveable { mutableStateOf("") }
    var openKey by rememberSaveable { mutableStateOf(startPage) }
    // Amazon Music's instructions, over the account page rather than in its animated content.
    var amazonImportHelp by rememberSaveable { mutableStateOf(false) }
    // The songs an import couldn't find, for matching by hand.
    var amazonMatches by rememberSaveable { mutableStateOf(false) }
    val signedIn by AccountStore.signedIn.collectAsState()
    val account by AccountStore.account.collectAsState()
    val updatePending = com.ngoprek.zura.ui.components.updatePending()
    val sections = settingsSections(onOpenEqualizer, onOpenReplay, onOpenWrapped, onSignIn, onOpenDownloads, onOpenSpotify, onOpenDevices, onOpenDiscord, onOpenConnect, onOpenTelegram, onOpenAmazonImport = { amazonImportHelp = true })
    val placed = remember(sections) { place(sections) }
    var sourcesOpen by rememberSaveable { mutableStateOf(false) }
    if (sourcesOpen) AudioAddonsSheet { sourcesOpen = false }
    val open = SETTINGS_CATEGORIES.firstOrNull { it.key == openKey }
    androidx.activity.compose.BackHandler(enabled = open != null) { openKey = null }
    val q = query.trim()
    val languageContext = LocalContext.current
    // Kept out here, so coming back from a page finds the main list where it was left.
    val mainList = androidx.compose.foundation.lazy.rememberLazyListState()
    // Which folded subsections have been opened with "See more".
    var unfolded by rememberSaveable { mutableStateOf(emptySet<String>()) }
    if (amazonMatches) {
        AmazonMusicMatchesScreen(contentPadding, onBack = { amazonMatches = false })
        return
    }
    if (amazonImportHelp) {
        AmazonMusicImportScreen(
            contentPadding,
            onBack = { amazonImportHelp = false },
            onOpenMatches = { amazonMatches = true },
        )
        return
    }

    val zura = com.ngoprek.zura.ui.theme.LocalZuraColors.current
    val settingsBackdrop = rememberLayerBackdrop()
    val backdropActive = com.ngoprek.zura.ui.components.backdropBlurOn()
    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .then(if (backdropActive) Modifier.layerBackdrop(settingsBackdrop) else Modifier),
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
        CompositionLocalProvider(
            com.ngoprek.zura.ui.components.LocalBackdrop provides settingsBackdrop.takeIf { backdropActive },
        ) {
        androidx.compose.animation.AnimatedContent(
            open,
            modifier = Modifier.fillMaxSize(),
            contentKey = { it?.key ?: "settings-root" },
        transitionSpec = {
            val forward = targetState != null
            val enter = if (motion.reduceAnimation) androidx.compose.animation.EnterTransition.None else
                androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(220)) +
                        androidx.compose.animation.slideInHorizontally(androidx.compose.animation.core.tween(260)) { if (forward) it / 8 else -it / 8 }
            val exit = if (motion.reduceAnimation) androidx.compose.animation.ExitTransition.None else
                androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(160))
            (enter togetherWith exit).using(null)
        },
        label = "settingsPage",
    ) { page ->
        LazyColumn(
            state = if (page == null) mainList else androidx.compose.foundation.lazy.rememberLazyListState(),
            contentPadding = contentPadding,
            modifier = Modifier.fillMaxSize(),
        ) {
            if (page != null) {
                item { PageHeader(com.ngoprek.zura.ui.theme.tr(page.title), onBack = { openKey = null }) }
                placed.filter { it.category == page && it.entry.title !in MAIN_PAGE_ONLY }.groupBy { it.group }.forEach { (group, rows) ->
                    item(key = "label:$group") {
                        when {
                            group in UNLABELLED_GROUPS -> androidx.compose.foundation.layout.Spacer(Modifier.height(12.dp))
                            // The side-by-side group wears its label in the middle, over the pair.
                            group in SIDE_BY_SIDE_GROUPS -> Text(
                                com.ngoprek.zura.ui.theme.tr(group).uppercase(),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(start = 28.dp, end = 28.dp, top = 28.dp, bottom = 10.dp),
                            )
                            else -> GroupLabel(group)
                        }
                    }
                    item(key = "card:$group") {
                        val shown = FOLDED_GROUPS[group]?.takeIf { group !in unfolded && it < rows.size }
                        if (group in SIDE_BY_SIDE_GROUPS) {
                            // No card behind this group: the pair sits on the page itself, together in the middle,
                            // in the layout's order on every screen — the first name sits on the left.
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(48.dp, Alignment.CenterHorizontally),
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                                ) {
                                    rows.forEach { row -> row.entry.content() }
                                }
                            }
                        } else {
                            GroupCard(if (motion.reduceAnimation) Modifier else Modifier.animateContentSize(spring(dampingRatio = 1f, stiffness = Spring.StiffnessMediumLow))) {
                                rows.take(shown ?: rows.size).forEachIndexed { i, row ->
                                    if (i > 0) RowDivider()
                                    row.entry.content()
                                }
                                if (FOLDED_GROUPS[group]?.let { it < rows.size } == true) {
                                    RowDivider()
                                    SeeMoreRow(open = shown == null, hidden = rows.size - (FOLDED_GROUPS[group] ?: 0)) {
                                        unfolded = if (group in unfolded) unfolded - group else unfolded + group
                                    }
                                }
                            }
                        }
                    }
                    GROUP_NOTES[group]?.let { note ->
                        item(key = "note:$group") {
                            Text(
                                note, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(start = 28.dp, end = 28.dp, top = 10.dp),
                            )
                        }
                    }
                }
            } else {
                item { PageHeader(com.ngoprek.zura.ui.theme.tr("Settings"), onBack = onBack) }
                item {
                    TextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        placeholder = { Text(com.ngoprek.zura.ui.theme.tr("Search settings"), color = zura.textSecondary) },
                        leadingIcon = { Icon(ImageVector.vectorResource(AppIcons.Search), null, tint = zura.accentText) },
                        trailingIcon = { if (query.isNotEmpty()) IconButton(onClick = { query = "" }) { Icon(ImageVector.vectorResource(AppIcons.Close), "Clear") } },
                        shape = CircleShape,
                        colors = TextFieldDefaults.colors(
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .glass(CircleShape, touchResponse = false, role = com.ngoprek.zura.ui.components.GlassRole.LENS),
                    )
                }
                if (q.isNotEmpty()) {
                    val hits = placed.filter {
                        // In English and in the app's language, so a search in either finds it.
                        listOf(it.entry.title, it.entry.summary, it.group, it.category.title)
                            .any { text -> text.contains(q, true) || com.ngoprek.zura.i18n.Tr.t(text).contains(q, true) }
                    }
                    if (hits.isEmpty()) {
                        item { Text(com.ngoprek.zura.i18n.Tr.f("No settings match \"{0}\".", q), color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(24.dp)) }
                    }
                    hits.groupBy { "${it.category.title} · ${it.group}" }.forEach { (where, rows) ->
                        item(key = "hit:$where") { GroupLabel(where) }
                        item(key = "hitcard:$where") {
                            GroupCard {
                                rows.forEachIndexed { i, row ->
                                    if (i > 0) RowDivider()
                                    row.entry.content()
                                }
                            }
                        }
                    }
                } else {
                    SETTINGS_HOME.forEach { (label, keys) ->
                        val cats = keys.mapNotNull { k -> SETTINGS_CATEGORIES.firstOrNull { it.key == k } }
                        item(key = "home:$label") { GroupLabel(label) }
                        item(key = "homecard:$label") {
                            GroupCard {
                                cats.forEachIndexed { i, c ->
                                    if (i > 0) RowDivider()
                                    // Audio sources sits on the main page, just above the sound settings.
                                    if (c.key == "audio") {
                                        NavRow("Audio sources", { sourcesOpen = true }, summary = audioSourcesSummary(), icon = ImageVector.vectorResource(AppIcons.Extension), titleMaxLines = 2, summaryMaxLines = 2)
                                        RowDivider()
                                    }
                                    val summary = if (c.key == "account") {
                                        if (signedIn) account?.name ?: "Signed in to YouTube Music" else "Not signed in"
                                    } else {
                                        c.summary
                                    }
                                    // The account row wears the signed-in Google photo in place of the icon.
                                    val avatar = account?.thumbnailUrl?.takeIf { c.key == "account" && signedIn }
                                    NavRow(
                                        c.title,
                                        { openKey = c.key },
                                        summary = summary,
                                        icon = if (avatar == null) ImageVector.vectorResource(c.iconRes) else null,
                                        dot = c.key == "updates" && updatePending,
                                        badge = if (c.key == "updates") BuildConfig.VERSION_NAME else null,
                                        leading = avatar?.let { url -> { Artwork(url, Modifier.size(28.dp), CircleShape) } },
                                        titleMaxLines = 2,
                                        summaryMaxLines = 2,
                                    )
                                }
                            }
                        }
                    }
                }
                item {
                    Text(
                        com.ngoprek.zura.i18n.Tr.f("ZURA {0} · By Ngoprek Digital", BuildConfig.VERSION_NAME),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(28.dp),
                    )
                }
            }
        }
        }
        }
    }
}

/** What the Audio sources row says: how many lossless sources are on, or that there are none yet. */
@Composable
private fun audioSourcesSummary(): String {
    val addons by com.ngoprek.zura.data.addons.AddonStore.addons.collectAsState()
    val on = addons.count { it.enabled && !it.ownerOff }
    return when {
        addons.isEmpty() -> com.ngoprek.zura.i18n.Tr.t("Add lossless sources and choose their order")
        on == 1 -> com.ngoprek.zura.i18n.Tr.t("1 lossless source on · choose the order")
        else -> com.ngoprek.zura.i18n.Tr.f("{0} lossless sources on · choose the order", on)
    }
}

/** One developer on the About page: the photo, the name under it, and a GitHub badge on the photo's corner — the badge alone is the button, and it opens the profile. */
@Composable
private fun DeveloperCard(name: String, avatarUrl: String, profileUrl: String) {
    val context = LocalContext.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(vertical = 8.dp),
    ) {
        Box {
            Artwork(avatarUrl, Modifier.size(64.dp), CircleShape)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest, CircleShape)
                    .border(2.dp, MaterialTheme.colorScheme.background, CircleShape)
                    .clickable { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, profileUrl.toUri())) } },
            ) {
                Icon(githubLogo, "GitHub", Modifier.size(17.dp), tint = MaterialTheme.colorScheme.onSurface)
            }
        }
        Text(name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 8.dp))
    }
}

/**
 * The About page's Contributors sheet: the repo's contributors, read from
 * GitHub as the sheet opens (see [com.ngoprek.zura.data.Contributors]), one row
 * per person, a tap opening their GitHub profile.
 */
@Composable
private fun ContributorsSheet(onDismiss: () -> Unit) {
    val context = LocalContext.current
    var people by remember { mutableStateOf<List<com.ngoprek.zura.data.Contributors.Person>?>(null) }
    var failed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        val loaded = com.ngoprek.zura.data.Contributors.people()
        if (loaded == null) failed = true else people = loaded
    }
    com.ngoprek.zura.ui.components.FloatingCard(onDismiss = onDismiss, title = "Contributors", icon = ImageVector.vectorResource(AppIcons.People)) {
        val list = people
        when {
            failed -> Text(
                com.ngoprek.zura.i18n.Tr.f("Couldn't load the contributors. Check your connection and try again."),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 14.dp),
            )
            list == null -> Box(Modifier.fillMaxWidth().padding(vertical = 22.dp), contentAlignment = Alignment.Center) {
                androidx.compose.material3.CircularProgressIndicator(Modifier.size(28.dp), strokeWidth = 2.5.dp)
            }
            list.isEmpty() -> Text(
                com.ngoprek.zura.i18n.Tr.f("No contributors yet."),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 14.dp),
            )
            else -> list.forEach { person ->
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Artwork(person.avatarUrl, Modifier.size(44.dp), CircleShape)
                    Text(person.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 14.dp).weight(1f))
                    // Only the GitHub badge is the button, as on the developers' cards above.
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHighest, CircleShape)
                            .clickable { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, person.profileUrl.toUri())) } },
                    ) {
                        Icon(githubLogo, "GitHub", Modifier.size(19.dp), tint = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }
    }
}

/** The last row of a folded subsection: "See more" with how many are tucked away, or "See less". */
@Composable
private fun SeeMoreRow(open: Boolean, hidden: Int, onClick: () -> Unit) {
    val turn by animateFloatAsState(if (open) 180f else 0f, spring(dampingRatio = 1f, stiffness = Spring.StiffnessMediumLow), label = "seeMore")
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(start = 72.dp, end = 24.dp, top = 16.dp, bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            if (open) "See less" else com.ngoprek.zura.i18n.Tr.f("See {0} more", hidden),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f),
        )
        Icon(ImageVector.vectorResource(AppIcons.ExpandMore), null, Modifier.graphicsLayer { rotationZ = turn }, tint = MaterialTheme.colorScheme.primary)
    }
}

/**
 * Puts every setting on its category page, in the order [SETTINGS_CATEGORIES]
 * lists them; one it doesn't name goes under "More" on its old section's page.
 */
private fun place(sections: List<Section>): List<Placed> {
    val byTitle = sections.flatMap { s -> s.entries.map { it to s.title } }.associateBy { it.first.title }
    val used = mutableSetOf<String>()
    val out = mutableListOf<Placed>()
    // Every named setting first, so a page's "More" only gets what no page claims.
    SETTINGS_CATEGORIES.forEach { c ->
        c.groups.forEach { (group, titles) ->
            titles.forEach { t -> byTitle[t]?.let { (e, _) -> out += Placed(e, c, group); used += t } }
        }
    }
    SETTINGS_CATEGORIES.forEach { c ->
        byTitle.values.filter { (e, section) -> e.title !in used && SECTION_HOME[section] == c.key }
            .forEach { (e, _) -> out += Placed(e, c, "More"); used += e.title }
    }
    // Anything left (a section with no page) still shows, on About.
    val about = SETTINGS_CATEGORIES.last()
    byTitle.values.filter { (e, _) -> e.title !in used }.forEach { (e, _) -> out += Placed(e, about, "More") }
    return out
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun settingsSections(
    onOpenEqualizer: () -> Unit,
    onOpenReplay: () -> Unit,
    onOpenWrapped: () -> Unit,
    onSignIn: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenSpotify: () -> Unit,
    onOpenDevices: () -> Unit,
    onOpenDiscord: () -> Unit,
    onOpenConnect: () -> Unit,
    onOpenTelegram: () -> Unit,
    onOpenAmazonImport: () -> Unit,
): List<Section> {
    // Read so a configuration pushed from the dashboard redraws the links below.
    com.ngoprek.zura.data.config.RemoteConfig.state.collectAsState().value
    val links = com.ngoprek.zura.data.config.RemoteConfig.current
    val discord by com.ngoprek.zura.data.discord.DiscordRpc.account.collectAsState()
    val discordOn by com.ngoprek.zura.data.discord.DiscordRpc.enabled.collectAsState()
    val discordStatus by com.ngoprek.zura.data.discord.DiscordRpc.status.collectAsState()
    val discordProblem by com.ngoprek.zura.data.discord.DiscordRpc.problem.collectAsState()
    val signedIn by AccountStore.signedIn.collectAsState()
    val account by AccountStore.account.collectAsState()
    val accounts by AccountStore.accounts.collectAsState()
    val done by Downloads.done.collectAsState(Downloads.doneNow())
    var downloadQualityDialog by remember { mutableStateOf(false) }
    var downloadedPlaybackDialog by remember { mutableStateOf(false) }
    var lyricsSourcesDialog by remember { mutableStateOf(false) }
    var bitPerfectSheet by remember { mutableStateOf(false) }
    var lastFmDialog by remember { mutableStateOf(false) }
    var serverDialog by remember { mutableStateOf(false) }
    var listenBrainzDialog by remember { mutableStateOf(false) }
    var sponsorBlockDialog by remember { mutableStateOf(false) }
    var showLicenses by remember { mutableStateOf(false) }
    if (showLicenses) LicenseReader { showLicenses = false }
    var showOpenSourceLegal by remember { mutableStateOf(false) }
    var showTechnicalInfo by remember { mutableStateOf(false) }
    var showWhatsNew by remember { mutableStateOf(false) }
    var supportDialog by remember { mutableStateOf(false) }
    var contributorsOpen by remember { mutableStateOf(false) }
    var playerStyleDialog by remember { mutableStateOf(false) }
    var automixPerformanceDialog by remember { mutableStateOf(false) }
    var profileDialog by remember { mutableStateOf(false) }
    var appIconDialog by remember { mutableStateOf(false) }
    var fontDialog by remember { mutableStateOf(false) }
    var languageDialog by remember { mutableStateOf(false) }
    var recommenderDialog by remember { mutableStateOf(false) }
    var historyTargetDialog by remember { mutableStateOf(false) }
    var followedDialog by remember { mutableStateOf(false) }
    var hiddenDialog by remember { mutableStateOf(false) }
    val hidden by LibraryStore.hidden.collectAsState()
    val followedArtists by NewReleases.followed.collectAsState()
    val listenBrainz by ListenBrainz.account.collectAsState()
    val listensWaiting by ListenBrainz.queued.collectAsState()
    val musicServer by Subsonic.server.collectAsState()
    val telegram by com.ngoprek.zura.data.telegram.Telegram.state.collectAsState()
    val telegramLibrary by com.ngoprek.zura.data.telegram.Telegram.library.collectAsState()
    var lyricsAnimationDialog by remember { mutableStateOf(false) }
    var dockMotionDialog by remember { mutableStateOf(false) }
    var dockLensDialog by remember { mutableStateOf(false) }
    var pageLayoutDialog by remember { mutableStateOf(false) }
    var choiceMenusDialog by remember { mutableStateOf(false) }
    var artistShadeDialog by remember { mutableStateOf(false) }
    var listBackgroundDialog by remember { mutableStateOf(false) }
    var pageButtonsDialog by remember { mutableStateOf(false) }
    var pageTransitionDialog by remember { mutableStateOf(false) }
    var coverChangeDialog by remember { mutableStateOf(false) }
    var controlStyleDialog by remember { mutableStateOf(false) }
    val lastFm by LastFm.account.collectAsState()
    val scrobblesWaiting by LastFm.queued.collectAsState()
    val lyricsSettings by AppSettings.lyrics.collectAsState()
    var confirmSignOut by remember { mutableStateOf(false) }
    var listenAsOpen by remember { mutableStateOf(false) }
    if (listenAsOpen) ListenAsSheet(
        onDismiss = { listenAsOpen = false },
        onAddAccount = { listenAsOpen = false; onSignIn() },
        onSignOutActive = { confirmSignOut = true },
    )
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val theme by AppSettings.theme.collectAsState()
    val pb by AppSettings.playback.collectAsState()
    val ui by AppSettings.ui.collectAsState()
    val lib by AppSettings.library.collectAsState()
    // What other settings decide, for the rows they make do nothing: those are shown greyed out,
    // with what turns them on, and keep what they're set to for when it does.
    val poster = ui.pageLayout == com.ngoprek.zura.data.settings.PageLayout.POSTER
    val reduced = ui.reduceAnimation
    val appleStyle = ui.playerStyle == PlayerStyle.APPLE_MUSIC
    val amoledPlayer = theme.playerBackground == PlayerBackground.AMOLED
    // The tabs are in a rail down the side in this window (AppRoot picks it the same way), not the dock.
    val railShown = with(androidx.compose.ui.platform.LocalDensity.current) {
        val window = androidx.compose.ui.platform.LocalWindowInfo.current.containerSize
        com.ngoprek.zura.ui.appLayout(window.width.toDp().value.toInt(), window.height.toDp().value.toInt(), hasSong = false, wideLayout = ui.wideLayout).nav == com.ngoprek.zura.ui.NavChrome.RAIL
    }
    val metered = remember { AppSettings.onMeteredNetwork() }
    val savingData by com.ngoprek.zura.data.DataPolicy.now.collectAsState()
    val spotifyConnected by com.ngoprek.zura.ui.spotify.SpotifyConnection.connected.collectAsState()
    val spotifyProblem by com.ngoprek.zura.ui.spotify.SpotifyConnection.problem.collectAsState()
    val spotifySync by com.ngoprek.zura.data.spotify.SpotifySync.status.collectAsState()
    LaunchedEffect(Unit) { withContext(Dispatchers.IO) { com.ngoprek.zura.ui.spotify.SpotifyConnection.refresh() } }
    var qualityDialog by remember { mutableStateOf<Boolean?>(null) } // true = Wi-Fi, false = mobile
    var audioAddons by remember { mutableStateOf(false) }
    if (audioAddons) AudioAddonsSheet { audioAddons = false }
    var folderDialog by remember { mutableStateOf(false) }
    // Outside the sheet: the sheet closes as the picker opens, and the picker's answer still lands.
    val pickMusicFolder = com.ngoprek.zura.ui.library.rememberMusicFolderPicker()
    var cacheBytes by remember { mutableLongStateOf(0L) }
    var message by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) { cacheBytes = withContext(Dispatchers.IO) { AudioCache.usedBytes(context) } }
    var playlistCacheBytes by remember { mutableLongStateOf(0L) }
    LaunchedEffect(lib.cachePlaylists) {
        playlistCacheBytes = if (lib.cachePlaylists) withContext(Dispatchers.IO) { com.ngoprek.zura.data.library.LibraryCache.playlistBytes() } else 0L
    }

    val exporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        scope.launch {
            message = runCatching {
                withContext(Dispatchers.IO) {
                    val doc = buildJsonObject {
                        put("app", "NepTune")
                        put("version", 1)
                        put("settings", AppSettings.exportJson())
                        put("history", History.exportJson())
                        put("library", LibraryStore.exportJson())
                    }
                    context.contentResolver.openOutputStream(uri)?.use { it.write(doc.toString().toByteArray()) }
                }
                "Exported settings, history, likes and playlists."
            }.getOrElse { com.ngoprek.zura.i18n.Tr.f("Export failed: {0}", it.message) }
        }
    }
    val importer = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        scope.launch {
            message = runCatching {
                val doc = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use { AppSettings.json.parseToJsonElement(it.readBytes().decodeToString()) }
                } as? JsonObject ?: error("not a NepTune export")
                doc["settings"]?.let(AppSettings::importJson)
                doc["history"]?.let(History::importJson)
                doc["library"]?.let(LibraryStore::importJson)
                "Imported settings, history, likes and playlists."
            }.getOrElse { com.ngoprek.zura.i18n.Tr.f("Import failed: {0}", it.message) }
        }
    }

    var videoQualityDialog by remember { mutableStateOf<Boolean?>(null) } // true = Wi-Fi, false = mobile
    videoQualityDialog?.let { wifi ->
        ChoiceSheet(
            title = if (wifi) "Video quality on Wi-Fi" else "Video quality on mobile data",
            options = com.ngoprek.zura.data.innertube.VideoQuality.CHOICES,
            selected = if (wifi) pb.wifiVideoQuality else pb.mobileVideoQuality,
            label = { if (it == com.ngoprek.zura.data.innertube.VideoQuality.AUTO) "Auto · follows the connection" else com.ngoprek.zura.data.innertube.VideoQuality.label(it) },
            onSelect = { q -> AppSettings.updatePlayback { com.ngoprek.zura.data.innertube.VideoQuality.withChoice(it, metered = !wifi, rung = q) } },
            onDismiss = { videoQualityDialog = null },
        )
    }
    qualityDialog?.let { wifi ->
        ChoiceSheet(
            title = if (wifi) "Quality on Wi-Fi" else "Quality on mobile data",
            options = AudioQuality.entries,
            selected = if (wifi) pb.wifiQuality else pb.mobileQuality,
            label = { "${it.label} · ${it.summary}" },
            onSelect = { q -> AppSettings.updatePlayback { if (wifi) it.copy(wifiQuality = q) else it.copy(mobileQuality = q) } },
            onDismiss = { qualityDialog = null },
        )
    }
    if (lyricsSourcesDialog) LyricsSourcesDialog(onDismiss = { lyricsSourcesDialog = false })
    if (lastFmDialog) LastFmDialog(onDismiss = { lastFmDialog = false })
    if (serverDialog) ServerDialog(onDismiss = { serverDialog = false })
    if (listenBrainzDialog) ListenBrainzDialog(onDismiss = { listenBrainzDialog = false })
    if (sponsorBlockDialog) SponsorBlockDialog(onDismiss = { sponsorBlockDialog = false })
    if (showWhatsNew) com.ngoprek.zura.ui.components.WhatsNewSheet(
        com.ngoprek.zura.ui.components.WhatsNew.since(null, BuildConfig.VERSION_NAME, BuildConfig.CHANGELOG),
        BuildConfig.VERSION_NAME, onDismiss = { showWhatsNew = false },
    )
    if (supportDialog) com.ngoprek.zura.ui.components.SupportDialog(onDismiss = { supportDialog = false })
    if (contributorsOpen) ContributorsSheet { contributorsOpen = false }
    if (followedDialog) FollowedArtistsDialog(onDismiss = { followedDialog = false })
    if (hiddenDialog) HiddenDialog(onDismiss = { hiddenDialog = false })
    if (appIconDialog) AppIconDialog { appIconDialog = false }
    if (fontDialog) com.ngoprek.zura.ui.theme.FontSettingsSheet { fontDialog = false }
    if (profileDialog) {
        ChoiceSheet(
            title = "Performance profile",
            options = com.ngoprek.zura.data.settings.PerformanceProfile.entries,
            selected = ui.performanceProfile,
            label = { "${it.label} · ${it.summary}" },
            onSelect = { profile ->
                val (newUi, newPb) = com.ngoprek.zura.data.settings.performanceApplied(AppSettings.ui.value, AppSettings.playback.value, profile)
                AppSettings.updateUi { newUi }
                AppSettings.updatePlayback { newPb }
            },
            onDismiss = { profileDialog = false },
        )
    }
    if (automixPerformanceDialog) {
        ChoiceSheet(
            title = "Automix performance",
            options = com.ngoprek.zura.data.settings.AutomixPerformance.entries,
            selected = pb.automixPerformance,
            label = { "${it.label} · ${it.summary}" },
            onSelect = { v -> AppSettings.updatePlayback { it.copy(automixPerformance = v) } },
            onDismiss = { automixPerformanceDialog = false },
        )
    }
    if (playerStyleDialog) {
        ChoiceSheet(
            title = "Player layout",
            options = PlayerStyle.entries,
            selected = ui.playerStyle,
            label = { "${it.label} · ${it.summary}" },
            // The Apple-inspired style is edge-to-edge artwork, so choosing it turns that on; it can be turned off after.
            onSelect = { v -> AppSettings.updateUi { it.copy(playerStyle = v, fullScreenCover = it.fullScreenCover || v == PlayerStyle.APPLE_MUSIC) } },
            onDismiss = { playerStyleDialog = false },
        )
    }
    if (languageDialog) {
        ChoiceSheet(
            title = com.ngoprek.zura.ui.theme.tr("App language"),
            options = com.ngoprek.zura.ui.theme.AppLanguage.entries,
            selected = com.ngoprek.zura.ui.theme.AppLanguages.selected(context),
            label = { it.label },
            onSelect = { language -> languageDialog = false; com.ngoprek.zura.ui.theme.AppLanguages.select(context, language) },
            onDismiss = { languageDialog = false },
        )
    }
    if (historyTargetDialog) {
        ChoiceSheet(
            title = "Sync listening history",
            options = com.ngoprek.zura.data.history.ListeningHistoryTarget.entries,
            selected = pb.listeningHistoryTarget,
            label = { "${it.label} · ${it.summary}" },
            onSelect = { target -> AppSettings.updatePlayback { it.copy(listeningHistoryTarget = target) } },
            onDismiss = { historyTargetDialog = false },
        )
    }
    if (recommenderDialog) {
        ChoiceSheet(
            title = "Recommendations",
            options = Recommender.entries,
            selected = pb.recommender,
            label = { "${it.label} · ${it.summary}" },
            onSelect = { r ->
                com.ngoprek.zura.data.MusicRepository.refreshHomeRecommendations()
                com.ngoprek.zura.ui.ScreenCache.invalidate(com.ngoprek.zura.ui.home.homeCacheKey(r))
                AppSettings.updatePlayback { it.copy(recommender = r) }
            },
            onDismiss = { recommenderDialog = false },
        )
    }
    if (controlStyleDialog && ui.playerStyle != PlayerStyle.APPLE_MUSIC) {
        ChoiceSheet(
            title = "Player buttons",
            options = ControlStyle.entries,
            selected = ui.controlStyle,
            label = { "${it.label} · ${it.summary}" },
            onSelect = { c -> AppSettings.updateUi { it.copy(controlStyle = c) } },
            onDismiss = { controlStyleDialog = false },
        )
    }
    if (dockMotionDialog) {
        ChoiceSheet(
            title = "Dock animation",
            options = DockMotion.entries,
            selected = ui.dockMotion,
            label = { "${it.label} · ${it.summary}" },
            onSelect = { m -> AppSettings.updateUi { it.copy(dockMotion = m) } },
            onDismiss = { dockMotionDialog = false },
        )
    }
    if (dockLensDialog) {
        ChoiceSheet(
            title = "Dock lens",
            options = DockLens.entries,
            selected = ui.dockLens,
            label = { "${it.label} · ${it.summary}" },
            onSelect = { l -> AppSettings.updateUi { it.copy(dockLens = l) } },
            onDismiss = { dockLensDialog = false },
        )
    }
    if (artistShadeDialog) {
        ChoiceSheet(
            title = "Artist page shade",
            options = com.ngoprek.zura.data.settings.ArtistShade.entries,
            selected = ui.artistShade,
            label = { "${com.ngoprek.zura.i18n.Tr.t(it.label)} · ${com.ngoprek.zura.i18n.Tr.t(it.summary)}" },
            onSelect = { m -> AppSettings.updateUi { it.copy(artistShade = m) } },
            onDismiss = { artistShadeDialog = false },
        )
    }
    if (listBackgroundDialog) {
        ChoiceSheet(
            title = "Playlist page background",
            options = com.ngoprek.zura.data.settings.ListBackground.entries,
            selected = ui.listBackground,
            label = { "${com.ngoprek.zura.i18n.Tr.t(it.label)} · ${com.ngoprek.zura.i18n.Tr.t(it.summary)}" },
            onSelect = { m -> AppSettings.updateUi { it.copy(listBackground = m) } },
            onDismiss = { listBackgroundDialog = false },
        )
    }
    if (pageButtonsDialog) {
        ChoiceSheet(
            title = "Page buttons",
            options = com.ngoprek.zura.data.settings.PageButtons.entries,
            selected = ui.pageButtons,
            label = { "${com.ngoprek.zura.i18n.Tr.t(it.label)} · ${com.ngoprek.zura.i18n.Tr.t(it.summary)}" },
            onSelect = { b -> AppSettings.updateUi { it.copy(pageButtons = b) } },
            onDismiss = { pageButtonsDialog = false },
        )
    }
    if (choiceMenusDialog) {
        ChoiceSheet(
            title = "Choice menus",
            options = ChoiceMenuStyle.entries,
            selected = ui.choiceMenus,
            label = { "${it.label} · ${it.summary}" },
            onSelect = { m -> AppSettings.updateUi { it.copy(choiceMenus = m) } },
            onDismiss = { choiceMenusDialog = false },
        )
    }
    if (pageLayoutDialog) {
        ChoiceSheet(
            title = "Page layout",
            options = com.ngoprek.zura.data.settings.PageLayout.entries,
            selected = ui.pageLayout,
            label = { "${it.label} · ${it.summary}" },
            onSelect = { l -> AppSettings.updateUi { it.copy(pageLayout = l) } },
            onDismiss = { pageLayoutDialog = false },
        )
    }
    if (pageTransitionDialog) {
        ChoiceSheet(
            title = "Page transitions",
            options = PageTransition.entries,
            selected = ui.pageTransition,
            label = { "${it.label} · ${it.summary}" },
            onSelect = { t -> AppSettings.updateUi { it.copy(pageTransition = t) } },
            onDismiss = { pageTransitionDialog = false },
        )
    }
    if (coverChangeDialog) {
        ChoiceSheet(
            title = "Song change",
            options = CoverChange.entries,
            selected = ui.coverChange,
            label = { "${it.label} · ${it.summary}" },
            onSelect = { c -> AppSettings.updateUi { it.copy(coverChange = c) } },
            onDismiss = { coverChangeDialog = false },
        )
    }
    if (lyricsAnimationDialog) {
        ChoiceSheet(
            title = "Lyrics animation",
            options = LyricsAnimation.entries,
            selected = ui.lyricsAnimation,
            label = { "${it.label} · ${it.summary}" },
            onSelect = { a -> AppSettings.updateUi { it.copy(lyricsAnimation = a) } },
            onDismiss = { lyricsAnimationDialog = false },
        )
    }
    if (downloadQualityDialog) {
        ChoiceSheet(
            title = "Download quality",
            options = AudioQuality.entries,
            selected = lib.downloadQuality,
            label = { "${it.label} · ${if (it == AudioQuality.MAX) "Lossless from add-ons when available; YouTube fallback" else it.summary}" },
            onSelect = { q -> AppSettings.updateLibrary { it.copy(downloadQuality = q) } },
            onDismiss = { downloadQualityDialog = false },
        )
    }
    if (downloadedPlaybackDialog) {
        val pb by AppSettings.playback.collectAsState()
        ChoiceSheet(
            title = "Stream downloaded songs",
            options = com.ngoprek.zura.data.download.DownloadedPlayback.entries,
            selected = pb.downloadedPlayback,
            label = { "${it.label} · ${it.summary}" },
            onSelect = { c -> AppSettings.updatePlayback { it.withDownloadedPlayback(c) } },
            onDismiss = { downloadedPlaybackDialog = false },
        )
    }
    if (confirmSignOut) {
        FloatingDialog(
            onDismissRequest = { confirmSignOut = false },
            title = { Text("Sign out?") },
            text = { Text("Your likes and playlists on this device stay. YouTube Music stops seeing what you play here.") },
            confirmButton = {
                SheetButton("Sign out", tone = SheetTone.Danger, onClick = {
                    confirmSignOut = false
                    AccountStore.signOut()
                    // Every cookie goes, so Spotify's sign-in is put back afterwards.
                    com.ngoprek.zura.ui.spotify.SpotifyConnection.keepingSpotify { android.webkit.CookieManager.getInstance().removeAllCookies(it) }
                })
            },
            dismissButton = { SheetButton("Cancel", onClick = { confirmSignOut = false }, closes = true) },
        )
    }
    if (folderDialog) {
        var folders by remember { mutableStateOf<List<Pair<String, Int>>>(emptyList()) }
        LaunchedEffect(Unit) { folders = runCatching { LocalMusic.folders(context) }.getOrDefault(emptyList()) }
        // Besides the phone's audio folders: the folder picked through Android's picker (read on
        // its own, without access to every audio file), and a row to pick one.
        // Never one of MediaStore's folders: those don't start with "//".
        val pickedRow = "//picked"
        val pickRow = "//pick"
        ChoiceSheet(
            title = "Local music folder",
            options = listOf<String?>(null) + folders.map { it.first } + listOfNotNull(lib.localTree?.let { pickedRow }) + pickRow,
            selected = if (lib.localTree != null) pickedRow else lib.localFolder,
            label = { f ->
                when (f) {
                    null -> "All audio folders · Every song on the phone"
                    pickRow -> "Choose a folder… · ZURA reads only that folder and its subfolders"
                    pickedRow -> com.ngoprek.zura.i18n.Tr.f("{0} · The folder you picked", lib.localTreeName ?: com.ngoprek.zura.i18n.Tr.t("Picked folder"))
                    else -> {
                        val n = folders.firstOrNull { it.first == f }?.second ?: 0
                        "$f · $n ${if (n == 1) "song" else "songs"}"
                    }
                }
            },
            onSelect = { f ->
                when (f) {
                    pickRow -> pickMusicFolder()
                    pickedRow -> Unit
                    else -> {
                        // One of the phone's own folders: the picked folder steps aside.
                        if (lib.localTree != null) com.ngoprek.zura.data.local.MusicFolder.forget(context)
                        AppSettings.updateLibrary { it.copy(localFolder = f) }
                    }
                }
            },
            onDismiss = { folderDialog = false },
        )
    }
    message?.let { m ->
        FloatingDialog(onDismissRequest = { message = null }, confirmButton = { SheetButton("OK", onClick = { message = null }, closes = true) }, text = { Text(m) })
    }

    return listOf(
        Section(
            "Account",
            listOfNotNull(
                Entry("YouTube Music account", "sign in login google profile switch add youtube") {
                    val active = accounts.firstOrNull { it.active }
                    if (signedIn && active != null) YouTubeMusicHero(active.name, active.email, active.thumbnailUrl, onSignIn)
                    else YouTubeMusicHero(null, null, null, onSignIn)
                },
                if (signedIn) {
                    Entry("Listen as", "listen as brand channel profile personal switch identity library") {
                        val listeningAs by AccountStore.listeningAs.collectAsState()
                        val own = accounts.firstOrNull { it.active }?.name.orEmpty()
                        val who = listeningAs ?: own.ifBlank { com.ngoprek.zura.i18n.Tr.t("Your own profile") }
                        // The accounts signed in here live in this page now, with their profiles.
                        val summary = if (accounts.size > 1) com.ngoprek.zura.i18n.Tr.f("{0} · {1} accounts", who, accounts.size) else who
                        NavRow("Listen as", { listenAsOpen = true }, summary = summary, icon = ImageVector.vectorResource(AppIcons.AccountCircle))
                    }
                } else null,
                if (signedIn) {
                    Entry("Add another account", "add switch google account multiple") {
                        NavRow("Add another account", onSignIn, summary = "Switch between YouTube Music accounts", icon = ImageVector.vectorResource(AppIcons.PersonAdd))
                    }
                } else null,
                Entry("Spotify account", "spotify connect sign in login account playlists library sync disconnect canvas video loop likes mixes") {
                    ServiceRow(
                        ServiceKind.Spotify, "Spotify",
                        connectedAs = if (spotifyConnected) "Connected" else null,
                        detail = when {
                            !spotifyConnected -> spotifyProblem?.let { com.ngoprek.zura.i18n.Tr.f("{0}. Sign in again", it) } ?: com.ngoprek.zura.i18n.Tr.t("Your playlists in Library, each song's Canvas, and mixes made for you")
                            spotifySync.running && spotifySync.error != null -> "Connection interrupted. Retrying…"
                            spotifySync.running && spotifySync.current != null -> com.ngoprek.zura.i18n.Tr.f("Bringing over {0} ({1} of {2})", spotifySync.current, spotifySync.index, spotifySync.count)
                            spotifySync.running -> "Reading your Spotify library…"
                            spotifySync.error != null -> com.ngoprek.zura.i18n.Tr.f("{0}. Tap Sync now to try again", spotifySync.error)
                            else -> "Playlists in Library. Playback uses YouTube Music"
                        },
                        onClick = {
                            if (spotifyConnected) { if (!spotifySync.running) com.ngoprek.zura.ui.spotify.SpotifyConnection.checkPlaylists(withMixes = true) }
                            else context.startActivity(android.content.Intent(context, com.ngoprek.zura.ui.spotify.SpotifyConnectActivity::class.java))
                        },
                        actions = listOf(
                            ServiceAction(if (spotifySync.running) "Syncing…" else "Sync now") { if (!spotifySync.running) com.ngoprek.zura.ui.spotify.SpotifyConnection.checkPlaylists(withMixes = true) },
                            ServiceAction("Disconnect", danger = true) { com.ngoprek.zura.ui.spotify.SpotifyConnection.disconnect() },
                        ),
                        chevron = false,
                    )
                },
                Entry("Link a device", "tv television web browser computer cast speaker chromecast watch wear together qr pairing sign in with your phone platforms") {
                    NavRow("Link a device", onOpenDevices, summary = "Sign in your TV, the web player, speakers and more", leading = { ServiceMark(ServiceKind.Devices) })
                },
                Entry("Your devices", "connect devices watch wear computer web player remote control move music pair") {
                    NavRow("Your devices", onOpenConnect, summary = "See and control what plays on your computer and watch", leading = { ServiceMark(ServiceKind.Devices) })
                },
                Entry("Open YouTube Music links", "open links shared share music.youtube.com youtube music default app supported links verified browser handle") {
                    // Only the listener can turn this on, in Android's own page; the row says where it stands
                    // and reads it again on the way back from that page.
                    var linksOn by remember { mutableStateOf(com.ngoprek.zura.ui.LinkHandling.enabled(context)) }
                    LifecycleResumeEffect(Unit) {
                        linksOn = com.ngoprek.zura.ui.LinkHandling.enabled(context)
                        onPauseOrDispose { }
                    }
                    val open = { com.ngoprek.zura.ui.LinkHandling.openSettings(context) }
                    val icon = ImageVector.vectorResource(AppIcons.Link)
                    when (val on = linksOn) {
                        null -> NavRow("Open YouTube Music links", open, summary = "Android asks which app opens a link. Choose ZURA, then Always", icon = icon)
                        else -> ToggleRow(
                            "Open YouTube Music links", on, { _ -> open() },
                            summary = if (on) "YouTube Music links open in ZURA" else "Turn on Open supported links, then add music.youtube.com",
                            icon = icon,
                        )
                    }
                },
                if (signedIn) {
                    Entry("Sign out", "logout account") {
                        CentredAction(if (accounts.size > 1) "Sign out of this account" else "Sign out", danger = true) { confirmSignOut = true }
                    }
                } else null,
            ),
        ),
        Section(
            "Import data",
            listOf(
                Entry("Amazon Music", "amazon music import history saved songs followed artists playlists metadata personal data backup zip") {
                    ServiceRow(
                        ServiceKind.AmazonMusic, "Amazon Music",
                        connectedAs = null,
                        detail = "Import Amazon Music metadata from Personal Data backup",
                        onClick = onOpenAmazonImport,
                        trailing = { ServicePill("Instructions", onOpenAmazonImport) },
                        chevron = false,
                    )
                },
            ),
        ),
        Section(
            "Audio quality",
            listOfNotNull(
                // The two look alike; the one for the network in use now says so.
                Entry("On Wi-Fi", "stream quality bitrate") {
                    NavRow("On Wi-Fi", { qualityDialog = true }, summary = if (!metered) "In use now" else null, icon = ImageVector.vectorResource(AppIcons.Wifi), value = pb.wifiQuality.label)
                },
                Entry("On mobile data", "stream quality bitrate cellular") {
                    NavRow("On mobile data", { qualityDialog = false }, summary = if (metered) "In use now" else null, icon = ImageVector.vectorResource(AppIcons.NetworkCell), value = pb.mobileQuality.label)
                },
                Entry("Output precision", "16-bit 32-bit float sample rate") {
                    SettingRow("Output precision", summary = outputSummary(context, pb.floatOutput), icon = ImageVector.vectorResource(AppIcons.GraphicEq), beta = true, below = {
                        PillSegmented(listOf(false, true), pb.floatOutput, { if (it) "32-bit float" else "16-bit PCM" }, { v -> AppSettings.updatePlayback { it.copy(floatOutput = v) } })
                        Text(
                            "Float keeps hi-res files in 32-bit all the way to the output, effects included. 16-bit is dithered once, after the effects. Takes effect after a restart.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    })
                },
                Entry("Lossless streaming", "flac lossless addons") {
                    ToggleRow("Lossless at other quality levels", pb.losslessStreaming, { v -> AppSettings.updatePlayback { it.copy(losslessStreaming = v) } }, summary = "Checks your add-ons at other quality levels too", icon = ImageVector.vectorResource(AppIcons.HighQuality))
                },
                Entry("Unmetered networks only", "flac saavn mobile wifi data") {
                    ToggleRow("Unmetered networks only", pb.losslessWifiOnly, { v -> AppSettings.updatePlayback { it.copy(losslessWifiOnly = v) } }, summary = "Uses YouTube on mobile data, even with Lossless on", icon = ImageVector.vectorResource(AppIcons.Wifi))
                },
                Entry("Not on the phone's speaker", "flac lossless speaker headphones bluetooth output") {
                    ToggleRow("Not on the phone's speaker", pb.losslessOffSpeaker, { v -> AppSettings.updatePlayback { it.copy(losslessOffSpeaker = v) } }, summary = "When on, the phone's own speaker plays YouTube even with Lossless selected. Headphones, Bluetooth, USB and other outputs still get FLAC", icon = ImageVector.vectorResource(AppIcons.HighQuality))
                },
                // On the main Settings page; here only so searching finds it.
                Entry("Audio sources", "audio add-ons addons source URL manifest order priority lossless flac high res") {
                    NavRow("Audio sources", { audioAddons = true }, summary = audioSourcesSummary(), icon = ImageVector.vectorResource(AppIcons.Extension))
                },
                Entry("Bit-perfect output", "dac exclusive mode usb audio player pro hiby passthrough hi-fi audiophile mixer bypass sample rate switching direct driver aaudio built-in") {
                    val usb by BitPerfectUsb.status.collectAsState()
                    val direct by com.ngoprek.zura.playback.nativeout.UsbDirect.status.collectAsState()
                    val mode = pb.bitPerfectMode
                    NavRow(
                        "Bit-perfect output",
                        { bitPerfectSheet = true },
                        summary = when (val s = usb) {
                            is BitPerfectUsb.Status.Active -> com.ngoprek.zura.i18n.Tr.f("{0}: {1} at {2} kHz, bit for bit", s.device, s.format.ifEmpty { "${s.bits}-bit" }, s.sampleRate / 1000.0)
                            is BitPerfectUsb.Status.NoMatch -> com.ngoprek.zura.i18n.Tr.f("The DAC has no bit-perfect mode for {0} kHz, so this song goes through Android's mixer", s.sampleRate / 1000.0)
                            else -> when (val d = direct) {
                                is com.ngoprek.zura.playback.nativeout.UsbDirect.Status.NeedsPermission -> com.ngoprek.zura.i18n.Tr.f("Tap to allow {0}", d.device)
                                is com.ngoprek.zura.playback.nativeout.UsbDirect.Status.Failed -> "${d.device}: ${d.why}"
                                com.ngoprek.zura.playback.nativeout.UsbDirect.Status.NoDac -> "Plug in a USB DAC and the music moves to it"
                                else -> mode.summary
                            }
                        },
                        icon = ImageVector.vectorResource(AppIcons.Usb),
                        value = mode.label,
                    )
                    if (bitPerfectSheet) BitPerfectSheet(mode, onDismiss = { bitPerfectSheet = false })
                },
                Entry("System audio effects", "dolby atmos soundalive equalizer device effects") {
                    ToggleRow("System audio effects", pb.systemEffects, { v -> AppSettings.updatePlayback { it.copy(systemEffects = v) } }, summary = "Lets your phone's sound effects process playback", icon = ImageVector.vectorResource(AppIcons.SurroundSound))
                },
                Entry("Background playback", "battery optimization doze killed stops samsung") {
                    val ignoring = remember { context.getSystemService(PowerManager::class.java)?.isIgnoringBatteryOptimizations(context.packageName) == true }
                    NavRow(
                        "Background playback",
                        { runCatching { context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) } },
                        summary = if (ignoring) "Unrestricted: music keeps playing with the screen off" else "Restricted: if playback stops in the background, set ZURA to Unrestricted",
                        icon = ImageVector.vectorResource(AppIcons.BatteryChargingFull),
                    )
                },
                Entry("Prefer USB DAC", "external dac usb audio") {
                    ToggleRow("Prefer USB DAC", pb.preferUsbDac, { v -> AppSettings.updatePlayback { it.copy(preferUsbDac = v) } }, summary = "Send audio to a USB DAC whenever one is plugged in", icon = ImageVector.vectorResource(AppIcons.Usb), beta = true)
                },
            ),
        ),
        Section(
            "Playback",
            listOfNotNull(
                Entry("Loudness normalization", "volume level") {
                    ToggleRow("Loudness normalization", pb.loudnessNormalization, { v -> AppSettings.updatePlayback { it.copy(loudnessNormalization = v) } }, summary = "Keeps every song at one steady volume", icon = ImageVector.vectorResource(AppIcons.VolumeUp))
                },
                if (pb.loudnessNormalization) Entry("Volume level", "loud louder quiet normal volume level loudness target boost") {
                    SettingRow("Volume level", summary = pb.volumeLevel.summary, icon = ImageVector.vectorResource(AppIcons.VolumeUp), below = {
                        PillSegmented(VolumeLevel.entries, pb.volumeLevel, { it.label }, { v -> AppSettings.updatePlayback { it.copy(volumeLevel = v) } })
                    })
                } else null,
                if (pb.loudnessNormalization) Entry("Normalize on the phone speaker", "loudness volume speaker louder quiet normalization level") {
                    ToggleRow(
                        "Normalize on the phone speaker",
                        pb.normalizeOnSpeaker,
                        { v -> AppSettings.updatePlayback { it.copy(normalizeOnSpeaker = v) } },
                        summary = if (pb.normalizeOnSpeaker) "Songs are levelled on the speaker too, which turns loud ones down"
                        else "Off: the speaker never turns a song down, only lifts quiet ones; headphones and Bluetooth are fully levelled",
                        icon = ImageVector.vectorResource(AppIcons.Speaker),
                    )
                } else null,
                Entry("Data saver", "data saver usage mobile data cellular metered hotspot megabytes buffer pause preload save internet") {
                    SettingRow(
                        "Data saver",
                        summary = pb.dataSaver.summary,
                        icon = ImageVector.vectorResource(AppIcons.NetworkCell),
                        trailing = if (savingData) {
                            { Text(com.ngoprek.zura.ui.theme.tr("In use now"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary) }
                        } else null,
                        below = {
                            PillSegmented(com.ngoprek.zura.data.settings.DataSaver.entries, pb.dataSaver, { it.label }, { v -> AppSettings.updatePlayback { it.copy(dataSaver = v) } })
                        },
                    )
                },
                Entry("Preload upcoming songs", "latency fast skip instant buffer lossless flac data") {
                    ToggleRow("Preload upcoming songs", pb.preloadUpcoming, { v -> AppSettings.updatePlayback { it.copy(preloadUpcoming = v) } }, summary = "Readies the next two songs so they start instantly", icon = ImageVector.vectorResource(AppIcons.Speed))
                },
                if (pb.preloadUpcoming) Entry("Preload whole lossless songs", "preload lossless flac data wifi unmetered buffer") {
                    SettingRow("Preload whole lossless songs", summary = pb.losslessPreload.summary, icon = ImageVector.vectorResource(AppIcons.HighQuality), below = {
                        PillSegmented(com.ngoprek.zura.data.settings.LosslessPreload.entries, pb.losslessPreload, { it.label }, { v -> AppSettings.updatePlayback { it.copy(losslessPreload = v) } })
                    })
                } else null,
                if (pb.preloadUpcoming) Entry("Boost preloading on Wi-Fi", "preload wifi unmetered buffer performance speed") {
                    ToggleRow(
                        "Boost preloading on Wi-Fi",
                        pb.preloadBoostOnWifi,
                        { v -> AppSettings.updatePlayback { it.copy(preloadBoostOnWifi = v) } },
                        summary = "Buffers ahead and readies 3 songs early on Wi-Fi",
                        icon = ImageVector.vectorResource(AppIcons.Wifi),
                        enabled = pb.dataSaver != com.ngoprek.zura.data.settings.DataSaver.ALWAYS,
                        disabledReason = "Off while Data saver is set to Always",
                    )
                } else null,
                Entry("Upgrade quality while playing", "better stream premium 256 opus swap") {
                    ToggleRow("Upgrade quality while playing", pb.qualityUpgrade, { v -> AppSettings.updatePlayback { it.copy(qualityUpgrade = v) } }, summary = "Switches to a better stream mid-song when one appears", icon = ImageVector.vectorResource(AppIcons.HighQuality), beta = true)
                },
                Entry("Video mode", "video music video watch song video switch player") {
                    ToggleRow("Video mode", pb.videoModeEnabled, { v -> AppSettings.updatePlayback { it.copy(videoModeEnabled = v) } }, summary = "Adds a Song / Video switch to the player", icon = ImageVector.vectorResource(AppIcons.PlayCircle), beta = true)
                },
                if (pb.videoModeEnabled) Entry("Grow video while playing", "video grow fill cover expand playing full") {
                    ToggleRow("Grow video while playing", ui.videoGrow, { v -> AppSettings.updateUi { it.copy(videoGrow = v) } }, summary = "While a video plays, it expands to the edges of the screen after 3 seconds, and shrinks back when paused", icon = ImageVector.vectorResource(AppIcons.Fullscreen), beta = true)
                } else null,
                if (pb.videoModeEnabled) Entry("Video takes the screen", "video takes screen controls hide focus playing title") {
                    ToggleRow("Video takes the screen", ui.videoFocus, { v -> AppSettings.updateUi { it.copy(videoFocus = v) } }, summary = "While a video plays, the controls slide down after a few seconds, leaving the title. Swipe up or tap to bring them back.", icon = ImageVector.vectorResource(AppIcons.Animation), beta = true)
                } else null,
                if (pb.videoModeEnabled) Entry("Lyrics line stays", "video lyrics line stays title controls screen") {
                    ToggleRow("Lyrics line stays", ui.videoLyricsLine, { v -> AppSettings.updateUi { it.copy(videoLyricsLine = v) } }, summary = "While a video takes the screen, the current lyrics line stays under the title instead of sliding away with the controls.", icon = ImageVector.vectorResource(AppIcons.Lyrics),
                        enabled = ui.videoFocus && !reduced, disabledReason = if (reduced) "Off while Reduce animation is on" else "Only with Video takes the screen on")
                } else null,
                if (pb.videoModeEnabled) Entry("Video quality on Wi-Fi", "music video resolution 1080p 720p hd size") {
                    NavRow("Video quality on Wi-Fi", { videoQualityDialog = true }, summary = if (!metered) "In use now" else null, icon = ImageVector.vectorResource(AppIcons.Wifi), value = com.ngoprek.zura.data.innertube.VideoQuality.label(pb.wifiVideoQuality))
                } else null,
                if (pb.videoModeEnabled) Entry("Video quality on mobile data", "music video resolution 480p 360p size cellular") {
                    NavRow("Video quality on mobile data", { videoQualityDialog = false }, summary = if (metered) "In use now" else null, icon = ImageVector.vectorResource(AppIcons.NetworkCell), value = com.ngoprek.zura.data.innertube.VideoQuality.label(pb.mobileVideoQuality))
                } else null,
                Entry("Automix", "auto mix dj blend beat transition seamless") {
                    ToggleRow(
                        "Automix",
                        pb.automix,
                        { v -> AppSettings.updatePlayback { it.copy(automix = v) } },
                        summary = if (pb.automix) "Each song blends into the next where it suits them: across a fade-out, on the beat, trading the bass over"
                        else "Off: songs end and start as set below",
                        icon = ImageVector.vectorResource(AppIcons.AutoAwesome),
                        beta = true,
                    )
                },
                if (pb.automix) Entry("Automix performance", "automix threads analysis speed battery heat efficient balanced performance") {
                    NavRow("Automix performance", { automixPerformanceDialog = true }, summary = pb.automixPerformance.summary, icon = ImageVector.vectorResource(AppIcons.Speed), value = pb.automixPerformance.label)
                } else null,
                if (pb.automix) Entry("Automix length", "automix blend length seconds long short auto duration") {
                    SettingRow(
                        "Automix length",
                        summary = if (pb.automixSeconds == 0) "Auto: each blend lasts as long as suits the two songs"
                        else com.ngoprek.zura.i18n.Tr.f("Each blend lasts about {0} s, kept to whole bars", pb.automixSeconds),
                        icon = ImageVector.vectorResource(AppIcons.Timer),
                        below = {
                            PillSegmented(
                                com.ngoprek.zura.data.settings.AUTOMIX_LENGTHS, pb.automixSeconds,
                                { if (it == 0) "Auto" else com.ngoprek.zura.i18n.Tr.f("{0} s", it) },
                                { v -> AppSettings.updatePlayback { it.copy(automixSeconds = v) } },
                            )
                        },
                    )
                } else null,
                if (pb.automix) Entry("Tempo match", "automix tempo bpm speed stretch beat match sync gentle full") {
                    SettingRow("Tempo match", summary = pb.tempoMatch.summary, icon = ImageVector.vectorResource(AppIcons.Speed), below = {
                        PillSegmented(com.ngoprek.zura.data.settings.TempoMatch.entries, pb.tempoMatch, { it.label }, { v -> AppSettings.updatePlayback { it.copy(tempoMatch = v) } })
                    })
                } else null,
                if (pb.automix) Entry("Always mix", "automix unsure analysis clash key beat force blend") {
                    ToggleRow(
                        "Always mix",
                        pb.automixAlwaysMix,
                        { v -> AppSettings.updatePlayback { it.copy(automixAlwaysMix = v) } },
                        summary = if (pb.automixAlwaysMix) "Blends in full even when the keys clash or the beat isn't clear"
                        else "Off: where Automix is unsure of the songs, it keeps the blend short",
                        icon = ImageVector.vectorResource(AppIcons.AutoAwesome),
                    )
                } else null,
                Entry("Crossfade", "fade blend transition overlap") {
                    SettingRow(
                        "Crossfade",
                        summary = when {
                            pb.crossfadeSeconds == 0 -> "Off: songs play back to back"
                            else -> com.ngoprek.zura.i18n.Tr.f("Blend each song into the next over {0} s", pb.crossfadeSeconds)
                        },
                        icon = ImageVector.vectorResource(AppIcons.Animation),
                        enabled = !pb.automix,
                        disabledReason = "Automix is choosing how long each blend lasts",
                        below = {
                            Slider(
                                value = pb.crossfadeSeconds.toFloat(),
                                onValueChange = { v -> AppSettings.updatePlayback { it.copy(crossfadeSeconds = v.toInt()) } },
                                valueRange = 0f..12f,
                                steps = 11,
                            )
                        },
                    )
                },
                if (pb.automix || pb.crossfadeSeconds > 0) Entry("Keep albums gapless", "gapless album live continuous mix crossfade automix order") {
                    ToggleRow(
                        "Keep albums gapless",
                        pb.gaplessAlbums,
                        { v -> AppSettings.updatePlayback { it.copy(gaplessAlbums = v) } },
                        summary = if (pb.gaplessAlbums) "An album played in its order runs on as recorded, never blended"
                        else "Off: songs from one album blend like any others",
                        icon = ImageVector.vectorResource(AppIcons.Album),
                    )
                } else null,
                Entry("Fade on pause and skip", "fade pause play skip resume smooth volume ease") {
                    ToggleRow(
                        "Fade on pause and skip",
                        pb.transportFade,
                        { v -> AppSettings.updatePlayback { it.copy(transportFade = v) } },
                        summary = when {
                            !pb.transportFade -> "Off: pause, play and skips act at once"
                            pb.automix || pb.crossfadeSeconds > 0 -> "Pause and play ease out and in; a skip blends into the next song"
                            else -> "Pause, play and skips ease the sound out and in"
                        },
                        icon = ImageVector.vectorResource(AppIcons.VolumeUp),
                    )
                },
                if (pb.transportFade) Entry("Fade length", "fade pause skip length seconds") {
                    val ms = pb.transportFadeMs.coerceIn(com.ngoprek.zura.data.settings.TRANSPORT_FADE_MIN_MS, com.ngoprek.zura.data.settings.TRANSPORT_FADE_MAX_MS)
                    SettingRow(
                        "Fade length",
                        summary = com.ngoprek.zura.i18n.Tr.f("Each fade lasts {0} s", fadeSeconds(ms)),
                        icon = ImageVector.vectorResource(AppIcons.Timer),
                        below = {
                            Slider(
                                value = ms.toFloat(),
                                onValueChange = { v -> AppSettings.updatePlayback { it.copy(transportFadeMs = (v / 100f).roundToInt() * 100) } },
                                valueRange = com.ngoprek.zura.data.settings.TRANSPORT_FADE_MIN_MS.toFloat()..com.ngoprek.zura.data.settings.TRANSPORT_FADE_MAX_MS.toFloat(),
                                // 0.1 s steps.
                                steps = (com.ngoprek.zura.data.settings.TRANSPORT_FADE_MAX_MS - com.ngoprek.zura.data.settings.TRANSPORT_FADE_MIN_MS) / 100 - 1,
                            )
                        },
                    )
                } else null,
                Entry("Skip silence", "gaps") {
                    ToggleRow("Skip silence", pb.skipSilence, { v -> AppSettings.updatePlayback { it.copy(skipSilence = v) } }, summary = "Trim gaps longer than a second", icon = ImageVector.vectorResource(AppIcons.SpaceBar))
                },
                Entry("Clarity", "studio master clarity presence air bass clear enhance") {
                    ToggleRow("Clarity", pb.clarity, { v -> AppSettings.updatePlayback { it.copy(clarity = v) } }, summary = "Firmer bass and clearer sound at the same loudness", icon = ImageVector.vectorResource(AppIcons.AutoAwesome), beta = true)
                },
                Entry("Spatial audio", "stereo widen immersive") {
                    ToggleRow("Spatial audio", pb.spatialAudio, { v -> AppSettings.updatePlayback { it.copy(spatialAudio = v) } }, summary = "Widens stereo tracks for a more open sound", icon = ImageVector.vectorResource(AppIcons.SurroundSound), beta = true)
                },
                Entry("Equalizer", "eq bands tone balance bass treble") {
                    NavRow("Equalizer", onOpenEqualizer, summary = "Fifteen bands, tone and balance", icon = ImageVector.vectorResource(AppIcons.Equalizer))
                },
                Entry("Autoplay", "radio continue") {
                    ToggleRow("Autoplay", pb.autoplay, AppSettings::setAutoplay, summary = "Keep playing similar songs when the queue ends", icon = ImageVector.vectorResource(AppIcons.PlaylistPlay))
                },
                Entry("Recommendations", "recommendation engine spotify jiosaavn saavn youtube music radio suggestions similar songs") {
                    NavRow(
                        "Recommendations",
                        { recommenderDialog = true },
                        summary = "Whose picks autoplay and Home recommendations use",
                        icon = ImageVector.vectorResource(AppIcons.AutoAwesome),
                        value = pb.recommender.label,
                    )
                },
                Entry("Sync listening history", "youtube account privacy sync spotify history") {
                    NavRow("Sync listening history", { historyTargetDialog = true },
                        summary = "YouTube Music needs sign-in. Spotify doesn't accept outside plays",
                        icon = ImageVector.vectorResource(AppIcons.History), value = pb.listeningHistoryTarget.label)
                },
                Entry("Pause account sync", "private pause youtube spotify history recommendations") {
                    ToggleRow("Pause account sync", pb.pauseListeningHistory,
                        { v -> AppSettings.updatePlayback { it.copy(pauseListeningHistory = v) } },
                        summary = "Pauses sharing your listens with YouTube Music",
                        icon = ImageVector.vectorResource(AppIcons.History))
                },
                Entry("Listens from YouTube Music", "import sync history youtube music other apps outside recents") {
                    ToggleRow("Listens from YouTube Music", pb.importAccountHistory,
                        { v -> AppSettings.updatePlayback { it.copy(importAccountHistory = v) }; if (v) com.ngoprek.zura.data.history.AccountHistory.syncSoon(force = true) },
                        summary = "Shows plays from your account's other apps in your history",
                        icon = ImageVector.vectorResource(AppIcons.History))
                },
                Entry("Don't repeat songs in current session", "autoplay duplicates") {
                    ToggleRow("Don't repeat songs in current session", pb.noRepeatInSession, { v -> AppSettings.updatePlayback { it.copy(noRepeatInSession = v) } }, summary = "Autoplay won't add a song already played or queued this session", icon = ImageVector.vectorResource(AppIcons.History))
                },
                Entry("Songs, not music videos", "audio only music video version omv atv song video switch") {
                    ToggleRow("Songs, not music videos", pb.songsOnly, { v -> AppSettings.updatePlayback { it.copy(songsOnly = v) } },
                        summary = "Plays one version of each song in radio and mixes",
                        icon = ImageVector.vectorResource(AppIcons.MusicNote))
                },
                Entry("Smart shuffle", "shuffle similar songs mix recommendations playlist album sparkle") {
                    ToggleRow("Smart shuffle", pb.smartShuffle, { v -> AppSettings.updatePlayback { it.copy(smartShuffle = v) } }, summary = "Mixes in a similar song after every four", icon = ImageVector.vectorResource(AppIcons.AutoAwesome))
                },
                Entry("Hidden songs and artists", "not interested don't play hide block artist unhide suggestions") {
                    val count = hidden.songs.size + hidden.artists.size
                    NavRow(
                        "Hidden songs and artists",
                        { hiddenDialog = true },
                        summary = if (count == 0) "Kept out of autoplay, radio and Home. Nothing hidden yet"
                        else listOfNotNull(
                            hidden.songs.size.takeIf { it > 0 }?.let { if (it == 1) "1 song" else com.ngoprek.zura.i18n.Tr.f("{0} songs", it) },
                            hidden.artists.size.takeIf { it > 0 }?.let { if (it == 1) "1 artist" else com.ngoprek.zura.i18n.Tr.f("{0} artists", it) },
                        ).joinToString(" and ") + " kept out of suggestions",
                        icon = ImageVector.vectorResource(AppIcons.VisibilityOff),
                    )
                },
                Entry("Resume when headphones connect", "bluetooth headset wired auto play resume connect car") {
                    ToggleRow("Resume when headphones connect", pb.resumeOnConnect, { v -> AppSettings.updatePlayback { it.copy(resumeOnConnect = v) } }, summary = "Resumes playing when headphones or Bluetooth connect", icon = com.ngoprek.zura.ui.player.PlayerIcons.Headphones)
                },
                Entry("Resume after other apps", "resume reels shorts instagram tiktok video interrupted focus auto play again") {
                    ToggleRow("Resume after other apps", pb.resumeAfterOtherApps, { v -> AppSettings.updatePlayback { it.copy(resumeAfterOtherApps = v) } }, summary = "Plays again when a video or another app stops using the sound", icon = ImageVector.vectorResource(AppIcons.PlayArrow))
                },
                Entry("Pause at zero volume", "mute volume down silent") {
                    ToggleRow("Pause at zero volume", pb.pauseAtZeroVolume, { v -> AppSettings.updatePlayback { it.copy(pauseAtZeroVolume = v) } }, summary = "Pauses at zero volume and resumes when it rises", icon = ImageVector.vectorResource(AppIcons.VolumeOff))
                },
                Entry("SponsorBlock", "sponsorblock skip sponsor intro outro non-music talking music video segments") {
                    ToggleRow("Skip non-music parts", pb.sponsorBlock, { v -> AppSettings.updatePlayback { it.copy(sponsorBlock = v) } }, summary = "Skips talking and sponsors in music videos", icon = ImageVector.vectorResource(AppIcons.FastForward))
                },
                if (pb.sponsorBlock) Entry("SponsorBlock categories", "sponsorblock skip categories") {
                    NavRow("What to skip", { sponsorBlockDialog = true }, summary = pb.sponsorBlockCategories.mapNotNull { SponsorBlock.CATEGORIES[it]?.label }.joinToString().ifEmpty { "Nothing" }, icon = ImageVector.vectorResource(AppIcons.FastForward))
                } else null,
                Entry("Stop music on close from recents", "swipe away") {
                    ToggleRow("Stop music on close from recents", pb.stopOnTaskRemoved, { v -> AppSettings.updatePlayback { it.copy(stopOnTaskRemoved = v) } }, summary = "Stops playback when swiped away from recent apps", icon = ImageVector.vectorResource(AppIcons.MusicOff))
                },
                Entry("Listen over other apps", "recognize recognise shazam what's this song name that song identify overlay display over other apps quick settings tile widget shortcut") {
                    // On only while NepTune may display over other apps; turning it on asks Android for that.
                    var allowed by remember { mutableStateOf(com.ngoprek.zura.widget.RecognizeOverlay.allowed(context)) }
                    LifecycleResumeEffect(Unit) {
                        allowed = com.ngoprek.zura.widget.RecognizeOverlay.allowed(context)
                        com.ngoprek.zura.widget.RecognizeWidget.refresh(context)
                        onPauseOrDispose { }
                    }
                    ToggleRow("Listen over other apps", ui.recognizeOverApps && allowed, { v ->
                        AppSettings.updateUi { it.copy(recognizeOverApps = v) }
                        if (v && !com.ngoprek.zura.widget.RecognizeOverlay.allowed(context)) {
                            runCatching { context.startActivity(com.ngoprek.zura.lyrics.FloatingLyrics.permissionIntent(context).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)) }
                        }
                        com.ngoprek.zura.widget.RecognizeWidget.refresh(context)
                    }, summary = "\"What's this song?\" from Quick Settings, the widget or the icon listens in a small card, and the app on screen keeps playing", icon = ImageVector.vectorResource(AppIcons.Mic))
                },
            ),
        ),
        Section(
            "Appearance",
            listOfNotNull(
                Entry("App language", "language locale hindi punjabi english भाषा ਭਾਸ਼ਾ") {
                    NavRow("App language", { languageDialog = true }, icon = ImageVector.vectorResource(AppIcons.Language),
                        value = com.ngoprek.zura.ui.theme.AppLanguages.selected(context).label)
                },
                Entry("App icon", "launcher icon design glass pearl midnight rose sunset ocean aurora gold neon") {
                    NavRow("App icon", { appIconDialog = true }, summary = "Choose the ZURA icon on your home screen", icon = ImageVector.vectorResource(AppIcons.Palette))
                },
                Entry("Fonts & readability", "font typeface text weight bold thin ttf otf import custom") {
                    NavRow("Fonts & readability", { fontDialog = true }, summary = "Text weight and custom font readability", icon = ImageVector.vectorResource(AppIcons.TextFields), value = theme.font.label)
                },
                Entry("Player beside the page", "tablet foldable large screen side pane docked player split landscape") {
                    ToggleRow(
                        "Player beside the page",
                        ui.sidePlayer,
                        { v -> AppSettings.updateUi { it.copy(sidePlayer = v) } },
                        summary = "On large screens, the player stays open on the right while music plays",
                        icon = ImageVector.vectorResource(AppIcons.VerticalSplit),
                        enabled = ui.wideLayout,
                        disabledReason = "Only with Wide-screen layout on",
                    )
                },
                Entry("Opening animation", "splash start launch intro logo optical reveal") {
                    ToggleRow(
                        "Opening animation",
                        ui.openingAnimation,
                        { v -> AppSettings.updateUi { it.copy(openingAnimation = v) } },
                        summary = "Plays the ZURA Optical Reveal when the app starts",
                        icon = ImageVector.vectorResource(AppIcons.AutoAwesome),
                        enabled = !reduced,
                        disabledReason = "Off while Reduce animation is on",
                    )
                },
                Entry("Double-tap to skip 10 seconds", "double tap cover seek forward back rewind ten seconds gesture") {
                    ToggleRow("Double-tap to skip 10 seconds", ui.doubleTapSeek, { v -> AppSettings.updateUi { it.copy(doubleTapSeek = v) } }, summary = "Double-tap the cover's sides to skip 10 seconds", icon = ImageVector.vectorResource(AppIcons.TouchApp))
                },
                Entry("Song change", "cover change next song skip animation flip carousel deck fade") {
                    NavRow("Song change", { coverChangeDialog = true }, summary = ui.coverChange.summary, icon = ImageVector.vectorResource(AppIcons.SwapHoriz), value = ui.coverChange.label,
                        enabled = !reduced, disabledReason = "Always a fade while Reduce animation is on")
                },
                Entry("Moving cover art", "motion artwork canvas animated cover drift zoom") {
                    ToggleRow("Moving cover art", ui.movingCover, { v -> AppSettings.updateUi { it.copy(movingCover = v) } }, summary = "Slowly drifts and zooms the cover in the player", icon = ImageVector.vectorResource(AppIcons.Animation),
                        enabled = !reduced, disabledReason = "Off while Reduce animation is on")
                },
                Entry("Moving covers on Home", "motion artwork animated cover drift zoom home cards mixes") {
                    ToggleRow("Moving covers on Home", ui.homeMovingCovers, { v -> AppSettings.updateUi { it.copy(homeMovingCovers = v) } }, summary = "Slowly drifts and zooms covers on Home", icon = ImageVector.vectorResource(AppIcons.Animation),
                        enabled = !reduced, disabledReason = "Off while Reduce animation is on")
                },
                Entry("Lyric preview while seeking", "scrub seek bar lyric line preview bubble drag") {
                    ToggleRow("Lyric preview while seeking", ui.lyricScrubPreview, { v -> AppSettings.updateUi { it.copy(lyricScrubPreview = v) } }, summary = "Shows the lyric at that point while you drag the seek bar", icon = ImageVector.vectorResource(AppIcons.Lyrics))
                },
                Entry("Seek bar time", "progress bar remaining total length duration time left") {
                    SettingRow("Time on the right", icon = ImageVector.vectorResource(AppIcons.Schedule), below = {
                        PillSegmented(com.ngoprek.zura.data.settings.SeekbarTime.entries, ui.seekbarTime, { it.label }, { v -> AppSettings.updateUi { it.copy(seekbarTime = v) } })
                    })
                },
                Entry("Audio details page", "signal path pipeline format details bit perfect output routing codec resolution") {
                    SettingRow("Audio details page", summary = "Choose what tapping the quality label opens", icon = ImageVector.vectorResource(AppIcons.GraphicEq), below = {
                        PillSegmented(com.ngoprek.zura.data.settings.SignalPathStyle.entries, ui.signalPathStyle, { it.label }, { v -> AppSettings.updateUi { it.copy(signalPathStyle = v) } })
                    })
                },
                Entry("Song part marks", "seek bar chorus verse dots marks parts") {
                    ToggleRow("Song part marks", ui.seekbarMarks, { v -> AppSettings.updateUi { it.copy(seekbarMarks = v) } }, summary = "Marks verses and choruses with dots on the seek bar", icon = ImageVector.vectorResource(AppIcons.MoreHoriz))
                },
                Entry("Skip to chorus", "chorus jump skip button song parts") {
                    ToggleRow("Skip to chorus button", ui.skipToChorus, { v -> AppSettings.updateUi { it.copy(skipToChorus = v) } }, summary = "Adds a button that jumps to the next chorus", icon = ImageVector.vectorResource(AppIcons.FastForward))
                },
                Entry("Audio quality label", "audio source quality pill badge codec bitrate jiosaavn youtube") {
                    ToggleRow("Show the quality label", ui.sourcePill, { v -> AppSettings.updateUi { it.copy(sourcePill = v) } }, summary = "Shows quality below the seek bar; tap for the signal path", icon = ImageVector.vectorResource(AppIcons.HighQuality))
                },
                Entry("Album covers", "artwork cover musicbrainz cover art archive video thumbnail") {
                    ToggleRow("Sharper album covers", ui.albumCovers, { v -> AppSettings.updateUi { it.copy(albumCovers = v) } }, summary = "Shows sharper album covers from Apple Music, Deezer and more", icon = ImageVector.vectorResource(AppIcons.Album))
                },
                Entry("Animated covers", "apple music motion artwork video moving album cover animated") {
                    ToggleRow("Animated covers", ui.animatedCovers, { v -> AppSettings.updateUi { it.copy(animatedCovers = v) } }, summary = "Loops Apple Music's moving covers in the player", icon = ImageVector.vectorResource(AppIcons.Animation),
                        enabled = !reduced, disabledReason = "Off while Reduce animation is on")
                    if (ui.animatedCovers) {
                        RowDivider()
                        SettingRow("Animated cover quality", summary = when (ui.motionQuality) {
                            com.ngoprek.zura.data.settings.MotionQuality.LOW -> "Up to 768 px, about 1.5 Mbps. Lightest on data"
                            com.ngoprek.zura.data.settings.MotionQuality.MEDIUM -> "Up to 1080 px, about 4 Mbps"
                            com.ngoprek.zura.data.settings.MotionQuality.HIGH -> "Up to 2160 px square, about 15 Mbps. Sharpest, uses the most data"
                        }, icon = ImageVector.vectorResource(AppIcons.HighQuality), enabled = !reduced, disabledReason = "Off while Reduce animation is on", below = {
                            PillSegmented(com.ngoprek.zura.data.settings.MotionQuality.entries, ui.motionQuality, { it.label }, { v -> AppSettings.updateUi { it.copy(motionQuality = v) } })
                        })
                    }
                },
                if (spotifyConnected) Entry("Spotify", "spotify canvas video loop background likes mixes home") {
                    ToggleRow("Spotify Canvas", ui.spotifyCanvas, { v -> AppSettings.updateUi { it.copy(spotifyCanvas = v) } }, summary = "Loops the song's Spotify Canvas behind the player", icon = ImageVector.vectorResource(AppIcons.Animation),
                        enabled = !reduced, disabledReason = "Off while Reduce animation is on")
                    RowDivider()
                    SettingRow("Behind the title and controls", summary = ui.canvasLook.summary, icon = ImageVector.vectorResource(AppIcons.BlurOn),
                        enabled = ui.spotifyCanvas && !reduced, disabledReason = if (reduced) "Off while Reduce animation is on" else "Only with Spotify Canvas on", below = {
                            PillSegmented(com.ngoprek.zura.data.settings.CanvasLook.entries, ui.canvasLook, { it.label }, { v -> AppSettings.updateUi { it.copy(canvasLook = v) } })
                        })
                    RowDivider()
                    ToggleRow("Canvas takes the screen", ui.canvasFocus, { v -> AppSettings.updateUi { it.copy(canvasFocus = v) } }, summary = "While a Canvas plays, the controls slide down after a few seconds, leaving the title. Swipe up or tap to bring them back.", icon = ImageVector.vectorResource(AppIcons.Animation),
                        enabled = ui.spotifyCanvas && !reduced, disabledReason = if (reduced) "Off while Reduce animation is on" else "Only with Spotify Canvas on")
                    RowDivider()
                    ToggleRow("Lyrics line stays", ui.canvasLyricsLine, { v -> AppSettings.updateUi { it.copy(canvasLyricsLine = v) } }, summary = "While a Canvas takes the screen, the current lyrics line stays under the title instead of sliding away with the controls.", icon = ImageVector.vectorResource(AppIcons.Lyrics),
                        enabled = ui.spotifyCanvas && ui.canvasFocus && !reduced, disabledReason = if (reduced) "Off while Reduce animation is on" else if (!ui.spotifyCanvas) "Only with Spotify Canvas on" else "Only with Canvas takes the screen on")
                    RowDivider()
                    ToggleRow("Save likes to Spotify", ui.spotifySaveLikes, { v -> AppSettings.updateUi { it.copy(spotifySaveLikes = v) } }, summary = "Saves your likes to Spotify, without adding plays", icon = ImageVector.vectorResource(AppIcons.Favorite))
                    RowDivider()
                    ToggleRow("Spotify mixes on Home", ui.spotifyMixes, { v -> AppSettings.updateUi { it.copy(spotifyMixes = v) } }, summary = "Your Spotify mixes and playlists, played from YouTube Music", icon = ImageVector.vectorResource(AppIcons.Album))
                } else null,
                Entry("Animated covers on Wi-Fi only", "mobile data metered save data wifi animated covers canvas video") {
                    ToggleRow("Animated covers on Wi-Fi only", ui.animatedCoversWifiOnly, { v -> AppSettings.updateUi { it.copy(animatedCoversWifiOnly = v) } }, summary = "Animated covers and Canvas don't load on mobile data", icon = ImageVector.vectorResource(AppIcons.Wifi),
                        enabled = !reduced && (ui.animatedCovers || (spotifyConnected && ui.spotifyCanvas)),
                        disabledReason = if (reduced) "Off while Reduce animation is on" else "Only with Animated covers or Spotify Canvas on")
                },
                Entry("Reduce animation", "motion accessibility") {
                    ToggleRow("Reduce animation", ui.reduceAnimation, { v -> AppSettings.updateUi { it.copy(reduceAnimation = v) } }, summary = "Freezes decorative motion and simplifies player and lyric transitions", icon = ImageVector.vectorResource(AppIcons.Animation))
                },
                Entry("Show tips", "tips hints help gestures swipe hold tutorial") {
                    val tipsOn by com.ngoprek.zura.data.tips.Tips.enabled.collectAsState()
                    ToggleRow("Show tips", tipsOn, com.ngoprek.zura.data.tips.Tips::setEnabled, summary = "A short hint the first time you meet a hidden gesture", icon = ImageVector.vectorResource(AppIcons.HelpOutline))
                },
                Entry("Show tips again", "tips hints help gestures reset again") {
                    val tipsSeen by com.ngoprek.zura.data.tips.Tips.seen.collectAsState()
                    val tipsOn by com.ngoprek.zura.data.tips.Tips.enabled.collectAsState()
                    NavRow("Show tips again", com.ngoprek.zura.data.tips.Tips::reset,
                        summary = if (tipsSeen.isEmpty() && tipsOn) "No tip seen yet" else "Each tip shows once more, the next time it's of use",
                        icon = ImageVector.vectorResource(AppIcons.RestartAlt),
                        enabled = tipsSeen.isNotEmpty() || !tipsOn)
                },
                Entry("Lite three-dot menu", "song menu page animation performance low end") {
                    ToggleRow("Lite three-dot menu", ui.liteThreeDotMenu, { v -> AppSettings.updateUi { it.copy(liteThreeDotMenu = v) } }, summary = "Opens the song menu as a plain page, lighter on slow phones", icon = ImageVector.vectorResource(AppIcons.Speed))
                },
                Entry("High performance mode", "120hz 90hz smooth fps refresh rate frame rate scrolling performance battery unrestricted lag") {
                    HighPerformanceRows(ui)
                },
                Entry("Streaks on Home", "streak badges milestones hours artists new week home") {
                    ToggleRow("Streaks on Home", ui.homeStreaks, { v -> AppSettings.updateUi { it.copy(homeStreaks = v) } },
                        summary = "Your streak, new artists and listening hours on Home", icon = ImageVector.vectorResource(AppIcons.LocalFireDepartment))
                },
                Entry("Speed dial", "home most played quick grid shortcuts favourites top") {
                    ToggleRow("Speed dial", ui.speedDial, { v -> AppSettings.updateUi { it.copy(speedDial = v) } }, summary = "Your most-played songs, albums and artists at the top of Home", icon = ImageVector.vectorResource(AppIcons.GridView))
                },
                Entry("Daylist on Home", "daylist home mix time of day morning evening card hide") {
                    ToggleRow("Daylist on Home", ui.homeDaylist, { v -> AppSettings.updateUi { it.copy(homeDaylist = v) } },
                        summary = "A mix that changes through the day, near the top of Home", icon = ImageVector.vectorResource(AppIcons.Schedule))
                },
                Entry("Podcasts", "podcasts episodes shows tab dock home hide") {
                    ToggleRow("Podcasts", ui.podcasts, { v -> AppSettings.updateUi { it.copy(podcasts = v) } },
                        summary = "The Podcasts tab and podcast rows on Home", icon = ImageVector.vectorResource(AppIcons.Podcasts))
                },
                Entry("Wide-screen layout", "tablet foldable large screen landscape rail side navigation dock columns") {
                    ToggleRow(
                        "Wide-screen layout",
                        ui.wideLayout,
                        { v -> AppSettings.updateUi { it.copy(wideLayout = v) } },
                        summary = "Moves tabs to a side rail on wide screens",
                        icon = ImageVector.vectorResource(AppIcons.TabletAndroid),
                    )
                },
                Entry("Reduce transparency", "glass frosted accessibility contrast") {
                    ToggleRow("Reduce transparency", ui.reduceBlur, { v -> AppSettings.updateUi { it.copy(reduceBlur = v) } }, summary = "Increases surface opacity for higher contrast and readability", icon = ImageVector.vectorResource(AppIcons.BlurOff))
                },
                Entry("Haptic feedback", "vibration haptics strength tap buzz intensity") {
                    val haptics = com.ngoprek.zura.ui.components.rememberHaptics()
                    SettingRow(
                        "Haptic feedback",
                        summary = com.ngoprek.zura.ui.components.Haptics.label(ui.hapticStrength) +
                                if (ui.hapticStrength > 0f) " · ${(ui.hapticStrength * 100).roundToInt()}%" else " · No taps or buzzes",
                        icon = ImageVector.vectorResource(AppIcons.Vibration),
                        below = {
                            Slider(
                                value = ui.hapticStrength,
                                onValueChange = { v -> AppSettings.updateUi { it.copy(hapticStrength = (v * 10).roundToInt() / 10f) } },
                                onValueChangeFinished = { haptics.press() },
                                valueRange = 0f..1f,
                                steps = 9,
                            )
                        },
                    )
                },
            ),
        ),
        Section(
            "Lyrics",
            listOf(
                Entry("Synced lyrics", "karaoke words") {
                    ToggleRow("Synced lyrics", ui.syncedLyrics, { v -> AppSettings.updateUi { it.copy(syncedLyrics = v) } }, summary = "Lights up the words as they're sung", icon = ImageVector.vectorResource(AppIcons.Lyrics))
                },
                // Animation, glow and blur are how synced lines move (SyncedLyrics); unsynced lyrics are plain text.
                Entry("Lyrics animation", "style karaoke slide zoom fluid motion") {
                    NavRow("Lyrics animation", { lyricsAnimationDialog = true }, summary = ui.lyricsAnimation.summary, icon = ImageVector.vectorResource(AppIcons.Animation), value = ui.lyricsAnimation.label,
                        enabled = ui.syncedLyrics && !reduced,
                        disabledReason = if (!ui.syncedLyrics) "Only with Synced lyrics on" else "Minimal while Reduce animation is on")
                },
                Entry("Lyrics text size", "font bigger smaller") {
                    SettingRow(
                        "Lyrics text size",
                        summary = "${(ui.lyricsTextScale * 100).roundToInt()}%" + if (ui.lyricsTextScale == 1f) " · Standard" else "",
                        icon = ImageVector.vectorResource(AppIcons.FormatSize),
                        below = {
                            Slider(
                                value = ui.lyricsTextScale,
                                onValueChange = { v -> AppSettings.updateUi { it.copy(lyricsTextScale = (v * 20).roundToInt() / 20f) } },
                                valueRange = 0.7f..1.5f,
                                steps = 15,
                            )
                        },
                    )
                },
                Entry("Lyrics alignment", "lyrics center centre left align") {
                    SettingRow("Lyrics alignment", icon = ImageVector.vectorResource(AppIcons.FormatAlignCenter), below = {
                        PillSegmented(LyricsAlign.entries, ui.lyricsAlign, { it.label }, { a -> AppSettings.updateUi { it.copy(lyricsAlign = a) } })
                    })
                },
                Entry("Glow on the sung line", "lyrics glow shine highlight") {
                    // Karaoke has the glow built in, whatever this says (motionOf in LyricsView).
                    val karaoke = ui.lyricsAnimation == LyricsAnimation.KARAOKE && !reduced
                    ToggleRow("Glow on the sung line", ui.lyricsGlow, { v -> AppSettings.updateUi { it.copy(lyricsGlow = v) } }, summary = "A soft halo around the line being sung, with any animation", icon = ImageVector.vectorResource(AppIcons.Flare),
                        enabled = ui.syncedLyrics && !karaoke,
                        disabledReason = if (!ui.syncedLyrics) "Only with Synced lyrics on" else "The Karaoke animation always glows")
                },
                Entry("Keep the screen on for lyrics", "keep screen awake on wake lock sleep dim lyrics") {
                    ToggleRow("Keep the screen on for lyrics", ui.keepScreenOnLyrics, { v -> AppSettings.updateUi { it.copy(keepScreenOnLyrics = v) } }, summary = "Keeps the screen awake while lyrics are showing", icon = ImageVector.vectorResource(AppIcons.LightMode))
                },
                Entry("Hide the navigation bar on the lyrics page", "navigation bar hide gesture bottom bar immersive lyrics") {
                    ToggleRow("Hide the navigation bar on the lyrics page", ui.hideNavigationBarOnLyrics, { v -> AppSettings.updateUi { it.copy(hideNavigationBarOnLyrics = v) } }, summary = "Hides the navigation bar on the lyrics page", icon = ImageVector.vectorResource(AppIcons.BorderBottom))
                },
                Entry("Hide the status bar on the lyrics page", "status bar hide top immersive lyrics") {
                    ToggleRow("Hide the status bar on the lyrics page", ui.hideStatusBarOnLyrics, { v -> AppSettings.updateUi { it.copy(hideStatusBarOnLyrics = v) } }, summary = "Hides the status bar on the lyrics page", icon = ImageVector.vectorResource(AppIcons.BorderTop))
                },
                Entry("Blur unfocused lyrics", "spotlight") {
                    // Karaoke and Minimal blur no line (and reduced motion plays Minimal), so there's nothing to turn off.
                    val unblurred = reduced || ui.lyricsAnimation == LyricsAnimation.KARAOKE || ui.lyricsAnimation == LyricsAnimation.MINIMAL
                    ToggleRow("Blur unfocused lyrics", ui.blurLyrics, { v -> AppSettings.updateUi { it.copy(blurLyrics = v) } }, summary = "Keeps the spotlight on the current line", icon = ImageVector.vectorResource(AppIcons.BlurOn),
                        enabled = ui.syncedLyrics && !unblurred,
                        disabledReason = when {
                            !ui.syncedLyrics -> "Only with Synced lyrics on"
                            reduced -> "Off while Reduce animation is on"
                            else -> "Only with the Fluid and Focus zoom lyrics animations"
                        })
                },
                Entry("Lyrics take the screen", "hide controls idle focus fullscreen lyrics auto") {
                    ToggleRow("Lyrics take the screen", ui.lyricsFocus, { v -> AppSettings.updateUi { it.copy(lyricsFocus = v) } }, summary = "Hides the lyrics controls after a few seconds", icon = ImageVector.vectorResource(AppIcons.Lyrics))
                },
                Entry("Lyrics on widgets", "widget home screen lyrics line next") {
                    ToggleRow("Lyrics on widgets", lyricsSettings.onWidgets, { v -> AppSettings.updateLyrics { it.copy(onWidgets = v) } },
                        summary = "The sung line and the next on the larger home-screen widgets", icon = ImageVector.vectorResource(AppIcons.Lyrics))
                },
                Entry("Floating lyrics", "overlay bubble pill float over other apps display") {
                    // Shown on only while the app may still draw over others; turning it on asks first.
                    var allowed by remember { mutableStateOf(com.ngoprek.zura.lyrics.FloatingLyrics.allowed(context)) }
                    var asking by remember { mutableStateOf(false) }
                    LifecycleResumeEffect(Unit) {
                        allowed = com.ngoprek.zura.lyrics.FloatingLyrics.allowed(context)
                        onPauseOrDispose { }
                    }
                    if (asking) FloatingLyricsDialog(onDismiss = { asking = false; allowed = com.ngoprek.zura.lyrics.FloatingLyrics.allowed(context) })
                    ToggleRow("Floating lyrics", lyricsSettings.floating && allowed, { v ->
                        if (v && !com.ngoprek.zura.lyrics.FloatingLyrics.allowed(context)) asking = true
                        else AppSettings.updateLyrics { it.copy(floating = v) }
                    }, summary = "The sung line in a small pill over other apps while music plays", icon = ImageVector.vectorResource(AppIcons.Subtitles))
                },
                Entry("Lyrics sources", "lrclib youtube order provider") {
                    NavRow(
                        "Lyrics sources",
                        { lyricsSourcesDialog = true },
                        summary = lyricsSettings.ordered.filter { it.enabled }.joinToString(", then ") { it.source.label }.ifEmpty { "None: lyrics are off" },
                        icon = ImageVector.vectorResource(AppIcons.TextFields),
                    )
                },
            ),
        ),
        Section(
            "New releases",
            listOf(
                Entry("New-release alerts", "new release album single notify follow artists notification") {
                    ToggleRow(
                        "New-release alerts",
                        lib.releaseAlerts,
                        { v ->
                            AppSettings.updateLibrary { it.copy(releaseAlerts = v) }
                            NewReleases.schedule(context)
                        },
                        summary = "Notifies you about new releases from artists you follow",
                        icon = ImageVector.vectorResource(AppIcons.NotificationsActive),
                    )
                },
                Entry("Followed artists", "follow artists unfollow") {
                    NavRow("Followed artists", { followedDialog = true }, summary = if (followedArtists.isEmpty()) "Follow from an artist's page" else com.ngoprek.zura.i18n.Tr.f("{0} artists", followedArtists.size), icon = ImageVector.vectorResource(AppIcons.Person))
                },
            ),
        ),
        Section(
            "Content",
            listOf(
                Entry("Hide explicit content", "explicit clean kids family parental filter") {
                    ToggleRow(
                        "Hide explicit content",
                        lib.hideExplicit,
                        { v -> AppSettings.updateLibrary { it.copy(hideExplicit = v) } },
                        summary = "Hides explicit songs and albums everywhere",
                        icon = ImageVector.vectorResource(AppIcons.FilterAlt),
                    )
                },
            ),
        ),
        Section(
            "Downloads",
            listOf(
                Entry("Downloaded songs", "offline saved") {
                    NavRow(
                        "Downloaded songs",
                        onOpenDownloads,
                        summary = com.ngoprek.zura.i18n.Tr.f("{0} songs · {1}", done.size, Formatter.formatShortFileSize(context, done.sumOf { it.bytes })),
                        icon = ImageVector.vectorResource(AppIcons.DownloadDone),
                    )
                },
                Entry("Smart downloads", "automatic offline favorite wifi battery") {
                    ToggleRow("Smart downloads", lib.smartDownloads,
                        { enabled -> AppSettings.updateLibrary { it.copy(smartDownloads = enabled) } },
                        summary = "Auto-downloads liked and top songs on Wi-Fi",
                        icon = ImageVector.vectorResource(AppIcons.DownloadDone))
                },
                Entry("Keep today's mixes offline", "smart download mixes daylist discover genre offline automatic") {
                    ToggleRow("Keep today's mixes offline", lib.smartDownloadMixes,
                        { v -> AppSettings.updateLibrary { it.copy(smartDownloadMixes = v) } },
                        summary = "Also saves the first songs of your Home mixes",
                        icon = ImageVector.vectorResource(AppIcons.AutoAwesome), enabled = lib.smartDownloads, disabledReason = "Only with Smart downloads on")
                },
                Entry("Smart download limit", "automatic offline songs storage threshold") {
                    var limit by remember(lib.smartDownloadLimit) { mutableStateOf(lib.smartDownloadLimit.coerceIn(10, 500).toFloat()) }
                    SettingRow("Smart download limit", icon = ImageVector.vectorResource(AppIcons.Storage),
                        summary = "${limit.toInt()} songs · Space used depends on download quality",
                        enabled = lib.smartDownloads, disabledReason = "Only with Smart downloads on", below = {
                            Slider(value = limit, onValueChange = { limit = (kotlin.math.round(it / 10f) * 10f).coerceIn(10f, 500f) },
                                onValueChangeFinished = { AppSettings.updateLibrary { it.copy(smartDownloadLimit = limit.toInt()) } },
                                valueRange = 10f..500f, steps = 48)
                        })
                },
                Entry("Smart download battery", "automatic offline battery threshold charging") {
                    var minimum by remember(lib.smartDownloadMinBattery) { mutableStateOf(lib.smartDownloadMinBattery.coerceIn(15, 80).toFloat()) }
                    SettingRow("Smart download battery", icon = ImageVector.vectorResource(AppIcons.BatteryFull),
                        summary = "At least ${minimum.toInt()}% battery, or while charging",
                        enabled = lib.smartDownloads, disabledReason = "Only with Smart downloads on", below = {
                            Slider(value = minimum, onValueChange = { minimum = (kotlin.math.round(it / 5f) * 5f).coerceIn(15f, 80f) },
                                onValueChangeFinished = { AppSettings.updateLibrary { it.copy(smartDownloadMinBattery = minimum.toInt()) } },
                                valueRange = 15f..80f, steps = 12)
                        })
                },
                Entry("Download quality", "offline bitrate") {
                    NavRow("Download quality", { downloadQualityDialog = true }, icon = ImageVector.vectorResource(AppIcons.Download), value = lib.downloadQuality.label)
                },
                Entry("Download on Wi-Fi only", "mobile data metered") {
                    ToggleRow("Download on Wi-Fi only", lib.downloadWifiOnly, { v -> AppSettings.updateLibrary { it.copy(downloadWifiOnly = v) }; com.ngoprek.zura.data.download.Downloads.requeueWaiting(context) }, summary = "Waits for Wi-Fi before saving songs", icon = ImageVector.vectorResource(AppIcons.Wifi))
                },
                Entry("Stream downloaded songs", "downloaded songs play from downloads when online offline file internet mobile data wifi quality") {
                    val pbd by AppSettings.playback.collectAsState()
                    NavRow("Stream downloaded songs", { downloadedPlaybackDialog = true }, icon = ImageVector.vectorResource(AppIcons.Wifi),
                        summary = "${com.ngoprek.zura.i18n.Tr.t(pbd.downloadedPlayback.label)} · ${com.ngoprek.zura.i18n.Tr.t(pbd.downloadedPlayback.summary)}")
                },
                Entry("Prefer the download when it's as good", "downloaded songs downloads file quality lossless data stream only when better") {
                    val pbd by AppSettings.playback.collectAsState()
                    ToggleRow("Prefer the download when it's as good", pbd.streamDownloadsOnlyIfBetter,
                        { v -> AppSettings.updatePlayback { it.copy(streamDownloadsOnlyIfBetter = v) } },
                        summary = "Plays the download when streaming wouldn't sound better",
                        icon = ImageVector.vectorResource(AppIcons.HighQuality), enabled = pbd.downloadedPlayback != com.ngoprek.zura.data.download.DownloadedPlayback.FILE,
                        disabledReason = "Downloaded songs always play from the file while Stream downloaded songs is Never")
                },
                Entry("Export compatible downloads", "music folder other apps files save export mp4 aac copy") {
                    val exportFolder = if (context.packageName == "com.ngoprek.zura") "Music/ZURA" else "Music/NepTune"
                    ToggleRow(
                        "Export compatible downloads",
                        lib.exportDownloads && com.ngoprek.zura.data.download.DownloadExport.supported,
                        { v ->
                            AppSettings.updateLibrary { it.copy(exportDownloads = v) }
                            // Turned on: the songs already downloaded go into the Music folder too.
                            if (v) scope.launch {
                                val (copied, skipped) = com.ngoprek.zura.data.download.Downloads.exportExisting(context.applicationContext)
                                val note = buildString {
                                    append(if (copied == 1) "1 song" else com.ngoprek.zura.i18n.Tr.f("{0} songs", copied))
                                    append(" copied to $exportFolder")
                                    if (skipped > 0) append(com.ngoprek.zura.i18n.Tr.f("; {0} in a format other apps can't play, download them again to export", skipped))
                                }
                                if (copied > 0 || skipped > 0) com.ngoprek.zura.data.Pills.done(note, context)
                            }
                        },
                        summary = if (com.ngoprek.zura.data.download.DownloadExport.supported)
                            "Also saves each download to $exportFolder as AAC (M4A) or FLAC, so other music apps can play it"
                        else "Needs Android 10 or newer",
                        icon = ImageVector.vectorResource(AppIcons.DownloadDone),
                        enabled = com.ngoprek.zura.data.download.DownloadExport.supported,
                    )
                },
            ),
        ),
        Section(
            "Local music",
            listOf(
                Entry("Local music folder", "device files pick choose folder privacy storage access") {
                    NavRow(
                        "Local music folder", { folderDialog = true },
                        summary = if (lib.localTree != null) lib.localTreeName ?: "Picked folder" else lib.localFolder ?: "All audio folders",
                        icon = ImageVector.vectorResource(AppIcons.Folder),
                    )
                },
                Entry("Filter non-music audio", "recordings voice notes") {
                    ToggleRow("Filter non-music audio", lib.filterNonMusic, { v -> AppSettings.updateLibrary { it.copy(filterNonMusic = v) } }, summary = "Hides short clips, voice notes and system sounds", icon = ImageVector.vectorResource(AppIcons.FilterAlt))
                },
            ),
        ),
        Section(
            "Storage",
            listOf(
                Entry("Song cache limit", "disk offline seeking") {
                    var draft by remember(lib.songCacheMb) { mutableFloatStateOf(lib.songCacheMb.toFloat()) }
                    SettingRow(
                        "Song cache limit",
                        summary = "Caches played audio for instant replays",
                        icon = ImageVector.vectorResource(AppIcons.Storage),
                        trailing = { Text(formatMb(draft.toInt()), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Normal) },
                        below = {
                            Slider(
                                value = draft,
                                onValueChange = { draft = (it / 128).toInt().coerceAtLeast(1) * 128f },
                                onValueChangeFinished = { AppSettings.updateLibrary { it.copy(songCacheMb = draft.toInt()) } },
                                valueRange = 128f..4096f,
                            )
                        },
                    )
                },
                Entry("Clear song cache", "free space") {
                    NavRow("Clear song cache", {
                        scope.launch {
                            withContext(Dispatchers.IO) { AudioCache.clear(context) }
                            cacheBytes = withContext(Dispatchers.IO) { AudioCache.usedBytes(context) }
                        }
                    }, summary = com.ngoprek.zura.i18n.Tr.f("Using {0}", Formatter.formatShortFileSize(context, cacheBytes)), icon = ImageVector.vectorResource(AppIcons.DeleteSweep))
                },
                Entry("Cache playlists", "playlist album cache keep open instantly loading reload songs count offline") {
                    ToggleRow(
                        "Cache playlists",
                        lib.cachePlaylists,
                        { v -> AppSettings.updateLibrary { it.copy(cachePlaylists = v) } },
                        summary = "Playlists and albums you've opened show in full at once, then quietly check for changes",
                        icon = ImageVector.vectorResource(AppIcons.Storage),
                    )
                },
                Entry("Clear playlist cache", "playlist album cache free space") {
                    NavRow("Clear playlist cache", {
                        scope.launch {
                            withContext(Dispatchers.IO) { com.ngoprek.zura.data.library.LibraryCache.clearPlaylists() }
                            playlistCacheBytes = 0
                            message = "Playlist cache cleared."
                        }
                    }, summary = if (playlistCacheBytes > 0) com.ngoprek.zura.i18n.Tr.f("Using {0}", Formatter.formatShortFileSize(context, playlistCacheBytes)) else "None kept",
                        icon = ImageVector.vectorResource(AppIcons.DeleteSweep), enabled = lib.cachePlaylists)
                },
                Entry("Clear image cache", "artwork") {
                    NavRow("Clear image cache", {
                        val loader = SingletonImageLoader.get(context)
                        loader.memoryCache?.clear()
                        scope.launch { withContext(Dispatchers.IO) { loader.diskCache?.clear() } }
                        message = "Image cache cleared."
                    }, summary = "Frees space used by album artwork", icon = ImageVector.vectorResource(AppIcons.DeleteSweep))
                },
            ),
        ),
        Section(
            "Your data",
            listOf(
                Entry("Replay", "stats top songs artists") {
                    NavRow("Replay", onOpenReplay, summary = "Your top songs, artists and albums", icon = ImageVector.vectorResource(AppIcons.BarChart))
                },
                Entry("Wrapped", "wrapped story year review stats recap top artists") {
                    NavRow("Wrapped", onOpenWrapped, summary = "Your listening as an animated story", icon = ImageVector.vectorResource(AppIcons.AutoAwesome))
                },
                Entry("Export data", "backup json") {
                    val exportFile = if (context.packageName == "com.ngoprek.zura") "zura-backup.json" else "opentune-backup.json"
                    NavRow("Export data", { exporter.launchSafely(context, exportFile) }, summary = "Settings, history, likes and playlists, as one JSON file", icon = ImageVector.vectorResource(AppIcons.Upload))
                },
                Entry("Import data", "restore json") {
                    NavRow("Import data", { importer.launchSafely(context, arrayOf("application/json")) }, summary = "Replaces the settings, history, likes and playlists on this device", icon = ImageVector.vectorResource(AppIcons.Download))
                },
                Entry("Clear listening history", "delete history") {
                    NavRow("Clear listening history", { History.clear(); com.ngoprek.zura.data.history.ListenedCollections.clear(); message = "Listening history cleared." }, summary = "Removes Recents and Replay data", icon = ImageVector.vectorResource(AppIcons.DeleteSweep))
                },
            ),
        ),
        Section(
            "Your music server",
            listOfNotNull(
                Entry("Music server", "subsonic navidrome gonic airsonic jellyfin flac lossless server sign out disconnect") {
                    val connected = musicServer
                    ServiceRow(
                        ServiceKind.Server, "Music server",
                        connectedAs = connected?.let { com.ngoprek.zura.i18n.Tr.f("{0} on {1}", it.user, it.url.substringAfter("://")) },
                        detail = if (connected == null) "Stream your own FLAC and hi-res files from any Subsonic server" else "Streams stored files as they are",
                        onClick = { serverDialog = true },
                        actions = listOf(
                            ServiceAction("Sign in again") { serverDialog = true },
                            ServiceAction("Disconnect", danger = true) { Subsonic.disconnect() },
                        ),
                        chevron = false,
                    )
                },
            ),
        ),
        Section(
            "Telegram",
            listOfNotNull(
                Entry("Telegram", "telegram chats saved messages music source flac mp3 cloud library cache sign out disconnect") {
                    val ready = telegram as? com.ngoprek.zura.data.telegram.TelegramState.Ready
                    ServiceRow(
                        ServiceKind.Telegram, "Telegram",
                        connectedAs = ready?.let { com.ngoprek.zura.i18n.Tr.f("Connected as {0}", it.name.ifBlank { com.ngoprek.zura.i18n.Tr.t("you") }) },
                        detail = when {
                            telegram == com.ngoprek.zura.data.telegram.TelegramState.Unavailable -> "Not available on this device"
                            ready == null -> "Play the music in your chats, such as Saved Messages, streamed as it plays"
                            telegramLibrary.sources.isEmpty() -> "Pick the chats to play music from"
                            else -> com.ngoprek.zura.i18n.Tr.f("{0} songs from {1} chats", telegramLibrary.tracks.size, telegramLibrary.sources.size)
                        },
                        onClick = onOpenTelegram,
                        enabled = telegram != com.ngoprek.zura.data.telegram.TelegramState.Unavailable,
                        actions = listOf(
                            ServiceAction("Chats and cache", onClick = onOpenTelegram),
                            ServiceAction("Sync now") { com.ngoprek.zura.data.telegram.Telegram.syncInBackground() },
                        ),
                    )
                },
            ),
        ),
        Section(
            "Discord",
            listOfNotNull(
                Entry("Show on Discord", "discord rich presence status listening activity profile sign out disconnect") {
                    val who = discord
                    ServiceRow(
                        ServiceKind.Discord, "Discord",
                        connectedAs = who?.let { com.ngoprek.zura.i18n.Tr.f("Connected as {0}", it.name) },
                        detail = when {
                            who == null -> "Show the song you play on your Discord profile"
                            !discordOn -> "Off: nothing shows on your profile"
                            discordProblem != null -> discordProblem!!
                            discordStatus == com.ngoprek.zura.data.discord.DiscordRpc.Status.Ready -> "Showing what you play on your profile"
                            else -> "Shows what you play on your profile while music plays"
                        },
                        onClick = { if (who == null) onOpenDiscord() else com.ngoprek.zura.data.discord.DiscordRpc.setEnabled(!discordOn) },
                        actions = listOf(ServiceAction("Disconnect", danger = true) { com.ngoprek.zura.data.discord.DiscordRpc.signOut() }),
                        trailing = if (who != null) { { AppSwitch(discordOn, { v -> com.ngoprek.zura.data.discord.DiscordRpc.setEnabled(v) }) } } else null,
                    )
                },
            ),
        ),
        Section(
            "Last.fm (optional)",
            listOfNotNull(
                Entry("Last.fm scrobbling", "scrobble lastfm audioscrobbler history sign out disconnect") {
                    val who = lastFm
                    ServiceRow(
                        ServiceKind.LastFm, "Last.fm",
                        connectedAs = who?.let { com.ngoprek.zura.i18n.Tr.f("Scrobbling as {0}", it.user) },
                        detail = when {
                            who == null -> "Scrobble what you play with your own Last.fm API account"
                            scrobblesWaiting > 0 -> com.ngoprek.zura.i18n.Tr.f("{0} scrobbles waiting to send", scrobblesWaiting)
                            else -> "Songs count after half their length or 4 minutes"
                        },
                        onClick = { if (who == null) lastFmDialog = true },
                        actions = listOf(ServiceAction("Disconnect", danger = true) { LastFm.signOut() }),
                        chevron = false,
                    )
                },
            ),
        ),
        Section(
            "ListenBrainz (optional)",
            listOfNotNull(
                Entry("ListenBrainz", "listenbrainz scrobble history recommendations metabrainz sign out disconnect") {
                    val who = listenBrainz
                    ServiceRow(
                        ServiceKind.ListenBrainz, "ListenBrainz",
                        connectedAs = who?.let { com.ngoprek.zura.i18n.Tr.f("Sending listens as {0}", it.user) },
                        detail = when {
                            who == null -> "Free, open listening history, and recommendations on Home"
                            listensWaiting > 0 -> com.ngoprek.zura.i18n.Tr.f("{0} listens waiting to send", listensWaiting)
                            else -> "Recommendations from your listens show on Home"
                        },
                        onClick = { if (who == null) listenBrainzDialog = true },
                        actions = listOf(ServiceAction("Disconnect", danger = true) { ListenBrainz.signOut() }),
                        chevron = false,
                    )
                },
            ),
        ),
        Section(
            "Import",
            listOf(
                Entry("Import a playlist", "spotify youtube music import playlist album link csv exportify transfer migrate") {
                    NavRow("Import a playlist", onOpenSpotify, summary = "From a Spotify or YouTube Music link, or a CSV export", icon = ImageVector.vectorResource(AppIcons.QueueMusic))
                },
            ),
        ),
        Section(
            "Miscellaneous",
            listOf(
                Entry("Playlists in Library", "playlists library tiles list grid view rows layout show all view all") {
                    SettingRow("Playlists in Library", summary = "Tiles in a row, or a list grouped by source", icon = ImageVector.vectorResource(AppIcons.QueueMusic), below = {
                        PillSegmented(listOf(false, true), ui.playlistList, { if (it) "List" else "Tiles" }, { v -> AppSettings.updateUi { it.copy(playlistList = v) } })
                    })
                },
                Entry("Swipe songs to queue them", "gesture swipe queue play next add to queue") {
                    ToggleRow("Swipe songs to queue them", pb.swipeToQueue, { v -> AppSettings.updatePlayback { it.copy(swipeToQueue = v) } }, summary = "Swipe right to play next, left to queue last", icon = ImageVector.vectorResource(AppIcons.PlaylistPlay))
                },
                Entry("Hide volume bar", "player slider") {
                    ToggleRow("Hide volume bar", ui.hideVolumeBar, { v -> AppSettings.updateUi { it.copy(hideVolumeBar = v) } }, summary = "Removes the volume slider from the player", icon = ImageVector.vectorResource(AppIcons.VolumeOff))
                },
                Entry("Hide device volume bar", "system volume panel keys") {
                    ToggleRow("Hide device volume bar", ui.hideDeviceVolumeBar, { v -> AppSettings.updateUi { it.copy(hideDeviceVolumeBar = v) } }, summary = "Volume keys work without Android's panel", icon = ImageVector.vectorResource(AppIcons.VolumeUp), enabled = !ui.hideVolumeBar, disabledReason = "Only while the player's volume bar is shown")
                },
                Entry("Lyrics preview", "player lyrics line apple music classic theme") {
                    ToggleRow("Lyrics preview", ui.lyricsPreview, { v -> AppSettings.updateUi { it.copy(lyricsPreview = v) } },
                        summary = "Show the current lyric on the player in every theme", icon = ImageVector.vectorResource(AppIcons.Lyrics))
                },
                Entry("Hide song status", "playing from") {
                    ToggleRow("Hide song status", ui.hideSongStatus, { v -> AppSettings.updateUi { it.copy(hideSongStatus = v) } }, summary = "Hides the \"Playing from\" line in the player", icon = ImageVector.vectorResource(AppIcons.VisibilityOff))
                },
                Entry("Hide output device", "output device name speaker bluetooth headphones") {
                    ToggleRow("Hide output device", ui.hideOutputDevice, { v -> AppSettings.updateUi { it.copy(hideOutputDevice = v) } }, summary = "Hides the output device's name at the bottom of the player", icon = ImageVector.vectorResource(AppIcons.VisibilityOff))
                },
            ),
        ),
        Section(
            "Advanced",
            listOf(
                Entry("What's new", "release notes changelog version highlights") {
                    NavRow("What's new", { showWhatsNew = true }, summary = com.ngoprek.zura.i18n.Tr.f("Highlights and improvements in {0}", BuildConfig.VERSION_NAME), icon = ImageVector.vectorResource(AppIcons.FiberNew))
                },
                Entry("About ZURA", "zura ngoprek digital version brand flow optical glass") {
                    ZuraAboutCard()
                },
                Entry("Official repository", "zura github repository source code ngoprek digital") {
                    NavRow(
                        "Official repository",
                        { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, "https://github.com/dandisetiawanco/zura".toUri())) } },
                        summary = "github.com/dandisetiawanco/zura",
                        icon = ImageVector.vectorResource(AppIcons.Code),
                    )
                },
                Entry("Developer", "ngoprek digital developer profile github maintainer") {
                    NavRow(
                        "Developer",
                        { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, "https://github.com/dandisetiawanco".toUri())) } },
                        summary = "Ngoprek Digital · github.com/dandisetiawanco",
                        icon = ImageVector.vectorResource(AppIcons.Person),
                    )
                },
                Entry("Privacy", "privacy policy no analytics tracking telemetry local sessions") {
                    SettingRow(
                        "Privacy",
                        summary = "No analytics or telemetry. Your library, history, and account sessions stay on your device.",
                        icon = ImageVector.vectorResource(AppIcons.Lock),
                    )
                },
                Entry("Open source & legal", "open source licenses gpl-3.0 upstream neptune opentune attribution lrclib contributors copyright") {
                    NavRow(
                        "Open source & legal",
                        { showOpenSourceLegal = true },
                        summary = "GNU GPL-3.0, upstream attribution, contributors, and third-party notices",
                        icon = ImageVector.vectorResource(AppIcons.Article),
                    )
                },
                Entry("Technical information", "diagnostics logs package build version troubleshooting") {
                    NavRow(
                        "Technical information",
                        { showTechnicalInfo = true },
                        summary = "Build details, audio routing, and export diagnostics",
                        icon = ImageVector.vectorResource(AppIcons.BugReport),
                    )
                },
                Entry("Show welcome overlay", "welcome intro overlay first launch zura") {
                    NavRow(
                        "Show welcome overlay",
                        { com.ngoprek.zura.data.Welcome.showAgain() },
                        summary = "Display the ZURA welcome overlay on Home",
                        icon = ImageVector.vectorResource(AppIcons.WavingHand),
                    )
                },
                Entry("ZURA", "updates version ngoprek digital") {
                    SettingRow("ZURA", summary = "Ngoprek Digital · ${BuildConfig.VERSION_NAME} · Independent build")
                },
                Entry("Show stats for nerds", "codec bitrate sample rate debug") {
                    ToggleRow("Show stats for nerds", ui.statsForNerds, { v -> AppSettings.updateUi { it.copy(statsForNerds = v) } }, summary = "Codec, bitrate and sample rate under the seek bar", icon = ImageVector.vectorResource(AppIcons.Info))
                },
            ),
        ),
    ).also {
        if (showOpenSourceLegal) {
            ZuraOpenSourceLegalDialog(
                upstreamGithub = links.github,
                onDismiss = { showOpenSourceLegal = false },
                onViewFullLicenses = { showOpenSourceLegal = false; showLicenses = true },
                onViewContributors = { showOpenSourceLegal = false; contributorsOpen = true },
            )
        }
        if (showTechnicalInfo) {
            ZuraTechnicalInfoDialog(
                audioSummary = outputSummary(context, pb.floatOutput),
                onDismiss = { showTechnicalInfo = false },
                onExportDiagnostics = {
                    showTechnicalInfo = false
                    scope.launch {
                        val log = LogExport.recent()
                        val send = Intent(Intent.ACTION_SEND).setType("text/plain")
                            .putExtra(Intent.EXTRA_SUBJECT, com.ngoprek.zura.i18n.Tr.f("ZURA {0} log", BuildConfig.VERSION_NAME))
                            .putExtra(Intent.EXTRA_TEXT, log)
                        context.startActivity(Intent.createChooser(send, "Share log"))
                    }
                },
            )
        }
    }
}

/**
 * The website, the project's social accounts, a donation page and the privacy policy, as
 * the dashboard last set them: a row for each one that's set, none for the rest, so a link
 * added, changed or removed there shows here without an update.
 */
private fun followEntries(links: com.ngoprek.zura.data.config.AppConfig, context: Context): List<Entry> {
    fun open(url: String) = runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri())) }
    fun shown(url: String) = url.removePrefix("https://").removePrefix("www.").trimEnd('/')
    val named = listOfNotNull(
        links.website?.let { Triple("Website", it, AppIcons.Public) },
    ) + links.socials.map { (key, url) -> Triple(SOCIAL_NAMES[key] ?: key, url, AppIcons.OpenInNew) } + listOfNotNull(
        links.donate?.let { Triple("Donate", it, AppIcons.Favorite) },
        links.privacy?.let { Triple("Privacy policy", it, AppIcons.Lock) },
    )
    return named.map { (name, url, icon) ->
        Entry(name, "follow social link $name website community") {
            NavRow(name, { open(url) }, summary = shown(url), icon = ImageVector.vectorResource(icon))
        }
    }
}

private val SOCIAL_NAMES = mapOf("x" to "X", "instagram" to "Instagram", "youtube" to "YouTube", "telegram" to "Telegram", "reddit" to "Reddit")

private fun outputSummary(context: Context, float: Boolean): String {
    val am = context.getSystemService(AudioManager::class.java)
    val rate = am?.getProperty(AudioManager.PROPERTY_OUTPUT_SAMPLE_RATE)?.toIntOrNull()
    val khz = rate?.let { "%.1f kHz".format(it / 1000f) } ?: "unknown rate"
    return "AudioTrack · ${Build.MODEL} · $khz · ${if (float) "32-bit float" else "16-bit PCM"}"
}

/** A fade's length as seconds to a tenth: "0.3", "1.0", "2.5". */
private fun fadeSeconds(ms: Int): String = "%.1f".format(ms / 1000f)

private fun formatMb(mb: Int): String =if (mb >= 1024) "%.1f GB".format(mb / 1024f) else com.ngoprek.zura.i18n.Tr.f("{0} MB", mb)

/** Spotify's green disc, for its rows in Account. */
/**
 * The four bit-perfect paths, each with what it does, and USB access for the direct driver.
 * A choice like any other in Settings: a sheet or a page of its own, as Choice menus says.
 * The Android-14 path shows dimmed where it isn't there; picking the direct driver stays
 * open until USB access is given, with the button to ask for it again.
 */
@Composable
private fun BitPerfectSheet(mode: com.ngoprek.zura.data.settings.BitPerfectOutput, onDismiss: () -> Unit) {
    val direct by com.ngoprek.zura.playback.nativeout.UsbDirect.status.collectAsState()
    val needsUsb = { o: com.ngoprek.zura.data.settings.BitPerfectOutput ->
        o == com.ngoprek.zura.data.settings.BitPerfectOutput.USB_DIRECT &&
                com.ngoprek.zura.playback.nativeout.UsbDirect.status.value is com.ngoprek.zura.playback.nativeout.UsbDirect.Status.NeedsPermission
    }
    // The phone's own DAC and jack open through AAudio, which isn't safe before Android 10 (#72).
    val aaudio = { o: com.ngoprek.zura.data.settings.BitPerfectOutput ->
        o == com.ngoprek.zura.data.settings.BitPerfectOutput.BUILT_IN || o == com.ngoprek.zura.data.settings.BitPerfectOutput.HEADPHONE_JACK
    }
    val available = { o: com.ngoprek.zura.data.settings.BitPerfectOutput ->
        (o != com.ngoprek.zura.data.settings.BitPerfectOutput.USB_ANDROID || BitPerfectUsb.supported) &&
                (!aaudio(o) || android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q)
    }
    com.ngoprek.zura.ui.components.ChoiceSheet(
        title = "Bit-perfect output",
        options = com.ngoprek.zura.data.settings.BitPerfectOutput.entries,
        selected = mode,
        label = { o ->
            com.ngoprek.zura.i18n.Tr.t(o.label) + " · " +
                    com.ngoprek.zura.i18n.Tr.t(if (available(o)) o.summary else if (aaudio(o)) "Needs Android 10 or newer" else "Needs Android 14 or newer")
        },
        onSelect = { option ->
            AppSettings.updatePlayback {
                it.copy(bitPerfectOutput = option, bitPerfectUsb = option == com.ngoprek.zura.data.settings.BitPerfectOutput.USB_ANDROID)
            }
            if (option == com.ngoprek.zura.data.settings.BitPerfectOutput.USB_DIRECT) com.ngoprek.zura.playback.nativeout.UsbDirect.requestPermission()
        },
        onDismiss = onDismiss,
        enabled = available,
        keepOpen = needsUsb,
        footer = {
            Column {
                if (mode == com.ngoprek.zura.data.settings.BitPerfectOutput.USB_DIRECT && direct is com.ngoprek.zura.playback.nativeout.UsbDirect.Status.NeedsPermission) {
                    androidx.compose.material3.Button(
                        onClick = { com.ngoprek.zura.playback.nativeout.UsbDirect.requestPermission() },
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                    ) { Text("Allow USB access") }
                }
                Text(
                    "Sends the track to the DAC unchanged. The equalizer, loudness normalization, crossfade, Automix and playback speed are bypassed; the volume is set by the app.",
                    Modifier.padding(horizontal = 20.dp, vertical = 16.dp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
    )
}

/** ZURA flagship identity card at the top of Settings › About ZURA. */
@Composable
private fun ZuraAboutCard() {
    val zura = com.ngoprek.zura.ui.theme.LocalZuraColors.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        androidx.compose.foundation.Image(
            androidx.compose.ui.res.painterResource(com.ngoprek.zura.R.drawable.zura_symbol_color),
            contentDescription = "ZURA",
            modifier = Modifier.size(60.dp),
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                "ZURA ${BuildConfig.VERSION_NAME}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = zura.textPrimary,
            )
            Text(
                "By Ngoprek Digital",
                style = MaterialTheme.typography.bodyMedium,
                color = zura.accentText,
                fontWeight = FontWeight.Medium,
            )
            Text(
                "Your music, in a new light.",
                style = MaterialTheme.typography.bodySmall,
                color = zura.textSecondary,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
    }
}

/** Dedicated Open Source & Legal compliance dialog preserving GPL-3.0 and upstream attribution. */
@Composable
private fun ZuraOpenSourceLegalDialog(
    upstreamGithub: String,
    onDismiss: () -> Unit,
    onViewFullLicenses: () -> Unit,
    onViewContributors: () -> Unit,
) {
    val context = LocalContext.current
    com.ngoprek.zura.ui.components.FloatingDialog(
        onDismissRequest = onDismiss,
        title = { Text("Open source & legal") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "ZURA is developed and maintained by Ngoprek Digital (github.com/dandisetiawanco/zura) and distributed under the GNU General Public License v3.0.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    "Upstream attribution: ZURA builds upon open-source foundations from the NepTune / OpenTune project (original authors justshivv, aerluc, and community contributors). Synchronized lyrics attribution includes LRCLIB and supported community lyric providers. Additional components include AndroidX Media3, Compose, and TDLib.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    NavRow("View GPL-3.0 & third-party licenses", onViewFullLicenses, icon = ImageVector.vectorResource(AppIcons.Article))
                    NavRow(
                        "ZURA source repository",
                        { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, "https://github.com/dandisetiawanco/zura".toUri())) } },
                        summary = "github.com/dandisetiawanco/zura",
                        icon = ImageVector.vectorResource(AppIcons.Code),
                    )
                    NavRow(
                        "Upstream NepTune repository",
                        { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, upstreamGithub.toUri())) } },
                        summary = upstreamGithub.removePrefix("https://").trimEnd('/'),
                        icon = ImageVector.vectorResource(AppIcons.OpenInNew),
                    )
                    NavRow("Upstream contributors", onViewContributors, icon = ImageVector.vectorResource(AppIcons.People))
                }
            }
        },
        confirmButton = {
            com.ngoprek.zura.ui.components.SheetButton("Close", onClick = onDismiss)
        },
    )
}

/** Secondary technical information and diagnostics dialog (kept separate from the main About card). */
@Composable
private fun ZuraTechnicalInfoDialog(
    audioSummary: String,
    onDismiss: () -> Unit,
    onExportDiagnostics: () -> Unit,
) {
    com.ngoprek.zura.ui.components.FloatingDialog(
        onDismissRequest = onDismiss,
        title = { Text("Technical information") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Version: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})", style = MaterialTheme.typography.bodyMedium)
                Text("Application ID: ${BuildConfig.APPLICATION_ID}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT}) · ${Build.MODEL}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Audio output: $audioSummary", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        dismissButton = {
            com.ngoprek.zura.ui.components.SheetButton("Export diagnostics", onClick = onExportDiagnostics)
        },
        confirmButton = {
            com.ngoprek.zura.ui.components.SheetButton("Close", onClick = onDismiss)
        },
    )
}

/** A card's own action, as plain centred text across the row: Sign out, Disconnect. */
@Composable
private fun CentredAction(label: String, danger: Boolean = false, onClick: () -> Unit) {
    Box(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 18.dp), contentAlignment = Alignment.Center) {
        Text(label, style = MaterialTheme.typography.titleMedium, color = if (danger) MaterialTheme.colorScheme.error else Color.Unspecified)
    }
}

