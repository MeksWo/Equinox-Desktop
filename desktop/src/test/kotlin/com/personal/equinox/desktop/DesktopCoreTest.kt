package com.personal.equinox.desktop

import com.personal.equinox.connect.EquiCommand
import com.personal.equinox.connect.EquiCommandType
import com.personal.equinox.connect.EquiConnectBridge
import com.personal.equinox.connect.EquiConnectJamEngine
import com.personal.equinox.connect.EquiConnectLanEngine
import com.personal.equinox.connect.EquiDeviceBeacon
import com.personal.equinox.connect.EquiDevicePlatform
import com.personal.equinox.connect.EquiPeerDevice
import com.personal.equinox.connect.EquiPlaybackSnapshot
import com.personal.equinox.connect.EquiTrackDto
import com.personal.equinox.desktop.audio.MpvAudioEngine
import com.personal.equinox.desktop.data.DesktopLocalLibrary
import com.personal.equinox.desktop.data.DesktopReleaseAsset
import com.personal.equinox.desktop.data.DesktopUpdateChecker
import com.personal.equinox.desktop.playback.DesktopPlayerController
import com.personal.equinox.desktop.ui.cleanDesktopHeading
import com.personal.equinox.ui.player.AudioOutputKind
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class DesktopCoreTest {

    @Test
    fun parseMpvAudioDevicesFiltersWasapiAndClassifiesKinds() {
        val raw = """
            [
              {"name": "auto", "description": "Autoselect device"},
              {"name": "wasapi/{111}", "description": "Speakers (FiiO K7 USB DAC)"},
              {"name": "wasapi/{222}", "description": "Headphones (Sony WH-1000XM5 Bluetooth)"},
              {"name": "openal/legacy", "description": "Legacy OpenAL Output"}
            ]
        """.trimIndent()
        val parsed = MpvAudioEngine.parseMpvAudioDevices(raw)
        assertEquals(3, parsed.size)
        assertEquals("auto", parsed[0].mpvName)
        assertEquals(AudioOutputKind.USB, parsed[1].kind)
        assertEquals(AudioOutputKind.BLUETOOTH, parsed[2].kind)
    }

    @Test
    fun buildLavfiEqualizerGraphProducesValidShelfAndBellChain() {
        assertEquals("", MpvAudioEngine.buildLavfiEqualizerGraph(listOf(0f, 0f, 0f, 0f, 0f, 0f, 0f)))
        val graph = MpvAudioEngine.buildLavfiEqualizerGraph(listOf(6f, 0f, -2f, 0f, 0f, 0f, 4f))
        assertTrue(graph.startsWith("lavfi=["))
        assertTrue(graph.contains("volume=-3.30dB"))
        assertTrue(graph.contains("lowshelf=f=60"))
        assertTrue(graph.contains("equalizer=f=400"))
        assertTrue(graph.contains("highshelf=f=14000"))
    }

    @Test
    fun formatAudioParamsReportsBitPerfectWhenWasapiExclusive() {
        val fmt = MpvAudioEngine.formatAudioParams("s24", 96000, 1411, exclusive = true)
        assertTrue(fmt.bitPerfect)
        assertEquals("24-bit PCM · 96 kHz · 1411 kbps · WASAPI Exclusive", fmt.summary)

        val shared = MpvAudioEngine.formatAudioParams("floatp", 48000, 128, exclusive = false)
        assertFalse(shared.bitPerfect)
        assertEquals("32-bit Float · 48 kHz · 128 kbps", shared.summary)
    }

    @Test
    fun desktopUpdateCheckerMatchesRollingAlphaBuildStampAndAsset() {
        assertTrue(DesktopUpdateChecker.compareBuildStamps("2026.12.16", "2026.12.14") > 0)
        assertEquals(0, DesktopUpdateChecker.compareBuildStamps("2026.12.14", "2026.12.14"))
        assertTrue(DesktopUpdateChecker.isTrustedGitHubUrl("https://github.com/MeksWo/Equinox-Desktop/releases/download/alpha/Equinox-Windows-Alpha.zip"))
        assertFalse(DesktopUpdateChecker.isTrustedGitHubUrl("https://evil.example.com/Equinox.exe"))

        val assets = listOf(
            DesktopReleaseAsset("checksums.txt", "https://github.com/checksums.txt", 256L),
            DesktopReleaseAsset("Equinox-Windows-Alpha.zip", "https://github.com/win.zip", 158_000_000L),
        )
        assertEquals("Equinox-Windows-Alpha.zip", DesktopUpdateChecker.selectWindowsAsset(assets)?.name)

        val json = """
            {
              "tag_name": "alpha",
              "name": "Equinox Desktop (Windows Alpha · 2026.12.18)",
              "draft": false,
              "prerelease": true,
              "published_at": "2026-12-18T10:00:00Z",
              "html_url": "https://github.com/MeksWo/Equinox-Desktop/releases/tag/alpha",
              "body": "- Cinematic fullscreen mode and Equi Connect",
              "assets": [
                {"name": "Equinox-Windows-Alpha.zip", "size": 158000000, "browser_download_url": "https://github.com/MeksWo/Equinox-Desktop/releases/download/alpha/Equinox-Windows-Alpha.zip"}
              ]
            }
        """.trimIndent()
        val parsed = DesktopUpdateChecker.parseReleaseJson(json, "2026.12.14")
        assertNotNull(parsed)
        assertEquals("2026.12.18", parsed?.buildStamp)
        assertEquals("Equinox-Windows-Alpha.zip", parsed?.assetName)
        assertNull(DesktopUpdateChecker.parseReleaseJson(json, "2026.12.18"))
    }

    @Test
    fun equiConnectValidatesRoomCodesFirebaseUrlsAndLanCommands() = runBlocking {
        val code = EquiConnectJamEngine.generateRoomCode()
        assertTrue(code.startsWith("EQX-"))
        assertEquals("EQX-4829", EquiConnectJamEngine.normalizeRoomCode("eqx-4829"))
        assertEquals("EQX-4829", EquiConnectJamEngine.normalizeRoomCode("4829"))
        assertNull(EquiConnectJamEngine.normalizeRoomCode("bad/path"))

        assertEquals(
            "https://equinox-jam-default-rtdb.asia-southeast1.firebasedatabase.app",
            EquiConnectJamEngine.normalizeFirebaseRelayUrl("https://equinox-jam-default-rtdb.asia-southeast1.firebasedatabase.app/"),
        )
        assertNull(EquiConnectJamEngine.normalizeFirebaseRelayUrl("http://insecure.firebasedatabase.app"))
        assertNull(EquiConnectJamEngine.normalizeFirebaseRelayUrl("https://evil.example.com/db"))

        var receivedCmd: EquiCommand? = null
        val bridge = object : EquiConnectBridge {
            override fun deviceId() = "test-pc"
            override fun deviceName() = "Test PC"
            override fun platform() = EquiDevicePlatform.WINDOWS
            override fun captureSnapshot() = EquiPlaybackSnapshot(
                deviceId = "test-pc",
                deviceName = "Test PC",
                platform = EquiDevicePlatform.WINDOWS,
                currentTrack = EquiTrackDto("vid1", "Song A", "Artist A"),
                isPlaying = true,
                positionMs = 42_000L,
                durationMs = 200_000L,
            )
            override fun applyRemoteCommand(command: EquiCommand) {
                receivedCmd = command
            }
            override fun syncFromJamState(
                track: EquiTrackDto?,
                queue: List<EquiTrackDto>,
                queueIndex: Int,
                isPlaying: Boolean,
                targetPositionMs: Long,
            ) = Unit
        }
        val lan = EquiConnectLanEngine(bridge = bridge)
        try {
            lan.start()
            val port = lan.boundPort.value
            assertTrue("LAN HTTP server should bind a port", port > 0)
            val selfPeer = EquiPeerDevice(
                beacon = EquiDeviceBeacon(deviceId = "test-pc", deviceName = "Test PC", platform = EquiDevicePlatform.WINDOWS, httpPort = port),
                hostAddress = "127.0.0.1",
                lastSeenMs = System.currentTimeMillis(),
            )
            val state = lan.fetchPeerState(selfPeer).getOrThrow()
            assertEquals("vid1", state.currentTrack?.videoId)
            assertEquals(42_000L, state.positionMs)

            lan.sendCommand(selfPeer, EquiCommand(type = EquiCommandType.SEEK, positionMs = 95_000L, senderName = "Phone")).getOrThrow()
            assertEquals(EquiCommandType.SEEK, receivedCmd?.type)
            assertEquals(95_000L, receivedCmd?.positionMs)

            // Test Spotify-style bidirectional heartbeat + mailbox delivery (works across NAT / MuMu)
            val remoteTrack = EquiTrackDto("vid2", "Song B", "Artist B", durationText = "3:00")
            val phoneBridge = object : EquiConnectBridge {
                override fun deviceId() = "test-phone"
                override fun deviceName() = "Test Phone"
                override fun platform() = EquiDevicePlatform.ANDROID
                var playing = false
                var current: EquiTrackDto? = null
                var pos = 0L
                override fun captureSnapshot() = EquiPlaybackSnapshot(
                    deviceId = "test-phone",
                    deviceName = "Test Phone",
                    platform = EquiDevicePlatform.ANDROID,
                    currentTrack = current,
                    queue = listOfNotNull(current),
                    queueIndex = 0,
                    isPlaying = playing,
                    positionMs = pos,
                    durationMs = if (current != null) 180_000L else 0L,
                )
                override fun applyRemoteCommand(command: EquiCommand) {
                    when (command.type) {
                        EquiCommandType.PLAY_SONGS, EquiCommandType.HANDOFF -> {
                            current = command.queue.getOrNull(command.queueIndex) ?: command.track
                            pos = command.positionMs
                            playing = command.isPlaying
                        }
                        EquiCommandType.PAUSE -> playing = false
                        else -> Unit
                    }
                }
                override fun syncFromJamState(
                    track: EquiTrackDto?,
                    queue: List<EquiTrackDto>,
                    queueIndex: Int,
                    isPlaying: Boolean,
                    targetPositionMs: Long,
                ) = Unit
            }
            val phoneLan = EquiConnectLanEngine(bridge = phoneBridge)
            try {
                phoneLan.start()
                // Phone probes Desktop directly (simulating 10.0.2.2 NAT probe)
                val discovered = phoneLan.probeDirectHost("127.0.0.1:$port").getOrThrow()
                assertEquals("test-pc", discovered.deviceId)
                assertEquals("vid1", discovered.snapshot?.currentTrack?.videoId)

                // Desktop should now see the Phone in its peer list via incoming heartbeat!
                val desktopSeesPhone = lan.peers.value.firstOrNull { it.deviceId == "test-phone" }
                assertNotNull("Desktop should automatically register Phone from heartbeat", desktopSeesPhone)

                // Desktop switches output to Phone (sends HANDOFF via direct or mailbox)
                val switchRes = lan.switchOutputToPeer(desktopSeesPhone!!)
                assertTrue(switchRes.isSuccess)
                // Phone does one heartbeat to flush any queued mailbox commands if direct wasn't used
                phoneLan.probeDirectHost("127.0.0.1:$port")
                assertEquals("vid1", phoneBridge.current?.videoId)
                assertTrue(phoneBridge.playing)

                // Desktop sends PLAY_SONGS to Phone
                lan.playSongsOnActiveRemote(listOf(remoteTrack), 0).getOrThrow()
                phoneLan.probeDirectHost("127.0.0.1:$port")
                assertEquals("vid2", phoneBridge.current?.videoId)
            } finally {
                phoneLan.close()
            }
        } finally {
            lan.close()
        }
    }

    @Test
    fun localFilenameMetaAndDurationParsingHandleStandardFormats() {
        val (artist, title) = DesktopLocalLibrary.parseFilenameMeta(File("C:/Music/01 - Daft Punk - Instant Crush.flac"))
        assertEquals("Daft Punk", artist)
        assertEquals("Instant Crush", title)

        assertEquals(225_000L, DesktopPlayerController.parseDurationText("3:45"))
        assertEquals(3_723_000L, DesktopPlayerController.parseDurationText("1:02:03"))
        assertEquals(0L, DesktopPlayerController.parseDurationText(null))
        assertEquals(
            "lavf://http://127.0.0.1:5000/stream/abc",
            MpvAudioEngine.normalizePlaybackSource("http://127.0.0.1:5000/stream/abc"),
        )
        assertEquals(
            "C:\\Music\\track.flac",
            MpvAudioEngine.normalizePlaybackSource("C:\\Music\\track.flac"),
        )
    }

    @Test
    fun cleanDesktopHeadingStripsDecorativeEmojisWhileKeepingMultilingualText() {
        assertEquals("Rain + Feels", cleanDesktopHeading("Rain + Feels \uD83C\uDF27\uFE0F\uD83C\uDFB6"))
        assertEquals("Hits Café", cleanDesktopHeading("Hits Café \u2615"))
        assertEquals("いつも僕は目を閉じては", cleanDesktopHeading("いつも僕は目を閉じては"))
        assertEquals("PAiNT it BLACK", cleanDesktopHeading("  PAiNT   it   BLACK  "))
    }
}
