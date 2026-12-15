package com.personal.equinox.desktop.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.personal.equinox.connect.EquiCommand
import com.personal.equinox.connect.EquiCommandType
import com.personal.equinox.connect.EquiConnectJamEngine
import com.personal.equinox.connect.EquiDevicePlatform
import com.personal.equinox.connect.EquiJamMode
import com.personal.equinox.connect.EquiJamStatus
import com.personal.equinox.desktop.connect.DesktopEquiConnectManager
import com.personal.equinox.desktop.data.DesktopHosts
import com.personal.equinox.desktop.data.DesktopSettings
import com.personal.equinox.ui.player.ThinSlider
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection

/**
 * Full Equi Connect Hub on Equinox Desktop:
 * 1. Nearby Devices (automatic same-Wi-Fi discovery of Android & Desktop, remote control, 1-click Handoff).
 * 2. Music Jam (listen together in sync on Same Wi-Fi or Worldwide via free Firebase Realtime Database).
 */
@Composable
fun EquiConnectView(
    equiConnect: DesktopEquiConnectManager,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val peers by equiConnect.lan.peers.collectAsState()
    val lanActive by equiConnect.lan.active.collectAsState()
    val jamStatus by equiConnect.jam.status.collectAsState()
    val deviceName by DesktopSettings.deviceName.collectAsState()
    val relayUrl by DesktopSettings.equiConnectRelayUrl.collectAsState()

    var joinCodeInput by remember { mutableStateOf("") }
    var allowGuestControl by remember { mutableStateOf(true) }
    var relayDraft by remember(relayUrl) { mutableStateOf(relayUrl) }
    var showRelaySetup by remember { mutableStateOf(false) }

    val worldwideReady = remember(relayUrl) {
        EquiConnectJamEngine.normalizeFirebaseRelayUrl(relayUrl) != null
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = contentPadding,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 880.dp).fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Equi Connect", style = MaterialTheme.typography.displayLarge, color = MaterialTheme.colorScheme.onBackground)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Control Equinox across your devices and listen together in real time.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (lanActive) "Discoverable" else "Paused",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.width(8.dp))
                        Switch(checked = lanActive, onCheckedChange = { equiConnect.setEnabled(it) })
                    }
                }
                Spacer(Modifier.height(8.dp))
                EclipseHorizonRule(modifier = Modifier.widthIn(max = 360.dp))
                Spacer(Modifier.height(22.dp))

                // --- SECTION 1: MUSIC JAM (WORLDWIDE & SAME WI-FI) ---
                ConnectCard(title = "MUSIC JAM · LISTEN TOGETHER") {
                    when (val st = jamStatus) {
                        EquiJamStatus.Connecting -> {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                                Text("Connecting to Equi Connect Jam...", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }

                        is EquiJamStatus.Active -> {
                            val room = st.room
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(
                                            imageVector = if (room.mode == EquiJamMode.WORLDWIDE) Icons.Rounded.Public else Icons.Rounded.Wifi,
                                            contentDescription = room.mode.name,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Text(
                                            text = room.roomCode,
                                            style = MaterialTheme.typography.headlineMedium.copy(letterSpacing = 1.5.sp),
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        IconButton(
                                            onClick = {
                                                runCatching {
                                                    val cb = Toolkit.getDefaultToolkit().systemClipboard
                                                    cb.setContents(StringSelection(room.roomCode), null)
                                                    DesktopHosts.showToast("Copied room code ${room.roomCode}")
                                                }
                                            },
                                            modifier = Modifier.size(30.dp).pointerHoverIcon(PointerIcon.Hand),
                                        ) {
                                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy room code", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                    Text(
                                        text = st.shareHint,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                ActionButton(
                                    label = if (st.isHost) "End Jam" else "Leave Jam",
                                    primary = false,
                                    onClick = { equiConnect.jam.leaveJam() },
                                )
                            }

                            if (st.isHost) {
                                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Allow friends to add tracks & control", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                        Text("Participants can add songs to the shared queue.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Switch(
                                        checked = room.allowGuestControl,
                                        onCheckedChange = { equiConnect.jam.setAllowGuestControl(it) },
                                    )
                                }
                            }

                            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                            Text(
                                text = "PARTICIPANTS (${room.members.size})",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(8.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                room.members.values.sortedByDescending { it.isHost }.forEach { member ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(9.dp))
                                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            imageVector = if (member.platform == EquiDevicePlatform.ANDROID) Icons.Rounded.PhoneAndroid else Icons.Rounded.Computer,
                                            contentDescription = member.platform.name,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Text(
                                            text = member.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f),
                                        )
                                        if (member.isHost) {
                                            Text("Host", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                }
                            }
                        }

                        else -> {
                            if (st is EquiJamStatus.Error) {
                                Text(
                                    text = st.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFF43F5E),
                                    modifier = Modifier.padding(bottom = 10.dp),
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                ActionButton(
                                    label = "Start Worldwide Jam",
                                    primary = true,
                                    enabled = worldwideReady,
                                    onClick = { equiConnect.jam.startJam(preferWorldwide = true, allowGuestControl = allowGuestControl) },
                                )
                                ActionButton(
                                    label = "Start Same Wi-Fi Jam",
                                    primary = !worldwideReady,
                                    onClick = { equiConnect.jam.startJam(preferWorldwide = false, allowGuestControl = allowGuestControl) },
                                )
                                Spacer(Modifier.weight(1f))
                                Text(
                                    text = if (worldwideReady) "Worldwide Relay Ready" else "Configure Worldwide Relay",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .pointerHoverIcon(PointerIcon.Hand)
                                        .clickable { showRelaySetup = !showRelaySetup }
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                )
                            }

                            if (!worldwideReady || showRelaySetup) {
                                Spacer(Modifier.height(12.dp))
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                                        .padding(14.dp),
                                ) {
                                    Text(
                                        text = "Worldwide Jam Relay (Free Firebase Realtime Database)",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "To listen together with friends across different cities/networks for free (Rp 0), paste your Firebase Realtime Database URL below (example: https://your-project-default-rtdb.asia-southeast1.firebasedatabase.app).",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        OutlinedTextField(
                                            value = relayDraft,
                                            onValueChange = { relayDraft = it },
                                            placeholder = { Text("https://project-default-rtdb.asia-southeast1.firebasedatabase.app") },
                                            singleLine = true,
                                            modifier = Modifier.weight(1f),
                                        )
                                        ActionButton(
                                            label = "Save",
                                            primary = true,
                                            onClick = {
                                                val cleaned = relayDraft.trim()
                                                if (cleaned.isEmpty()) {
                                                    DesktopSettings.setEquiConnectRelayUrl("")
                                                    DesktopHosts.showToast("Cleared Worldwide Relay URL")
                                                } else if (EquiConnectJamEngine.normalizeFirebaseRelayUrl(cleaned) != null) {
                                                    DesktopSettings.setEquiConnectRelayUrl(cleaned)
                                                    showRelaySetup = false
                                                    DesktopHosts.showToast("Worldwide Relay saved")
                                                } else {
                                                    DesktopHosts.showToast("Use an HTTPS *.firebasedatabase.app or *.firebaseio.com URL")
                                                }
                                            },
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

                            // Join Room Row
                            Text("Join a Jam Room", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                OutlinedTextField(
                                    value = joinCodeInput,
                                    onValueChange = { joinCodeInput = it.uppercase() },
                                    placeholder = { Text("Enter room code (e.g. EQX-4829)") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                )
                                ActionButton(
                                    label = "Join Jam",
                                    primary = true,
                                    enabled = joinCodeInput.trim().length >= 4,
                                    onClick = { equiConnect.jam.joinJam(joinCodeInput) },
                                )
                            }

                            // Auto-detected LAN Jam rooms on same Wi-Fi
                            val lanJams = peers.filter { !it.beacon.jamRoomCode.isNullOrBlank() }
                            if (lanJams.isNotEmpty()) {
                                Spacer(Modifier.height(12.dp))
                                Text("ACTIVE JAMS ON YOUR WI-FI", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.height(6.dp))
                                lanJams.forEach { host ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(Icons.Rounded.Group, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("${host.deviceName} · ${host.beacon.jamRoomCode}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                            host.beacon.nowPlayingTitle?.let { t ->
                                                Text(t, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                        }
                                        ActionButton(
                                            label = "Join",
                                            primary = true,
                                            onClick = { equiConnect.jam.joinJam(host.beacon.jamRoomCode.orEmpty(), directPeer = host) },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                // --- SECTION 2: NEARBY DEVICES (AUTO-DISCOVERY, ZERO QR) ---
                ConnectCard(title = "NEARBY DEVICES · SAME WI-FI (AUTO-DETECTED)") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "This PC: $deviceName (${equiConnect.lan.localLanIpHint()})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "${peers.size} device${if (peers.size == 1) "" else "s"} online",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (peers.isNotEmpty()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.height(12.dp))

                    if (peers.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                                .padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(Icons.Rounded.Devices, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(28.dp))
                            Spacer(Modifier.height(8.dp))
                            Text("Waiting for Equinox on your Wi-Fi", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Open Equinox on your Android phone (v1.0.3+) or another Windows PC on the same Wi-Fi network. Devices appear here automatically with no QR scan required.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            peers.forEach { peer ->
                                val shape = RoundedCornerShape(12.dp)
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(shape)
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                        .border(0.75.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), shape)
                                        .padding(14.dp),
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.surface),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = if (peer.platform == EquiDevicePlatform.ANDROID) Icons.Rounded.PhoneAndroid else Icons.Rounded.Computer,
                                                contentDescription = peer.platform.name,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(peer.deviceName, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                            Text(
                                                text = peer.beacon.nowPlayingTitle?.let {
                                                    val stateTag = if (peer.beacon.isPlaying) "Playing" else "Paused"
                                                    "$stateTag: $it · ${peer.beacon.nowPlayingArtist.orEmpty()}"
                                                } ?: "Ready on ${peer.hostAddress}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            ActionButton(
                                                label = "Send to Device",
                                                primary = true,
                                                onClick = { equiConnect.handoffToPeer(peer) },
                                            )
                                            ActionButton(
                                                label = "Play Here",
                                                primary = false,
                                                enabled = !peer.beacon.nowPlayingVideoId.isNullOrBlank(),
                                                onClick = { equiConnect.pullFromPeer(peer) },
                                            )
                                        }
                                    }

                                    Spacer(Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        IconButton(
                                            onClick = { equiConnect.sendToPeer(peer, EquiCommand(EquiCommandType.PREVIOUS)) },
                                            modifier = Modifier.size(32.dp).pointerHoverIcon(PointerIcon.Hand),
                                        ) {
                                            Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous on device", tint = MaterialTheme.colorScheme.onSurface)
                                        }
                                        IconButton(
                                            onClick = { equiConnect.sendToPeer(peer, EquiCommand(EquiCommandType.PLAY_PAUSE)) },
                                            modifier = Modifier.size(34.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary).pointerHoverIcon(PointerIcon.Hand),
                                        ) {
                                            Icon(
                                                if (peer.beacon.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                                contentDescription = "Play/Pause on device",
                                                tint = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                        IconButton(
                                            onClick = { equiConnect.sendToPeer(peer, EquiCommand(EquiCommandType.NEXT)) },
                                            modifier = Modifier.size(32.dp).pointerHoverIcon(PointerIcon.Hand),
                                        ) {
                                            Icon(Icons.Rounded.SkipNext, contentDescription = "Next on device", tint = MaterialTheme.colorScheme.onSurface)
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Text("Vol", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        ThinSlider(
                                            value = peer.beacon.volume.coerceIn(0f, 1f),
                                            onValueChange = { v ->
                                                equiConnect.sendToPeer(peer, EquiCommand(EquiCommandType.SET_VOLUME, volume = v))
                                            },
                                            idleHeight = 4.dp,
                                            activeHeight = 6.dp,
                                            activeColor = MaterialTheme.colorScheme.primary,
                                            inactiveColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.16f),
                                            markerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                                            modifier = Modifier.width(150.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun ConnectCard(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
        )
        val shape = RoundedCornerShape(16.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(MaterialTheme.colorScheme.surface)
                .border(0.75.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f), shape)
                .padding(18.dp),
        ) {
            content()
        }
    }
}
