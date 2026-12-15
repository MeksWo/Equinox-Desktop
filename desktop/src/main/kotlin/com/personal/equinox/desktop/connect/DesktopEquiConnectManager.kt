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
import com.personal.equinox.data.model.Song
import com.personal.equinox.desktop.data.DesktopHosts
import com.personal.equinox.desktop.data.DesktopSettings
import com.personal.equinox.desktop.playback.DesktopPlayerController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * Owns **Equi Connect** on Equinox Desktop with Spotify-Connect-style behavior:
 * - Automatic discovery & continuous 500ms live playback mirroring with Equinox Android/Desktop.
 * - Seamless 1-click audio output switching (`This PC` <-> `Phone`) at the exact millisecond.
 * - Transparent playback control (play any track, next, prev, pause, seek, volume) from either device.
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
                EquiCommandType.PLAY_SONGS, EquiCommandType.HANDOFF -> {
                    val songs = command.queue.map { it.toSong() }
                        .ifEmpty { listOfNotNull(command.track?.toSong()) }
                    if (songs.isNotEmpty()) {
                        val idx = command.queueIndex.coerceIn(0, songs.lastIndex)
                        controller.playAtPosition(
                            songs = songs,
                            startIndex = idx,
                            startPositionMs = command.positionMs,
                            playImmediately = command.isPlaying,
                            sourceLabel = "Equi Connect",
                        )
                        if (command.type == EquiCommandType.HANDOFF && command.senderName.isNotBlank()) {
                            DesktopHosts.showToast("Listening on this PC (from ${command.senderName})")
                        }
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
                    sourceLabel = "EquiJam",
                )
            } else {
                if (controller.isPlaying.value != isPlaying) controller.setPlaying(isPlaying)
                if (kotlin.math.abs(controller.position.positionMs - targetPositionMs) > 1_500L) {
                    controller.seekTo(targetPositionMs)
                }
            }
        }
    }

    val lan: EquiConnectLanEngine
    val jam: EquiConnectJamEngine

    val peers: StateFlow<List<EquiPeerDevice>> get() = lan.peers
    val activeTargetPeerId: StateFlow<String?> get() = lan.activeTargetPeerId
    val activeRemoteState: StateFlow<EquiPlaybackSnapshot?> get() = lan.activeRemoteState

    init {
        lan = EquiConnectLanEngine(
            bridge = bridge,
            savedHostProvider = { DesktopSettings.equiConnectRelayUrl.value.takeIf { !it.startsWith("https://") }.orEmpty() },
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

    val isRemoteControlling: Boolean
        get() = lan.activeTargetPeerId.value != null && lan.activeRemoteState.value != null

    fun setEnabled(enabled: Boolean) {
        DesktopSettings.setEquiConnectEnabled(enabled)
        if (enabled) lan.start() else lan.stop()
    }

    fun switchToThisPc() {
        val rs = activeRemoteState.value
        controller.rememberTrackDuration(rs?.currentTrack?.videoId, rs?.durationMs ?: 0L)
        scope.launch {
            lan.switchOutputToLocal()
                .onSuccess { DesktopHosts.showToast("Audio switched to this PC") }
                .onFailure { DesktopHosts.showToast(it.message ?: "Could not switch playback") }
        }
    }

    fun switchToPeer(peer: EquiPeerDevice) {
        scope.launch {
            lan.switchOutputToPeer(peer)
                .onSuccess { DesktopHosts.showToast("Listening on ${peer.deviceName}") }
                .onFailure { DesktopHosts.showToast(it.message ?: "Could not reach ${peer.deviceName}") }
        }
    }

    fun sendToActiveRemote(command: EquiCommand) {
        scope.launch {
            lan.sendToActiveRemote(command)
                .onFailure { DesktopHosts.showToast("Connected device unreachable") }
        }
    }

    fun playSongsOnActiveRemote(songs: List<Song>, startIndex: Int) {
        if (songs.isEmpty()) return
        val dtos = songs.take(40).map { it.toEquiTrack() }
        val idx = startIndex.coerceIn(0, dtos.lastIndex)
        scope.launch {
            lan.playSongsOnActiveRemote(dtos, idx)
                .onFailure { DesktopHosts.showToast("Could not play on connected device") }
        }
    }

    fun probeHost(ip: String) {
        scope.launch {
            lan.probeDirectHost(ip)
                .onSuccess { peer -> DesktopHosts.showToast("Connected to ${peer.deviceName}") }
                .onFailure { err -> DesktopHosts.showToast(err.message ?: "No Equinox device found") }
        }
    }

    override fun close() {
        jam.close()
        lan.close()
    }
}
