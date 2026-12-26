# ZURA Changelog

All notable engineering, build, design, security, and verification changes for ZURA by Ngoprek Digital.

## [4.0.1] (Android versionCode 53) - Complete Source-Level Technical Rebranding

- **Gradle / Android / KMP / Desktop (`com.ngoprek.zura`):** Migrated Kotlin/Java packages, namespaces, manifests, ProGuard rules, JNI C++ bindings (`libzura_audio.so`), themes (`Theme.Zura`, `Theme.ZuraTv`), application class (`ZuraApp`), and `rootProject.name = "ZURA"` across `app`, `core`, `shared`, `desktop`, `wear`, and `tv`.
- **Upgrade & Data Compatibility:** Added `Lyrics` `@SerialName` disk-cache compatibility, `ZuraApp` WorkManager legacy `com.opentune.*` worker remap, legacy launcher shortcut action acceptance in `Links.kt`, and retained Compose Desktop keyring/upgrade identifiers.
- **Web & Electron (`@zura/*`):** Migrated workspace packages to `zura-web`, `@zura/app`, `@zura/desktop`, `@zura/shared`, and `@zura/extension`, updated preload bridge to `window.zuraDesktop` (with `window.neptuneDesktop` compatibility alias), regenerated `web/pnpm-lock.yaml`, and preserved `app://neptune/`, `persist:neptune`, `opentune:*` storage keys, and cross-device pairing protocols.
- **iOS (`ZuraCore` / `Zura.xcodeproj`):** Renamed `OpenTuneCore` -> `ZuraCore`, `ios/OpenTune` -> `ios/Zura`, `OpenTuneApp` -> `ZuraApp`, `OpenTuneUITests` -> `ZuraUITests`, and `OpenTune.xcodeproj` / `OpenTune` scheme -> `Zura.xcodeproj` / `Zura`, with automatic `Application Support/OpenTune` -> `Zura` data migration.
- **CI, Scripts & Docs:** Updated GitHub Actions workflows, verification scripts (`scripts/check-zura.py`, `scripts/verify-zura.py`, `scripts/i18n/extract.py`), and `README.md` build commands to match the migrated ZURA technical identity while preserving GPL-3.0 and upstream attribution.

## [4.0.0] (Android versionCode 52) - ZURA Flow Multiplatform Release

### Android (ZURA Flow V4 — Accepted & Preserved)
- Opens Home immediately on first launch with a single dismissible Liquid Glass welcome overlay (`ZuraWelcomeOverlay`) instead of a multi-step setup wizard.
- Unified single-logo optical launch transition matching Android's system splash with `ic_zura_splash_mark`.
- Rebuilt Home around ZURA Flow with an interactive swipeable Your Rotation artwork stage, 3-item personal access rail (`Liked`, `Downloads`, `Recents`), and editorial discovery.
- Removed Radio from visible navigation (`Home`, `Podcasts`, `Library`, and floating Search lens) while preserving autoplay and related recommendations.
- Added an automatic album-driven adaptive optical environment shared smoothly across Now Playing, Queue, and Lyrics.
- Rebuilt Lyrics into borderless Liquid Lyrics Flow with minimal top controls and a slim refractive bottom mini player with next-track support.
- Refined transparent optical glass materials across Mini Player, Queue, Settings, and Ngoprek Digital About ZURA & Open Source Legal screen.
- Shipped verified signed release APKs across all 4 ABIs (`arm64-v8a`, `armeabi-v7a`, `x86_64`, `universal`).

### Desktop (macOS Intel, macOS Apple Silicon, Windows 10/11)
- Upgraded desktop application (`web/desktop` + `web/app`) to ZURA 4.0.0 with bundled offline `Outfit` typography (`400`/`500`/`600`/`700`, SIL OFL).
- Added native macOS `under-window` vibrancy, Windows 11 Mica material support (with clean Windows 10 compatibility fallback), adaptive system appearance backgrounds, and a full native macOS Application Menu (`ZURA`, `Edit`, `View`, `Playback`, `Window`) with keyboard accelerators.
- Implemented editorial **ZURA Flow** Home with interactive Your Rotation showcase stage, 3-item personal quick-access rail (`Liked`, `Library`, `Recents`), and single dismissible V4 Liquid Glass Welcome Overlay.
- Added dedicated **Podcasts** hub (`PodcastsPage`) with topic chips, live podcast search, and episode playback.
- Removed Radio from visible navigation across sidebar, mobile dock, and home quick-access.
- Restored authentic album-driven adaptive optical backgrounds in Now Playing (`MeshBackdrop` active animation + unified refractive `.ot-optical-slab` + centered bottom optical action dock for Lyrics, Queue, and Devices).
- Added highlighted **Now Playing** card inside Optical Queue (`UpNext`), fixed SidePanel content padding on wide viewports, and ensured clean compact window resizing with zero horizontal overflow.
- Added local desktop listening history support in Library before YouTube Music phone pairing, plus updated About ZURA & GPL-3.0 attribution.
- Built, ad-hoc signed, installed into `/Applications/ZURA.app`, and functionally verified on macOS Sequoia Intel (`x86_64`, 8 GB RAM) including live Search, playback, CoreAudio output, Queue, Lyrics, Podcasts, Light/Dark modes, and window resize.
- Packaged native `ZURA-4.0.0-macos-intel.dmg` and `ZURA-4.0.0-macos-arm64.dmg`, and configured GitHub Actions matrix workflows for macOS Apple Silicon, macOS Intel, and Windows (`x64` / `arm64`) NSIS installers.

### iOS / iPadOS (Native SwiftUI + `OpenTuneCore`)
- Upgraded native SwiftUI iOS target (`com.ngoprek.zura`) to version `4.0.0` (build `52`) with native iOS 26 Liquid Glass (`glassEffect`, `.tabViewBottomAccessory`, `.tabBarMinimizeBehavior`) and `.ultraThinMaterial` compatibility fallback for iOS 16–25.
- Added **Podcasts** tab (`PodcastsView`), editorial **ZURA Flow** Home with Your Rotation showcase and 3-item optical personal access rail, single dismissible Welcome Overlay, authentic album-driven Now Playing backdrop and optical glass bottom dock, and About ZURA / GPL-3.0 Settings section.
- Verified `OpenTuneCore` Swift package (84/84 unit tests passing) and compiled and launched the iOS Simulator build (`ZURA.app`) on iOS 26.3 Simulator (`iPhone 17 Pro`).

---

## [1.2.0] (versionCode 48) - ZURA 2.0 Flagship Overhaul

### Build Toolchain & Dependency Modernization
- Upgraded Android Gradle Plugin `8.10.1` -> `9.3.3` with built-in Kotlin enabled; removed legacy `org.jetbrains.kotlin.android` plugin and deprecated `android.builtInKotlin=false` / `android.newDsl=false` flags.
- Upgraded Gradle wrapper `8.11.1` -> `9.5.0` with verified official SHA-256 checksum.
- Aligned SDK detection and CI/recovery scripts (`scripts/build-zura.sh`, `scripts/recover-zura.sh`, `.github/workflows/ci.yml`, `.github/workflows/release.yml`) to `platforms;android-37.0`, `build-tools;37.0.0`, `ndk;27.2.12479018`, and `cmake;3.22.1`.
- Modernized Compose BOM (`2026.09.00` / Compose `1.12.1`), Material 3 (`1.5.0`), Coil 3 (`3.6.3`), Backdrop (`2.0.1`), Haze (`1.7.3`), Material Kolor (`4.1.1`), Media3 (`1.11.2`), AndroidX Activity (`1.13.1`), Navigation (`2.10.2`), Lifecycle (`2.11.1`), Core (`1.20.0`), WorkManager (`2.12.0`), CameraX (`1.7.0`), and Robolectric (`4.17`).
- Preserved pinned stream extractors (`innertubex-android:v0.8.6` with Ktor `3.5.2` / serialization `1.11.0`, `NewPipeExtractor:v0.26.3`).
- Added optional `-PabiFilter` property for focused local `arm64-v8a` / `x86_64` packaging while preserving multi-ABI CI defaults.
- Updated `scripts/verify-zura.py` for Build-Tools `37.0.0` `apksigner` `V2 Signer:` output parsing.
- Compiled pinned ARM64 TDLib `1.8.70` (`23383aef218a`) + OpenSSL `3.5.9` (`45e844fa2a14`) with 16 KB page alignment and verified `JsonClient.java` parity.

### ZURA 2.0 Design System & Optical Liquid Glass
- Built `@Immutable ZuraSemanticColors` + `LocalZuraColors` across Glacier Light (`#F4F8FF`), Midnight Dark (`#080C14`), true black AMOLED (`#000000` with midnight-blue elevated containers), System, and optional Adaptive Artwork themes.
- Set `Outfit` as default editorial typeface (`AppFont.OUTFIT`) and ZURA Primary Blue (`#0866FF`) as lead seed color.
- Rebuilt Optical Liquid Glass (`Glass.kt`, `GlassPerformance.kt`) with `Performance`, `Balanced` (default), and `Ultra` modes, optional `artworkTint`, `Highlight.Plain` software-canvas safety, and 10 ms 120 Hz frame-pacing threshold.
- Unified splash and opening reveal on Midnight `#080C14` and fixed monochrome status-bar/media notification icon (`ic_stat_opentune.xml`, `24dp x 24dp` `#FFFFFFFF`).

### Privacy, Security & Performance
- Blocked upstream usage telemetry (`Usage.init` / `Usage.enabled`), disabled upstream auto-updates, and suppressed upstream NepTune remote banners and support prompts on `com.ngoprek.zura`.
- Added `ZuraDesignTest` covering WCAG AA/AAA contrast ratios across Light, Dark, and AMOLED plus `GlassRenderer` API fallback coverage.
