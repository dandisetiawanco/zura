<p align="center">
  <img src="web/app/src/assets/logo-mark.svg" width="96" alt="ZURA Logo">
</p>

<h1 align="center">ZURA</h1>

<p align="center"><strong>Your music, in a new light.</strong></p>

<p align="center">
  Developed and maintained by <strong>Ngoprek Digital</strong> · Multiplatform Music &amp; Podcasts Player · GNU GPL-3.0
</p>

<p align="center">
  <a href="https://github.com/dandisetiawanco/zura/releases/latest"><strong>Download ZURA 4.0.1</strong></a> ·
  <a href="https://github.com/dandisetiawanco/zura/releases/download/v4.0.1/SHA256SUMS.txt">SHA-256 Checksums</a> ·
  <a href="CHANGELOG.md">Changelog</a> ·
  <a href="DESIGN_SYSTEM.md">Design System</a> ·
  <a href="KNOWN_ISSUES.md">Known Limitations</a>
</p>

---

**ZURA** is an open-source multiplatform music and podcast player built around **ZURA Flow** (V4): adaptive album-driven optical glass, editorial discovery, synced Liquid Lyrics, optical queue management, and native desktop and mobile ergonomics across Android, macOS, Windows, and iOS.

## Screenshots

<p align="center">
  <img src="docs/screens/zura-v4-macos-home-dark.png" width="100%" alt="ZURA 4.0.0 on macOS Dark Mode">
</p>

| macOS Light Mode | macOS Podcasts | macOS Optical Queue | macOS Liquid Lyrics |
| --- | --- | --- | --- |
| ![macOS Light](docs/screens/zura-v4-macos-home-light.png) | ![macOS Podcasts](docs/screens/zura-v4-macos-podcasts.png) | ![macOS Queue](docs/screens/zura-v4-macos-queue-dark.png) | ![macOS Lyrics](docs/screens/zura-v4-macos-lyrics.png) |

| Android V4 Home | Android V4 Now Playing | Android V4 Liquid Lyrics |
| --- | --- | --- |
| ![Android Home](docs/screens/zura-v4-android-home-dark.png) | ![Android Now Playing](docs/screens/zura-v4-android-now-playing.png) | ![Android Lyrics](docs/screens/zura-v4-android-lyrics.png) |

---

## Platform Availability & Direct Downloads (`v4.0.1`)

Always verify downloaded installers against [`SHA256SUMS.txt`](https://github.com/dandisetiawanco/zura/releases/download/v4.0.1/SHA256SUMS.txt) on the [v4.0.1 Release page](https://github.com/dandisetiawanco/zura/releases/tag/v4.0.1). Previous [`v4.0.0` release assets](https://github.com/dandisetiawanco/zura/releases/tag/v4.0.0) remain preserved on GitHub Releases.

| Platform | Architecture | Status | Direct Download |
| --- | --- | --- | --- |
| **Android** | ARM64 (`arm64-v8a`) — Recommended | **Available** | [ZURA-4.0.1-arm64-v8a-release.apk](https://github.com/dandisetiawanco/zura/releases/download/v4.0.1/ZURA-4.0.1-arm64-v8a-release.apk) |
| **Android** | Universal (All ABIs) | **Available** | [ZURA-4.0.1-universal-release.apk](https://github.com/dandisetiawanco/zura/releases/download/v4.0.1/ZURA-4.0.1-universal-release.apk) |
| **Android** | ARMv7 (`armeabi-v7a`) | **Available** | [ZURA-4.0.1-armeabi-v7a-release.apk](https://github.com/dandisetiawanco/zura/releases/download/v4.0.1/ZURA-4.0.1-armeabi-v7a-release.apk) |
| **Android** | `x86_64` | **Available** | [ZURA-4.0.1-x86_64-release.apk](https://github.com/dandisetiawanco/zura/releases/download/v4.0.1/ZURA-4.0.1-x86_64-release.apk) |
| **macOS** | Intel (`x86_64`) | **Available** *(ad-hoc signed)* | [ZURA-4.0.1-macos-intel.dmg](https://github.com/dandisetiawanco/zura/releases/download/v4.0.1/ZURA-4.0.1-macos-intel.dmg) |
| **macOS** | Apple Silicon (`arm64`) | **Available** *(ad-hoc signed, Apple Silicon runner build)* | [ZURA-4.0.1-macos-arm64.dmg](https://github.com/dandisetiawanco/zura/releases/download/v4.0.1/ZURA-4.0.1-macos-arm64.dmg) |
| **Windows** | `x64` (Windows 10 / 11) | **Available** *(unsigned NSIS installer)* | [ZURA-4.0.1-windows-x64.exe](https://github.com/dandisetiawanco/zura/releases/download/v4.0.1/ZURA-4.0.1-windows-x64.exe) |
| **Windows** | `arm64` (Windows 10 / 11 ARM) | **Available** *(unsigned NSIS installer)* | [ZURA-4.0.1-windows-arm64.exe](https://github.com/dandisetiawanco/zura/releases/download/v4.0.1/ZURA-4.0.1-windows-arm64.exe) |
| **iOS / iPadOS** | Native SwiftUI (`arm64` / Simulator) | **Pending Apple signing** *(source & simulator validated)* | Build from `ios/` in Xcode (TestFlight pending Apple Developer signing) |

---

## Key Features

- **Editorial ZURA Flow Home:** Interactive Your Rotation artwork showcase, 3-item optical glass quick-access rail (`Liked`, `Downloads`/`Library`, `Recents`), and focused navigation (`Home`, `Podcasts`, `Library`, `Search`, with Radio removed from visible navigation).
- **Adaptive Optical Glass:** Album-driven adaptive backdrops across Now Playing, Optical Queue, and Liquid Lyrics, using native materials on supported platforms (Android Liquid Glass / Backdrop, macOS `under-window` vibrancy, Windows Mica, iOS 26 `.glassEffect`) with efficient compatibility renderers.
- **Liquid Lyrics & Optical Queue:** Word/line synced lyrics from multiple sources, reorderable Up Next queues, AutoPlay, Crossfade, Sleep Timer, and loudness normalization.
- **Podcasts:** Dedicated Podcasts discovery, topic filtering, live search, and background playback.
- **Integrations:** YouTube Music phone QR pairing on desktop, Spotify playlist import, Last.fm scrobbling, Discord Rich Presence, Listen Together rooms, and lossless audio add-ons.

---

## Installation Guides

### Android
1. Download `ZURA-4.0.1-arm64-v8a-release.apk` (recommended for modern Android phones) or `ZURA-4.0.1-universal-release.apk` from [Releases](https://github.com/dandisetiawanco/zura/releases/latest).
2. Verify the SHA-256 checksum against `SHA256SUMS.txt`.
3. Tap the APK on your device and allow installation from your browser or file manager.

### macOS (Intel & Apple Silicon)
1. Download `ZURA-4.0.1-macos-intel.dmg` (Intel Macs) or `ZURA-4.0.1-macos-arm64.dmg` (Apple Silicon M1/M2/M3/M4 Macs).
2. Open the `.dmg` file and drag **ZURA.app** into **Applications**.
3. **First-launch note:** Community builds without an Apple Developer ID certificate are ad-hoc signed and not Apple-notarized. On first launch, right-click **ZURA.app** in Applications and choose **Open** (or approve under **System Settings -> Privacy & Security**). Do not disable Gatekeeper or SIP.

### Windows 10 / 11
1. Download `ZURA-4.0.1-windows-x64.exe` (standard 64-bit PCs) or `ZURA-4.0.1-windows-arm64.exe` (Windows on ARM) from [Releases](https://github.com/dandisetiawanco/zura/releases/latest).
2. Verify its SHA-256 checksum against `SHA256SUMS.txt` and run the NSIS installer.
3. **First-launch note:** Community Windows builds are currently unsigned; Windows SmartScreen may show an unknown-publisher prompt until you click **More info -> Run anyway**.

### iOS / iPadOS (Source Build)
Signed IPA and TestFlight distribution require Apple Developer Program signing credentials and provisioning profiles. To run locally from source:
```sh
cd ios
xcodegen generate
open Zura.xcodeproj
```
Select your Apple Development Team under **Signing & Capabilities** for a physical device, or select any iOS Simulator with the `Zura` scheme to run unsigned.

---

## System Requirements

| Platform | Minimum Requirements |
| --- | --- |
| **Android** | Android 8.0 (API 26)+; Android 12/13+ recommended for hardware optical refraction |
| **macOS** | macOS 13.0 (Ventura)+, Intel `x86_64` or Apple Silicon `arm64`, 8 GB RAM |
| **Windows** | Windows 10 (1903+) or Windows 11, `x64` or `arm64`, 4 GB+ RAM |
| **iOS / iPadOS** | iOS 16.0+ (iOS 26+ for native Liquid Glass APIs; `.ultraThinMaterial` fallback on iOS 16–25) |

---

## Build Instructions

### Android
Requires JDK 21, Android SDK 37, Build-Tools `37.0.0`, NDK `27.2.12479018`, and CMake `3.22.1`. See [BUILD_RECOVERY.md](BUILD_RECOVERY.md).
```sh
third_party/tdlib/build-android.sh --jobs 2 arm64-v8a
ZURA_ABIS=arm64-v8a bash scripts/build-zura.sh
```

### Desktop (macOS, Windows, Linux)
Requires Node.js 22+ and `pnpm` (version pinned in `web/package.json`).
```sh
cd web
pnpm install --frozen-lockfile
pnpm --filter @zura/app typecheck
pnpm --filter @zura/desktop typecheck
pnpm --filter @zura/desktop test
pnpm --filter @zura/desktop build
pnpm --filter @zura/desktop dist
```

### iOS (SwiftUI + `ZuraCore`)
Requires macOS with Xcode 16+ (Xcode 26 for iOS 26 Liquid Glass SDK) and `xcodegen`.
```sh
cd ios/ZuraCore && swift test
cd .. && xcodegen generate
xcodebuild build -project Zura.xcodeproj -scheme Zura \
  -destination 'platform=iOS Simulator,name=iPhone 17 Pro' CODE_SIGNING_ALLOWED=NO
```

### Technical Identity & Compatibility

All active first-party namespaces, packages, and projects use the ZURA identity:
- **Android / Wear / TV / KMP / Desktop Kotlin:** `com.ngoprek.zura` (`app`, `core`, `shared`, `desktop`, `wear`, `tv`), native audio library `libzura_audio.so`.
- **Web & Electron Desktop (`web/`):** `@zura/app`, `@zura/desktop`, `@zura/shared`, `@zura/extension`.
- **iOS (`ios/`):** `ZuraCore` Swift package, `Zura.xcodeproj`, `Zura` target/scheme (`com.ngoprek.zura`).

To preserve seamless upgrades, existing user data, sessions, and external interoperability, select internal compatibility identifiers are intentionally retained:
- Electron desktop origin (`app://neptune/`), session partition (`persist:neptune`), and `opentune:*` web storage keys (preserving IndexedDB library, settings, and signed-in sessions across upgrades).
- Cross-device deep links and pairing protocols (`opentune://` URI scheme, `OpenTune pairing v1/` AAD, and external add-on hosts).
- Disk-cache `Lyrics` `@SerialName` discriminators, Android WorkManager legacy `com.opentune.*` worker class fallback, and iOS automatic `Application Support/OpenTune` -> `Zura` directory migration.
- Compose Desktop (`desktop/`) installer upgrade identifiers (`com.opentune.desktop`, Linux package `opentune`, and keyring vault schema).

---

## License & Legal Notices

ZURA is developed and maintained by **Ngoprek Digital** (`com.ngoprek.zura`) and licensed under the **GNU General Public License v3.0 (GPL-3.0)**. See [LICENSE](LICENSE).

ZURA is derived from [NepTune / OpenTune](https://github.com/justshivv/Opentune) under GPL-3.0. All original copyright notices, corresponding source code, and third-party attributions (including the SIL OFL 1.1 `Outfit` font in `third_party/outfit/OFL.txt`) are preserved in [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).

For security issues, see [SECURITY_REPORT.md](SECURITY_REPORT.md). Never include signing keystores, passwords, cookies, or private keys in issues or pull requests.
