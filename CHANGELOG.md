# ZURA Changelog

All notable engineering, build, design, security, and verification changes for ZURA by Ngoprek Digital.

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

### Screen Overhauls & Live Visual QA Fixes
- **Home:** Rebuilt masthead aligning the `ZURA` wordmark across from the floating `TabPillBar`, single-line contextual greeting, quick-access row (`Liked`, `Downloads`, `Recents`, `Radio`), `ContinueListeningHero`, 2-column `RecentQuickGrid`, and actionable offline/empty `HomeStateCard`.
- **Navigation & Mini Player:** Unified floating glass chrome (`dockInk()` Cobalt light / Optical Cyan dark active lens), rounded-square `12dp` artwork, subtle artwork tinting, and zero-recomposition `Canvas` progress hairline.
- **Full Now Playing:** Fixed compact-height responsiveness (`roomy = windowHeight >= 720.dp` + `fitSquare()`) so album artwork stays prominent on 640dp phones while retaining full controls on tall POCO X6 displays.
- **Lyrics:** Upgraded return control to floating Midnight optical glass `Back to live` pill (`44dp`).
- **Search:** Source-gated live search & suggestions, cancelled in-flight queries on clear/switch, and added `AtomicLong searchGeneration` guard against stale results.
- **Welcome:** Replaced upstream GitHub/Discord step with ZURA **"Ready for ZURA"** finish step + Glass Quality picker + GPL-3.0 attribution; added AMOLED & Adaptive Artwork toggles to `LookStep`; fixed Light-mode `SystemBars` contrast and compact `SignInStep` spacing.
- **Settings & About ZURA:** Added dedicated **Liquid Glass** settings category, `ZuraAboutCard` preserving GPL-3.0 licenses and upstream credits, `Music/ZURA` export folder, `zura-backup.json` backup name, adaptive `PillSegmented` text sizing, and cleaned remaining NepTune UI labels (`AddonApprovalActivity`, `UpdateRequiredScreen`, `UpdateDialog`, `LinkDeviceScreen`, `TvRemoteScreen`, `WhatsNew`).

### Privacy, Security & Performance
- Blocked upstream usage telemetry (`Usage.init` / `Usage.enabled`), disabled upstream auto-updates, and suppressed upstream NepTune remote banners and support prompts on `com.ngoprek.zura`.
- Improved 120 Hz display refresh rate selection in `MainActivity.kt` (picks highest supported mode `<= targetHz`, gracefully falling back to 60 Hz on 60 Hz panels or Battery Saver) and replaced deprecated `launchWhenStarted`.
- Fixed `LocalMusic.ALBUM_ART` eager `Uri.parse`, Robolectric JDK 21 `--add-exports`, `LibraryHome` horizontal tab bar recycling, and all 5 AGP 9.3.3 Android Lint errors.
- Added `ZuraDesignTest` covering WCAG AA/AAA contrast ratios across Light, Dark, and AMOLED plus `GlassRenderer` API fallback coverage.

### Deliverables & Documentation
- Produced and verified signed Release ARM64 deliverable `deliverables/ZURA-arm64.apk` (36 MB) and `deliverables/ZURA-arm64.apk.sha256`.
- Consolidated obsolete pre-recovery blocker reports into 8 canonical root documents (`README.md`, `BUILD_RECOVERY.md`, `DESIGN_SYSTEM.md`, `DEPENDENCY_REPORT.md`, `SECURITY_REPORT.md`, `TEST_REPORT.md`, `KNOWN_ISSUES.md`, `CHANGELOG.md`).
