package com.personal.equinox.desktop.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.personal.equinox.connect.EquiDevicePlatform
import com.personal.equinox.data.lyrics.LyricLine
import com.personal.equinox.data.lyrics.LyricsSource
import com.personal.equinox.data.model.ROW_ART_PX
import com.personal.equinox.data.model.Song
import com.personal.equinox.data.model.artworkAt
import com.personal.equinox.desktop.connect.DesktopEquiConnectManager
import com.personal.equinox.desktop.data.DesktopRightPanel
import com.personal.equinox.desktop.data.DesktopSettings
import com.personal.equinox.desktop.playback.DesktopPlayerController
import com.personal.equinox.ui.components.SearchPlayingBars
import com.personal.equinox.ui.player.SyncedLyricsPanel

/**
 * Collapsible right-side utility panel (Lyrics / Queue / Connect to a device).
 */
@Composable
fun DesktopSidePanel(
    activeTab: DesktopRightPanel,
    controller: DesktopPlayerController,
    equiConnect: DesktopEquiConnectManager,
    effectiveSong: Song?,
    effectiveIsPlaying: Boolean,
    effectiveQueue: List<Song>,
    effectiveQueueIndex: Int,
    isRemoteMode: Boolean,
    lyrics: List<LyricLine>?,
    lyricsSource: LyricsSource?,
    lyricsUnavailable: Boolean,
    onJumpToQueue: (Int) -> Unit,
    onRemoveFromQueue: (Int) -> Unit,
    onClearQueue: () -> Unit,
    onSeekMs: (Long) -> Unit,
    onSelectTab: (DesktopRightPanel) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .width(340.dp)
            .fillMaxHeight()
            .background(MaterialTheme.colorScheme.surface),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                PanelTabPill("Lyrics", activeTab == DesktopRightPanel.LYRICS) { onSelectTab(DesktopRightPanel.LYRICS) }
                PanelTabPill("Queue", activeTab == DesktopRightPanel.QUEUE) { onSelectTab(DesktopRightPanel.QUEUE) }
                PanelTabPill("Devices", activeTab == DesktopRightPanel.CONNECT) { onSelectTab(DesktopRightPanel.CONNECT) }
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
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (activeTab) {
                DesktopRightPanel.LYRICS -> SideLyricsBody(
                    song = effectiveSong,
                    isPlaying = effectiveIsPlaying,
                    controller = controller,
                    lyrics = lyrics,
                    lyricsSource = lyricsSource,
                    lyricsUnavailable = lyricsUnavailable,
                    onSeekMs = onSeekMs,
                )

                DesktopRightPanel.QUEUE -> SideQueueBody(
                    queue = effectiveQueue,
                    queueIndex = effectiveQueueIndex,
                    isPlaying = effectiveIsPlaying,
                    isRemoteMode = isRemoteMode,
                    onJumpTo = onJumpToQueue,
                    onRemove = onRemoveFromQueue,
                    onClear = onClearQueue,
                )

                DesktopRightPanel.CONNECT -> SideDevicePickerBody(
                    equiConnect = equiConnect,
                    localSong = controller.currentSong.value,
                    localIsPlaying = controller.isPlaying.value,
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
    val hover = remember { MutableInteractionSource() }
    val hovered by hover.collectIsHoveredAsState()
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(
                when {
                    selected -> MaterialTheme.colorScheme.surfaceVariant
                    hovered -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    else -> Color.Transparent
                },
            )
            .hoverable(hover)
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
    onSeekMs: (Long) -> Unit,
) {
    if (song == null) {
        SideEmptyState(
            title = "No track playing",
            subtitle = "Play any song on this PC or a connected phone to follow synced lyrics here.",
        )
        return
    }
    Column(modifier = Modifier.fillMaxSize()) {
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

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(10.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF0C0C11))
                .padding(horizontal = 10.dp, vertical = 6.dp),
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
                    onSeekToLine = onSeekMs,
                    centerFocus = false,
                    modifier = Modifier.fillMaxSize(),
                )
                else -> SyncedLyricsPanel(
                    lines = lyrics,
                    trackKey = song.videoId,
                    position = controller.position,
                    looking = false,
                    isPlaying = isPlaying,
                    onSeekToLine = onSeekMs,
                    centerFocus = false,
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
    isRemoteMode: Boolean,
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
            if (!isRemoteMode) {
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
        }
        LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
            itemsIndexed(queue, key = { idx, s -> "${s.videoId}_$idx" }) { idx, song ->
                val isCurrent = idx == queueIndex
                val rowHover = remember { MutableInteractionSource() }
                val hovered by rowHover.collectIsHoveredAsState()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            when {
                                isCurrent -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)
                                hovered -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f)
                                else -> Color.Transparent
                            },
                        )
                        .hoverable(rowHover)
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
                    } else if (!isRemoteMode) {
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

/**
 * Clean Spotify-style "Connect to a device" output switcher panel.
 * Tap any device to move live audio output there immediately while controlling from either device.
 */
@Composable
private fun SideDevicePickerBody(
    equiConnect: DesktopEquiConnectManager,
    localSong: Song?,
    localIsPlaying: Boolean,
) {
    val peers by equiConnect.peers.collectAsState()
    val activeTargetId by equiConnect.activeTargetPeerId.collectAsState()
    val remoteState by equiConnect.activeRemoteState.collectAsState()
    val deviceName by DesktopSettings.deviceName.collectAsState()
    var showManualIp by remember { mutableStateOf(false) }
    var manualIp by remember { mutableStateOf("") }

    val thisPcIsActive = activeTargetId == null

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Text(
                text = "Connect to a device",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "Pick where audio plays. Control playback freely from either your PC or Android.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // Current / Active Output Device
        item {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Current device",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        item {
            val activePeer = peers.firstOrNull { it.deviceId == activeTargetId }
            if (activePeer != null) {
                DeviceChoiceRow(
                    title = activePeer.deviceName,
                    subtitle = remoteState?.currentTrack?.let {
                        val verb = if (remoteState?.isPlaying == true) "Listening" else "Paused"
                        "$verb · ${it.title}"
                    } ?: "Connected on ${activePeer.hostAddress}",
                    isPhone = activePeer.platform == EquiDevicePlatform.ANDROID,
                    selected = true,
                    playing = remoteState?.isPlaying == true,
                    onClick = {},
                )
            } else {
                DeviceChoiceRow(
                    title = "This PC ($deviceName)",
                    subtitle = localSong?.let {
                        val verb = if (localIsPlaying) "Playing" else "Ready"
                        "$verb · ${it.title}"
                    } ?: "Ready on ${equiConnect.lan.localLanIpHint()}",
                    isPhone = false,
                    selected = true,
                    playing = localIsPlaying,
                    onClick = {},
                )
            }
        }

        // Other Selectable Devices
        item {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Other devices",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // If currently controlling a remote peer, offer 1-click "This PC" to bring sound back!
        if (!thisPcIsActive) {
            item(key = "switch_to_pc") {
                DeviceChoiceRow(
                    title = "This PC ($deviceName)",
                    subtitle = "Switch audio output to this computer",
                    isPhone = false,
                    selected = false,
                    playing = false,
                    onClick = { equiConnect.switchToThisPc() },
                )
            }
        }

        val otherPeers = peers.filter { it.deviceId != activeTargetId }
        if (otherPeers.isEmpty() && thisPcIsActive) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                        .padding(14.dp),
                ) {
                    Text("No other devices found", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Open Equinox on your Android phone on the same Wi-Fi network (${equiConnect.lan.localLanIpHint()}).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            itemsIndexed(otherPeers, key = { _, p -> p.deviceId }) { _, peer ->
                DeviceChoiceRow(
                    title = peer.deviceName,
                    subtitle = peer.activeTitle?.let {
                        val st = if (peer.isPlaying) "Playing" else "Paused"
                        "$st · $it"
                    } ?: "Tap to move audio to ${peer.deviceName}",
                    isPhone = peer.platform == EquiDevicePlatform.ANDROID,
                    selected = false,
                    playing = peer.isPlaying,
                    onClick = { equiConnect.switchToPeer(peer) },
                )
            }
        }

        // Quiet fallback for strict Wi-Fi routers
        item {
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (showManualIp) "Hide IP connect" else "Router blocking discovery? Connect by IP",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .pointerHoverIcon(PointerIcon.Hand)
                    .clickable { showManualIp = !showManualIp }
                    .padding(vertical = 4.dp, horizontal = 2.dp),
            )
            if (showManualIp) {
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = manualIp,
                        onValueChange = { manualIp = it },
                        placeholder = { Text("192.168.100.x") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    ActionButton(
                        label = "Link",
                        primary = true,
                        enabled = manualIp.trim().length >= 7,
                        onClick = { equiConnect.probeHost(manualIp) },
                    )
                }
            }
        }
    }
}

@Composable
private fun DeviceChoiceRow(
    title: String,
    subtitle: String,
    isPhone: Boolean,
    selected: Boolean,
    playing: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(12.dp)
    val hover = remember { MutableInteractionSource() }
    val hovered by hover.collectIsHoveredAsState()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                when {
                    selected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                    hovered -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.78f)
                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f)
                },
            )
            .border(
                width = 0.75.dp,
                color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                shape = shape,
            )
            .hoverable(hover)
            .pointerHoverIcon(if (!selected) PointerIcon.Hand else PointerIcon.Default)
            .clickable(enabled = !selected, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (isPhone) Icons.Rounded.PhoneAndroid else Icons.Rounded.Computer,
                contentDescription = title,
                tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(18.dp),
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(8.dp))
        when {
            playing -> SearchPlayingBars()
            selected -> Icon(Icons.Rounded.Check, contentDescription = "Active device", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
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
