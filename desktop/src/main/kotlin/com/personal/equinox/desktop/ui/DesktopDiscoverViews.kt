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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.personal.equinox.data.model.BrowseItem
import com.personal.equinox.data.model.BrowseType
import com.personal.equinox.data.model.CARD_ART_PX
import com.personal.equinox.data.model.EntityType
import com.personal.equinox.data.model.LibraryPage
import com.personal.equinox.data.model.LocalPlaylist
import com.personal.equinox.data.model.MoodGenre
import com.personal.equinox.data.model.MoodGenreSection
import com.personal.equinox.data.model.ROW_ART_PX
import com.personal.equinox.data.model.SearchFilter
import com.personal.equinox.data.model.SearchHistoryEntity
import com.personal.equinox.data.model.SearchResult
import com.personal.equinox.data.model.ShelfItem
import com.personal.equinox.data.model.Song
import com.personal.equinox.data.model.UiState
import com.personal.equinox.data.model.artworkAt
import com.personal.equinox.ui.components.MessageState
import com.personal.equinox.ui.components.SearchPlayingBars
import kotlinx.coroutines.launch

/**
 * Native desktop Explore view replacing the mobile-sized sharedUi ExploreScreen.
 * Adapts fluidly from compact windows to 1920px+ widescreen monitors with distinct
 * section headings (Moods & moments vs Genres) and real hover/pointer feedback.
 */
@Composable
fun DesktopExploreView(
    state: UiState<List<MoodGenreSection>>,
    listState: LazyListState,
    onCategoryClick: (MoodGenre) -> Unit,
    onRetry: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            state = listState,
            modifier = Modifier.widthIn(max = 1560.dp).fillMaxSize(),
            contentPadding = contentPadding,
        ) {
            item(key = "explore_header") {
                Column(modifier = Modifier.fillMaxWidth().padding(bottom = 22.dp)) {
                    Text(
                        text = "Explore",
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Spacer(Modifier.height(8.dp))
                    EclipseHorizonRule(modifier = Modifier.widthIn(max = 220.dp))
                }
            }

            when (state) {
                UiState.Loading -> item(key = "explore_loading") {
                    Box(Modifier.fillMaxWidth().padding(vertical = 80.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(strokeWidth = 2.5.dp, modifier = Modifier.size(30.dp))
                    }
                }

                is UiState.Error -> item(key = "explore_error") {
                    MessageState(state.message, actionLabel = "Retry", onAction = onRetry)
                }

                is UiState.Success -> {
                    val sections = state.data.filter { it.items.isNotEmpty() }
                    if (sections.isEmpty()) {
                        item(key = "explore_empty") {
                            MessageState("No moods or genres available right now.", actionLabel = "Refresh", onAction = onRetry)
                        }
                    } else {
                        sections.forEachIndexed { sectionIndex, section ->
                            val isFeaturedSection = sectionIndex == 0
                            val heading = cleanDesktopHeading(section.title).ifBlank {
                                if (isFeaturedSection) "Moods & moments" else "Genres"
                            }
                            item(key = "explore_section_${sectionIndex}_$heading") {
                                Column(modifier = Modifier.fillMaxWidth().padding(bottom = 30.dp)) {
                                    Text(
                                        text = heading,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        modifier = Modifier.padding(bottom = 14.dp),
                                    )
                                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                                        val cols = if (isFeaturedSection) {
                                            when {
                                                maxWidth >= 1260.dp -> 5
                                                maxWidth >= 960.dp -> 4
                                                maxWidth >= 640.dp -> 3
                                                else -> 2
                                            }
                                        } else {
                                            when {
                                                maxWidth >= 1320.dp -> 6
                                                maxWidth >= 1040.dp -> 5
                                                maxWidth >= 780.dp -> 4
                                                maxWidth >= 520.dp -> 3
                                                else -> 2
                                            }
                                        }
                                        val rows = section.items.chunked(cols)
                                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                            rows.forEach { rowItems ->
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                                ) {
                                                    rowItems.forEach { mood ->
                                                        if (isFeaturedSection) {
                                                            FeaturedMoodCard(
                                                                mood = mood,
                                                                onClick = { onCategoryClick(mood) },
                                                                modifier = Modifier.weight(1f),
                                                            )
                                                        } else {
                                                            CompactGenreTile(
                                                                mood = mood,
                                                                onClick = { onCategoryClick(mood) },
                                                                modifier = Modifier.weight(1f),
                                                            )
                                                        }
                                                    }
                                                    repeat(cols - rowItems.size) {
                                                        Spacer(Modifier.weight(1f))
                                                    }
                                                }
                                            }
                                        }
                                    }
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
private fun FeaturedMoodCard(
    mood: MoodGenre,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hover = remember { MutableInteractionSource() }
    val hovered by hover.collectIsHoveredAsState()
    val shape = RoundedCornerShape(12.dp)
    val accentHue = moodColor(mood)

    Box(
        modifier = modifier
            .height(88.dp)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        accentHue.copy(alpha = if (hovered) 0.30f else 0.20f),
                        accentHue.copy(alpha = if (hovered) 0.12f else 0.06f),
                        Color.Transparent,
                    ),
                ),
            )
            .border(
                width = 0.75.dp,
                color = if (hovered) accentHue.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                shape = shape,
            )
            .hoverable(hover)
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .width(3.dp)
                .height(28.dp)
                .clip(CircleShape)
                .background(accentHue.copy(alpha = 0.9f)),
        )
        Text(
            text = cleanDesktopHeading(mood.title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.W600,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.align(Alignment.CenterStart).padding(start = 14.dp, end = 8.dp),
        )
    }
}

@Composable
private fun CompactGenreTile(
    mood: MoodGenre,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hover = remember { MutableInteractionSource() }
    val hovered by hover.collectIsHoveredAsState()
    val shape = RoundedCornerShape(10.dp)
    val accentHue = moodColor(mood)

    Row(
        modifier = modifier
            .height(54.dp)
            .clip(shape)
            .background(
                if (hovered) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)
                else MaterialTheme.colorScheme.surface,
            )
            .border(
                width = 0.75.dp,
                color = if (hovered) accentHue.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                shape = shape,
            )
            .hoverable(hover)
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(accentHue),
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = cleanDesktopHeading(mood.title),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
    }
}

private fun moodColor(mood: MoodGenre): Color {
    val raw = mood.stripeColor
    if (raw != null && raw != 0L) {
        val c = Color(raw.toInt())
        return Color(c.red, c.green, c.blue, 1f)
    }
    val palette = listOf(
        Color(0xFF38BDF8),
        Color(0xFF10B981),
        Color(0xFFF59E0B),
        Color(0xFFA78BFA),
        Color(0xFFF43F5E),
        Color(0xFF14B8A6),
    )
    return palette[kotlin.math.abs(mood.title.hashCode()) % palette.size]
}

/**
 * Native desktop Library workspace replacing the mobile-sized sharedUi LibraryScreen.
 * Unifies Liked Songs, Local Music, History, Local Playlists, and signed-in YouTube Music library
 * into responsive desktop grids and track tables.
 */
@Composable
fun DesktopLibraryView(
    signedIn: Boolean,
    state: UiState<LibraryPage>,
    listState: LazyListState,
    localPlaylists: List<LocalPlaylist>,
    localTrackCount: Int,
    likedCount: Int,
    historyCount: Int,
    currentSong: Song?,
    isPlaying: Boolean,
    onOpenLocalMusic: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenLocalPlaylist: (String) -> Unit,
    onNewPlaylist: () -> Unit,
    onPlaySongs: (List<Song>, Int, String?) -> Unit,
    onShelfItemClick: (ShelfItem, String) -> Unit,
    onSongMenu: (Song) -> Unit,
    onSignIn: () -> Unit,
    onRetry: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val page = (state as? UiState.Success)?.data
    val syncedLikedSongs = page?.likedSongs.orEmpty()
    val effectiveLikedCount = maxOf(likedCount, syncedLikedSongs.size)

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            state = listState,
            modifier = Modifier.widthIn(max = 1560.dp).fillMaxSize(),
            contentPadding = contentPadding,
        ) {
            item(key = "library_header") {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 22.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Library",
                            style = MaterialTheme.typography.displayLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Spacer(Modifier.height(8.dp))
                        EclipseHorizonRule(modifier = Modifier.widthIn(max = 220.dp))
                    }
                    ActionButton(
                        label = "New Playlist",
                        primary = true,
                        onClick = onNewPlaylist,
                    )
                }
            }

            // Quick Collections Grid (adapts 2 -> 4 columns across compact & widescreen windows)
            item(key = "library_quick_cards") {
                BoxWithConstraints(modifier = Modifier.fillMaxWidth().padding(bottom = 28.dp)) {
                    val cols = if (maxWidth >= 900.dp) 4 else 2
                    val quickCards = listOf(
                        QuickLibraryCardData(
                            title = "Liked Songs",
                            subtitle = "$effectiveLikedCount track${if (effectiveLikedCount == 1) "" else "s"}",
                            icon = Icons.Rounded.Favorite,
                            highlighted = true,
                            onClick = {
                                if (syncedLikedSongs.isNotEmpty()) {
                                    onPlaySongs(syncedLikedSongs, 0, "Liked Songs")
                                } else {
                                    onOpenHistory()
                                }
                            },
                        ),
                        QuickLibraryCardData(
                            title = "Local Music",
                            subtitle = "$localTrackCount track${if (localTrackCount == 1) "" else "s"} on this PC",
                            icon = Icons.Rounded.Folder,
                            highlighted = false,
                            onClick = onOpenLocalMusic,
                        ),
                        QuickLibraryCardData(
                            title = "Recently Played",
                            subtitle = "$historyCount track${if (historyCount == 1) "" else "s"} in history",
                            icon = Icons.Rounded.History,
                            highlighted = false,
                            onClick = onOpenHistory,
                        ),
                        QuickLibraryCardData(
                            title = "Create Playlist",
                            subtitle = "${localPlaylists.size} local playlist${if (localPlaylists.size == 1) "" else "s"}",
                            icon = Icons.Rounded.Add,
                            highlighted = false,
                            onClick = onNewPlaylist,
                        ),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        quickCards.chunked(cols).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                rowItems.forEach { card ->
                                    LibraryQuickCard(
                                        data = card,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                repeat(cols - rowItems.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    }
                }
            }

            // Local Playlists Grid
            if (localPlaylists.isNotEmpty()) {
                item(key = "library_local_playlists") {
                    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 28.dp)) {
                        Text(
                            text = "Local playlists",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(bottom = 14.dp),
                        )
                        ResponsiveCardGrid(
                            items = localPlaylists.map { pl ->
                                ShelfItem(
                                    title = pl.title,
                                    subtitle = "${pl.songs.size} track${if (pl.songs.size == 1) "" else "s"}",
                                    thumbnailUrl = pl.thumbnailUrl,
                                    videoId = null,
                                    browseId = pl.id,
                                )
                            },
                            currentSong = currentSong,
                            isPlaying = isPlaying,
                            onItemClick = { item -> item.browseId?.let(onOpenLocalPlaylist) },
                        )
                    }
                }
            }

            // YouTube Music Library State
            when {
                !signedIn -> item(key = "library_guest_card") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(0.75.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
                            Text(
                                text = "Sync your YouTube Music library",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = "Sign in inside Settings to access your saved playlists, albums, artists, and liked tracks across Desktop and Android.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        ActionButton(label = "Sign In", primary = true, onClick = onSignIn)
                    }
                }

                state is UiState.Loading -> item(key = "library_loading") {
                    Box(Modifier.fillMaxWidth().padding(vertical = 48.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(strokeWidth = 2.5.dp, modifier = Modifier.size(28.dp))
                    }
                }

                state is UiState.Error -> item(key = "library_error") {
                    MessageState(state.message, actionLabel = "Retry", onAction = onRetry)
                }

                page != null -> {
                    val shelves = page.shelves.filter { it.items.isNotEmpty() }
                    shelves.forEachIndexed { idx, shelf ->
                        val title = cleanDesktopHeading(shelf.title).ifBlank { "Saved" }
                        item(key = "lib_shelf_${idx}_$title") {
                            Column(modifier = Modifier.fillMaxWidth().padding(bottom = 28.dp)) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.padding(bottom = 14.dp),
                                )
                                ResponsiveCardGrid(
                                    items = shelf.items,
                                    currentSong = currentSong,
                                    isPlaying = isPlaying,
                                    onItemClick = { onShelfItemClick(it, title) },
                                )
                            }
                        }
                    }

                    val libraryTracks = (page.likedSongs + page.librarySongs)
                        .distinctBy { it.videoId }
                        .take(30)
                    if (libraryTracks.isNotEmpty()) {
                        item(key = "lib_tracks_header") {
                            val showAlbum = libraryTracks.any { !it.albumName.isNullOrBlank() }
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Saved songs",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                                ActionButton(
                                    label = "Play All",
                                    primary = false,
                                    onClick = { onPlaySongs(libraryTracks, 0, "Library") },
                                )
                            }
                            DesktopTrackTableHeader(showAlbum = showAlbum)
                        }
                        val showAlbum = libraryTracks.any { !it.albumName.isNullOrBlank() }
                        itemsIndexed(libraryTracks, key = { i, s -> "lib_${s.videoId}_$i" }) { idx, song ->
                            DesktopTrackRow(
                                index = idx + 1,
                                song = song,
                                isCurrent = currentSong?.videoId == song.videoId,
                                isPlaying = isPlaying,
                                showAlbum = showAlbum,
                                onClick = { onPlaySongs(libraryTracks, idx, "Library") },
                                onMore = { onSongMenu(song) },
                            )
                        }
                    } else if (shelves.isEmpty() && localPlaylists.isEmpty()) {
                        item(key = "lib_empty_signed_in") {
                            MessageState("No YouTube Music playlists or saved tracks returned yet. Save albums or create a playlist to build your library.")
                        }
                    }
                }
            }
        }
    }
}

private data class QuickLibraryCardData(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val highlighted: Boolean,
    val onClick: () -> Unit,
)

@Composable
private fun LibraryQuickCard(
    data: QuickLibraryCardData,
    modifier: Modifier = Modifier,
) {
    val hover = remember { MutableInteractionSource() }
    val hovered by hover.collectIsHoveredAsState()
    val shape = RoundedCornerShape(12.dp)
    val accent = MaterialTheme.colorScheme.primary

    Row(
        modifier = modifier
            .height(78.dp)
            .clip(shape)
            .background(
                when {
                    data.highlighted -> MaterialTheme.colorScheme.surface
                    hovered -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)
                    else -> MaterialTheme.colorScheme.surface
                },
            )
            .then(
                if (data.highlighted) {
                    Modifier.background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                accent.copy(alpha = if (hovered) 0.24f else 0.16f),
                                Color.Transparent,
                            ),
                        ),
                    )
                } else {
                    Modifier
                },
            )
            .border(
                width = 0.75.dp,
                color = if (hovered || data.highlighted) accent.copy(alpha = if (hovered) 0.55f else 0.35f)
                else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                shape = shape,
            )
            .hoverable(hover)
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(onClick = data.onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (data.highlighted) accent.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = data.icon,
                contentDescription = null,
                tint = if (data.highlighted) accent else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(21.dp),
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = data.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.W600,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = data.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Native desktop Search view replacing the mobile-sized sharedUi SearchScreen.
 * Features a horizontal filter chip strip, clickable suggestion chips, an iconic 2-column
 * Top Result + Songs split on wide viewports, categorized desktop shelves, and a Recent Searches grid.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DesktopSearchView(
    query: String,
    filter: SearchFilter,
    results: UiState<List<SearchResult>>?,
    suggestions: List<String>,
    typeaheadResults: List<SearchResult>,
    history: List<SearchHistoryEntity>,
    loadingMore: Boolean,
    hasMore: Boolean,
    listState: LazyListState,
    currentSong: Song?,
    isPlaying: Boolean,
    onFilterChange: (SearchFilter) -> Unit,
    onSuggestionClick: (String) -> Unit,
    onPlaySongs: (List<Song>, Int, String?) -> Unit,
    onSongMenu: (Song) -> Unit,
    onBrowseClick: (BrowseItem) -> Unit,
    onHistoryClick: (SearchHistoryEntity) -> Unit,
    onHistoryRemove: (String) -> Unit,
    onHistoryClear: () -> Unit,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val activeRows: List<SearchResult> = when (results) {
        is UiState.Success -> results.data
        null -> typeaheadResults
        else -> emptyList()
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            state = listState,
            modifier = Modifier.widthIn(max = 1560.dp).fillMaxSize(),
            contentPadding = contentPadding,
        ) {
            // Header + Filter Chips
            item(key = "search_header") {
                Column(modifier = Modifier.fillMaxWidth().padding(bottom = 18.dp)) {
                    Text(
                        text = if (query.isBlank()) "Search" else "Results for \"$query\"",
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(8.dp))
                    EclipseHorizonRule(modifier = Modifier.widthIn(max = 240.dp))

                    if (query.isNotBlank()) {
                        Spacer(Modifier.height(16.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            SearchFilter.entries.forEach { f ->
                                SelectableChip(
                                    label = f.label,
                                    selected = filter == f,
                                    onClick = { onFilterChange(f) },
                                )
                            }
                        }
                    }
                }
            }

            // Empty query -> Recent Searches Desktop Grid
            if (query.isBlank()) {
                if (history.isEmpty()) {
                    item(key = "search_empty_landing") {
                        MessageState("Type a song, artist, album, or playlist in the search bar above (Ctrl+K).")
                    }
                } else {
                    item(key = "search_history_header") {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Recent searches",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                text = "Clear all",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .pointerHoverIcon(PointerIcon.Hand)
                                    .clickable(onClick = onHistoryClear)
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    }
                    item(key = "search_history_grid") {
                        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                            val cols = when {
                                maxWidth >= 1200.dp -> 4
                                maxWidth >= 820.dp -> 3
                                maxWidth >= 520.dp -> 2
                                else -> 1
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                history.chunked(cols).forEach { rowItems ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        rowItems.forEach { ent ->
                                            RecentSearchTile(
                                                entity = ent,
                                                onClick = { onHistoryClick(ent) },
                                                onRemove = { onHistoryRemove(ent.id) },
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                        repeat(cols - rowItems.size) { Spacer(Modifier.weight(1f)) }
                                    }
                                }
                            }
                        }
                    }
                }
                return@LazyColumn
            }

            // Sleek horizontal suggestion chips (never giant vertical phone rows)
            if (suggestions.isNotEmpty() && results !is UiState.Success) {
                item(key = "search_suggestions_strip") {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        suggestions.take(6).forEach { sug ->
                            val hover = remember { MutableInteractionSource() }
                            val hovered by hover.collectIsHoveredAsState()
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (hovered) MaterialTheme.colorScheme.surfaceVariant
                                        else MaterialTheme.colorScheme.surface,
                                    )
                                    .border(0.75.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                    .hoverable(hover)
                                    .pointerHoverIcon(PointerIcon.Hand)
                                    .clickable { onSuggestionClick(sug) }
                                    .padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Rounded.Search, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(7.dp))
                                Text(sug, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
            }

            // Loading / Error / Empty states
            when (results) {
                UiState.Loading -> {
                    item(key = "search_loading") {
                        Box(Modifier.fillMaxWidth().padding(vertical = 72.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(strokeWidth = 2.5.dp, modifier = Modifier.size(30.dp))
                        }
                    }
                    return@LazyColumn
                }

                is UiState.Error -> {
                    item(key = "search_error") {
                        MessageState(results.message, actionLabel = "Retry", onAction = onRetry)
                    }
                    return@LazyColumn
                }

                else -> Unit
            }

            if (activeRows.isEmpty()) {
                item(key = "search_no_results") {
                    MessageState(
                        if (results == null) "Press Enter to search YouTube Music for \"$query\"."
                        else "No matching results found for \"$query\".",
                    )
                }
                return@LazyColumn
            }

            // Separate rows into Top Result, Tracks, Artists, Albums, Playlists
            val topResult = activeRows.firstOrNull { it is SearchResult.TopTrack } ?: activeRows.first()
            val allTracks = activeRows.mapNotNull {
                when (it) {
                    is SearchResult.TopTrack -> it.song
                    is SearchResult.Track -> it.song
                    is SearchResult.Browse -> null
                }
            }.distinctBy { it.videoId }
            val browseItems = activeRows.mapNotNull { (it as? SearchResult.Browse)?.item }
            val artists = browseItems.filter { it.type == BrowseType.ARTIST }
            val albums = browseItems.filter { it.type == BrowseType.ALBUM }
            val playlists = browseItems.filter { it.type == BrowseType.PLAYLIST || it.type == BrowseType.OTHER }

            // Filtered Track-only layout (Songs / Videos)
            if (filter == SearchFilter.SONGS || filter == SearchFilter.VIDEOS) {
                val showAlbum = allTracks.any { !it.albumName.isNullOrBlank() }
                item(key = "search_tracks_header") { DesktopTrackTableHeader(showAlbum = showAlbum) }
                itemsIndexed(allTracks, key = { i, s -> "st_${s.videoId}_$i" }) { idx, song ->
                    DesktopTrackRow(
                        index = idx + 1,
                        song = song,
                        isCurrent = currentSong?.videoId == song.videoId,
                        isPlaying = isPlaying,
                        showAlbum = showAlbum,
                        onClick = { onPlaySongs(allTracks, idx, "Search") },
                        onMore = { onSongMenu(song) },
                    )
                }
            } else if (filter == SearchFilter.ALBUMS || filter == SearchFilter.ARTISTS || filter == SearchFilter.PLAYLISTS) {
                item(key = "search_filtered_grid") {
                    DesktopBrowseCardGrid(
                        items = browseItems,
                        onClick = onBrowseClick,
                    )
                }
            } else {
                // Iconic Desktop 2-Column Split (Top Result Hero Left + Songs List Right)
                item(key = "search_split_hero") {
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth().padding(bottom = 30.dp)) {
                        val wide = maxWidth >= 820.dp && allTracks.isNotEmpty()
                        if (wide) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(24.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Column(modifier = Modifier.weight(0.38f)) {
                                    Text(
                                        text = "Top result",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        modifier = Modifier.padding(bottom = 12.dp),
                                    )
                                    SearchTopResultHeroCard(
                                        result = topResult,
                                        currentSong = currentSong,
                                        isPlaying = isPlaying,
                                        onPlaySong = { song -> onPlaySongs(listOf(song), 0, "Search") },
                                        onBrowse = onBrowseClick,
                                    )
                                }
                                Column(modifier = Modifier.weight(0.62f)) {
                                    Text(
                                        text = "Songs",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        modifier = Modifier.padding(bottom = 12.dp),
                                    )
                                    allTracks.take(5).forEachIndexed { idx, song ->
                                        CompactSearchSongRow(
                                            song = song,
                                            isCurrent = currentSong?.videoId == song.videoId,
                                            isPlaying = isPlaying,
                                            onClick = { onPlaySongs(allTracks, idx, "Search") },
                                            onMore = { onSongMenu(song) },
                                        )
                                    }
                                }
                            }
                        } else {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "Top result",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.padding(bottom = 12.dp),
                                )
                                SearchTopResultHeroCard(
                                    result = topResult,
                                    currentSong = currentSong,
                                    isPlaying = isPlaying,
                                    onPlaySong = { song -> onPlaySongs(listOf(song), 0, "Search") },
                                    onBrowse = onBrowseClick,
                                )
                                if (allTracks.isNotEmpty()) {
                                    Spacer(Modifier.height(24.dp))
                                    Text(
                                        text = "Songs",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        modifier = Modifier.padding(bottom = 10.dp),
                                    )
                                    allTracks.take(6).forEachIndexed { idx, song ->
                                        CompactSearchSongRow(
                                            song = song,
                                            isCurrent = currentSong?.videoId == song.videoId,
                                            isPlaying = isPlaying,
                                            onClick = { onPlaySongs(allTracks, idx, "Search") },
                                            onMore = { onSongMenu(song) },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Categorized Horizontal Shelves (Artists, Albums, Playlists)
                if (artists.isNotEmpty()) {
                    item(key = "search_artists_shelf") {
                        DesktopBrowseShelf("Artists", artists, onBrowseClick)
                        Spacer(Modifier.height(28.dp))
                    }
                }
                if (albums.isNotEmpty()) {
                    item(key = "search_albums_shelf") {
                        DesktopBrowseShelf("Albums", albums, onBrowseClick)
                        Spacer(Modifier.height(28.dp))
                    }
                }
                if (playlists.isNotEmpty()) {
                    item(key = "search_playlists_shelf") {
                        DesktopBrowseShelf("Playlists", playlists, onBrowseClick)
                        Spacer(Modifier.height(28.dp))
                    }
                }
                if (allTracks.size > 5) {
                    val remaining = allTracks.drop(5)
                    item(key = "search_more_songs_header") {
                        Text(
                            text = "More songs",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(bottom = 10.dp),
                        )
                    }
                    itemsIndexed(remaining, key = { i, s -> "more_${s.videoId}_$i" }) { idx, song ->
                        CompactSearchSongRow(
                            song = song,
                            isCurrent = currentSong?.videoId == song.videoId,
                            isPlaying = isPlaying,
                            onClick = { onPlaySongs(allTracks, idx + 5, "Search") },
                            onMore = { onSongMenu(song) },
                        )
                    }
                }
            }

            if (hasMore && results is UiState.Success) {
                item(key = "search_load_more") {
                    Box(Modifier.fillMaxWidth().padding(vertical = 16.dp), contentAlignment = Alignment.Center) {
                        ActionButton(
                            label = if (loadingMore) "Loading more..." else "Load more results",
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

@Composable
private fun SearchTopResultHeroCard(
    result: SearchResult,
    currentSong: Song?,
    isPlaying: Boolean,
    onPlaySong: (Song) -> Unit,
    onBrowse: (BrowseItem) -> Unit,
) {
    val hover = remember { MutableInteractionSource() }
    val hovered by hover.collectIsHoveredAsState()
    val shape = RoundedCornerShape(14.dp)

    val title: String
    val subtitle: String
    val typeLabel: String
    val artUrl: String?
    val isArtist: Boolean
    val isCurrent: Boolean
    val onClick: () -> Unit

    when (result) {
        is SearchResult.TopTrack -> {
            title = result.song.title
            subtitle = result.song.artist
            typeLabel = "Song"
            artUrl = result.song.thumbnailUrl
            isArtist = false
            isCurrent = currentSong?.videoId == result.song.videoId
            onClick = { onPlaySong(result.song) }
        }
        is SearchResult.Track -> {
            title = result.song.title
            subtitle = result.song.artist
            typeLabel = "Song"
            artUrl = result.song.thumbnailUrl
            isArtist = false
            isCurrent = currentSong?.videoId == result.song.videoId
            onClick = { onPlaySong(result.song) }
        }
        is SearchResult.Browse -> {
            title = result.item.title
            subtitle = result.item.subtitle
            typeLabel = result.item.type.name.lowercase().replaceFirstChar { it.uppercase() }
            artUrl = result.item.thumbnailUrl
            isArtist = result.item.type == BrowseType.ARTIST
            isCurrent = false
            onClick = { onBrowse(result.item) }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(228.dp)
            .clip(shape)
            .background(
                if (hovered) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)
                else MaterialTheme.colorScheme.surface,
            )
            .border(
                width = 0.75.dp,
                color = if (hovered) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                shape = shape,
            )
            .hoverable(hover)
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(onClick = onClick)
            .padding(20.dp),
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(if (isArtist) CircleShape else RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center,
            ) {
                if (!artUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = artUrl.artworkAt(CARD_ART_PX),
                        contentDescription = title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Icon(
                        imageVector = if (isArtist) Icons.Rounded.Person else Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(36.dp),
                    )
                }
            }
            Column(modifier = Modifier.padding(end = 56.dp)) {
                Text(
                    text = cleanDesktopHeading(title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                val metaLine = when {
                    subtitle.isBlank() -> typeLabel
                    subtitle.startsWith(typeLabel, ignoreCase = true) -> subtitle
                    else -> "$typeLabel · $subtitle"
                }
                Text(
                    text = metaLine,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(46.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (isCurrent && isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = if (isArtist) "Open $title" else "Play $title",
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(25.dp),
            )
        }
    }
}

@Composable
private fun CompactSearchSongRow(
    song: Song,
    isCurrent: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onMore: () -> Unit,
) {
    val hover = remember { MutableInteractionSource() }
    val hovered by hover.collectIsHoveredAsState()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(
                when {
                    isCurrent -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)
                    hovered -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    else -> Color.Transparent
                },
            )
            .hoverable(hover)
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            if (!song.thumbnailUrl.isNullOrBlank()) {
                AsyncImage(
                    model = song.thumbnailUrl.artworkAt(ROW_ART_PX),
                    contentDescription = song.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Icon(Icons.Rounded.MusicNote, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
            }
            if (hovered && !(isCurrent && isPlaying)) {
                Box(
                    modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.PlayArrow, null, tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = song.title,
                style = MaterialTheme.typography.titleSmall,
                color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = song.artist,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (isCurrent && isPlaying) {
            SearchPlayingBars()
            Spacer(Modifier.width(10.dp))
        }
        if (!song.durationText.isNullOrBlank()) {
            Text(
                text = song.durationText.orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.End,
                modifier = Modifier.width(44.dp),
            )
        }
        IconButton(onClick = onMore, modifier = Modifier.size(32.dp).pointerHoverIcon(PointerIcon.Hand)) {
            Icon(Icons.Rounded.MoreVert, contentDescription = "More actions", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(17.dp))
        }
    }
}

@Composable
private fun RecentSearchTile(
    entity: SearchHistoryEntity,
    onClick: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hover = remember { MutableInteractionSource() }
    val hovered by hover.collectIsHoveredAsState()
    val shape = RoundedCornerShape(10.dp)
    val isArtist = entity.entityType == EntityType.ARTIST

    Row(
        modifier = modifier
            .height(64.dp)
            .clip(shape)
            .background(
                if (hovered) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)
                else MaterialTheme.colorScheme.surface,
            )
            .border(0.75.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), shape)
            .hoverable(hover)
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(if (isArtist) CircleShape else RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            if (!entity.artworkUrl.isNullOrBlank()) {
                AsyncImage(
                    model = entity.artworkUrl.artworkAt(ROW_ART_PX),
                    contentDescription = entity.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Icon(Icons.Rounded.History, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = cleanDesktopHeading(entity.title),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
            if (entity.subtitle.isNotBlank()) {
                Text(
                    text = entity.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        IconButton(onClick = onRemove, modifier = Modifier.size(28.dp).pointerHoverIcon(PointerIcon.Hand)) {
            Icon(Icons.Rounded.Close, contentDescription = "Remove from history", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(15.dp))
        }
    }
}

@Composable
private fun DesktopBrowseShelf(
    title: String,
    items: List<BrowseItem>,
    onClick: (BrowseItem) -> Unit,
) {
    val rowState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(
                    onClick = { scope.launch { rowState.animateScrollToItem((rowState.firstVisibleItemIndex - 3).coerceAtLeast(0)) } },
                    enabled = rowState.canScrollBackward,
                    modifier = Modifier.size(30.dp).pointerHoverIcon(if (rowState.canScrollBackward) PointerIcon.Hand else PointerIcon.Default),
                ) {
                    Icon(
                        Icons.Rounded.ChevronLeft,
                        contentDescription = "Scroll left",
                        tint = if (rowState.canScrollBackward) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                        modifier = Modifier.size(20.dp),
                    )
                }
                IconButton(
                    onClick = { scope.launch { rowState.animateScrollToItem((rowState.firstVisibleItemIndex + 3).coerceAtMost((items.size - 1).coerceAtLeast(0))) } },
                    enabled = rowState.canScrollForward,
                    modifier = Modifier.size(30.dp).pointerHoverIcon(if (rowState.canScrollForward) PointerIcon.Hand else PointerIcon.Default),
                ) {
                    Icon(
                        Icons.Rounded.ChevronRight,
                        contentDescription = "Scroll right",
                        tint = if (rowState.canScrollForward) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
        LazyRow(state = rowState, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            items(items, key = { "${it.browseId}_${it.title}" }) { item ->
                BrowseCardTile(item = item, onClick = { onClick(item) }, modifier = Modifier.width(178.dp))
            }
        }
    }
}

@Composable
private fun DesktopBrowseCardGrid(
    items: List<BrowseItem>,
    onClick: (BrowseItem) -> Unit,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val cols = (maxWidth / 196.dp).toInt().coerceIn(2, 7)
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            items.chunked(cols).forEach { rowItems ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    rowItems.forEach { item ->
                        BrowseCardTile(item = item, onClick = { onClick(item) }, modifier = Modifier.weight(1f))
                    }
                    repeat(cols - rowItems.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun BrowseCardTile(
    item: BrowseItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hover = remember { MutableInteractionSource() }
    val hovered by hover.collectIsHoveredAsState()
    val isArtist = item.type == BrowseType.ARTIST
    val cardShape = RoundedCornerShape(12.dp)

    Column(
        modifier = modifier
            .clip(cardShape)
            .background(if (hovered) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f) else Color.Transparent)
            .hoverable(hover)
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(onClick = onClick)
            .padding(10.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(if (isArtist) CircleShape else RoundedCornerShape(10.dp))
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
                Icon(
                    imageVector = if (isArtist) Icons.Rounded.Person else Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(34.dp),
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = cleanDesktopHeading(item.title),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.W600,
            color = MaterialTheme.colorScheme.onSurface,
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

@Composable
private fun ResponsiveCardGrid(
    items: List<ShelfItem>,
    currentSong: Song?,
    isPlaying: Boolean,
    onItemClick: (ShelfItem) -> Unit,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val cols = (maxWidth / 196.dp).toInt().coerceIn(2, 7)
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            items.chunked(cols).forEach { rowItems ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    rowItems.forEach { item ->
                        val isArtist = item.videoId == null && (item.browseId?.startsWith("UC") == true || item.browseId?.startsWith("MPAD") == true)
                        val isCurrent = item.videoId != null && item.videoId == currentSong?.videoId
                        val hover = remember { MutableInteractionSource() }
                        val hovered by hover.collectIsHoveredAsState()
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    when {
                                        isCurrent -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)
                                        hovered -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                        else -> Color.Transparent
                                    },
                                )
                                .hoverable(hover)
                                .pointerHoverIcon(PointerIcon.Hand)
                                .clickable { onItemClick(item) }
                                .padding(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                                    .clip(if (isArtist) CircleShape else RoundedCornerShape(10.dp))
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
                                    Icon(Icons.Rounded.MusicNote, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(34.dp))
                                }
                                if (hovered || isCurrent) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(8.dp)
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = if (isCurrent && isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = "Play ${item.title}",
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(20.dp),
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
                    repeat(cols - rowItems.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}
