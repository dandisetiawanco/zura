<p align="center"><img src="web/app/src/assets/logo-mark.svg" width="92" alt="ZURA"></p>

# ZURA

**Music, beautifully reimagined.**

A music player by Ngoprek Digital. Browse recommendations, revisit your library and follow synchronized lyrics. ZURA Optical Blue brings album color into floating controls while keeping artwork, text and touch targets sharp.

![ZURA Home on an Intel Mac in dark mode](docs/screens/zura-mac-dark.png)

[Light appearance](docs/screens/zura-mac-light.png) · [Compact AMOLED layout](docs/screens/zura-mac-amoled.png) · [Releases and checksums](https://github.com/dandisetiawanco/zura/releases)

## Install

Only files attached to a release are distributed builds. Check the filename and SHA-256 against that release’s `SHA256SUMS.txt`.

| Platform | Architecture | Installation |
| --- | --- | --- |
| Android 8+ | ARM64 | Open `ZURA-Android-arm64.apk` on the device and follow Android’s installation prompts. |
| macOS | Intel or Apple Silicon | Choose the matching DMG and drag ZURA into Applications. Local development builds may lack Apple notarization. |
| Windows | x64 or ARM64 | Run the matching Setup executable when available. |
| iPhone and iPad | iOS 16+ | Native SwiftUI target. Distribution requires an Apple-signed build. |

Android supports local audio, provider sign-in, downloads, playlists, queue controls and background playback. Desktop has a persistent player, keyboard shortcuts and expandable lyrics. Provider and offline features vary by platform. Word highlighting requires timed source data.

## Build

**Android** uses JDK 21 and the checked-in Gradle wrapper. Follow the [toolchain guide](BUILD_RECOVERY.md) for Android SDK, NDK and CMake versions. On a fresh checkout, build the pinned TDLib libraries before packaging.

```sh
third_party/tdlib/build-android.sh --jobs 2 arm64-v8a
ZURA_ABIS=arm64-v8a bash scripts/build-zura.sh
```

The helper creates local signing credentials under the Gradle user home if absent. Back up the original release key separately. Updating an existing ZURA installation requires its matching signature.

**Desktop** uses the [Electron workspace](web/desktop/README.md). Use Node 24 and the pnpm version pinned by the workspace on the target OS.

```sh
cd web
pnpm install --frozen-lockfile
pnpm --filter @opentune/desktop start
pnpm --filter @opentune/desktop dist
```

**iOS and iPadOS** use Xcode and XcodeGen. Run `cd ios && xcodegen generate`, then open `OpenTune.xcodeproj` and choose the OpenTune scheme. Select a simulator or configure your Apple development team for physical devices. Run the core tests with `swift test --package-path OpenTuneCore` from the iOS directory.

## Security and attribution

Use the [private reporting channel](https://github.com/dandisetiawanco/zura/security) for security issues where enabled. Keep signing keys, account cookies and profile databases out of bug reports. [Security notes](SECURITY_REPORT.md) · [Design system](DESIGN_SYSTEM.md)

ZURA modifies [NepTune / OpenTune](https://github.com/justshivv/Opentune) under the [GNU GPL v3](LICENSE). Original copyright notices and [third-party credits](THIRD_PARTY_NOTICES.md) remain in the source. Ngoprek Digital’s changes include the ZURA identity, optical rendering, platform packaging and interface refinements. External providers retain their own terms.
