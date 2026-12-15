package com.personal.equinox.desktop.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import coil3.compose.AsyncImage
import com.personal.equinox.connect.EquiCommand
import com.personal.equinox.connect.EquiCommandType
import com.personal.equinox.connect.EquiDevicePlatform
import com.personal.equinox.connect.EquiJamStatus
import com.personal.equinox.data.lyrics.LyricLine
import com.personal.equinox.data.lyrics.LyricsSource
import com.personal.equinox.data.model.ROW_ART_PX
import com.personal.equinox.data.model.Song
import com.personal.equinox.data.model.artworkAt
import com.personal.equinox.desktop.connect.DesktopEquiConnectManager
import com.personal.equinox.desktop.data.DesktopRightPanel
import com.personal.equinox.desktop.playback.DesktopPlayerController
import com.personal.equinox.ui.components.SearchPlayingBars
import com.personal.equinox.ui.icons.EquinoxIcons
import com.personal.equinox.ui.player.SyncedLyricsPanel

/**
 * Collapsible right-side utility panel (Spotify / Apple Music desktop ergonomics):
 * view live Synced Lyrics, edit Queue, or control Equi Connect devices and Jam rooms
 * without ever leaving your library or search view.
 */
@Composable
fun DesktopSidePanel(
    activeTab: DesktopRightPanel,
    controller: DesktopPlayerController,
    equiConnect: DesktopEquiConnectManager,
    currentSong: Song?,
    isPlaying: Boolean,
    queue: List<Song>,
    queueIndex: Int,
    lyrics: List<LyricLine>?,
    lyricsSource: LyricsSource?,
    lyricsUnavailable: Boolean,
    onSelectTab: (DesktopRightPanel) -> Unit,
    onOpenFullscreen: () -> Unit,
    onOpenEquiConnectHub: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .width(344.dp)
            .fillMaxHeight()
            .background(MaterialTheme.colorScheme.surface),
    ) {
        // Panel Header Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                PanelTabPill(
                    label = "Lyrics",
                    selected = activeTab == DesktopRightPanel.LYRICS,
                    onClick = { onSelectTab(DesktopRightPanel.LYRICS) },
                )
                PanelTabPill(
                    label = "Queue",
                    selected = activeTab == DesktopRightPanel.QUEUE,
                    onClick = { onSelectTab(DesktopRightPanel.QUEUE) },
                )
                PanelTabPill(
                    label = "Connect",
                    selected = activeTab == DesktopRightPanel.CONNECT,
                    onClick = { onSelectTab(DesktopRightPanel.CONNECT) },
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (currentSong != null && activeTab == DesktopRightPanel.LYRICS) {
                    IconButton(
                        onClick = onOpenFullscreen,
                        modifier = Modifier.size(30.dp).pointerHoverIcon(PointerIcon.Hand),
                    ) {
                        Icon(
                            Icons.Rounded.Fullscreen,
                            contentDescription = "Open fullscreen lyrics",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.size(30.dp).pointerHoverIcon(PointerIcon.Hand),
                ) {
                    Icon(
                        Icons.Rounded.Close,
                        contentDescription = "Close side panel",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (activeTab) {
                DesktopRightPanel.LYRICS -> SideLyricsBody(
                    song = currentSong,
                    isPlaying = isPlaying,
                    controller = controller,
                    lyrics = lyrics,
                    lyricsSource = lyricsSource,
                    lyricsUnavailable = lyricsUnavailable,
                )

                DesktopRightPanel.QUEUE -> SideQueueBody(
                    queue = queue,
                    queueIndex = queueIndex,
                    isPlaying = isPlaying,
                    onJumpTo = controller::jumpTo,
                    onRemove = controller::removeFromQueue,
                    onClear = controller::clearQueue,
                )

                DesktopRightPanel.CONNECT -> SideEquiConnectBody(
                    equiConnect = equiConnect,
                    onOpenHub = onOpenEquiConnectHub,
                )

                DesktopRightPanel.NONE -> Unit
            }
        }
    }
}

@Composable
private fun PanelTabPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent)
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.W600 else FontWeight.W500,
            color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SideLyricsBody(
    song: Song?,
    isPlaying: Boolean,
    controller: DesktopPlayerController,
    lyrics: List<LyricLine>?,
    lyricsSource: LyricsSource?,
    lyricsUnavailable: Boolean,
) {
    if (song == null) {
        SideEmptyState(
            title = "No track playing",
            subtitle = "Play any song to follow word-synced lyrics right here while you browse.",
        )
        return
    }
    Column(modifier = Modifier.fillMaxSize()) {
        // Track header strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(7.dp))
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
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(song.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    text = lyricsSource?.let { "${song.artist} · ${it.name.lowercase()}" } ?: song.artist,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

        // SyncedLyricsPanel uses high-contrast white lyric typography, so sit it on a deep obsidian stage
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color(0xFF0A0A0F))
                .padding(horizontal = 8.dp),
        ) {
            when {
                lyricsUnavailable -> SideEmptyState(
                    title = "Lyrics unavailable",
                    subtitle = "No synced or plain lyrics matched \"${song.title}\".",
                    darkStage = true,
                )
                lyrics == null -> SyncedLyricsPanel(
                    lines = emptyList(),
                    trackKey = song.videoId,
                    position = controller.position,
                    looking = true,
                    isPlaying = isPlaying,
                    onSeekToLine = controller::seekTo,
                    centerFocus = true,
                    modifier = Modifier.fillMaxSize(),
                )
                else -> SyncedLyricsPanel(
                    lines = lyrics,
                    trackKey = song.videoId,
                    position = controller.position,
                    looking = false,
                    isPlaying = isPlaying,
                    onSeekToLine = controller::seekTo,
                    centerFocus = true,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}

@Composable
private fun SideQueueBody(
    queue: List<Song>,
    queueIndex: Int,
    isPlaying: Boolean,
    onJumpTo: (Int) -> Unit,
    onRemove: (Int) -> Unit,
    onClear: () -> Unit,
) {
    if (queue.isEmpty()) {
        SideEmptyState(
            title = "Queue is empty",
            subtitle = "Start playing an album, playlist, or song to build your Up Next queue.",
        )
        return
    }
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "${queue.size} tracks in queue",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "Clear",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .pointerHoverIcon(PointerIcon.Hand)
                    .clickable(onClick = onClear)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
        LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
            itemsIndexed(queue, key = { idx, s -> "${s.videoId}_$idx" }) { idx, song ->
                val isCurrent = idx == queueIndex
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (isCurrent) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f) else Color.Transparent)
                        .pointerHoverIcon(PointerIcon.Hand)
                        .clickable { onJumpTo(idx) }
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(7.dp))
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
                            Icon(Icons.Rounded.MusicNote, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = song.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = song.artist,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (isCurrent && isPlaying) {
                        SearchPlayingBars()
                    } else {
                        IconButton(
                            onClick = { onRemove(idx) },
                            modifier = Modifier.size(26.dp).pointerHoverIcon(PointerIcon.Hand),
                        ) {
                            Icon(
                                Icons.Rounded.DeleteOutline,
                                contentDescription = "Remove from queue",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SideEquiConnectBody(
    equiConnect: DesktopEquiConnectManager,
    onOpenHub: () -> Unit,
) {
    val peers by equiConnect.lan.peers.collectAsState()
    val jamStatus by equiConnect.jam.status.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Equi Connect", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Text(
                    text = "Open Hub",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .pointerHoverIcon(PointerIcon.Hand)
                        .clickable(onClick = onOpenHub)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }

        // Jam Status Summary Card
        item {
            val shape = RoundedCornerShape(12.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                    .border(0.75.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), shape)
                    .padding(12.dp),
            ) {
                when (val st = jamStatus) {
                    is EquiJamStatus.Active -> {
                        Text(
                            text = "Jam Active · ${st.room.roomCode}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = "${st.room.members.size} listening · ${st.shareHint}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(8.dp))
                        ActionButton(
                            label = if (st.isHost) "End Jam" else "Leave Jam",
                            primary = false,
                            onClick = { equiConnect.jam.leaveJam() },
                        )
                    }
                    EquiJamStatus.Connecting -> {
                        Text("Connecting to Equi Connect Jam...", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    else -> {
                        Text("Music Jam", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Listen together in sync on the same Wi-Fi or worldwide.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(8.dp))
                        ActionButton(label = "Start or Join Jam", primary = true, onClick = onOpenHub)
                    }
                }
            }
        }

        // Nearby Devices
        item {
            Text(
                text = "NEARBY DEVICES (${peers.size})",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (peers.isEmpty()) {
            item {
                Text(
                    text = "No other Equinox devices detected on this Wi-Fi yet. Open Equinox on your phone or another PC on the same network.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            itemsIndexed(peers, key = { _, p -> p.deviceId }) { _, peer ->
                val shape = RoundedCornerShape(12.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                        .border(0.75.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), shape)
                        .padding(12.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (peer.platform == EquiDevicePlatform.ANDROID) Icons.Rounded.PhoneAndroid else Icons.Rounded.Computer,
                            contentDescription = peer.platform.name,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(peer.deviceName, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                text = peer.beacon.nowPlayingTitle?.let { "$it · ${peer.beacon.nowPlayingArtist.orEmpty()}" } ?: "Idle on ${peer.hostAddress}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { equiConnect.sendToPeer(peer, EquiCommand(EquiCommandType.PLAY_PAUSE)) },
                            modifier = Modifier.size(30.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant).pointerHoverIcon(PointerIcon.Hand),
                        ) {
                            Icon(
                                if (peer.beacon.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = "Toggle remote play",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                        IconButton(
                            onClick = { equiConnect.sendToPeer(peer, EquiCommand(EquiCommandType.NEXT)) },
                            modifier = Modifier.size(30.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant).pointerHoverIcon(PointerIcon.Hand),
                        ) {
                            Icon(Icons.Rounded.SkipNext, contentDescription = "Remote next", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(16.dp))
                        }
                        Spacer(Modifier.weight(1f))
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.primary)
                                .pointerHoverIcon(PointerIcon.Hand)
                                .clickable { equiConnect.handoffToPeer(peer) }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.SwapHoriz, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Send", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SideEmptyState(
    title: String,
    subtitle: String,
    darkStage: Boolean = false,
) {
    Box(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = if (darkStage) Color.White else MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = if (darkStage) Color.White.copy(alpha = 0.65f) else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
