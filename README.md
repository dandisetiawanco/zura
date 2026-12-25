<p align="center"><img src="web/app/src/assets/logo-mark.svg" width="88" alt="ZURA"></p>

# ZURA 4.0.0 — ZURA Flow

**Multiplatform music and podcast player by Ngoprek Digital.**

ZURA 4.0.0 introduces **ZURA Flow**: an adaptive album-driven optical glass interface across Android, macOS, Windows, and native iOS. Every screen prioritizes album artwork, editorial discovery, Liquid Lyrics, Podcasts, and tactile queue management while removing Radio clutter from visible navigation.

![ZURA 4.0.0 on macOS Dark Mode](docs/screens/zura-v4-macos-home-dark.png)

[macOS Light](docs/screens/zura-v4-macos-home-light.png) · [macOS Podcasts](docs/screens/zura-v4-macos-podcasts.png) · [macOS Optical Queue](docs/screens/zura-v4-macos-queue-dark.png) · [macOS Liquid Lyrics](docs/screens/zura-v4-macos-lyrics.png) · [Android V4 Home](docs/screens/zura-v4-android-home-dark.png) · [Android V4 Now Playing](docs/screens/zura-v4-android-now-playing.png) · [Releases & SHA-256 Checksums](https://github.com/dandisetiawanco/zura/releases)

---

## Supported Platforms

Only files attached to an official GitHub Release are distributed builds. Always verify downloaded files against the release's `SHA256SUMS.txt`.

| Platform | Target / Architecture | Release Artifact | Status |
| --- | --- | --- | --- |
| **Android 8+** | `arm64-v8a`, `armeabi-v7a`, `x86_64`, `universal` | `ZURA-4.0.0-*-release.apk` | Verified (versionCode 52, signed release APKs) |
| **macOS Intel** | macOS 13+ (`x86_64`) | `ZURA-4.0.0-macos-intel.dmg` | Built, installed, and functionally verified on macOS Sequoia Intel (ad-hoc signed; see limitations) |
| **macOS Apple Silicon** | macOS 13+ (`arm64`) | `ZURA-4.0.0-macos-arm64.dmg` | Packaged native `arm64` DMG (ad-hoc signed; Apple Silicon runtime verified only on ARM64 hardware/runners) |
| **Windows 10 / 11** | `x64`, `arm64` | `ZURA-4.0.0-windows-x64.exe`, `ZURA-4.0.0-windows-arm64.exe` | Built via Windows GitHub Actions runner (`electron-desktop.yml`) |
| **iOS / iPadOS 16+** | Native SwiftUI (`com.ngoprek.zura`) | Source + XcodeGen project | Simulator target built and validated on iOS 26.3 SDK (`OpenTuneCore` 84/84 tests passing); TestFlight / signed IPA pending Apple Developer signing credentials |

---

## Highlights in ZURA 4.0.0 (ZURA Flow)

- **Editorial ZURA Flow Home:** Swipeable/interactive Your Rotation artwork stage, 3-item optical personal access rail (`Liked`, `Library`/`Downloads`, `Recents`), and live discovery shelves.
- **Focused Navigation:** Home, Podcasts, Library, and Search across Android, Desktop, and iOS; Radio removed from visible navigation while preserving autoplay and related recommendations.
- **Adaptive Album-Driven Optical Rendering:** Dynamic cover-driven ambient backdrops shared across Now Playing, Optical Queue, and Liquid Lyrics, using native platform materials (Android Liquid Glass / Backdrop, macOS `under-window` vibrancy, Windows Mica, iOS 26 `.glassEffect`) with efficient compatibility renderers on older OS versions and Intel hardware.
- **Bundled `Outfit` Typography:** SIL Open Font License geometric sans-serif bundled locally across Android and Desktop.
- **Desktop Ergonomics:** Native macOS window controls, application menu (`Cmd+,`, `Cmd+1/2/3`, `Cmd+F`, `Cmd+\`), keyboard shortcuts, media session controls, tray background playback, automatic system appearance, and persistent data storage.
- **Podcasts:** Dedicated Podcasts discovery and live search with direct playback and background audio.
- **Account & Service Integrations:** Phone QR pairing for YouTube Music sign-in on desktop, Spotify playlist import, Last.fm scrobbling, Discord Rich Presence, Listen Together rooms, and lossless audio add-ons.

---

## Installation Guides

### Android
1. Download the APK matching your device architecture from [GitHub Releases](https://github.com/dandisetiawanco/zura/releases) (`ZURA-4.0.0-arm64-v8a-release.apk` for most modern phones, or `ZURA-4.0.0-universal-release.apk`).
2. Verify its SHA-256 hash against `SHA256SUMS.txt`.
3. Open the APK on your Android device and approve installation.

### macOS (Intel & Apple Silicon)
1. Download `ZURA-4.0.0-macos-intel.dmg` (Intel Macs) or `ZURA-4.0.0-macos-arm64.dmg` (Apple Silicon M-series Macs).
2. Open the DMG and drag **ZURA.app** into **Applications**.
3. **Important distribution note:** Community builds packaged without an Apple Developer ID certificate are ad-hoc signed and not notarized by Apple. On first launch, macOS Gatekeeper may require right-clicking `ZURA.app` -> **Open** (or approving via **System Settings -> Privacy & Security**). Never disable Gatekeeper or SIP.

### Windows 10 / 11
1. Download `ZURA-4.0.0-windows-x64.exe` (or `ZURA-4.0.0-windows-arm64.exe` on Windows ARM64) when attached to the release.
2. Verify its SHA-256 hash against `SHA256SUMS.txt` and run the NSIS installer.

### iOS / iPadOS (Build from Source)
Signed IPA / TestFlight builds are not yet distributed because Apple Developer Program signing credentials and provisioning profiles are not configured in this release. Developers can build and run directly with Xcode:
```sh
cd ios
xcodegen generate
open OpenTune.xcodeproj
```
Select your Apple Development Team in Signing & Capabilities to run on a physical iPhone/iPad, or select any iOS Simulator to run unsigned.

---

## Build Instructions

### Android
Requires JDK 21, Android SDK 37, Build-Tools 37.0.0, NDK 27.2.12479018, and CMake 3.22.1. See [BUILD_RECOVERY.md](BUILD_RECOVERY.md).
```sh
third_party/tdlib/build-android.sh --jobs 2 arm64-v8a
ZURA_ABIS=arm64-v8a bash scripts/build-zura.sh
```

### Desktop (macOS, Windows, Linux)
Requires Node 22+ and `pnpm` (pinned in `web/package.json`).
```sh
cd web
pnpm install --frozen-lockfile
pnpm --filter @opentune/app typecheck
pnpm --filter @opentune/desktop typecheck
pnpm --filter @opentune/desktop test
pnpm --filter @opentune/desktop build
pnpm --filter @opentune/desktop dist
```

### iOS (SwiftUI + `OpenTuneCore`)
Requires macOS with Xcode 16+ (Xcode 26 recommended for native iOS 26 Liquid Glass SDK) and `xcodegen`.
```sh
cd ios/OpenTuneCore && swift test
cd .. && xcodegen generate
xcodebuild build -project OpenTune.xcodeproj -scheme OpenTune \
  -destination 'platform=iOS Simulator,name=iPhone 17 Pro' CODE_SIGNING_ALLOWED=NO
```

---

## Known Limitations

See [KNOWN_ISSUES.md](KNOWN_ISSUES.md) for transparent hardware, signing, and platform notes:
- **macOS Code Signing / Notarization:** Ad-hoc signed locally; requires an Apple Developer ID Application certificate and `notarytool` credentials for Gatekeeper-notarized distribution.
- **Apple Silicon Runtime Verification:** `ZURA-4.0.0-macos-arm64.dmg` is verified structurally (`arm64` Mach-O + valid ad-hoc signature) and via ARM64 CI packaging; live interactive audio verification was performed on Intel macOS Sequoia.
- **iOS Distribution:** Native SwiftUI source and simulator build are verified; signed `.ipa` archive and TestFlight upload require an Apple Developer Program team, distribution certificate, provisioning profile, and App Store Connect API credentials.

---

## Legal Notices & Open-Source Attribution

ZURA by **Ngoprek Digital** (`com.ngoprek.zura`) is free and open-source software licensed under the **GNU General Public License v3.0 (GPL-3.0)** — see [LICENSE](LICENSE).

ZURA is built upon and modifies [NepTune / OpenTune](https://github.com/justshivv/Opentune) under GPL-3.0. All upstream copyright notices, corresponding source code, and third-party license attributions are preserved in [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) and [LICENSE](LICENSE). Bundled `Outfit` font files are redistributed under the SIL Open Font License 1.1 (`third_party/outfit/OFL.txt`).

For security reports, see [SECURITY_REPORT.md](SECURITY_REPORT.md) and never attach signing keystores, passwords, cookies, or private keys to public issues.
