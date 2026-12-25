package com.ngoprek.zura.ui.home

import com.ngoprek.zura.ui.components.menuClickable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.layout.layout
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import com.ngoprek.zura.ui.theme.Icon
import androidx.compose.material3.MaterialTheme
import com.ngoprek.zura.ui.theme.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ngoprek.zura.data.history.SpeedDial
import com.ngoprek.zura.data.model.BrowseType
import com.ngoprek.zura.data.model.CARD_ART_PX
import com.ngoprek.zura.data.model.ShelfItem
import com.ngoprek.zura.data.model.artworkAt
import com.ngoprek.zura.ui.opens
import com.ngoprek.zura.ui.cardMenu
import com.ngoprek.zura.ui.components.Artwork
import com.ngoprek.zura.ui.components.CardMenu
import com.ngoprek.zura.ui.components.glass
import com.ngoprek.zura.ui.components.readyOnPress
import com.ngoprek.zura.ui.components.CollectionContextMenu
import com.ngoprek.zura.ui.components.ItemCard
import com.ngoprek.zura.ui.components.MenuAnchor
import com.ngoprek.zura.ui.components.PageHeader
import com.ngoprek.zura.ui.components.SongContextMenu
import com.ngoprek.zura.ui.components.menuAnchor
import com.ngoprek.zura.ui.components.tipAnchor
import com.ngoprek.zura.ui.components.rememberHaptics
import com.ngoprek.zura.ui.type
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import com.ngoprek.zura.ui.theme.AppIcons

/** What Home's Speed dial shows, for its full page: Home sets it as it lays out. */
object SpeedDialItems {
    var items by mutableStateOf<List<ShelfItem>>(emptyList())
}

/**
 * Speed dial, as in YouTube Music: the songs, albums, playlists and artists
 * played most, three rows of three to a page, a swipe apart. The header
 * opens them all on a page of their own.
 */
@Composable
internal fun SpeedDialSection(
    items: List<ShelfItem>,
    /** The grey line over the title: YouTube Music's (the account's name), or the first name. */
    strapline: String,
    avatarUrl: String?,
    onItemClick: (ShelfItem) -> Unit,
    onOpenAll: () -> Unit,
    title: String = SpeedDial.TITLE,
) {
    val shown = items.take(SpeedDial.ON_HOME)
    if (shown.isEmpty()) return
    val pageCount = (shown.size + PER_PAGE - 1) / PER_PAGE
    val zura = com.ngoprek.zura.ui.theme.LocalZuraColors.current
    Column(Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 6.dp)) {
        Row(
            Modifier.fillMaxWidth().clickable(onClickLabel = "Show all", onClick = onOpenAll).padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = zura.textPrimary,
                    maxLines = 1,
                )
            }
            Text(
                "See all",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = zura.accentText,
            )
        }
        // The first tile, when it has a menu, points out the press and hold, once.
        val holdTip = com.ngoprek.zura.ui.components.rememberTipTarget(
            com.ngoprek.zura.data.tips.Tip.HOLD_TILE,
            "Press and hold a tile for more options.",
            enabled = shown.first().cardMenu() != null,
        )
        val pager = rememberPagerState(pageCount = { pageCount })
        val onPage = remember(shown, pager.currentPage) {
            shown.drop(pager.currentPage * PER_PAGE).take(PER_PAGE).mapNotNull { item ->
                item.videoId?.let { com.ngoprek.zura.data.model.Song(it, item.title, item.subtitle, item.thumbnailUrl, isVideo = item.video) }
            }
        }
        com.ngoprek.zura.ui.components.PreloadCandidates("speed-dial", onPage)
        BoxWithConstraints(Modifier.fillMaxWidth().padding(top = 8.dp)) {
            val containerInset = 12.dp
            val innerWidth = maxWidth - SIDE * 2 - containerInset * 2
            val tile = (innerWidth - GAP * 2) / 3
            // Reserve only occupied rows. Page 0 with >= 5 items displays a curated asymmetric
            // lead 2x2 tile beside stacked tiles + a lower row for editorial album presence.
            val visibleCount = (shown.size - pager.currentPage * PER_PAGE).coerceIn(1, PER_PAGE)
            val asymmetricLead = pager.currentPage == 0 && visibleCount >= 5
            val rows = if (asymmetricLead) {
                if (visibleCount > 3) 3 else 2
            } else {
                (visibleCount + 2) / 3
            }
            val pageHeight = animateDpAsState(tile * rows + GAP * (rows - 1) + containerInset * 2, label = "speed-dial-height")
            val frameShape = RoundedCornerShape(26.dp)
            HorizontalPager(
                state = pager,
                modifier = Modifier.fillMaxWidth().layout { measurable, constraints ->
                    val h = pageHeight.value.roundToPx().coerceAtLeast(0)
                    val placeable = measurable.measure(constraints.copy(minHeight = h, maxHeight = h))
                    layout(placeable.width, h) { placeable.place(0, 0) }
                },
                contentPadding = PaddingValues(horizontal = SIDE),
                pageSpacing = SIDE,
                verticalAlignment = Alignment.Top,
            ) { page ->
                val pageItems = shown.drop(page * PER_PAGE).take(PER_PAGE)
                val curated = page == 0 && pageItems.size >= 5
                Column(
                    Modifier
                        .fillMaxWidth()
                        .glass(frameShape, touchResponse = false, role = com.ngoprek.zura.ui.components.GlassRole.FROST)
                        .padding(containerInset),
                    verticalArrangement = Arrangement.spacedBy(GAP),
                ) {
                    if (curated) {
                        val leadSize = tile * 2 + GAP
                        Row(horizontalArrangement = Arrangement.spacedBy(GAP)) {
                            SpeedDialTile(pageItems[0], { onItemClick(pageItems[0]) }, Modifier.size(leadSize), tip = holdTip)
                            Column(verticalArrangement = Arrangement.spacedBy(GAP)) {
                                SpeedDialTile(pageItems[1], { onItemClick(pageItems[1]) }, Modifier.size(tile))
                                SpeedDialTile(pageItems[2], { onItemClick(pageItems[2]) }, Modifier.size(tile))
                            }
                        }
                        val tail = pageItems.drop(3).take(3)
                        Row(horizontalArrangement = Arrangement.spacedBy(GAP)) {
                            for (column in 0 until 3) {
                                val item = tail.getOrNull(column)
                                if (item != null) SpeedDialTile(item, { onItemClick(item) }, Modifier.size(tile))
                                else Spacer(Modifier.size(tile))
                            }
                        }
                    } else {
                        for (row in 0 until (pageItems.size + 2) / 3) {
                            Row(horizontalArrangement = Arrangement.spacedBy(GAP)) {
                                for (column in 0 until 3) {
                                    val item = pageItems.getOrNull(row * 3 + column)
                                    if (item != null) SpeedDialTile(item, { onItemClick(item) }, Modifier.size(tile), tip = holdTip.takeIf { page == 0 && row == 0 && column == 0 })
                                    else Spacer(Modifier.size(tile))
                                }
                            }
                        }
                    }
                }
            }
        }
        if (pageCount > 1) {
            Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                repeat(pageCount) { i ->
                    val on = pager.currentPage == i
                    Box(
                        Modifier
                            .padding(horizontal = 3.dp)
                            .width(if (on) 18.dp else 6.dp)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(if (on) zura.actionPrimary else zura.divider),
                    )
                }
            }
        }
    }
}

/** One square: the cover edge to edge (an artist's photo round), its name over a shade at the foot. */
@Composable
private fun SpeedDialTile(item: ShelfItem, onClick: () -> Unit, modifier: Modifier, tip: com.ngoprek.zura.ui.components.TipTarget? = null) {
    val round = item.type() == BrowseType.ARTIST
    val menu = item.cardMenu()
    val anchor = remember { MenuAnchor() }
    val view = LocalView.current
    val haptics = rememberHaptics()
    var menuOpen by remember { mutableStateOf(false) }
    val at = anchor.rect
    if (menuOpen && at != null && menu != null) {
        // The tile itself lifts out, the same face in the same corners, so it lands back without a jump.
        val preview: @Composable () -> Unit = {
            Box(Modifier.fillMaxSize().clip(RoundedCornerShape(TILE_CORNER)).background(MaterialTheme.colorScheme.surfaceContainerHigh)) {
                SpeedDialTileFace(item, round)
            }
        }
        when (menu) {
            is CardMenu.ForSong -> SongContextMenu(menu.song, at, onDismiss = { menuOpen = false }, liftCorner = TILE_CORNER, preview = preview)
            is CardMenu.ForList -> CollectionContextMenu(menu.list, at, onDismiss = { menuOpen = false }, liftCorner = TILE_CORNER, preview = preview)
        }
    }
    Box(
        modifier
            .tipAnchor(tip)
            .menuAnchor(anchor, view)
            .clip(RoundedCornerShape(TILE_CORNER))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .readyOnPress((menu as? CardMenu.ForSong)?.song)
            .then(
                if (menu == null) Modifier.clickable(onClick = onClick)
                else Modifier.menuClickable(onClick = onClick, onLongClick = {
                    haptics.press()
                    com.ngoprek.zura.data.tips.Tips.done(com.ngoprek.zura.data.tips.Tip.HOLD_TILE)
                    menuOpen = true
                }),
            ),
    ) {
        SpeedDialTileFace(item, round)
    }
}

private val TILE_CORNER = 14.dp

/** A tile's cover, shade and name, shared by the tile and its lifted copy. */
@Composable
private fun androidx.compose.foundation.layout.BoxScope.SpeedDialTileFace(item: ShelfItem, round: Boolean) {
    if (round) {
        Artwork(
            item.thumbnailUrl.artworkAt(CARD_ART_PX),
            Modifier.fillMaxSize(0.84f).align(Alignment.TopCenter).padding(top = 8.dp).aspectRatio(1f),
            CircleShape,
            placeholder = ImageVector.vectorResource(AppIcons.Person),
        )
    } else {
        Artwork(item.thumbnailUrl.artworkAt(CARD_ART_PX), Modifier.fillMaxSize(), RectangleShape)
    }
    Box(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(
                0.38f to Color.Transparent,
                1f to com.ngoprek.zura.ui.theme.ZuraPalette.nearBlack.copy(alpha = 0.86f),
            ),
        ),
    )
    Row(
        Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(start = 10.dp, end = 6.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            item.title,
            color = Color.White,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
        )
        // An album, playlist or artist opens a page rather than playing.
        if (item.browseId != null) Icon(ImageVector.vectorResource(AppIcons.KeyboardArrowRight), null, Modifier.size(18.dp), tint = Color.White)
    }
}

/** Every Speed dial pick, four to a row, each with its kind and artist under it. */
@Composable
fun SpeedDialScreen(contentPadding: PaddingValues, onItemClick: (ShelfItem) -> Unit, onBack: () -> Unit) {
    // Opened again after Android closed the app in the background, Home hasn't set them
    // yet: then the picks made on the phone, rather than an empty page.
    val records by com.ngoprek.zura.data.history.History.records.collectAsState()
    val plays by com.ngoprek.zura.data.history.ListenedCollections.plays.collectAsState()
    val local = remember(records, plays) { SpeedDial.fromHistory(records, collections = plays) }
    val items = SpeedDial.personalized(local, SpeedDialItems.items)
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val width = (maxWidth - 16.dp) / 4
        LazyVerticalGrid(GridCells.Fixed(4), contentPadding = contentPadding, modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp)) {
            item(span = { GridItemSpan(maxLineSpan) }) { PageHeader(com.ngoprek.zura.ui.theme.tr(SpeedDial.TITLE), onBack = onBack) }
            itemsIndexed(items, key = { i, item -> "$i:${item.videoId ?: item.browseId}" }) { _, item ->
                ItemCard(
                    item.title, item.subtitle, item.thumbnailUrl, item.type(),
                    onClick = { onItemClick(item) },
                    width = width,
                    explicit = item.explicit,
                    menu = item.cardMenu(),
                    opens = item.opens(),
                )
            }
        }
    }
}

private const val PER_PAGE = 9
private val SIDE = 16.dp
private val GAP = 8.dp
