package com.personal.equinox.desktop.data

import com.personal.equinox.data.lyrics.LyricsSource
import com.personal.equinox.data.settings.AudioQuality
import com.personal.equinox.data.settings.LastPlayerScreen
import com.personal.equinox.data.settings.LibrarySort
import com.personal.equinox.data.settings.MixBlend
import com.personal.equinox.data.settings.MixTransitionView
import com.personal.equinox.data.settings.SmartAnalysis
import com.personal.equinox.data.settings.TransitionWindow
import com.personal.equinox.playback.EqualizerPreset
import com.personal.equinox.ui.player.PlayerSettingsSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.net.InetAddress
import java.util.UUID

enum class DesktopThemeMode { SYSTEM, DARK, LIGHT }

enum class DesktopColorTheme(val label: String) {
    MONOCHROME("Obsidian"),
    MIDNIGHT("Midnight"),
    EMERALD("Emerald"),
    AMBER("Amber"),
    NEON("Neon"),
    CRIMSON("Crimson"),
}

enum class DesktopFont { DEFAULT, CLASSIC }

enum class DesktopRightPanel { NONE, LYRICS, QUEUE, CONNECT }

@Serializable
private data class DesktopSettingsSnapshot(
    val themeMode: String = DesktopThemeMode.DARK.name,
    val colorTheme: String = DesktopColorTheme.MONOCHROME.name,
    val font: String = DesktopFont.DEFAULT.name,
    val audioQuality: String = AudioQuality.HIGH.name,
    val wasapiExclusive: Boolean = false,
    val audioDeviceName: String = "auto",
    val volume: Float = 0.85f,
    val eqEnabled: Boolean = false,
    val eqBandsDb: List<Float> = EqualizerPreset.FLAT.bands,
    val localFolders: List<String> = emptyList(),
    val syncedLyrics: Boolean = true,
    val lyricsBlur: Boolean = true,
    val lyricsOffsetMs: Int = 0,
    val translationLanguage: String = "",
    val fullBleedArtwork: Boolean = false,
    val showQueueHistory: Boolean = true,
    val showNerdStats: Boolean = false,
    val reduceAnimation: Boolean = false,
    val reduceDynamicBlur: Boolean = false,
    val autoCheckUpdates: Boolean = true,
    val skippedUpdateVersion: String = "",
    val pinnedPlaylists: List<String> = emptyList(),
    val librarySort: String = LibrarySort.DEFAULT.name,
    val discordRpcEnabled: Boolean = false,
    val discordToken: String = "",
    val deviceId: String = "",
    val deviceName: String = "",
    val equiConnectEnabled: Boolean = true,
    val equiConnectRelayUrl: String = "",
    val sidebarCollapsed: Boolean = false,
    val rightPanel: String = DesktopRightPanel.LYRICS.name,
)

/**
 * Reactive settings store persisted to `%APPDATA%\Equinox\settings.json`.
 * Implements `:sharedUi`'s [PlayerSettingsSource] directly.
 */
object DesktopSettings : PlayerSettingsSource {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = true
    }

    private val _themeMode = MutableStateFlow(DesktopThemeMode.DARK)
    val themeMode: StateFlow<DesktopThemeMode> = _themeMode.asStateFlow()

    private val _colorTheme = MutableStateFlow(DesktopColorTheme.MONOCHROME)
    val colorTheme: StateFlow<DesktopColorTheme> = _colorTheme.asStateFlow()

    private val _font = MutableStateFlow(DesktopFont.DEFAULT)
    val font: StateFlow<DesktopFont> = _font.asStateFlow()

    private val _wasapiExclusive = MutableStateFlow(false)
    val wasapiExclusive: StateFlow<Boolean> = _wasapiExclusive.asStateFlow()

    private val _audioDeviceName = MutableStateFlow("auto")
    val audioDeviceName: StateFlow<String> = _audioDeviceName.asStateFlow()

    private val _volume = MutableStateFlow(0.85f)
    val volume: StateFlow<Float> = _volume.asStateFlow()

    private val _eqEnabled = MutableStateFlow(false)
    val eqEnabled: StateFlow<Boolean> = _eqEnabled.asStateFlow()

    private val _eqBandsDb = MutableStateFlow(EqualizerPreset.FLAT.bands)
    val eqBandsDb: StateFlow<List<Float>> = _eqBandsDb.asStateFlow()

    private val _localFolders = MutableStateFlow<List<String>>(emptyList())
    val localFolders: StateFlow<List<String>> = _localFolders.asStateFlow()

    private val _autoCheckUpdates = MutableStateFlow(true)
    val autoCheckUpdates: StateFlow<Boolean> = _autoCheckUpdates.asStateFlow()

    private val _skippedUpdateVersion = MutableStateFlow("")
    val skippedUpdateVersion: StateFlow<String> = _skippedUpdateVersion.asStateFlow()

    private val _pinnedPlaylists = MutableStateFlow<List<String>>(emptyList())
    val pinnedPlaylists: StateFlow<List<String>> = _pinnedPlaylists.asStateFlow()

    private val _librarySort = MutableStateFlow(LibrarySort.DEFAULT)
    val librarySort: StateFlow<LibrarySort> = _librarySort.asStateFlow()

    private val _discordRpcEnabled = MutableStateFlow(false)
    val discordRpcEnabled: StateFlow<Boolean> = _discordRpcEnabled.asStateFlow()

    private val _discordToken = MutableStateFlow("")
    val discordToken: StateFlow<String> = _discordToken.asStateFlow()

    private val _deviceId = MutableStateFlow("")
    val deviceId: StateFlow<String> = _deviceId.asStateFlow()

    private val _deviceName = MutableStateFlow(defaultHostDeviceName())
    val deviceName: StateFlow<String> = _deviceName.asStateFlow()

    private val _equiConnectEnabled = MutableStateFlow(true)
    val equiConnectEnabled: StateFlow<Boolean> = _equiConnectEnabled.asStateFlow()

    private val _equiConnectRelayUrl = MutableStateFlow("")
    val equiConnectRelayUrl: StateFlow<String> = _equiConnectRelayUrl.asStateFlow()

    private val _sidebarCollapsed = MutableStateFlow(false)
    val sidebarCollapsed: StateFlow<Boolean> = _sidebarCollapsed.asStateFlow()

    private val _rightPanel = MutableStateFlow(DesktopRightPanel.LYRICS)
    val rightPanel: StateFlow<DesktopRightPanel> = _rightPanel.asStateFlow()

    // --- PlayerSettingsSource contract ---
    override val animatedCanvas = MutableStateFlow(false)
    override val audioQualityWifi = MutableStateFlow(AudioQuality.HIGH)
    override val audioQualityCellular = MutableStateFlow(AudioQuality.HIGH)
    override val canvasOverCellular = MutableStateFlow(false)
    override val dataSaver = MutableStateFlow(false)
    override val fullBleedArtwork = MutableStateFlow(false)
    override val hideSongStatus = MutableStateFlow(false)
    override val showQueueHistory = MutableStateFlow(true)
    override val hideVolumeBar = MutableStateFlow(false)
    override val hideStatusBar = MutableStateFlow(false)
    override val lastPlayerScreen = MutableStateFlow(LastPlayerScreen.MAIN)
    override val lyricsBlur = MutableStateFlow(true)
    override val lyricsOffsetMs = MutableStateFlow(0)
    override val lyricsSourceOrder = MutableStateFlow(LyricsSource.offered)
    override val meteredConnection = MutableStateFlow<Boolean?>(false)
    override val streamCeilingOverride = MutableStateFlow<AudioQuality?>(null)
    override val preferUsbDac = MutableStateFlow(false)
    override val prioritizeSpotifyCanvas = MutableStateFlow(false)
    override val reduceAnimation = MutableStateFlow(false)
    override val reduceDynamicBlur = MutableStateFlow(false)
    override val showNerdStats = MutableStateFlow(false)
    override val smartAnalysis = MutableStateFlow(SmartAnalysis())
    override val automixDetail = MutableStateFlow<String?>(null)
    override val smartFadeEnabled = MutableStateFlow(false)
    override val smartMixInProgress = MutableStateFlow(false)
    override val smartMixBlend = MutableStateFlow<MixBlend?>(null)
    override val smartMixView = MutableStateFlow<MixTransitionView?>(null)
    override val smartMixProgress = MutableStateFlow(0f)
    override val smartTransitionWindow = MutableStateFlow<TransitionWindow?>(null)
    override val spotifyCanvasAutoHide = MutableStateFlow(false)
    override val syncedLyrics = MutableStateFlow(true)
    override val translationLanguage = MutableStateFlow("")
    override val versionAlignmentInProgress = MutableStateFlow(false)

    val swipeToPlayNext = MutableStateFlow(false)

    fun init() {
        val file = DesktopPaths.settingsFile
        val snap = if (file.isFile) {
            runCatching { json.decodeFromString<DesktopSettingsSnapshot>(file.readText()) }
                .getOrDefault(DesktopSettingsSnapshot())
        } else {
            val defaultDirs = buildList {
                if (DesktopPaths.defaultMusicDir.isDirectory) add(DesktopPaths.defaultMusicDir.absolutePath)
            }
            DesktopSettingsSnapshot(localFolders = defaultDirs)
        }
        _themeMode.value = runCatching { DesktopThemeMode.valueOf(snap.themeMode) }.getOrDefault(DesktopThemeMode.DARK)
        _colorTheme.value = runCatching { DesktopColorTheme.valueOf(snap.colorTheme) }.getOrDefault(DesktopColorTheme.MONOCHROME)
        _font.value = runCatching { DesktopFont.valueOf(snap.font) }.getOrDefault(DesktopFont.DEFAULT)
        val q = runCatching { AudioQuality.valueOf(snap.audioQuality) }.getOrDefault(AudioQuality.HIGH)
        audioQualityWifi.value = q
        audioQualityCellular.value = q
        _wasapiExclusive.value = snap.wasapiExclusive
        preferUsbDac.value = snap.wasapiExclusive
        _audioDeviceName.value = snap.audioDeviceName.ifBlank { "auto" }
        _volume.value = snap.volume.coerceIn(0f, 1f)
        _eqEnabled.value = snap.eqEnabled
        _eqBandsDb.value = if (snap.eqBandsDb.size == 7) snap.eqBandsDb else EqualizerPreset.FLAT.bands
        _localFolders.value = snap.localFolders.distinct()
        syncedLyrics.value = snap.syncedLyrics
        lyricsBlur.value = snap.lyricsBlur
        lyricsOffsetMs.value = snap.lyricsOffsetMs
        translationLanguage.value = snap.translationLanguage
        fullBleedArtwork.value = snap.fullBleedArtwork
        showQueueHistory.value = snap.showQueueHistory
        showNerdStats.value = snap.showNerdStats
        reduceAnimation.value = snap.reduceAnimation
        reduceDynamicBlur.value = snap.reduceDynamicBlur
        _autoCheckUpdates.value = snap.autoCheckUpdates
        _skippedUpdateVersion.value = snap.skippedUpdateVersion
        _pinnedPlaylists.value = snap.pinnedPlaylists
        _librarySort.value = runCatching { LibrarySort.valueOf(snap.librarySort) }.getOrDefault(LibrarySort.DEFAULT)
        _discordRpcEnabled.value = snap.discordRpcEnabled
        _discordToken.value = snap.discordToken

        val persistedId = snap.deviceId.ifBlank { "win-" + UUID.randomUUID().toString().take(8) }
        _deviceId.value = persistedId
        _deviceName.value = snap.deviceName.ifBlank { defaultHostDeviceName() }
        _equiConnectEnabled.value = snap.equiConnectEnabled
        _equiConnectRelayUrl.value = snap.equiConnectRelayUrl.trim()
        _sidebarCollapsed.value = snap.sidebarCollapsed
        _rightPanel.value = runCatching { DesktopRightPanel.valueOf(snap.rightPanel) }.getOrDefault(DesktopRightPanel.LYRICS)

        if (snap.deviceId.isBlank()) save()
    }

    private fun defaultHostDeviceName(): String {
        val envName = System.getenv("COMPUTERNAME")?.trim().orEmpty()
        if (envName.isNotBlank()) return envName
        return runCatching { InetAddress.getLocalHost().hostName }.getOrNull()
            ?.takeIf { it.isNotBlank() && it != "localhost" }
            ?: "Equinox Desktop"
    }

    private fun save() {
        val snap = DesktopSettingsSnapshot(
            themeMode = _themeMode.value.name,
            colorTheme = _colorTheme.value.name,
            font = _font.value.name,
            audioQuality = audioQualityWifi.value.name,
            wasapiExclusive = _wasapiExclusive.value,
            audioDeviceName = _audioDeviceName.value,
            volume = _volume.value,
            eqEnabled = _eqEnabled.value,
            eqBandsDb = _eqBandsDb.value,
            localFolders = _localFolders.value,
            syncedLyrics = syncedLyrics.value,
            lyricsBlur = lyricsBlur.value,
            lyricsOffsetMs = lyricsOffsetMs.value,
            translationLanguage = translationLanguage.value,
            fullBleedArtwork = fullBleedArtwork.value,
            showQueueHistory = showQueueHistory.value,
            showNerdStats = showNerdStats.value,
            reduceAnimation = reduceAnimation.value,
            reduceDynamicBlur = reduceDynamicBlur.value,
            autoCheckUpdates = _autoCheckUpdates.value,
            skippedUpdateVersion = _skippedUpdateVersion.value,
            pinnedPlaylists = _pinnedPlaylists.value,
            librarySort = _librarySort.value.name,
            discordRpcEnabled = _discordRpcEnabled.value,
            discordToken = _discordToken.value,
            deviceId = _deviceId.value,
            deviceName = _deviceName.value,
            equiConnectEnabled = _equiConnectEnabled.value,
            equiConnectRelayUrl = _equiConnectRelayUrl.value,
            sidebarCollapsed = _sidebarCollapsed.value,
            rightPanel = _rightPanel.value.name,
        )
        runCatching { DesktopPaths.settingsFile.writeText(json.encodeToString(snap)) }
    }

    fun setThemeMode(mode: DesktopThemeMode) { _themeMode.value = mode; save() }
    fun setColorTheme(theme: DesktopColorTheme) { _colorTheme.value = theme; save() }
    fun setFont(font: DesktopFont) { _font.value = font; save() }
    fun setAudioQuality(q: AudioQuality) { audioQualityWifi.value = q; audioQualityCellular.value = q; save() }
    fun setWasapiExclusive(enabled: Boolean) { _wasapiExclusive.value = enabled; preferUsbDac.value = enabled; save() }
    fun setAudioDeviceName(name: String) { _audioDeviceName.value = name.ifBlank { "auto" }; save() }
    fun setVolume(v: Float) { _volume.value = v.coerceIn(0f, 1f); save() }
    fun setEqEnabled(enabled: Boolean) { _eqEnabled.value = enabled; save() }
    fun setEqBands(bands: List<Float>) { _eqBandsDb.value = bands.take(7); save() }
    fun setEqPreset(preset: EqualizerPreset) {
        if (preset != EqualizerPreset.CUSTOM) {
            _eqBandsDb.value = preset.bands
            save()
        }
    }
    fun addLocalFolder(path: String) {
        val cleaned = path.trim()
        if (cleaned.isNotEmpty() && cleaned !in _localFolders.value) {
            _localFolders.value = _localFolders.value + cleaned
            save()
        }
    }
    fun removeLocalFolder(path: String) {
        _localFolders.value = _localFolders.value.filterNot { it == path }
        save()
    }
    fun setSyncedLyrics(enabled: Boolean) { syncedLyrics.value = enabled; save() }
    fun setLyricsBlur(enabled: Boolean) { lyricsBlur.value = enabled; save() }
    fun setTranslationLanguage(tag: String) { translationLanguage.value = tag; save() }
    fun setShowNerdStats(enabled: Boolean) { showNerdStats.value = enabled; save() }
    fun setReduceAnimation(enabled: Boolean) { reduceAnimation.value = enabled; save() }
    fun setReduceDynamicBlur(enabled: Boolean) { reduceDynamicBlur.value = enabled; save() }
    fun setAutoCheckUpdates(enabled: Boolean) { _autoCheckUpdates.value = enabled; save() }
    fun setSkippedUpdateVersion(ver: String) { _skippedUpdateVersion.value = ver; save() }
    fun setDeviceName(name: String) { _deviceName.value = name.trim().ifBlank { defaultHostDeviceName() }; save() }
    fun setEquiConnectEnabled(enabled: Boolean) { _equiConnectEnabled.value = enabled; save() }
    fun setEquiConnectRelayUrl(url: String) {
        _equiConnectRelayUrl.value = url.trim().trimEnd('/')
        save()
    }
    fun setSidebarCollapsed(collapsed: Boolean) { _sidebarCollapsed.value = collapsed; save() }
    fun setRightPanel(panel: DesktopRightPanel) { _rightPanel.value = panel; save() }
    fun toggleRightPanel(panel: DesktopRightPanel) {
        _rightPanel.value = if (_rightPanel.value == panel) DesktopRightPanel.NONE else panel
        save()
    }

    override fun setLastPlayerScreen(value: LastPlayerScreen) {
        lastPlayerScreen.value = value
    }

    override fun setLyricsOffsetMs(value: Int) {
        lyricsOffsetMs.value = value
        save()
    }
}
