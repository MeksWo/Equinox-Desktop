<div align="center">

<a href="https://github.com/MeksWo/Equinox-Desktop/releases/tag/alpha">
  <img src="docs/images/banner.png" alt="Equinox Desktop Banner" width="100%" />
</a>

<br /><br />

<p>
  <a href="https://github.com/MeksWo/Equinox-Desktop/releases/tag/alpha">
    <img src="https://img.shields.io/badge/Channel-Windows%20Alpha-14141A?style=flat-square&labelColor=09090D&logo=windows&logoColor=FAFAFC" alt="Windows Alpha Channel" />
  </a>
  <a href="https://github.com/MeksWo/Equinox">
    <img src="https://img.shields.io/badge/Companion-Equinox%20Android%20%26%20TV-14141A?style=flat-square&labelColor=09090D&logo=android&logoColor=FAFAFC" alt="Equinox Android Companion" />
  </a>
  <img src="https://img.shields.io/badge/Compose%20Desktop-Kotlin%20JVM-14141A?style=flat-square&labelColor=09090D&logo=kotlin&logoColor=FAFAFC" alt="Compose Desktop & Kotlin JVM" />
  <a href="LICENSE">
    <img src="https://img.shields.io/badge/License-GPL--3.0-14141A?style=flat-square&labelColor=09090D" alt="GPL-3.0 License" />
  </a>
</p>

<p>
  <a href="#preview"><b>Preview</b></a> &nbsp;·&nbsp;
  <a href="#features"><b>Features</b></a> &nbsp;·&nbsp;
  <a href="#equi-connect"><b>Equi Connect</b></a> &nbsp;·&nbsp;
  <a href="#download-alpha"><b>Download</b></a> &nbsp;·&nbsp;
  <a href="https://github.com/MeksWo/Equinox"><b>Android & TV Repo</b></a> &nbsp;·&nbsp;
  <a href="#building-from-source"><b>Build</b></a>
</p>

</div>

---

> Looking for the Android phone, tablet, or Android TV app? Visit the companion repository: **[MeksWo/Equinox (Android & TV)](https://github.com/MeksWo/Equinox)**.

## Preview

<div align="center">
  <img src="docs/images/desktop_showcase.png" alt="Equinox Desktop for Windows Alpha Showcase" width="100%" />
</div>

---

## Features

Equinox Desktop is built specifically for widescreen Windows listening while staying in visual harmony with **[Equinox for Android](https://github.com/MeksWo/Equinox)**:

| Area | Highlights |
| :--- | :--- |
| **Desktop-First 3-Column Interface** | Collapsible Smoked Obsidian navigation rail, browser-style Back/Forward history, centered `Ctrl+K` search toolbar, quick-pick editorial home grid, hoverable track tables, and a collapsible right panel for **Live Synced Lyrics**, **Queue**, and **Equi Connect**. |
| **Cinematic Fullscreen Mode (`F11`)** | Full-screen Artwork-First Mesh Backdrop derived directly from the playing cover, large sleeve and transport stage, giant interactive word-synced lyrics, and an auto-hiding HUD. |
| **Audiophile Windows Audio (`libmpv` WASAPI)** | Direct in-process `libmpv` WASAPI engine, **WASAPI Exclusive (bit-perfect)** toggle, live Windows DAC/speaker switching, real-time format readout (`32-bit Float / 24-bit PCM · kHz`), and a 7-band `lavfi` parametric equalizer. |
| **Local Lossless + YouTube Music** | Stream YouTube Music in Guest mode or signed in, scan Windows folders for FLAC/ALAC/MP3/M4A/Opus/WAV/DSD tracks, and sync likes/playlists with your YouTube Music account. |
| **Native Windows Ergonomics** | Native Windows 10/11 DWM dark/light title bar, **Global Media Keys** (`Play/Pause`, `Next`, `Prev`, `Stop` even when minimized or in games), System Tray controls, and 6 Equinox themes in Dark and Light modes. |

---

## Equi Connect

**Equi Connect** links your Windows PC and Android phone into one live listening session on the same Wi-Fi, with no QR code required:

- **Automatic Detection & Live Mirroring:** Start playing on your phone and Equinox Desktop mirrors the active song, artwork, live progress, queue, and synced lyrics automatically (and vice versa on Android).
- **Bidirectional Control:** Play, pause, skip, seek, adjust volume, or click any song or playlist from either your PC or your phone to control whichever device is currently playing audio.
- **1-Click Audio Output Switching:** Open the **Devices** button in the bottom player bar (or click **Switch to this PC** on the active Connect strip) to transfer audio output between Windows and Android at the exact millisecond.
- **NAT & Strict Router Resilience:** Uses UDP broadcast, IPv4 multicast, and a continuous bidirectional heartbeat mailbox so devices stay synced even across strict routers or emulators (with an optional manual IP fallback).

---

## Download (Alpha)

Equinox Desktop is currently distributed as a rolling **Alpha** build (no numbered `v1.0.x` versions yet, completely independent of Android releases):

- **Windows x64 Portable ZIP:** [Download `Equinox-Windows-Alpha.zip`](https://github.com/MeksWo/Equinox-Desktop/releases/download/alpha/Equinox-Windows-Alpha.zip)
- Extract anywhere and run `Equinox\Equinox.exe` (includes bundled JDK 21 runtime and `libmpv-2.dll`, zero prerequisites).

---

## Building from Source

Requires **JDK 21** on Windows x64 (no Android SDK required):

```bash
# Run unit tests across shared, sharedUi, and desktop
./gradlew :shared:jvmTest :sharedUi:jvmTest :desktop:test

# Place libmpv-2.dll in desktop/appResources/windows-x64/libmpv-2.dll, then:
./gradlew :desktop:run
./gradlew :desktop:createDistributable
```

---

## Open-Source Credits & License

Licensed under **[GNU GPL-3.0](LICENSE)**. Built with Compose Multiplatform, **[mpv / libmpv](https://github.com/mpv-player/mpv)** ([shinchiro winbuild](https://github.com/shinchiro/mpv-winbuild-cmake)), **[InnerTubeX](https://github.com/MetrolistGroup/innertubex)**, **[NewPipeExtractor](https://github.com/TeamNewPipe/NewPipeExtractor)**, SIL OFL **Space Grotesk** & **Inter**, and Apache-2.0 Material Icons.
