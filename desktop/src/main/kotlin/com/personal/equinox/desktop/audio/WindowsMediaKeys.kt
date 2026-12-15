package com.personal.equinox.desktop.audio

import com.sun.jna.Native
import com.sun.jna.platform.win32.User32
import com.sun.jna.platform.win32.WinUser
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Registers Windows global media hotkeys (`Play/Pause`, `Next`, `Previous`, `Stop`)
 * via Win32 `RegisterHotKey` on a lightweight background message-loop thread so keyboard
 * media keys keep controlling Equinox Desktop even when minimized or behind games.
 */
class WindowsMediaKeys(
    private val onPlayPause: () -> Unit,
    private val onNext: () -> Unit,
    private val onPrevious: () -> Unit,
    private val onStop: () -> Unit,
) : AutoCloseable {

    private val running = AtomicBoolean(false)
    @Volatile
    private var threadId: Int = 0
    private var worker: Thread? = null

    fun start() {
        val os = System.getProperty("os.name").orEmpty()
        if (!os.contains("Windows", ignoreCase = true)) return
        if (!running.compareAndSet(false, true)) return

        worker = Thread({
            runCatching { runLoop() }
        }, "Equinox-GlobalMediaKeys").apply {
            isDaemon = true
            start()
        }
    }

    private fun runLoop() {
        val u32 = User32.INSTANCE
        val k32 = com.sun.jna.platform.win32.Kernel32.INSTANCE
        threadId = k32.GetCurrentThreadId()

        // Register standard hardware media keys (MOD_NOREPEAT = 0x4000)
        val registered = mutableListOf<Int>()
        fun tryReg(id: Int, vk: Int) {
            if (u32.RegisterHotKey(null, id, MOD_NOREPEAT, vk)) {
                registered += id
            }
        }
        tryReg(ID_PLAY_PAUSE, VK_MEDIA_PLAY_PAUSE)
        tryReg(ID_NEXT, VK_MEDIA_NEXT_TRACK)
        tryReg(ID_PREV, VK_MEDIA_PREV_TRACK)
        tryReg(ID_STOP, VK_MEDIA_STOP)

        if (registered.isEmpty()) {
            running.set(false)
            return
        }

        val msg = WinUser.MSG()
        try {
            while (running.get()) {
                val res = u32.GetMessage(msg, null, 0, 0)
                if (res <= 0) break
                if (msg.message == WinUser.WM_HOTKEY) {
                    when (msg.wParam.toInt()) {
                        ID_PLAY_PAUSE -> runCatching { onPlayPause() }
                        ID_NEXT -> runCatching { onNext() }
                        ID_PREV -> runCatching { onPrevious() }
                        ID_STOP -> runCatching { onStop() }
                    }
                }
            }
        } finally {
            registered.forEach { id -> runCatching { u32.UnregisterHotKey(null, id) } }
            running.set(false)
        }
    }

    override fun close() {
        if (!running.getAndSet(false)) return
        val tid = threadId
        if (tid != 0) {
            runCatching {
                User32.INSTANCE.PostThreadMessage(tid, WinUser.WM_QUIT, null, null)
            }
        }
        runCatching { worker?.join(500) }
    }

    private companion object {
        const val MOD_NOREPEAT = 0x4000
        const val VK_MEDIA_NEXT_TRACK = 0xB0
        const val VK_MEDIA_PREV_TRACK = 0xB1
        const val VK_MEDIA_STOP = 0xB2
        const val VK_MEDIA_PLAY_PAUSE = 0xB3

        const val ID_PLAY_PAUSE = 101
        const val ID_NEXT = 102
        const val ID_PREV = 103
        const val ID_STOP = 104
    }
}
