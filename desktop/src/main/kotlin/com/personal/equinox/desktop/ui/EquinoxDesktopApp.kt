package com.personal.equinox.desktop.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.personal.equinox.connect.EquiCommand
import com.personal.equinox.connect.EquiCommandType
import com.personal.equinox.connect.toEquiTrack
import com.personal.equinox.connect.toSong
import com.personal.equinox.data.LocalPlaylistManager
import com.personal.equinox.data.YtMusicRepository
import com.personal.equinox.data.model.BrowseItem
import com.personal.equinox.data.model.BrowseType
import com.personal.equinox.data.model.EntityType
import com.personal.equinox.data.model.HomeShelf
import com.personal.equinox.data.model.LibraryPage
import com.personal.equinox.data.model.MoodGenreSection
import com.personal.equinox.data.model.ROW_ART_PX
import com.personal.equinox.data.model.SearchFilter
import com.personal.equinox.data.model.SearchHistoryEntity
import com.personal.equinox.data.model.SearchResult
import com.personal.equinox.data.model.ShelfItem
import com.personal.equinox.data.model.Song
import com.personal.equinox.data.model.UiState
import com.personal.equinox.data.model.artworkAt
import com.personal.equinox.desktop.DesktopBuildInfo
import com.personal.equinox.desktop.connect.DesktopEquiConnectManager
import com.personal.equinox.desktop.data.DesktopAuthStore
import com.personal.equinox.desktop.data.DesktopHosts
import com.personal.equinox.desktop.data.DesktopLocalLibrary
import com.personal.equinox.desktop.data.DesktopPaths
import com.personal.equinox.desktop.data.DesktopRightPanel
import com.personal.equinox.desktop.data.DesktopSettings
import com.personal.equinox.desktop.data.DesktopUpdateChecker
import com.personal.equinox.desktop.data.DesktopUpdateState
import com.personal.equinox.desktop.playback.DesktopPlayerController
import com.personal.equinox.sharedui.resources.Res
import com.personal.equinox.sharedui.resources.ic_logo
import com.personal.equinox.ui.LocalPullToRefreshEnabled
import com.personal.equinox.ui.icons.EquinoxIcons
import com.personal.equinox.ui.player.RepeatModes
import com.personal.equinox.ui.player.ThinSlider
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.jetbrains.compose.resources.painterResource
import java.util.Locale
import kotlin.math.roundToLong

enum class DesktopTab(val label: String) {
    HOME("For You"),
    EXPLORE("Explore"),
    LIBRARY("Library"),
    SEARCH("Search"),
    LOCAL("Local Music"),
    HISTORY("History"),
    SETTINGS("Settings"),
}

private data class NavEntry(
    val tab: DesktopTab,
    val detail: DetailTarget? = null,
)

private val searchHistoryJson = Json { ignoreUnknownKeys = true; encodeDefaults = true }

@Composable
fun EquinoxDesktopApp(
    controller: DesktopPlayerController,
    equiConnect: DesktopEquiConnectManager,
    searchFocusRequester: FocusRequester,
    isFullscreen: Boolean,
    onEnterFullscreen: () -> Unit,
    onSearchActiveChanged: (Boolean) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val themeMode by DesktopSettings.themeMode.collectAsState()
    val colorTheme by DesktopSettings.colorTheme.collectAsState()
    val font by DesktopSettings.font.collectAsState()
    val sidebarCollapsed by DesktopSettings.sidebarCollapsed.collectAsState()
    val rightPanel by DesktopSettings.rightPanel.collectAsState()

    val signedIn by DesktopAuthStore.signedIn.collectAsState()
    val account by DesktopAuthStore.account.collectAsState()
    val localPlaylists by LocalPlaylistManager.playlists.collectAsState()
    val localSongs by DesktopLocalLibrary.songs.collectAsState()
    val updateState by DesktopUpdateChecker.state.collectAsState()
    val toastMessage by DesktopHosts.toastMessage.collectAsState()

    // Local playback state
    val localSong by controller.currentSong.collectAsState()
    val localIsPlaying by controller.isPlaying.collectAsState()
    val localIsLoading by controller.isLoading.collectAsState()
    val localDurationMs by controller.durationMs.collectAsState()
    val localQueue by controller.queue.collectAsState()
    val localQueueIndex by controller.queueIndex.collectAsState()
    val localRepeatMode by controller.repeatMode.collectAsState()
    val localShuffle by controller.shuffleEnabled.collectAsState()
    val localVolume by DesktopSettings.volume.collectAsState()
    val outputFormat by controller.outputFormat.collectAsState()

    // Equi Connect live state (Spotify-Connect-style active output)
    val peers by equiConnect.peers.collectAsState()
    val activeTargetPeerId by equiConnect.activeTargetPeerId.collectAsState()
    val remoteState by equiConnect.activeRemoteState.collectAsState()
    val activeRemotePeer = remember(peers, activeTargetPeerId) {
        peers.firstOrNull { it.deviceId == activeTargetPeerId }
    }
    val isRemoteMode = activeRemotePeer != null && remoteState != null

    // Smooth remote clock ticker (pauses in main window while Fullscreen host owns the ticker)
    var remoteClockMs by remember { mutableLongStateOf(0L) }
    LaunchedEffect(isRemoteMode, remoteState, isFullscreen) {
        val rs = remoteState
        if (!isRemoteMode || rs == null || isFullscreen) {
            if (!isRemoteMode || rs == null) remoteClockMs = 0L
            return@LaunchedEffect
        }
        while (true) {
            val est = rs.interpolatedPositionMs()
            remoteClockMs = est
            rs.currentTrack?.toSong()?.let { song ->
                controller.syncRemoteLyricsAndClock(song, est, rs.isPlaying, rs.durationMs)
            }
            delay(250L)
        }
    }

    // Unified Effective Playback State (Local PC OR Active Remote Device)
    val effectiveSong: Song? = if (isRemoteMode) remoteState?.currentTrack?.toSong() else localSong
    val effectiveIsPlaying: Boolean = if (isRemoteMode) remoteState?.isPlaying == true else localIsPlaying
    val effectiveIsLoading: Boolean = if (isRemoteMode) false else localIsLoading
    val effectiveDurationMs: Long = if (isRemoteMode) remoteState?.durationMs ?: 0L else localDurationMs
    val effectivePositionMs: Long = if (isRemoteMode) remoteClockMs else controller.position.positionMs
    val effectiveQueue: List<Song> = remember(isRemoteMode, remoteState, localQueue) {
        if (isRemoteMode) remoteState?.queue?.map { it.toSong() }.orEmpty() else localQueue
    }
    val effectiveQueueIndex: Int = if (isRemoteMode) remoteState?.queueIndex ?: -1 else localQueueIndex
    val effectiveRepeatMode: Int = if (isRemoteMode) remoteState?.repeatMode ?: RepeatModes.OFF else localRepeatMode
    val effectiveShuffle: Boolean = if (isRemoteMode) remoteState?.shuffleEnabled == true else localShuffle
    val effectiveVolume: Float = if (isRemoteMode) remoteState?.volume ?: 0.85f else localVolume

    val lyrics by controller.lyrics.collectAsState()
    val lyricsSource by controller.lyricsSource.collectAsState()
    val lyricsUnavailable by controller.lyricsUnavailable.collectAsState()
    val likedIds by controller.likedIds.collectAsState()
    val history by controller.history.collectAsState()

    // Unified Playback Actions (Transparently route to Local PC OR Active Remote Phone!)
    fun playTracks(songs: List<Song>, startIndex: Int = 0, sourceLabel: String? = null) {
        if (songs.isEmpty()) return
        if (isRemoteMode) {
            equiConnect.playSongsOnActiveRemote(songs, startIndex)
        } else {
            controller.play(songs, startIndex, sourceLabel)
        }
    }

    fun dispatchPlayPause() {
        if (isRemoteMode) equiConnect.sendToActiveRemote(EquiCommand(EquiCommandType.PLAY_PAUSE))
        else controller.togglePlayPause()
    }

    fun dispatchNext() {
        if (isRemoteMode) equiConnect.sendToActiveRemote(EquiCommand(EquiCommandType.NEXT))
        else controller.next()
    }

    fun dispatchPrevious() {
        if (isRemoteMode) equiConnect.sendToActiveRemote(EquiCommand(EquiCommandType.PREVIOUS))
        else controller.previous()
    }

    fun dispatchSeekMs(ms: Long) {
        if (isRemoteMode) equiConnect.sendToActiveRemote(EquiCommand(EquiCommandType.SEEK, positionMs = ms.coerceAtLeast(0L)))
        else controller.seekTo(ms)
    }

    fun dispatchSeekFraction(fraction: Float) {
        val dur = effectiveDurationMs
        if (dur <= 0L) return
        dispatchSeekMs((fraction.coerceIn(0f, 1f) * dur).roundToLong())
    }

    fun dispatchVolume(level: Float) {
        val v = level.coerceIn(0f, 1f)
        if (isRemoteMode) equiConnect.sendToActiveRemote(EquiCommand(EquiCommandType.SET_VOLUME, volume = v))
        else controller.setVolume(v)
    }

    fun dispatchShuffle() {
        if (isRemoteMode) equiConnect.sendToActiveRemote(EquiCommand(EquiCommandType.TOGGLE_SHUFFLE))
        else controller.toggleShuffle()
    }

    fun dispatchRepeat() {
        if (isRemoteMode) equiConnect.sendToActiveRemote(EquiCommand(EquiCommandType.CYCLE_REPEAT))
        else controller.cycleRepeat()
    }

    fun dispatchJumpToQueue(index: Int) {
        if (isRemoteMode) equiConnect.sendToActiveRemote(EquiCommand(EquiCommandType.JUMP_TO, queueIndex = index))
        else controller.jumpTo(index)
    }

    fun dispatchPlayNext(song: Song) {
        if (isRemoteMode) equiConnect.sendToActiveRemote(EquiCommand(EquiCommandType.PLAY_NEXT, track = song.toEquiTrack()))
        else controller.playNext(song)
    }

    fun dispatchAddToQueue(song: Song) {
        if (isRemoteMode) equiConnect.sendToActiveRemote(EquiCommand(EquiCommandType.ADD_TO_QUEUE, track = song.toEquiTrack()))
        else controller.addToQueue(song)
    }

    // --- Browser-style Back/Forward Navigation Stack ---
    var navHistory by remember { mutableStateOf(listOf(NavEntry(DesktopTab.HOME))) }
    var navCursor by remember { mutableIntStateOf(0) }
    val currentNav = navHistory.getOrElse(navCursor) { NavEntry(DesktopTab.HOME) }
    val activeTab = currentNav.tab
    val activeDetail = currentNav.detail

    fun navigateTo(entry: NavEntry) {
        if (entry == currentNav) return
        val trimmed = navHistory.take(navCursor + 1) + entry
        navHistory = trimmed.takeLast(40)
        navCursor = navHistory.lastIndex
    }

    fun goBack() {
        if (navCursor > 0) navCursor--
    }

    fun goForward() {
        if (navCursor < navHistory.lastIndex) navCursor++
    }

    var activeSongMenu by remember { mutableStateOf<Song?>(null) }
    var newPlaylistOpen by remember { mutableStateOf(false) }
    var authRefreshTick by remember { mutableIntStateOf(0) }

    // --- Feed states ---
    var homeState by remember { mutableStateOf<UiState<List<HomeShelf>>>(UiState.Loading) }
    var homeContinuation by remember { mutableStateOf<String?>(null) }
    var homeLoadingMore by remember { mutableStateOf(false) }
    var exploreState by remember { mutableStateOf<UiState<List<MoodGenreSection>>>(UiState.Loading) }
    var libraryState by remember { mutableStateOf<UiState<LibraryPage>>(UiState.Loading) }

    // --- Search state ---
    var searchQuery by remember { mutableStateOf("") }
    var searchFilter by remember { mutableStateOf(SearchFilter.ALL) }
    var searchResults by remember { mutableStateOf<UiState<List<SearchResult>>?>(null) }
    var searchContinuation by remember { mutableStateOf<String?>(null) }
    var searchLoadingMore by remember { mutableStateOf(false) }
    var searchSuggestions by remember { mutableStateOf<List<String>>(emptyList()) }
    var searchTypeahead by remember { mutableStateOf<List<SearchResult>>(emptyList()) }
    var searchScrollReset by remember { mutableIntStateOf(0) }
    var searchHistory by remember {
        mutableStateOf(
            runCatching {
                if (DesktopPaths.searchHistoryFile.isFile) {
                    searchHistoryJson.decodeFromString<List<SearchHistoryEntity>>(DesktopPaths.searchHistoryFile.readText())
                } else emptyList()
            }.getOrDefault(emptyList()),
        )
    }

    val homeListState = rememberLazyListState()
    val exploreListState = rememberLazyListState()
    val libraryListState = rememberLazyListState()
    val searchListState = rememberLazyListState()

    fun saveSearchHistory(next: List<SearchHistoryEntity>) {
        searchHistory = next
        scope.launch {
            runCatching { DesktopPaths.searchHistoryFile.writeText(searchHistoryJson.encodeToString(next)) }
        }
    }

    fun recordSearchEntity(entity: SearchHistoryEntity) {
        val next = (listOf(entity) + searchHistory.filterNot { it.id == entity.id }).take(25)
        saveSearchHistory(next)
    }

    fun runSearch(query: String = searchQuery, filter: SearchFilter = searchFilter) {
        val q = query.trim()
        if (q.isEmpty()) {
            searchResults = null
            searchContinuation = null
            return
        }
        navigateTo(NavEntry(DesktopTab.SEARCH))
        searchResults = UiState.Loading
        searchScrollReset++
        scope.launch {
            YtMusicRepository.searchPage(q, filter, anonymous = !signedIn).fold(
                onSuccess = { page ->
                    searchResults = UiState.Success(page.rows)
                    searchContinuation = page.continuation
                },
                onFailure = { err ->
                    searchResults = UiState.Error(err.message ?: "Search failed")
                },
            )
        }
    }

    fun openShelfItem(item: ShelfItem, shelfTitle: String = "") {
        val vid = item.videoId
        val bid = item.browseId
        when {
            !vid.isNullOrBlank() -> {
                val song = Song(
                    videoId = vid,
                    title = item.title,
                    artist = item.subtitle,
                    thumbnailUrl = item.thumbnailUrl,
                    isVideo = item.isVideo,
                )
                playTracks(listOf(song), 0, sourceLabel = shelfTitle.ifBlank { null })
            }
            !bid.isNullOrBlank() && bid.startsWith("local:") -> navigateTo(NavEntry(DesktopTab.LOCAL))
            !bid.isNullOrBlank() && bid.startsWith("lp_") -> navigateTo(NavEntry(activeTab, DetailTarget.LocalPlaylistTarget(bid)))
            !bid.isNullOrBlank() && (bid.startsWith("UC") || bid.startsWith("MPAD")) -> {
                navigateTo(NavEntry(activeTab, DetailTarget.Artist(bid, item.title, item.thumbnailUrl)))
            }
            !bid.isNullOrBlank() -> {
                navigateTo(NavEntry(activeTab, DetailTarget.Collection(bid, item.title, item.subtitle, item.thumbnailUrl)))
            }
        }
    }

    fun openBrowseItem(item: BrowseItem) {
        recordSearchEntity(
            SearchHistoryEntity(
                id = item.browseId,
                title = item.title,
                subtitle = item.subtitle,
                artworkUrl = item.thumbnailUrl,
                entityType = when (item.type) {
                    BrowseType.ALBUM -> EntityType.ALBUM
                    BrowseType.ARTIST -> EntityType.ARTIST
                    BrowseType.PLAYLIST -> EntityType.PLAYLIST
                    else -> EntityType.OTHER
                },
            ),
        )
        val target = if (item.type == BrowseType.ARTIST) {
            DetailTarget.Artist(item.browseId, item.title, item.thumbnailUrl)
        } else {
            DetailTarget.Collection(item.browseId, item.title, item.subtitle, item.thumbnailUrl)
        }
        navigateTo(NavEntry(activeTab, target))
    }

    fun loadHome() {
        homeState = UiState.Loading
        scope.launch {
            YtMusicRepository.home().fold(
                onSuccess = { feed ->
                    homeState = UiState.Success(feed.shelves)
                    homeContinuation = feed.continuation
                    // Auto-fill initial viewport when YouTube Music returns only 1-3 shelves on the first page
                    val token = feed.continuation
                    if (feed.shelves.size < 4 && !token.isNullOrBlank()) {
                        homeLoadingMore = true
                        YtMusicRepository.moreHome(token).onSuccess { more ->
                            val existing = (homeState as? UiState.Success)?.data.orEmpty()
                            homeState = UiState.Success(existing + more.shelves)
                            homeContinuation = more.continuation
                        }
                        homeLoadingMore = false
                    }
                },
                onFailure = { err ->
                    homeState = UiState.Error(err.message ?: "Could not load YouTube Music home")
                },
            )
        }
    }

    fun loadExplore() {
        exploreState = UiState.Loading
        scope.launch {
            YtMusicRepository.moodAndGenres().fold(
                onSuccess = { exploreState = UiState.Success(it) },
                onFailure = { exploreState = UiState.Error(it.message ?: "Could not load Explore") },
            )
        }
    }

    fun loadLibrary() {
        if (!signedIn) {
            libraryState = UiState.Success(LibraryPage(likedSongs = emptyList(), librarySongs = emptyList(), shelves = emptyList()))
            return
        }
        libraryState = UiState.Loading
        scope.launch {
            YtMusicRepository.library().fold(
                onSuccess = { libraryState = UiState.Success(it) },
                onFailure = { libraryState = UiState.Error(it.message ?: "Could not load Library") },
            )
        }
    }

    LaunchedEffect(authRefreshTick) {
        loadHome()
        loadExplore()
        loadLibrary()
        DesktopAuthStore.refreshAccount()
    }
    LaunchedEffect(Unit) {
        DesktopLocalLibrary.rescan()
        if (DesktopSettings.autoCheckUpdates.value) {
            delay(2_500L)
            DesktopUpdateChecker.check(manual = false)
        }
    }

    LaunchedEffect(searchQuery, activeTab) {
        onSearchActiveChanged(searchQuery.isNotBlank() || activeTab == DesktopTab.SEARCH || activeTab == DesktopTab.SETTINGS)
        val q = searchQuery.trim()
        if (q.length < 2) {
            searchSuggestions = emptyList()
            searchTypeahead = emptyList()
            return@LaunchedEffect
        }
        delay(220L)
        launch { YtMusicRepository.searchSuggestions(q).onSuccess { searchSuggestions = it } }
        launch { YtMusicRepository.searchTypeahead(q).onSuccess { searchTypeahead = it.rows } }
    }

    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            delay(3_200L)
            DesktopHosts.clearToast()
        }
    }

    EquinoxDesktopTheme(
        themeMode = themeMode,
        colorTheme = colorTheme,
        font = font,
        artworkUrl = effectiveSong?.thumbnailUrl,
    ) {
        CompositionLocalProvider(LocalPullToRefreshEnabled provides false) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
            ) {
                val isCompact = maxWidth < 1080.dp
                val isMedium = maxWidth < 1300.dp
                val hasSidePanel = rightPanel != DesktopRightPanel.NONE
                val overlaySidePanel = hasSidePanel && maxWidth < 1140.dp
                val effectiveSidebarCollapsed = sidebarCollapsed || isCompact || (isMedium && hasSidePanel && !overlaySidePanel)
                val sidePanelWidth = if (maxWidth >= 1380.dp) 340.dp else 304.dp
                val pageHPad = when {
                    maxWidth >= 1400.dp -> 34.dp
                    maxWidth >= 1100.dp -> 26.dp
                    else -> 18.dp
                }

                Column(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        Row(modifier = Modifier.fillMaxSize()) {
                            DesktopNavRail(
                                collapsed = effectiveSidebarCollapsed,
                                activeTab = activeTab,
                                hasDetail = activeDetail != null,
                                signedIn = signedIn,
                                accountName = account?.name,
                                localTrackCount = localSongs.size,
                                localPlaylists = localPlaylists,
                                updateAvailable = updateState is DesktopUpdateState.Available,
                                onToggleCollapse = { DesktopSettings.setSidebarCollapsed(!sidebarCollapsed) },
                                onSelectTab = { tab -> navigateTo(NavEntry(tab)) },
                                onOpenLocalPlaylist = { plId -> navigateTo(NavEntry(DesktopTab.LIBRARY, DetailTarget.LocalPlaylistTarget(plId))) },
                                onNewPlaylist = { newPlaylistOpen = true },
                                onOpenAndroidRepo = { DesktopUpdateChecker.openExternalUrl(DesktopBuildInfo.ANDROID_REPO_URL) },
                            )

                            VerticalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))

                            Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                DesktopTopBar(
                                    canGoBack = navCursor > 0,
                                    canGoForward = navCursor < navHistory.lastIndex,
                                    searchQuery = searchQuery,
                                    searchFocusRequester = searchFocusRequester,
                                    horizontalPadding = pageHPad,
                                    onBack = ::goBack,
                                    onForward = ::goForward,
                                    onSearchQueryChange = { q ->
                                        searchQuery = q
                                        searchResults = null
                                        searchContinuation = null
                                        if (q.isNotBlank() && (activeTab != DesktopTab.SEARCH || activeDetail != null)) {
                                            navigateTo(NavEntry(DesktopTab.SEARCH))
                                        }
                                    },
                                    onSearchSubmit = { runSearch() },
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))

                                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                    val pagePadding = PaddingValues(horizontal = pageHPad, vertical = 22.dp)
                                    if (activeDetail != null) {
                                        DesktopDetailView(
                                            target = activeDetail,
                                            currentSong = effectiveSong,
                                            isPlaying = effectiveIsPlaying,
                                            onBack = ::goBack,
                                            onPlaySongs = { list, idx, src -> playTracks(list, idx, src) },
                                            onSongMenu = { activeSongMenu = it },
                                            onOpenShelfItem = { openShelfItem(it) },
                                            contentPadding = pagePadding,
                                        )
                                    } else {
                                        when (activeTab) {
                                            DesktopTab.HOME -> DesktopHomeView(
                                                state = homeState,
                                                listState = homeListState,
                                                currentSong = effectiveSong,
                                                isPlaying = effectiveIsPlaying,
                                                signedIn = signedIn,
                                                accountName = account?.name,
                                                loadingMore = homeLoadingMore,
                                                hasMore = homeContinuation != null,
                                                onItemClick = { item, shelfTitle -> openShelfItem(item, shelfTitle) },
                                                onItemMore = { item ->
                                                    item.videoId?.let { vid ->
                                                        activeSongMenu = Song(vid, item.title, item.subtitle, item.thumbnailUrl, isVideo = item.isVideo)
                                                    }
                                                },
                                                onRefresh = ::loadHome,
                                                onLoadMore = {
                                                    val token = homeContinuation ?: return@DesktopHomeView
                                                    if (!homeLoadingMore) {
                                                        homeLoadingMore = true
                                                        scope.launch {
                                                            YtMusicRepository.moreHome(token).onSuccess { more ->
                                                                val existing = (homeState as? UiState.Success)?.data.orEmpty()
                                                                homeState = UiState.Success(existing + more.shelves)
                                                                homeContinuation = more.continuation
                                                            }
                                                            homeLoadingMore = false
                                                        }
                                                    }
                                                },
                                                onOpenSettings = { navigateTo(NavEntry(DesktopTab.SETTINGS)) },
                                                contentPadding = pagePadding,
                                            )

                                            DesktopTab.EXPLORE -> DesktopExploreView(
                                                state = exploreState,
                                                listState = exploreListState,
                                                onCategoryClick = { mood ->
                                                    navigateTo(
                                                        NavEntry(
                                                            DesktopTab.EXPLORE,
                                                            DetailTarget.MoodCategory(mood.browseId, mood.params, mood.title),
                                                        ),
                                                    )
                                                },
                                                onRetry = ::loadExplore,
                                                contentPadding = pagePadding,
                                            )

                                            DesktopTab.LIBRARY -> DesktopLibraryView(
                                                signedIn = signedIn,
                                                state = libraryState,
                                                listState = libraryListState,
                                                localPlaylists = localPlaylists,
                                                localTrackCount = localSongs.size,
                                                likedCount = likedIds.size,
                                                historyCount = history.size,
                                                currentSong = effectiveSong,
                                                isPlaying = effectiveIsPlaying,
                                                onOpenLocalMusic = { navigateTo(NavEntry(DesktopTab.LOCAL)) },
                                                onOpenHistory = { navigateTo(NavEntry(DesktopTab.HISTORY)) },
                                                onOpenLocalPlaylist = { plId -> navigateTo(NavEntry(DesktopTab.LIBRARY, DetailTarget.LocalPlaylistTarget(plId))) },
                                                onNewPlaylist = { newPlaylistOpen = true },
                                                onPlaySongs = { list, idx, src -> playTracks(list, idx, src) },
                                                onShelfItemClick = { item, title -> openShelfItem(item, title) },
                                                onSongMenu = { activeSongMenu = it },
                                                onSignIn = { navigateTo(NavEntry(DesktopTab.SETTINGS)) },
                                                onRetry = ::loadLibrary,
                                                contentPadding = pagePadding,
                                            )

                                            DesktopTab.SEARCH -> DesktopSearchView(
                                                query = searchQuery,
                                                filter = searchFilter,
                                                results = searchResults,
                                                suggestions = searchSuggestions,
                                                typeaheadResults = searchTypeahead,
                                                history = searchHistory,
                                                loadingMore = searchLoadingMore,
                                                hasMore = searchContinuation != null,
                                                listState = searchListState,
                                                currentSong = effectiveSong,
                                                isPlaying = effectiveIsPlaying,
                                                onFilterChange = { f ->
                                                    searchFilter = f
                                                    if (searchQuery.isNotBlank()) runSearch(searchQuery, f)
                                                },
                                                onSuggestionClick = { sug ->
                                                    searchQuery = sug
                                                    runSearch(sug)
                                                },
                                                onPlaySongs = { songs, idx, src ->
                                                    songs.getOrNull(idx)?.let { s ->
                                                        recordSearchEntity(
                                                            SearchHistoryEntity(
                                                                id = s.videoId,
                                                                title = s.title,
                                                                subtitle = "Song · ${s.artist}",
                                                                artworkUrl = s.thumbnailUrl,
                                                                entityType = EntityType.TRACK,
                                                            ),
                                                        )
                                                    }
                                                    playTracks(songs, idx, sourceLabel = src)
                                                },
                                                onSongMenu = { activeSongMenu = it },
                                                onBrowseClick = ::openBrowseItem,
                                                onHistoryClick = { ent ->
                                                    when (ent.entityType) {
                                                        EntityType.TRACK -> playTracks(
                                                            listOf(Song(ent.id, ent.title, ent.subtitle.removePrefix("Song · "), ent.artworkUrl)),
                                                            0,
                                                        )
                                                        EntityType.ARTIST -> navigateTo(NavEntry(DesktopTab.SEARCH, DetailTarget.Artist(ent.id, ent.title, ent.artworkUrl)))
                                                        else -> navigateTo(NavEntry(DesktopTab.SEARCH, DetailTarget.Collection(ent.id, ent.title, ent.subtitle, ent.artworkUrl)))
                                                    }
                                                },
                                                onHistoryRemove = { id -> saveSearchHistory(searchHistory.filterNot { it.id == id }) },
                                                onHistoryClear = { saveSearchHistory(emptyList()) },
                                                onLoadMore = {
                                                    val tok = searchContinuation ?: return@DesktopSearchView
                                                    if (searchLoadingMore) return@DesktopSearchView
                                                    searchLoadingMore = true
                                                    scope.launch {
                                                        YtMusicRepository.searchContinuation(tok, searchFilter).onSuccess { more ->
                                                            val cur = (searchResults as? UiState.Success)?.data.orEmpty()
                                                            searchResults = UiState.Success(cur + more.rows)
                                                            searchContinuation = more.continuation
                                                        }
                                                        searchLoadingMore = false
                                                    }
                                                },
                                                onRetry = { runSearch() },
                                                contentPadding = pagePadding,
                                            )

                                            DesktopTab.LOCAL -> DesktopLocalMusicView(
                                                currentSong = effectiveSong,
                                                isPlaying = effectiveIsPlaying,
                                                onPlaySongs = { list, idx, src ->
                                                    // Local PC files always play on this PC
                                                    if (isRemoteMode) equiConnect.switchToThisPc()
                                                    controller.play(list, idx, src)
                                                },
                                                onSongMenu = { activeSongMenu = it },
                                                contentPadding = pagePadding,
                                            )

                                            DesktopTab.HISTORY -> DesktopHistoryView(
                                                history = history,
                                                currentSong = effectiveSong,
                                                isPlaying = effectiveIsPlaying,
                                                onPlaySongs = { list, idx, src -> playTracks(list, idx, src) },
                                                onSongMenu = { activeSongMenu = it },
                                                contentPadding = pagePadding,
                                            )

                                            DesktopTab.SETTINGS -> DesktopSettingsView(
                                                controller = controller,
                                                equiConnect = equiConnect,
                                                onSignedInChanged = { authRefreshTick++ },
                                                contentPadding = pagePadding,
                                            )
                                        }
                                    }
                                }
                            }

                            // Docked Right Side Panel on medium/wide windows (>= 1140dp)
                            if (hasSidePanel && !overlaySidePanel) {
                                VerticalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                                DesktopSidePanel(
                                    activeTab = rightPanel,
                                    controller = controller,
                                    equiConnect = equiConnect,
                                    effectiveSong = effectiveSong,
                                    effectiveIsPlaying = effectiveIsPlaying,
                                    effectiveQueue = effectiveQueue,
                                    effectiveQueueIndex = effectiveQueueIndex,
                                    isRemoteMode = isRemoteMode,
                                    lyrics = lyrics,
                                    lyricsSource = lyricsSource,
                                    lyricsUnavailable = lyricsUnavailable,
                                    onJumpToQueue = ::dispatchJumpToQueue,
                                    onRemoveFromQueue = controller::removeFromQueue,
                                    onClearQueue = controller::clearQueue,
                                    onSeekMs = ::dispatchSeekMs,
                                    onSelectTab = { DesktopSettings.setRightPanel(it) },
                                    onClose = { DesktopSettings.setRightPanel(DesktopRightPanel.NONE) },
                                    panelWidth = sidePanelWidth,
                                )
                            }
                        }

                        // Anchored Overlay Side Panel on compact windows (< 1140dp) so main content is never crushed
                        if (overlaySidePanel) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.44f))
                                    .clickable { DesktopSettings.setRightPanel(DesktopRightPanel.NONE) },
                            )
                            Row(modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight()) {
                                VerticalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
                                DesktopSidePanel(
                                    activeTab = rightPanel,
                                    controller = controller,
                                    equiConnect = equiConnect,
                                    effectiveSong = effectiveSong,
                                    effectiveIsPlaying = effectiveIsPlaying,
                                    effectiveQueue = effectiveQueue,
                                    effectiveQueueIndex = effectiveQueueIndex,
                                    isRemoteMode = isRemoteMode,
                                    lyrics = lyrics,
                                    lyricsSource = lyricsSource,
                                    lyricsUnavailable = lyricsUnavailable,
                                    onJumpToQueue = ::dispatchJumpToQueue,
                                    onRemoveFromQueue = controller::removeFromQueue,
                                    onClearQueue = controller::clearQueue,
                                    onSeekMs = ::dispatchSeekMs,
                                    onSelectTab = { DesktopSettings.setRightPanel(it) },
                                    onClose = { DesktopSettings.setRightPanel(DesktopRightPanel.NONE) },
                                    panelWidth = 320.dp,
                                )
                            }
                        }
                    }

                    // Bottom Desktop Transport Bar + Spotify-style Active Connect Strip
                    DesktopBottomPlayerBar(
                        song = effectiveSong,
                        isPlaying = effectiveIsPlaying,
                        isLoading = effectiveIsLoading,
                        isLiked = effectiveSong?.videoId in likedIds,
                        positionMs = effectivePositionMs,
                        durationMs = effectiveDurationMs,
                        shuffleEnabled = effectiveShuffle,
                        repeatMode = effectiveRepeatMode,
                        volume = effectiveVolume,
                        formatSummary = if (isRemoteMode) "" else outputFormat.summary,
                        activeRemoteName = activeRemotePeer?.deviceName,
                        peerCount = peers.size,
                        rightPanel = rightPanel,
                        onPlayPause = ::dispatchPlayPause,
                        onNext = ::dispatchNext,
                        onPrevious = ::dispatchPrevious,
                        onSeekFraction = ::dispatchSeekFraction,
                        onVolumeChange = ::dispatchVolume,
                        onToggleShuffle = ::dispatchShuffle,
                        onCycleRepeat = ::dispatchRepeat,
                        onToggleLike = { effectiveSong?.let(controller::toggleLike) },
                        onToggleLyrics = { DesktopSettings.toggleRightPanel(DesktopRightPanel.LYRICS) },
                        onToggleQueue = { DesktopSettings.toggleRightPanel(DesktopRightPanel.QUEUE) },
                        onToggleConnect = { DesktopSettings.toggleRightPanel(DesktopRightPanel.CONNECT) },
                        onSwitchToThisPc = { equiConnect.switchToThisPc() },
                        onFullscreen = { if (effectiveSong != null) onEnterFullscreen() },
                    )
                }

                // Dialogs
                activeSongMenu?.let { song ->
                    SongActionsDialog(
                        song = song,
                        isLiked = song.videoId in likedIds,
                        localPlaylists = localPlaylists,
                        onDismiss = { activeSongMenu = null },
                        onPlayNext = { dispatchPlayNext(song) },
                        onAddToQueue = { dispatchAddToQueue(song) },
                        onToggleLike = { controller.toggleLike(song) },
                        onAddToLocalPlaylist = { plId -> LocalPlaylistManager.addSongs(plId, listOf(song)) },
                        onOpenAlbum = { albumId ->
                            navigateTo(NavEntry(activeTab, DetailTarget.Collection(albumId, song.albumName ?: "Album", song.artist, song.thumbnailUrl)))
                        },
                        onOpenArtist = { artistId ->
                            navigateTo(NavEntry(activeTab, DetailTarget.Artist(artistId, song.artist)))
                        },
                    )
                }

                if (newPlaylistOpen) {
                    NewPlaylistDialog(
                        onDismiss = { newPlaylistOpen = false },
                        onCreate = { name ->
                            val created = LocalPlaylistManager.create(name)
                            DesktopHosts.showToast("Created playlist ${created.title}")
                        },
                    )
                }

                (updateState as? DesktopUpdateState.Available)?.let { avail ->
                    DesktopUpdateDialog(
                        info = avail.info,
                        onDismiss = { DesktopUpdateChecker.dismiss() },
                    )
                }

                AnimatedVisibility(
                    visible = toastMessage != null,
                    enter = fadeIn() + slideInVertically { it / 2 },
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 104.dp),
                ) {
                    toastMessage?.let { msg ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .border(0.75.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.75f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                        ) {
                            Text(msg, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DesktopTopBar(
    canGoBack: Boolean,
    canGoForward: Boolean,
    searchQuery: String,
    searchFocusRequester: FocusRequester,
    horizontalPadding: androidx.compose.ui.unit.Dp,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSearchSubmit: () -> Unit,
) {
    var searchFocused by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = horizontalPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            IconButton(
                onClick = onBack,
                enabled = canGoBack,
                modifier = Modifier.size(32.dp).pointerHoverIcon(if (canGoBack) PointerIcon.Hand else PointerIcon.Default),
            ) {
                Icon(
                    Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = if (canGoBack) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                    modifier = Modifier.size(18.dp),
                )
            }
            IconButton(
                onClick = onForward,
                enabled = canGoForward,
                modifier = Modifier.size(32.dp).pointerHoverIcon(if (canGoForward) PointerIcon.Hand else PointerIcon.Default),
            ) {
                Icon(
                    Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = "Forward",
                    tint = if (canGoForward) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        Spacer(Modifier.width(16.dp))

        Box(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .height(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(
                        width = if (searchFocused) 1.25.dp else 0.75.dp,
                        color = if (searchFocused) MaterialTheme.colorScheme.primary.copy(alpha = 0.75f)
                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(10.dp),
                    )
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    Icons.Rounded.Search,
                    contentDescription = "Search",
                    tint = if (searchFocused) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(17.dp),
                )
                Spacer(Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = "Search songs, albums, artists... (Ctrl+K)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurface),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { onSearchSubmit() }),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(searchFocusRequester)
                            .onFocusChanged { searchFocused = it.isFocused }
                            .onPreviewKeyEvent { ev ->
                                if (ev.type == KeyEventType.KeyDown && (ev.key == Key.Enter || ev.key == Key.NumPadEnter)) {
                                    onSearchSubmit()
                                    true
                                } else {
                                    false
                                }
                            },
                    )
                }
                if (searchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { onSearchQueryChange("") },
                        modifier = Modifier.size(26.dp).pointerHoverIcon(PointerIcon.Hand),
                    ) {
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = "Clear search",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DesktopNavRail(
    collapsed: Boolean,
    activeTab: DesktopTab,
    hasDetail: Boolean,
    signedIn: Boolean,
    accountName: String?,
    localTrackCount: Int,
    localPlaylists: List<com.personal.equinox.data.model.LocalPlaylist>,
    updateAvailable: Boolean,
    onToggleCollapse: () -> Unit,
    onSelectTab: (DesktopTab) -> Unit,
    onOpenLocalPlaylist: (String) -> Unit,
    onNewPlaylist: () -> Unit,
    onOpenAndroidRepo: () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(if (collapsed) 72.dp else 232.dp)
            .fillMaxHeight()
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = if (collapsed) 10.dp else 14.dp, vertical = 0.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(58.dp).padding(horizontal = if (collapsed) 0.dp else 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (collapsed) Arrangement.Center else Arrangement.SpaceBetween,
        ) {
            if (!collapsed) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Image(
                        painter = painterResource(Res.drawable.ic_logo),
                        contentDescription = "Equinox",
                        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.height(24.dp),
                    )
                    Text(
                        text = DesktopBuildInfo.CHANNEL,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            IconButton(
                onClick = onToggleCollapse,
                modifier = Modifier.size(28.dp).pointerHoverIcon(PointerIcon.Hand),
            ) {
                Icon(
                    imageVector = if (collapsed) Icons.Rounded.ChevronRight else Icons.Rounded.ChevronLeft,
                    contentDescription = if (collapsed) "Expand sidebar" else "Collapse sidebar",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
        Spacer(Modifier.height(14.dp))

        if (!collapsed) SectionGroupLabel("Discover")
        SidebarNavItem("For You", EquinoxIcons.Home, !hasDetail && activeTab == DesktopTab.HOME, collapsed) { onSelectTab(DesktopTab.HOME) }
        SidebarNavItem("Explore", EquinoxIcons.TabExplore, !hasDetail && activeTab == DesktopTab.EXPLORE, collapsed) { onSelectTab(DesktopTab.EXPLORE) }

        Spacer(Modifier.height(12.dp))
        if (!collapsed) SectionGroupLabel("Library")
        SidebarNavItem("Library", EquinoxIcons.TabLibrary, !hasDetail && activeTab == DesktopTab.LIBRARY, collapsed) { onSelectTab(DesktopTab.LIBRARY) }
        SidebarNavItem(
            label = if (localTrackCount > 0) "Local Music ($localTrackCount)" else "Local Music",
            icon = Icons.Rounded.Folder,
            selected = !hasDetail && activeTab == DesktopTab.LOCAL,
            collapsed = collapsed,
        ) { onSelectTab(DesktopTab.LOCAL) }
        SidebarNavItem("History", Icons.Rounded.History, !hasDetail && activeTab == DesktopTab.HISTORY, collapsed) { onSelectTab(DesktopTab.HISTORY) }
        SidebarNavItem(
            label = if (updateAvailable) "Settings · Update" else "Settings",
            icon = Icons.Rounded.Settings,
            selected = !hasDetail && activeTab == DesktopTab.SETTINGS,
            collapsed = collapsed,
        ) { onSelectTab(DesktopTab.SETTINGS) }

        if (!collapsed) {
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Playlists", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                IconButton(
                    onClick = onNewPlaylist,
                    modifier = Modifier.size(26.dp).pointerHoverIcon(PointerIcon.Hand),
                ) {
                    Icon(
                        Icons.Rounded.Add,
                        contentDescription = "New playlist",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(17.dp),
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            if (localPlaylists.isEmpty()) {
                val createHover = remember { MutableInteractionSource() }
                val isCreateHovered by createHover.collectIsHoveredAsState()
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (isCreateHovered) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f) else Color.Transparent)
                            .hoverable(createHover)
                            .pointerHoverIcon(PointerIcon.Hand)
                            .clickable(onClick = onNewPlaylist)
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Create playlist",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(localPlaylists, key = { it.id }) { pl ->
                        val plHover = remember { MutableInteractionSource() }
                        val isPlHovered by plHover.collectIsHoveredAsState()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (isPlHovered) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f) else Color.Transparent)
                                .hoverable(plHover)
                                .pointerHoverIcon(PointerIcon.Hand)
                                .clickable { onOpenLocalPlaylist(pl.id) }
                                .padding(horizontal = 8.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(pl.title, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        } else {
            Spacer(Modifier.weight(1f))
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
        Spacer(Modifier.height(8.dp))
        SidebarNavItem("Android APK", Icons.Rounded.PhoneAndroid, false, collapsed, onClick = onOpenAndroidRepo)
        if (!collapsed) {
            Spacer(Modifier.height(4.dp))
            val profHover = remember { MutableInteractionSource() }
            val isProfHovered by profHover.collectIsHoveredAsState()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isProfHovered) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f) else Color.Transparent)
                    .hoverable(profHover)
                    .pointerHoverIcon(PointerIcon.Hand)
                    .clickable { onSelectTab(DesktopTab.SETTINGS) }
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier.size(26.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Person, null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(15.dp))
                }
                Spacer(Modifier.width(9.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (signedIn) (accountName ?: "YouTube Music") else "Guest Mode",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "Windows ${DesktopBuildInfo.DISPLAY_VERSION}",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionGroupLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 10.dp, bottom = 4.dp),
    )
}

@Composable
private fun SidebarNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    collapsed: Boolean,
    onClick: () -> Unit,
) {
    val hover = remember { MutableInteractionSource() }
    val hovered by hover.collectIsHoveredAsState()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(
                when {
                    selected -> MaterialTheme.colorScheme.surfaceVariant
                    hovered -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.48f)
                    else -> Color.Transparent
                },
            )
            .hoverable(hover)
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(onClick = onClick)
            .padding(horizontal = if (collapsed) 0.dp else 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (collapsed) Arrangement.Center else Arrangement.Start,
    ) {
        if (!collapsed && selected) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(16.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
            )
            Spacer(Modifier.width(8.dp))
        }
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
        )
        if (!collapsed) {
            Spacer(Modifier.width(10.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.W600 else FontWeight.W500,
                color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun DesktopBottomPlayerBar(
    song: Song?,
    isPlaying: Boolean,
    isLoading: Boolean,
    isLiked: Boolean,
    positionMs: Long,
    durationMs: Long,
    shuffleEnabled: Boolean,
    repeatMode: Int,
    volume: Float,
    formatSummary: String,
    activeRemoteName: String?,
    peerCount: Int,
    rightPanel: DesktopRightPanel,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeekFraction: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleLike: () -> Unit,
    onToggleLyrics: () -> Unit,
    onToggleQueue: () -> Unit,
    onToggleConnect: () -> Unit,
    onSwitchToThisPc: () -> Unit,
    onFullscreen: () -> Unit,
) {
    var dragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableStateOf(0f) }
    val progress = when {
        dragging -> dragFraction
        durationMs > 0L -> (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
        else -> 0f
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .border(0.75.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val compactBar = maxWidth < 1080.dp
            val barHPad = if (compactBar) 12.dp else 20.dp
            val leftWeight = if (compactBar) 0.27f else 0.30f
            val centerWeight = if (compactBar) 0.44f else 0.42f
            val rightWeight = if (compactBar) 0.29f else 0.28f
            val titleMaxW = if (compactBar) 144.dp else 240.dp
            val volSliderW = if (compactBar) 64.dp else 92.dp

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(86.dp)
                    .padding(horizontal = barHPad),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Left: Artwork + Title + Like grouped tightly together (no floating gap)
                Row(
                    modifier = Modifier.weight(leftWeight),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .clip(RoundedCornerShape(10.dp))
                            .pointerHoverIcon(if (song != null) PointerIcon.Hand else PointerIcon.Default)
                            .clickable(enabled = song != null, onClick = onFullscreen)
                            .padding(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(if (compactBar) 46.dp else 52.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (song?.thumbnailUrl != null) {
                                AsyncImage(
                                    model = song.thumbnailUrl.artworkAt(ROW_ART_PX),
                                    contentDescription = song.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            } else {
                                Icon(Icons.Rounded.MusicNote, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.widthIn(max = titleMaxW)) {
                            Text(
                                text = song?.title ?: "Nothing playing",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = song?.artist ?: "Pick any track to listen",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    if (song != null) {
                        Spacer(Modifier.width(2.dp))
                        IconButton(
                            onClick = onToggleLike,
                            modifier = Modifier.size(32.dp).pointerHoverIcon(PointerIcon.Hand),
                        ) {
                            Icon(
                                imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = if (isLiked) "Unlike" else "Like",
                                tint = if (isLiked) Color(0xFFF43F5E) else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }

                // Center: Transport + ThinSlider Scrubber
                Column(
                    modifier = Modifier.weight(centerWeight).padding(horizontal = if (compactBar) 8.dp else 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(if (compactBar) 6.dp else 10.dp),
                    ) {
                        IconButton(onClick = onToggleShuffle, modifier = Modifier.size(32.dp).pointerHoverIcon(PointerIcon.Hand)) {
                            Icon(
                                Icons.Rounded.Shuffle,
                                contentDescription = "Shuffle",
                                tint = if (shuffleEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(17.dp),
                            )
                        }
                        IconButton(onClick = onPrevious, enabled = song != null, modifier = Modifier.size(34.dp).pointerHoverIcon(if (song != null) PointerIcon.Hand else PointerIcon.Default)) {
                            Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = if (song != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f), modifier = Modifier.size(22.dp))
                        }
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(if (song != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                                .pointerHoverIcon(if (song != null) PointerIcon.Hand else PointerIcon.Default)
                                .clickable(enabled = song != null, onClick = onPlayPause),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp))
                            } else {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (isPlaying) "Pause" else "Play",
                                    tint = if (song != null) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(21.dp),
                                )
                            }
                        }
                        IconButton(onClick = onNext, enabled = song != null, modifier = Modifier.size(34.dp).pointerHoverIcon(if (song != null) PointerIcon.Hand else PointerIcon.Default)) {
                            Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = if (song != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f), modifier = Modifier.size(22.dp))
                        }
                        IconButton(onClick = onCycleRepeat, modifier = Modifier.size(32.dp).pointerHoverIcon(PointerIcon.Hand)) {
                            Icon(
                                imageVector = if (repeatMode == RepeatModes.ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                                contentDescription = "Repeat",
                                tint = if (repeatMode != RepeatModes.OFF) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(17.dp),
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth().height(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = formatClock(if (dragging) (dragFraction * durationMs).toLong() else positionMs),
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.End,
                            modifier = Modifier.width(36.dp),
                        )
                        ThinSlider(
                            value = progress,
                            onValueChange = { f ->
                                if (song != null && durationMs > 0L) {
                                    dragging = true
                                    dragFraction = f
                                }
                            },
                            onValueChangeFinished = {
                                if (dragging) {
                                    onSeekFraction(dragFraction)
                                    dragging = false
                                }
                            },
                            loading = isLoading,
                            idleHeight = 4.dp,
                            activeHeight = 7.dp,
                            activeColor = MaterialTheme.colorScheme.primary,
                            inactiveColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.16f),
                            markerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                            modifier = Modifier.weight(1f).padding(horizontal = 8.dp).pointerHoverIcon(if (song != null) PointerIcon.Hand else PointerIcon.Default),
                        )
                        Text(
                            text = formatClock(durationMs),
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Start,
                            modifier = Modifier.width(36.dp),
                        )
                    }
                }

                // Right: Lyrics, Queue, Connect Devices, Volume, Fullscreen
                Row(
                    modifier = Modifier.weight(rightWeight),
                    horizontalArrangement = Arrangement.spacedBy(if (compactBar) 0.dp else 2.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onToggleLyrics, modifier = Modifier.size(32.dp).pointerHoverIcon(PointerIcon.Hand)) {
                        Icon(
                            EquinoxIcons.LyricsQuote,
                            contentDescription = "Lyrics",
                            tint = if (rightPanel == DesktopRightPanel.LYRICS) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    IconButton(onClick = onToggleQueue, modifier = Modifier.size(32.dp).pointerHoverIcon(PointerIcon.Hand)) {
                        Icon(
                            Icons.AutoMirrored.Rounded.QueueMusic,
                            contentDescription = "Queue",
                            tint = if (rightPanel == DesktopRightPanel.QUEUE) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                    IconButton(onClick = onToggleConnect, modifier = Modifier.size(32.dp).pointerHoverIcon(PointerIcon.Hand)) {
                        Icon(
                            Icons.Rounded.Devices,
                            contentDescription = "Connect to a device",
                            tint = if (rightPanel == DesktopRightPanel.CONNECT || activeRemoteName != null || peerCount > 0) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    IconButton(
                        onClick = { onVolumeChange(if (volume > 0.01f) 0f else 0.85f) },
                        modifier = Modifier.size(30.dp).pointerHoverIcon(PointerIcon.Hand),
                    ) {
                        Icon(
                            imageVector = when {
                                volume <= 0.01f -> Icons.AutoMirrored.Rounded.VolumeOff
                                volume < 0.5f -> Icons.AutoMirrored.Rounded.VolumeDown
                                else -> Icons.AutoMirrored.Rounded.VolumeUp
                            },
                            contentDescription = "Mute",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    ThinSlider(
                        value = volume,
                        onValueChange = onVolumeChange,
                        idleHeight = 4.dp,
                        activeHeight = 7.dp,
                        activeColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.90f),
                        inactiveColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.16f),
                        markerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                        modifier = Modifier.width(volSliderW).padding(horizontal = 4.dp).pointerHoverIcon(PointerIcon.Hand),
                    )
                    IconButton(onClick = onFullscreen, enabled = song != null, modifier = Modifier.size(32.dp).pointerHoverIcon(if (song != null) PointerIcon.Hand else PointerIcon.Default)) {
                        Icon(
                            Icons.Rounded.Fullscreen,
                            contentDescription = "Fullscreen (F11)",
                            tint = if (song != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }

        // Restrained Connect status bar (quiet surface with thin accent top hairline)
        if (activeRemoteName != null) {
            HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.78f))
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.pointerHoverIcon(PointerIcon.Hand).clickable(onClick = onToggleConnect),
                ) {
                    Icon(
                        Icons.Rounded.Devices,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Listening on $activeRemoteName",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.W600,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                val switchHover = remember { MutableInteractionSource() }
                val isSwitchHovered by switchHover.collectIsHoveredAsState()
                Text(
                    text = "Switch to this PC",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.W600,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .clip(RoundedCornerShape(7.dp))
                        .background(
                            if (isSwitchHovered) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                            else MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                        )
                        .border(0.75.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f), RoundedCornerShape(7.dp))
                        .hoverable(switchHover)
                        .pointerHoverIcon(PointerIcon.Hand)
                        .clickable(onClick = onSwitchToThisPc)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }
    }
}

/**
 * Standalone host for the native borderless Fullscreen Window (`undecorated = true`).
 * Shares live playback and Equi Connect state with [EquinoxDesktopApp] with zero AWT resize glitches.
 */
@Composable
fun EquinoxDesktopFullscreenHost(
    controller: DesktopPlayerController,
    equiConnect: DesktopEquiConnectManager,
    onExitFullscreen: () -> Unit,
) {
    val themeMode by DesktopSettings.themeMode.collectAsState()
    val colorTheme by DesktopSettings.colorTheme.collectAsState()
    val font by DesktopSettings.font.collectAsState()

    val localSong by controller.currentSong.collectAsState()
    val localIsPlaying by controller.isPlaying.collectAsState()
    val localIsLoading by controller.isLoading.collectAsState()
    val localDurationMs by controller.durationMs.collectAsState()
    val localQueue by controller.queue.collectAsState()
    val localQueueIndex by controller.queueIndex.collectAsState()
    val localRepeatMode by controller.repeatMode.collectAsState()
    val localShuffle by controller.shuffleEnabled.collectAsState()
    val localVolume by DesktopSettings.volume.collectAsState()
    val outputFormat by controller.outputFormat.collectAsState()

    val peers by equiConnect.peers.collectAsState()
    val activeTargetPeerId by equiConnect.activeTargetPeerId.collectAsState()
    val remoteState by equiConnect.activeRemoteState.collectAsState()
    val activeRemotePeer = remember(peers, activeTargetPeerId) {
        peers.firstOrNull { it.deviceId == activeTargetPeerId }
    }
    val isRemoteMode = activeRemotePeer != null && remoteState != null

    var remoteClockMs by remember { mutableLongStateOf(0L) }
    LaunchedEffect(isRemoteMode, remoteState) {
        val rs = remoteState
        if (!isRemoteMode || rs == null) {
            remoteClockMs = 0L
            return@LaunchedEffect
        }
        while (true) {
            val est = rs.interpolatedPositionMs()
            remoteClockMs = est
            rs.currentTrack?.toSong()?.let { s -> controller.syncRemoteLyricsAndClock(s, est, rs.isPlaying, rs.durationMs) }
            delay(250L)
        }
    }

    val song = if (isRemoteMode) remoteState?.currentTrack?.toSong() else localSong
    if (song == null) {
        LaunchedEffect(Unit) { onExitFullscreen() }
        return
    }

    val isPlaying = if (isRemoteMode) remoteState?.isPlaying == true else localIsPlaying
    val isLoading = if (isRemoteMode) false else localIsLoading
    val durationMs = if (isRemoteMode) remoteState?.durationMs ?: 0L else localDurationMs
    val positionMs = if (isRemoteMode) remoteClockMs else controller.position.positionMs
    val queue = remember(isRemoteMode, remoteState, localQueue) {
        if (isRemoteMode) remoteState?.queue?.map { it.toSong() }.orEmpty() else localQueue
    }
    val queueIndex = if (isRemoteMode) remoteState?.queueIndex ?: -1 else localQueueIndex
    val repeatMode = if (isRemoteMode) remoteState?.repeatMode ?: RepeatModes.OFF else localRepeatMode
    val shuffle = if (isRemoteMode) remoteState?.shuffleEnabled == true else localShuffle
    val volume = if (isRemoteMode) remoteState?.volume ?: 0.85f else localVolume

    val lyrics by controller.lyrics.collectAsState()
    val lyricsSource by controller.lyricsSource.collectAsState()
    val lyricsUnavailable by controller.lyricsUnavailable.collectAsState()
    val likedIds by controller.likedIds.collectAsState()

    EquinoxDesktopTheme(
        themeMode = themeMode,
        colorTheme = colorTheme,
        font = font,
        artworkUrl = song.thumbnailUrl,
    ) {
        DesktopFullscreenPlayer(
            song = song,
            isPlaying = isPlaying,
            isLoading = isLoading,
            isLiked = song.videoId in likedIds,
            controller = controller,
            positionMs = positionMs,
            durationMs = durationMs,
            queue = queue,
            queueIndex = queueIndex,
            shuffleEnabled = shuffle,
            repeatMode = repeatMode,
            volume = volume,
            formatSummary = if (isRemoteMode) "" else outputFormat.summary,
            activeRemoteName = activeRemotePeer?.deviceName,
            lyrics = lyrics,
            lyricsSource = lyricsSource,
            lyricsUnavailable = lyricsUnavailable,
            onPlayPause = {
                if (isRemoteMode) equiConnect.sendToActiveRemote(EquiCommand(EquiCommandType.PLAY_PAUSE))
                else controller.togglePlayPause()
            },
            onNext = {
                if (isRemoteMode) equiConnect.sendToActiveRemote(EquiCommand(EquiCommandType.NEXT))
                else controller.next()
            },
            onPrevious = {
                if (isRemoteMode) equiConnect.sendToActiveRemote(EquiCommand(EquiCommandType.PREVIOUS))
                else controller.previous()
            },
            onSeekMs = { ms ->
                if (isRemoteMode) equiConnect.sendToActiveRemote(EquiCommand(EquiCommandType.SEEK, positionMs = ms.coerceAtLeast(0L)))
                else controller.seekTo(ms)
            },
            onSeekFraction = { f ->
                if (durationMs > 0L) {
                    val ms = (f.coerceIn(0f, 1f) * durationMs).roundToLong()
                    if (isRemoteMode) equiConnect.sendToActiveRemote(EquiCommand(EquiCommandType.SEEK, positionMs = ms))
                    else controller.seekTo(ms)
                }
            },
            onVolumeChange = { v ->
                val clamped = v.coerceIn(0f, 1f)
                if (isRemoteMode) equiConnect.sendToActiveRemote(EquiCommand(EquiCommandType.SET_VOLUME, volume = clamped))
                else controller.setVolume(clamped)
            },
            onToggleShuffle = {
                if (isRemoteMode) equiConnect.sendToActiveRemote(EquiCommand(EquiCommandType.TOGGLE_SHUFFLE))
                else controller.toggleShuffle()
            },
            onCycleRepeat = {
                if (isRemoteMode) equiConnect.sendToActiveRemote(EquiCommand(EquiCommandType.CYCLE_REPEAT))
                else controller.cycleRepeat()
            },
            onJumpTo = { idx ->
                if (isRemoteMode) equiConnect.sendToActiveRemote(EquiCommand(EquiCommandType.JUMP_TO, queueIndex = idx))
                else controller.jumpTo(idx)
            },
            onToggleLike = { controller.toggleLike(song) },
            onExitFullscreen = onExitFullscreen,
        )
    }
}

private fun formatClock(ms: Long): String {
    if (ms <= 0L) return "0:00"
    val totalSec = ms / 1000L
    val m = totalSec / 60L
    val s = totalSec % 60L
    return String.format(Locale.US, "%d:%02d", m, s)
}
