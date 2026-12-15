package com.personal.equinox.desktop

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Tray
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.disk.DiskCache
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import com.personal.equinox.connect.EquiCommand
import com.personal.equinox.connect.EquiCommandType
import com.personal.equinox.data.Http
import com.personal.equinox.data.LocalPlaylistManager
import com.personal.equinox.data.MonotonicClock
import com.personal.equinox.data.innertube.InnerTubeXResolver
import com.personal.equinox.data.innertube.StreamResolver
import com.personal.equinox.data.lyrics.LyricsTranslation
import com.personal.equinox.desktop.audio.WindowsMediaKeys
import com.personal.equinox.desktop.connect.DesktopEquiConnectManager
import com.personal.equinox.desktop.data.DesktopAuthStore
import com.personal.equinox.desktop.data.DesktopHosts
import com.personal.equinox.desktop.data.DesktopPaths
import com.personal.equinox.desktop.data.DesktopSettings
import com.personal.equinox.desktop.data.DesktopThemeMode
import com.personal.equinox.desktop.playback.DesktopPlayerController
import com.personal.equinox.desktop.ui.EquinoxDesktopApp
import com.personal.equinox.desktop.ui.EquinoxDesktopFullscreenHost
import com.personal.equinox.desktop.ui.WindowsTitleBar
import com.personal.equinox.ui.player.PlayerBack
import okio.Path.Companion.toOkioPath
import org.jetbrains.skia.Image
import java.awt.Dimension
import java.io.File
import java.util.Properties

fun main() {
    bootstrapDesktopPlatform()

    val controller = DesktopPlayerController(onShowMessage = DesktopHosts::showToast)
    DesktopHosts.install(controller)
    val equiConnect = DesktopEquiConnectManager(controller)
    fun smartPlayPause() {
        if (equiConnect.isRemoteControlling) equiConnect.sendToActiveRemote(EquiCommand(EquiCommandType.PLAY_PAUSE))
        else controller.togglePlayPause()
    }
    fun smartNext() {
        if (equiConnect.isRemoteControlling) equiConnect.sendToActiveRemote(EquiCommand(EquiCommandType.NEXT))
        else controller.next()
    }
    fun smartPrev() {
        if (equiConnect.isRemoteControlling) equiConnect.sendToActiveRemote(EquiCommand(EquiCommandType.PREVIOUS))
        else controller.previous()
    }
    fun smartVolumeDelta(delta: Float) {
        if (equiConnect.isRemoteControlling) {
            val cur = equiConnect.activeRemoteState.value?.volume ?: 0.85f
            equiConnect.sendToActiveRemote(EquiCommand(EquiCommandType.SET_VOLUME, volume = (cur + delta).coerceIn(0f, 1f)))
        } else {
            controller.setVolume(DesktopSettings.volume.value + delta)
        }
    }
    val mediaKeys = WindowsMediaKeys(
        onPlayPause = ::smartPlayPause,
        onNext = ::smartNext,
        onPrevious = ::smartPrev,
        onStop = {
            if (equiConnect.isRemoteControlling) equiConnect.sendToActiveRemote(EquiCommand(EquiCommandType.PAUSE))
            else controller.setPlaying(false)
        },
    ).apply { start() }

    val appIconPainter = loadAppIconPainter()

    fun shutdownAll() {
        mediaKeys.close()
        equiConnect.close()
        controller.close()
    }

    application {
        var windowVisible by remember { mutableStateOf(true) }
        var fullscreenMode by remember { mutableStateOf(false) }
        var mainHiddenForFullscreen by remember { mutableStateOf(false) }
        var fullscreenBounds by remember {
            val ge = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment()
            mutableStateOf(ge.defaultScreenDevice.defaultConfiguration.bounds)
        }
        var mainWindowRef by remember { mutableStateOf<java.awt.Window?>(null) }
        var searchActive by remember { mutableStateOf(false) }
        val searchFocus = remember { FocusRequester() }
        val windowState = rememberWindowState(size = DpSize(1360.dp, 840.dp))

        fun setFullscreen(enable: Boolean) {
            if (enable == fullscreenMode) return
            if (enable) {
                runCatching {
                    mainWindowRef?.graphicsConfiguration?.device?.defaultConfiguration?.bounds?.let {
                        fullscreenBounds = it
                    }
                }
                fullscreenMode = true
            } else {
                // Unhide main window BEFORE closing fullscreen so Windows never hands focus to another app behind Equinox
                mainHiddenForFullscreen = false
                fullscreenMode = false
            }
        }

        if (appIconPainter != null) {
            Tray(
                icon = appIconPainter,
                tooltip = "Equinox Desktop (${DesktopBuildInfo.DISPLAY_VERSION})",
                onAction = { windowVisible = true },
                menu = {
                    Item(if (windowVisible) "Hide Equinox" else "Show Equinox") {
                        windowVisible = !windowVisible
                    }
                    Separator()
                    Item("Play / Pause") { smartPlayPause() }
                    Item("Next Track") { smartNext() }
                    Item("Previous Track") { smartPrev() }
                    Separator()
                    Item("Quit") {
                        shutdownAll()
                        exitApplication()
                    }
                },
            )
        }

        if (windowVisible) {
            val windowTitle = "Equinox (${DesktopBuildInfo.DISPLAY_VERSION})"
            Window(
                onCloseRequest = {
                    shutdownAll()
                    exitApplication()
                },
                visible = !mainHiddenForFullscreen,
                state = windowState,
                title = windowTitle,
                icon = appIconPainter,
                onPreviewKeyEvent = { ev ->
                    if (ev.type != KeyEventType.KeyDown) return@Window false
                    when {
                        ev.key == Key.F11 -> {
                            val hasTrack = controller.currentSong.value != null || equiConnect.activeRemoteState.value?.currentTrack != null
                            if (hasTrack || fullscreenMode) {
                                setFullscreen(!fullscreenMode)
                            } else {
                                windowState.placement = if (windowState.placement == WindowPlacement.Fullscreen) {
                                    WindowPlacement.Floating
                                } else {
                                    WindowPlacement.Fullscreen
                                }
                            }
                            true
                        }
                        ev.key == Key.Escape -> {
                            when {
                                PlayerBack.dispatch() -> true
                                fullscreenMode -> {
                                    setFullscreen(false)
                                    true
                                }
                                else -> false
                            }
                        }
                        ev.isCtrlPressed && ev.key == Key.K -> {
                            if (fullscreenMode) setFullscreen(false)
                            runCatching { searchFocus.requestFocus() }
                            true
                        }
                        ev.isCtrlPressed && ev.key == Key.DirectionRight -> {
                            smartNext()
                            true
                        }
                        ev.isCtrlPressed && ev.key == Key.DirectionLeft -> {
                            smartPrev()
                            true
                        }
                        ev.isCtrlPressed && ev.key == Key.DirectionUp -> {
                            smartVolumeDelta(0.05f)
                            true
                        }
                        ev.isCtrlPressed && ev.key == Key.DirectionDown -> {
                            smartVolumeDelta(-0.05f)
                            true
                        }
                        ev.key == Key.Spacebar && !searchActive -> {
                            smartPlayPause()
                            true
                        }
                        else -> false
                    }
                },
            ) {
                window.minimumSize = Dimension(980, 650)
                mainWindowRef = window
                val themeMode by DesktopSettings.themeMode.collectAsState()
                val isDarkTitle = when (themeMode) {
                    DesktopThemeMode.DARK -> true
                    DesktopThemeMode.LIGHT -> false
                    DesktopThemeMode.SYSTEM -> isSystemInDarkTheme()
                }
                LaunchedEffect(isDarkTitle, fullscreenMode, mainHiddenForFullscreen) {
                    if (!fullscreenMode && !mainHiddenForFullscreen) {
                        WindowsTitleBar.applyTheme(
                            window = window,
                            dark = isDarkTitle,
                            captionColorRgb = if (isDarkTitle) 0x09090D else 0xF6F6F9,
                        )
                        window.toFront()
                        window.requestFocus()
                    }
                }
                EquinoxDesktopApp(
                    controller = controller,
                    equiConnect = equiConnect,
                    searchFocusRequester = searchFocus,
                    isFullscreen = fullscreenMode,
                    onEnterFullscreen = { setFullscreen(true) },
                    onSearchActiveChanged = { searchActive = it },
                )
            }

            if (fullscreenMode) {
                // +1px off-bottom height prevents Windows DWM/MPO exclusive-fullscreen swapchain flicker while covering 100% of taskbar
                val fsWindowState = rememberWindowState(
                    placement = WindowPlacement.Floating,
                    position = WindowPosition.Absolute(fullscreenBounds.x.dp, fullscreenBounds.y.dp),
                    size = DpSize(fullscreenBounds.width.dp, (fullscreenBounds.height + 1).dp),
                )
                Window(
                    onCloseRequest = {
                        shutdownAll()
                        exitApplication()
                    },
                    state = fsWindowState,
                    undecorated = true,
                    resizable = true,
                    alwaysOnTop = false,
                    title = windowTitle,
                    icon = appIconPainter,
                    onPreviewKeyEvent = { ev ->
                        if (ev.type != KeyEventType.KeyDown) return@Window false
                        when {
                            ev.key == Key.Escape || ev.key == Key.F11 -> {
                                setFullscreen(false)
                                true
                            }
                            ev.key == Key.Spacebar -> {
                                smartPlayPause()
                                true
                            }
                            ev.isCtrlPressed && ev.key == Key.DirectionRight -> {
                                smartNext()
                                true
                            }
                            ev.isCtrlPressed && ev.key == Key.DirectionLeft -> {
                                smartPrev()
                                true
                            }
                            ev.isCtrlPressed && ev.key == Key.DirectionUp -> {
                                smartVolumeDelta(0.05f)
                                true
                            }
                            ev.isCtrlPressed && ev.key == Key.DirectionDown -> {
                                smartVolumeDelta(-0.05f)
                                true
                            }
                            else -> false
                        }
                    },
                ) {
                    LaunchedEffect(fullscreenBounds) {
                        window.setBounds(
                            fullscreenBounds.x,
                            fullscreenBounds.y,
                            fullscreenBounds.width,
                            fullscreenBounds.height + 1,
                        )
                        window.toFront()
                        window.requestFocus()
                        // Wait briefly so Windows transfers foreground focus cleanly from main window before hiding it
                        kotlinx.coroutines.delay(140L)
                        mainHiddenForFullscreen = true
                        window.toFront()
                        window.requestFocus()
                    }
                    EquinoxDesktopFullscreenHost(
                        controller = controller,
                        equiConnect = equiConnect,
                        onExitFullscreen = { setFullscreen(false) },
                    )
                }
            }
        }
    }
}

private fun bootstrapDesktopPlatform() {
    MonotonicClock.nowMs = { System.nanoTime() / 1_000_000L }
    DesktopSettings.init()
    DesktopAuthStore.init()
    LocalPlaylistManager.init(DesktopPaths.dataDir)
    LyricsTranslation.cacheDir = DesktopPaths.lyricsCacheDir
    StreamResolver.maxKbps = { DesktopSettings.audioQualityWifi.value.maxKbps }

    val propsStore = PropertiesConfigStore(DesktopPaths.innerTubePropsFile)
    InnerTubeXResolver.init(
        filesDir = DesktopPaths.cacheDir,
        store = propsStore,
        poTokenProvider = null,
    )

    SingletonImageLoader.setSafe { context ->
        ImageLoader.Builder(context)
            .components {
                add(OkHttpNetworkFetcherFactory(callFactory = { Http.client }))
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(DesktopPaths.coilCacheDir.toOkioPath())
                    .maxSizeBytes(128L * 1024L * 1024L)
                    .build()
            }
            .build()
    }
}

private fun loadAppIconPainter(): BitmapPainter? = runCatching {
    val bytes = Thread.currentThread().contextClassLoader
        ?.getResourceAsStream("icons/equinox.png")
        ?.use { it.readBytes() }
        ?: return null
    BitmapPainter(Image.makeFromEncoded(bytes).toComposeImageBitmap())
}.getOrNull()

private class PropertiesConfigStore(private val file: File) : InnerTubeXResolver.ConfigStore {
    private val lock = Any()
    private val props = Properties().apply {
        if (file.isFile) {
            runCatching { file.inputStream().use(::load) }
        }
    }

    override fun getString(key: String): String? = synchronized(lock) { props.getProperty(key) }
    override fun getLong(key: String): Long? = synchronized(lock) { props.getProperty(key)?.toLongOrNull() }

    override fun putString(key: String, value: String) = synchronized(lock) {
        props.setProperty(key, value)
        flush()
    }

    override fun putLong(key: String, value: Long) = synchronized(lock) {
        props.setProperty(key, value.toString())
        flush()
    }

    private fun flush() {
        runCatching {
            file.parentFile?.mkdirs()
            file.outputStream().use { props.store(it, "Equinox Desktop InnerTubeX cache") }
        }
    }
}
