<p align="center">
  <img src="docs/images/banner.png" alt="Equinox Desktop" width="100%" />
</p>

# Equinox Desktop (Alpha)

Equinox Desktop is a lightweight Windows desktop client for YouTube Music built with **Tauri v2, Rust, Svelte 5, Tailwind CSS, and libmpv**.

> **Rolling Alpha:** This repository tracks the desktop app independently from [Equinox for Android](https://github.com/MeksWo/Equinox). The previous Compose Multiplatform Desktop build is preserved on the [`legacy-compose`](https://github.com/MeksWo/Equinox-Desktop/tree/legacy-compose) branch.

## Download

Get the latest rolling Windows x64 build from the [Alpha release](https://github.com/MeksWo/Equinox-Desktop/releases/tag/alpha):

- **Installer (per-user, no admin required):** [`Equinox-Windows-Alpha-Setup.exe`](https://github.com/MeksWo/Equinox-Desktop/releases/download/alpha/Equinox-Windows-Alpha-Setup.exe)
- **Portable archive:** [`Equinox-Windows-Alpha.zip`](https://github.com/MeksWo/Equinox-Desktop/releases/download/alpha/Equinox-Windows-Alpha.zip)

*Note: Builds are currently unsigned for Windows Authenticode, so Windows SmartScreen may show an unknown publisher warning on first launch.*

## Highlights

- Native Tauri v2 + WebView2 UI with `libmpv` audio playback (gapless playback, loudness normalization, crossfade, local music library)
- Calm monochrome Equinox default palette with Artwork-First dynamic accent and dark/light mode support
- Direct YouTube Music InnerTube playback and account library sync
- Multiple synced lyric providers (Unison, LyricsPlus, Lrc.Red, LRCLIB, YouTube Music, Netease, QQ, Kugou) with built-in lyric editor
- On-device vocal removal (Karaoke via ONNX Runtime / DirectML, downloaded only when enabled)
- Mini player, fullscreen theater mode, global hotkeys, Last.fm / ListenBrainz scrobbling, and Spotify playlist import

## Privacy & Upstream Independence

Equinox Desktop does **not** upload telemetry or user data to upstream Limusic servers:

- `lyrics.limusic.app` (community lyrics/account API and hints) is disabled
- `sync.limusic.app` default relay server is cleared (Listen Together and device linking connect only if you enter your own self-hosted WebSocket relay URL)
- Upstream Limusic updater endpoints, signing keys, Discord App ID, Discord invite, Ko-fi, and Weblate links are removed
- App identity, data folder (`com.equinox.desktop` / `equinox.sqlite`), icons, and release notes point exclusively to `MeksWo/Equinox-Desktop`

## Building on Windows

See `.github/workflows/windows-alpha.yml` for the automated CI recipe (Rust MSVC, Node 22 + pnpm 10, pinned `libmpv-2.dll`, MSVC `dumpbin`/`lib.exe`, and `@tauri-apps/cli@2.11.5`).

## License & Attribution

Equinox Desktop is distributed under the **GNU General Public License v3.0 or later (`GPL-3.0-or-later`)**; see [`LICENSE`](LICENSE) and [`THIRD-PARTY-NOTICES.md`](THIRD-PARTY-NOTICES.md).

This desktop codebase is adapted from [`SimoHypers/limusic`](https://github.com/SimoHypers/limusic) (`v1.5.0`, GPL-3.0-or-later). All Equinox brand identity, privacy decoupling, default monochrome theming, and Windows release packaging are maintained in this repository.
