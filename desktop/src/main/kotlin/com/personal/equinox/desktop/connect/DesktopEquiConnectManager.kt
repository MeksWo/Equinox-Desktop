package com.personal.equinox.desktop.connect

import com.personal.equinox.connect.EquiCommand
import com.personal.equinox.connect.EquiCommandType
import com.personal.equinox.connect.EquiConnectBridge
import com.personal.equinox.connect.EquiConnectJamEngine
import com.personal.equinox.connect.EquiConnectLanEngine
import com.personal.equinox.connect.EquiDevicePlatform
import com.personal.equinox.connect.EquiPeerDevice
import com.personal.equinox.connect.EquiPlaybackSnapshot
import com.personal.equinox.connect.EquiTrackDto
import com.personal.equinox.connect.toEquiTrack
import com.personal.equinox.connect.toSong
import com.personal.equinox.desktop.data.DesktopHosts
import com.personal.equinox.desktop.data.DesktopSettings
import com.personal.equinox.desktop.playback.DesktopPlayerController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Owns Equi Connect on Equinox Desktop:
 * 1. Automatic same-Wi-Fi discovery of Equinox Android / Desktop devices (no QR needed).
 * 2. Live remote playback control & 1-click Handoff between Laptop and Phone.
 * 3. Equi Connect Music Jam (Same Wi-Fi + Worldwide via Firebase Realtime Database).
 */
class DesktopEquiConnectManager(
    private val controller: DesktopPlayerController,
) : AutoCloseable {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val bridge = object : EquiConnectBridge {
        override fun deviceId(): String = DesktopSettings.deviceId.value
        override fun deviceName(): String = DesktopSettings.deviceName.value
        override fun platform(): EquiDevicePlatform = EquiDevicePlatform.WINDOWS

        override fun captureSnapshot(): EquiPlaybackSnapshot = EquiPlaybackSnapshot(
            deviceId = deviceId(),
            deviceName = deviceName(),
            platform = EquiDevicePlatform.WINDOWS,
            currentTrack = controller.currentSong.value?.toEquiTrack(),
            queue = controller.queue.value.take(40).map { it.toEquiTrack() },
            queueIndex = controller.queueIndex.value,
            isPlaying = controller.isPlaying.value,
            positionMs = controller.position.positionMs,
            durationMs = controller.durationMs.value,
            volume = DesktopSettings.volume.value,
            shuffleEnabled = controller.shuffleEnabled.value,
            repeatMode = controller.repeatMode.value,
            updatedAtMs = System.currentTimeMillis(),
        )

        override fun applyRemoteCommand(command: EquiCommand) {
            when (command.type) {
                EquiCommandType.PLAY_PAUSE -> controller.togglePlayPause()
                EquiCommandType.PLAY -> controller.setPlaying(true)
                EquiCommandType.PAUSE -> controller.setPlaying(false)
                EquiCommandType.NEXT -> controller.next()
                EquiCommandType.PREVIOUS -> controller.previous()
                EquiCommandType.SEEK -> controller.seekTo(command.positionMs)
                EquiCommandType.SET_VOLUME -> controller.setVolume(command.volume)
                EquiCommandType.TOGGLE_SHUFFLE -> controller.toggleShuffle()
                EquiCommandType.CYCLE_REPEAT -> controller.cycleRepeat()
                EquiCommandType.JUMP_TO -> controller.jumpTo(command.queueIndex)
                EquiCommandType.ADD_TO_QUEUE -> command.track?.let { controller.addToQueue(it.toSong()) }
                EquiCommandType.PLAY_NEXT -> command.track?.let { controller.playNext(it.toSong()) }
                EquiCommandType.HANDOFF -> {
                    val songs = command.queue.map { it.toSong() }
                        .ifEmpty { listOfNotNull(command.track?.toSong()) }
                    if (songs.isNotEmpty()) {
                        val idx = command.queueIndex.coerceIn(0, songs.lastIndex)
                        controller.playAtPosition(
                            songs = songs,
                            startIndex = idx,
                            startPositionMs = command.positionMs,
                            playImmediately = command.isPlaying,
                            sourceLabel = "Equi Connect · ${command.senderName.ifBlank { "Device" }}",
                        )
                        DesktopHosts.showToast("Continuing from ${command.senderName.ifBlank { "connected device" }}")
                    }
                }
            }
        }

        override fun syncFromJamState(
            track: EquiTrackDto?,
            queue: List<EquiTrackDto>,
            queueIndex: Int,
            isPlaying: Boolean,
            targetPositionMs: Long,
        ) {
            val target = track ?: return
            val cur = controller.currentSong.value
            if (cur?.videoId != target.videoId) {
                val songs = queue.map { it.toSong() }.ifEmpty { listOf(target.toSong()) }
                val idx = songs.indexOfFirst { it.videoId == target.videoId }.takeIf { it >= 0 }
                    ?: queueIndex.coerceIn(0, songs.lastIndex)
                controller.playAtPosition(
                    songs = songs,
                    startIndex = idx,
                    startPositionMs = targetPositionMs,
                    playImmediately = isPlaying,
                    sourceLabel = "Equi Connect Jam",
                )
            } else {
                if (controller.isPlaying.value != isPlaying) {
                    controller.setPlaying(isPlaying)
                }
                if (kotlin.math.abs(controller.position.positionMs - targetPositionMs) > 1_500L) {
                    controller.seekTo(targetPositionMs)
                }
            }
        }
    }

    val lan: EquiConnectLanEngine
    val jam: EquiConnectJamEngine

    private val _selectedPeerId = MutableStateFlow<String?>(null)
    val selectedPeerId: StateFlow<String?> = _selectedPeerId.asStateFlow()

    init {
        lan = EquiConnectLanEngine(
            bridge = bridge,
            activeJamCodeProvider = { jam.activeHostedLanRoomCode() },
            localJamGetHandler = { code -> jam.handleIncomingLanGet(code) },
            localJamJoinHandler = { code, member -> jam.handleIncomingLanJoin(code, member) },
            localJamCommandHandler = { code, cmd -> jam.handleIncomingLanCommand(code, cmd) },
        )
        jam = EquiConnectJamEngine(
            bridge = bridge,
            relayUrlProvider = { DesktopSettings.equiConnectRelayUrl.value },
            lanPeersProvider = { lan.peers.value },
            lanAddressProvider = { lan.localLanIpHint() },
            onNotify = DesktopHosts::showToast,
        )
        if (DesktopSettings.equiConnectEnabled.value) {
            lan.start()
        }
    }

    fun setEnabled(enabled: Boolean) {
        DesktopSettings.setEquiConnectEnabled(enabled)
        if (enabled) lan.start() else lan.stop()
    }

    fun selectPeer(deviceId: String?) {
        _selectedPeerId.value = deviceId
    }

    fun sendToPeer(peer: EquiPeerDevice, command: EquiCommand) {
        scope.launch {
            lan.sendCommand(peer, command.copy(senderName = DesktopSettings.deviceName.value))
                .onFailure { DesktopHosts.showToast("Could not reach ${peer.deviceName}") }
        }
    }

    fun handoffToPeer(peer: EquiPeerDevice) {
        scope.launch {
            lan.handoffToPeer(peer)
                .onSuccess { DesktopHosts.showToast("Handed off playback to ${peer.deviceName}") }
                .onFailure { DesktopHosts.showToast(it.message ?: "Handoff failed") }
        }
    }

    fun pullFromPeer(peer: EquiPeerDevice) {
        scope.launch {
            lan.pullFromPeer(peer)
                .onSuccess { DesktopHosts.showToast("Continuing playback from ${peer.deviceName}") }
                .onFailure { DesktopHosts.showToast(it.message ?: "Could not pull playback") }
        }
    }

    override fun close() {
        jam.close()
        lan.close()
    }
}
