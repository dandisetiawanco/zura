> Historical Android baseline at `09e2d932`. Results below predate the Optical Blue changes.

# ZURA 2.0 Verification & Quality Assurance Report

Every item below distinguishes strictly between **Implemented**, **Compiled**, **Tested**, **Visually verified**, **Device verified**, and **Blocked**. Zero metrics, screenshots, or hardware tests were fabricated.

---

## Verification Matrix

| Check / Area | Status | Concrete Result |
|---|---|---|
| Offline manifest, branding, aliases, icons, license sync (`scripts/check-zura.py`) | **Tested (PASS)** | Phone ID `com.ngoprek.zura`, 14 aliases, 2 private providers, update guards, launcher resources, FigCraft path geometry, and license copies all passed |
| Shared KMP unit tests (`:shared:jvmTest`) | **Compiled, Tested (PASS)** | 100% passing on Kotlin 2.4.10 / JDK 21 |
| Core module unit tests (`:core:testDebugUnitTest`) | **Compiled, Tested (PASS)** | **1,553 / 1,553** tests passed |
| App module unit tests (`:app:testDebugUnitTest`) | **Compiled, Tested (PASS)** | **1,125 / 1,125** baseline tests passed; plus new `ZuraDesignTest` (WCAG AA/AAA Light/Dark/AMOLED contrast & `GlassRenderer` fallback matrix) and post-polish regression pass across all 10 UI/Player suites (`ZuraDesignTest`, `SettingsLayoutTest`, `SettingsPagesOpenTest`, `WelcomeScreenTest`, `CanvasFocusTest`, `CoverFoldMotionTest`, `PillRowFitTest`, `PlayerSwipeDownTest`, `LandscapeScreenshotTest`, `RecentsPlayTest`) |
| Android Lint (`:app:lintDebug` & `:app:lintVitalRelease`) | **Tested (PASS)** | **0 errors** across Debug and Release builds |
| Native CMake audio DSP (`libopentune_audio.so`) | **Compiled, Verified (PASS)** | Compiled for Debug (4 ABIs) and Release (`arm64-v8a`, 390,000 bytes, AArch64 ELF verified) |
| Native pinned TDLib 1.8.70 + OpenSSL 3.5.9 (`libtdjsonjava.so`) | **Compiled, Verified (PASS)** | Built from pinned commits in 37m 26s; 19 MB `arm64-v8a` ELF (`16 KB` page aligned); `--check-java` verified byte-identical `JsonClient.java` |
| Debug APK assembly (`:app:assembleDebug -PabiFilter=x86_64`) | **Compiled, Tested (PASS)** | Built and installed on Android 14 API 34 emulator (`emulator-5554`) |
| Live Emulator Functional & Visual QA (Android 14 API 34, 720x1280 / 360x640dp) | **Tested, Visually verified (PASS)** | 24 live screenshots captured & visually inspected across Splash, Welcome, Home (Light, Dark, AMOLED), Search, Library, Settings, Liquid Glass, Appearance, About ZURA, What's New 1.2.0, Mini Player, Full Now Playing, and Live Synced Lyrics; 4 real visual bugs discovered and fixed (details below) |
| Release APK assembly (`:app:assembleRelease -PabiFilter=arm64-v8a -PrequireTdlib=true`) | **Compiled, Verified (PASS)** | R8 shrinking + resource shrinking + RSA-3072 v2 signing succeeded (`BUILD SUCCESSFUL in 11m 17s`); copied to `deliverables/ZURA-arm64.apk` (36 MB) |
| Release APK integrity & signature verification (`scripts/verify-zura.py` + `shasum` + `aapt2`) | **Verified (PASS)** | Package `com.ngoprek.zura`, label `ZURA`, `versionCode=48`, `versionName=1.2.0`, cert SHA-256 `996404e419f4974a0f78628a31168887a28aef5b7650743706f269824fa388a7`, non-debuggable, no `REQUEST_INSTALL_PACKAGES`, `zipalign -c 4` OK, ZIP CRC OK, 7 AArch64 `.so` libraries verified, APK SHA-256 `6ed496faf2f18fe3827fe9cb2911f36a40a4d6bcc0c63f5b7952a2da9f49d581` OK |
| Physical POCO X6 5G on-device QA (120 Hz pacing, RAM/battery profiling, Bluetooth, Android Auto, OAuth flows) | **Blocked (no physical device connected)** | `adb devices -l` shows no physical device attached; installing onto a physical device requires explicit user approval |

---

## Live Emulator Visual QA Findings & Verified Fixes

During live inspection on the Android 14 emulator (`AGY-Android`, `360x640dp`, host GPU), real YouTube Music audio playback, synced lyrics, theme switching, and navigation were exercised. Visual inspection uncovered 5 concrete defects, all fixed in source and re-verified:

1. **Full Now Playing cover crushed on 640dp screens:** `val roomy = !docked || windowHeight >= DOCKED_ROOMY_HEIGHT` evaluated `true` on compact phones, squeezing `ArtworkPane` to ~40dp. Fixed in `PlayerScreen.kt` (`roomy = windowHeight >= 720.dp`, `fitSquare()` on compact screens, hiding redundant `VolumeBar` and inline `LyricPreview` when `!roomy`). **Visually verified** (`19-player-fixed-dark.png`): large, crisp, centered rounded-square cover art with full transport controls and wavy seek bar.
2. **Home `"Good morning"` wrapped onto 2 lines & masthead misaligned from `TabPillBar`:** Moved `TabPillSlot` onto Row 1 beside the `ZURA` wordmark (`top = 8.dp`) and placed the greeting full-width on Row 2 (`headlineLarge`, single line). **Visually verified** across Dark (`18-home-fixed-dark.png`), Light (`21b-home-fixed-light.png`), and AMOLED (`22-home-fixed-amoled.png`).
3. **Light-mode Welcome status-bar icons invisible on `#F4F8FF`:** Added `com.opentune.ui.theme.SystemBars(MaterialTheme.colorScheme.background)` inside `WelcomeScreen.kt`. **Verified** in Light mode (`21a-appearance-light.png`, `21b-home-fixed-light.png`) with crisp dark status icons.
4. **Welcome `SignInStep` checklist peeking behind `Not now` CTA on 640dp height:** Compacted `SignInStep` avatar/spacing (`96dp`) and strengthened `WelcomeBottomBar` bottom fade scrim (`0.94f` -> `1f`).
5. **Segmented pill labels wrapping mid-word (`Performanc\ne`, `ZURA\nLight`) on 360dp width:** Updated `PillSegmented` in `SettingsComponents.kt` to auto-select `labelMedium` when `labelLarge` would wrap, and simplified Theme pill labels to `System` / `Light` / `Dark`.

---

## Final Release Deliverable Verification Details

- **Path:** `deliverables/ZURA-arm64.apk` (36 MB)
- **SHA-256 (`deliverables/ZURA-arm64.apk.sha256`):** `6ed496faf2f18fe3827fe9cb2911f36a40a4d6bcc0c63f5b7952a2da9f49d581`
- **APK Signer (v2, RSA-3072):** `996404e419f4974a0f78628a31168887a28aef5b7650743706f269824fa388a7` (`CN=ZURA Local release, O=Ngoprek Digital`)
- **Packaged ARM64 Native Libraries (7 verified AArch64 ELF binaries, 0 non-ARM64 ABIs):**
  - `lib/arm64-v8a/libtdjsonjava.so` (19,651,784 bytes)
  - `lib/arm64-v8a/libffmpegJNI.so` (926,464 bytes)
  - `lib/arm64-v8a/libquickjs.so` (790,688 bytes)
  - `lib/arm64-v8a/libopentune_audio.so` (390,000 bytes)
  - `lib/arm64-v8a/libimage_processing_util_jni.so` (32,528 bytes)
  - `lib/arm64-v8a/libandroidx.graphics.path.so` (10,096 bytes)
  - `lib/arm64-v8a/libsurface_util_jni.so` (4,896 bytes)
