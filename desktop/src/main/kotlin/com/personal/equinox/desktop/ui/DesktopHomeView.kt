package com.personal.equinox.desktop.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.personal.equinox.data.model.CARD_ART_PX
import com.personal.equinox.data.model.HomeShelf
import com.personal.equinox.data.model.ShelfItem
import com.personal.equinox.data.model.Song
import com.personal.equinox.data.model.UiState
import com.personal.equinox.data.model.artworkAt
import com.personal.equinox.ui.components.MessageState
import com.personal.equinox.ui.components.SearchPlayingBars
import kotlinx.coroutines.launch
import java.util.Calendar

/**
 * Widescreen Home view for Equinox Desktop:
 * - Editorial time-of-day greeting with Eclipse Horizon rule.
 * - Responsive Quick Picks grid (3 columns wide, 2 columns when side panel is open) with crisp HiDPI art.
 * - Clean horizontal media shelves with stripped upstream emojis and hover play affordances.
 */
@Composable
fun DesktopHomeView(
    state: UiState<List<HomeShelf>>,
    listState: LazyListState,
    currentSong: Song?,
    isPlaying: Boolean,
    signedIn: Boolean,
    accountName: String?,
    loadingMore: Boolean,
    hasMore: Boolean,
    onItemClick: (ShelfItem, String) -> Unit,
    onItemMore: (ShelfItem) -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onOpenSettings: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val greeting = remember(accountName, signedIn) {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val base = when (hour) {
            in 5..11 -> "Good morning"
            in 12..17 -> "Good afternoon"
            else -> "Good evening"
        }
        val firstName = accountName?.trim()?.substringBefore(' ')?.takeIf { it.isNotBlank() }
        if (signedIn && firstName != null) "$base, $firstName" else base
    }

    val shouldAutoLoadMore by remember(listState, hasMore, loadingMore) {
        derivedStateOf {
            if (!hasMore || loadingMore) return@derivedStateOf false
            val info = listState.layoutInfo
            val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: return@derivedStateOf false
            info.totalItemsCount > 2 && lastVisible >= info.totalItemsCount - 2
        }
    }
    LaunchedEffect(shouldAutoLoadMore) {
        if (shouldAutoLoadMore) onLoadMore()
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            state = listState,
            modifier = Modifier.widthIn(max = 1560.dp).fillMaxSize(),
            contentPadding = contentPadding,
        ) {
        item(key = "home_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = greeting,
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(8.dp))
                    EclipseHorizonRule(modifier = Modifier.widthIn(max = 220.dp))
                }
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier.pointerHoverIcon(PointerIcon.Hand),
                ) {
                    Icon(
                        Icons.Rounded.Refresh,
                        contentDescription = "Refresh For You",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(22.dp))
        }

        when (state) {
            UiState.Loading -> {
                item(key = "home_loading") {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 80.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(strokeWidth = 2.5.dp, modifier = Modifier.size(30.dp))
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = "Loading your YouTube Music feed...",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            is UiState.Error -> {
                item(key = "home_error") {
                    MessageState(
                        message = state.message,
                        actionLabel = "Retry",
                        onAction = onRefresh,
                    )
                }
            }

            is UiState.Success -> {
                val shelves = state.data.filter { it.items.isNotEmpty() }
                if (shelves.isEmpty()) {
                    item(key = "home_empty") {
                        MessageState(
                            message = "Your For You feed is empty right now. Refresh or sign in to YouTube Music.",
                            actionLabel = "Refresh",
                            onAction = onRefresh,
                        )
                    }
                } else {
                    val firstShelf = shelves.first()
                    val firstTitle = cleanDesktopHeading(firstShelf.title)
                    val quickItems = firstShelf.items.take(8)
                    item(key = "quick_picks_grid") {
                        DesktopQuickPicksGrid(
                            title = firstTitle,
                            items = quickItems,
                            currentSong = currentSong,
                            isPlaying = isPlaying,
                            onItemClick = { onItemClick(it, firstTitle) },
                        )
                        Spacer(Modifier.height(30.dp))
                    }

                    // Move straight to distinct shelves to keep visual rhythm varied (no duplicate "<Title> · More")
                    val remaining = if (shelves.size > 1) {
                        shelves.drop(1)
                    } else if (firstShelf.items.size > 6) {
                        listOf(firstShelf.copy(title = "More picks", items = firstShelf.items.drop(6)))
                    } else {
                        emptyList()
                    }

                    remaining.forEachIndexed { idx, shelf ->
                        val cleanTitle = cleanDesktopHeading(shelf.title)
                        item(key = "shelf_${idx}_$cleanTitle") {
                            DesktopHorizontalShelf(
                                title = cleanTitle,
                                items = shelf.items,
                                currentSong = currentSong,
                                isPlaying = isPlaying,
                                onItemClick = { onItemClick(it, cleanTitle) },
                            )
                            Spacer(Modifier.height(30.dp))
                        }
                    }

                    if (!signedIn) {
                        item(key = "guest_banner") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                                    .border(0.75.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                    .padding(horizontal = 18.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
                                    Text(
                                        text = "Sync your personal mixes and likes",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = "Sign in with YouTube Music in Settings to keep playlists and likes synced with Equinox Android.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                ActionButton(label = "Sign In", primary = false, onClick = onOpenSettings)
                            }
                            Spacer(Modifier.height(16.dp))
                        }
                    }

                    if (hasMore) {
                        item(key = "load_more") {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                ActionButton(
                                    label = if (loadingMore) "Loading more..." else "Load more",
                                    primary = false,
                                    enabled = !loadingMore,
                                    onClick = onLoadMore,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun DesktopQuickPicksGrid(
    title: String,
    items: List<ShelfItem>,
    currentSong: Song?,
    isPlaying: Boolean,
    onItemClick: (ShelfItem) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(bottom = 14.dp),
        )
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            // Smooth 1 -> 2 -> 3 -> 4 column desktop reflow across compact, laptop, and 1080p/4K windows
            val columns = when {
                maxWidth >= 1260.dp -> 4
                maxWidth >= 860.dp -> 3
                maxWidth >= 500.dp -> 2
                else -> 1
            }
            val visibleItems = items.take(if (columns == 4) 8 else if (columns == 1) 4 else 6)
            val rows = visibleItems.chunked(columns)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                rows.forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        rowItems.forEach { item ->
                            QuickPickTile(
                                item = item,
                                isCurrent = item.videoId != null && item.videoId == currentSong?.videoId,
                                isPlaying = isPlaying,
                                onClick = { onItemClick(item) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        repeat(columns - rowItems.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickPickTile(
    item: ShelfItem,
    isCurrent: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val shape = RoundedCornerShape(10.dp)
    val bg = when {
        isCurrent -> MaterialTheme.colorScheme.surfaceVariant
        hovered -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.88f)
        else -> MaterialTheme.colorScheme.surface
    }

    Row(
        modifier = modifier
            .height(68.dp)
            .clip(shape)
            .background(bg)
            .border(
                width = 0.75.dp,
                color = if (isCurrent) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                else MaterialTheme.colorScheme.outline.copy(alpha = 0.28f),
                shape = shape,
            )
            .hoverable(interaction)
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(onClick = onClick)
            .padding(end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(68.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            if (!item.thumbnailUrl.isNullOrBlank()) {
                AsyncImage(
                    model = item.thumbnailUrl.artworkAt(CARD_ART_PX),
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
            }
        }
        Spacer(Modifier.width(14.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = cleanDesktopHeading(item.title),
                style = MaterialTheme.typography.titleSmall,
                color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
            if (item.subtitle.isNotBlank()) {
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (isCurrent && isPlaying) {
            Spacer(Modifier.width(10.dp))
            SearchPlayingBars()
        } else if (hovered || isCurrent) {
            Spacer(Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isCurrent && isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = "Play ${item.title}",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(19.dp),
                )
            }
        }
    }
}

@Composable
private fun DesktopHorizontalShelf(
    title: String,
    items: List<ShelfItem>,
    currentSong: Song?,
    isPlaying: Boolean,
    onItemClick: (ShelfItem) -> Unit,
) {
    val rowState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(
                    onClick = {
                        scope.launch {
                            val target = (rowState.firstVisibleItemIndex - 3).coerceAtLeast(0)
                            rowState.animateScrollToItem(target)
                        }
                    },
                    enabled = rowState.canScrollBackward,
                    modifier = Modifier.size(30.dp).pointerHoverIcon(if (rowState.canScrollBackward) PointerIcon.Hand else PointerIcon.Default),
                ) {
                    Icon(
                        Icons.Rounded.ChevronLeft,
                        contentDescription = "Scroll left",
                        tint = if (rowState.canScrollBackward) MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                        modifier = Modifier.size(20.dp),
                    )
                }
                IconButton(
                    onClick = {
                        scope.launch {
                            val target = (rowState.firstVisibleItemIndex + 3).coerceAtMost((items.size - 1).coerceAtLeast(0))
                            rowState.animateScrollToItem(target)
                        }
                    },
                    enabled = rowState.canScrollForward,
                    modifier = Modifier.size(30.dp).pointerHoverIcon(if (rowState.canScrollForward) PointerIcon.Hand else PointerIcon.Default),
                ) {
                    Icon(
                        Icons.Rounded.ChevronRight,
                        contentDescription = "Scroll right",
                        tint = if (rowState.canScrollForward) MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }

        LazyRow(
            state = rowState,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            items(items, key = { "${it.videoId ?: it.browseId ?: it.title}_${it.subtitle}" }) { item ->
                val isArtist = item.videoId == null && (item.browseId?.startsWith("UC") == true || item.browseId?.startsWith("MPAD") == true)
                DesktopMediaCard(
                    item = item,
                    isArtist = isArtist,
                    isCurrent = item.videoId != null && item.videoId == currentSong?.videoId,
                    isPlaying = isPlaying,
                    onClick = { onItemClick(item) },
                )
            }
        }
    }
}

@Composable
private fun DesktopMediaCard(
    item: ShelfItem,
    isArtist: Boolean,
    isCurrent: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val cardShape = RoundedCornerShape(12.dp)
    val artShape = if (isArtist) CircleShape else RoundedCornerShape(10.dp)

    Column(
        modifier = Modifier
            .width(180.dp)
            .clip(cardShape)
            .background(
                when {
                    isCurrent -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)
                    hovered -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.52f)
                    else -> Color.Transparent
                },
            )
            .hoverable(interaction)
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(onClick = onClick)
            .padding(10.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(artShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            if (!item.thumbnailUrl.isNullOrBlank()) {
                AsyncImage(
                    model = item.thumbnailUrl.artworkAt(CARD_ART_PX),
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(34.dp))
            }

            if (hovered || isCurrent) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (isCurrent && isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = "Play ${item.title}",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(21.dp),
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = cleanDesktopHeading(item.title),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.W600,
            color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
        if (item.subtitle.isNotBlank()) {
            Spacer(Modifier.height(3.dp))
            Text(
                text = item.subtitle,
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 16.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
