# ZURA 2.0: Native Android Music Experience

**ZURA** is an independently branded native Android music application by **Ngoprek Digital**, built on an upstream GPL-3.0 NepTune/OpenTune codebase with a modernized Android toolchain, unified Optical Liquid Glass architecture, semantic color system, privacy hardening, and verified ARM64 native packaging.

- **Product:** ZURA (`1.2.0`, `versionCode 48`)
- **Brand:** Ngoprek Digital
- **Application ID:** `com.ngoprek.zura` (side-by-side installable alongside original NepTune)
- **Target Architecture:** `arm64-v8a` (optimized for Android 14/15/16 devices including POCO X6 5G, AMOLED 120 Hz)
- **License:** GNU General Public License v3.0 ([LICENSE](LICENSE)) with full third-party attribution ([THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md))

---

## Status Summary

| Capability | Status | Evidence |
|---|---|---|
| Build toolchain (AGP 9.3.3, Gradle 9.5.0, Kotlin 2.4.10, SDK 37.0) | **Implemented, Compiled, Tested** | `:app:assembleDebug`, `:app:assembleRelease`, `:app:lintDebug` (0 errors) |
| Native audio DSP (`libopentune_audio.so`) & TDLib 1.8.70 (`libtdjsonjava.so`) | **Implemented, Compiled, Tested** | Built from pinned sources via NDK 27.2.12479018; 7 ARM64 ELFs verified |
| ZURA 2.0 Design System (Light, Dark, AMOLED, Optical Glass, Outfit) | **Implemented, Compiled, Tested, Visually verified** | `ZuraDesignTest` WCAG checks + 24 live Android 14 emulator screenshots |
| Core Android UX (Home, Nav/Mini Player, Full Player, Lyrics, Search, Library, Welcome, Settings) | **Implemented, Compiled, Tested, Visually verified** | Live playback, synced lyrics, theme switching, and compact layout fixes verified on emulator |
| Privacy & update hardening (`com.ngoprek.zura` isolation) | **Implemented, Compiled, Tested** | `scripts/check-zura.py` + `scripts/verify-zura.py` passed |
| Signed Release ARM64 Deliverable (`deliverables/ZURA-arm64.apk`) | **Compiled, Verified** | 36 MB, RSA-3072 v2 signed, `zipalign -c 4`, CRC, SHA-256 verified |
| Physical POCO X6 5G hardware run (120 Hz telemetry, Bluetooth, OAuth) | **Blocked (awaiting device)** | No physical device attached via ADB; install requires explicit user approval |

---

## Key Capabilities

- **Visual Identity & Themes:** ZURA Glacier Light (`#F4F8FF`), Midnight Dark (`#080C14`), true black AMOLED (`#000000`), System follow, and optional Adaptive Artwork tinting while preserving natural album cover colors.
- **Optical Liquid Glass Engine:** Unified backdrop refraction and translucency system with three selectable quality modes (`Performance`, `Balanced` default, `Ultra`) and software-canvas fallback.
- **Editorial Home & Navigation:** Aligned ZURA masthead with floating glass top pill, contextual greeting, quick-access row (Liked, Downloads, Recents, Radio), Speed dial, Quick picks, and actionable empty/offline states.
- **Now Playing & Synced Lyrics:** Responsive full-player sizing across compact and tall screens, subtle bottom-edge mini-player progress hairline, smooth transitions, word-level synced lyrics when real timing data exists, and floating Midnight glass "Back to live" pill.
- **Music Sources & Audio:** Preserves YouTube Music (InnerTubeX + NewPipeExtractor), Telegram (TDLib 1.8.70), Subsonic, local audio, offline downloads, 15-band EQ/AutoEq, bit-perfect USB DAC/AAudio output, live radio, podcasts, Android Auto, widgets, and MediaSession controls.
- **Privacy First:** Upstream usage telemetry, update installer permission (`REQUEST_INSTALL_PACKAGES`), upstream update checks, and promotional popups are disabled for `com.ngoprek.zura`.

---

## Deliverable & Verification

The signed ARM64 release APK and checksum live under `deliverables/`:

- `deliverables/ZURA-arm64.apk` (36 MB, gitignored binary on disk)
- `deliverables/ZURA-arm64.apk.sha256` (`6ed496faf2f18fe3827fe9cb2911f36a40a4d6bcc0c63f5b7952a2da9f49d581`)
- `deliverables/SHA256SUMS.txt`
- `deliverables/DESIGN_TOKENS.json`

Verify checksum and APK integrity locally:

```sh
cd deliverables && shasum -a 256 -c ZURA-arm64.apk.sha256
cd .. && ANDROID_HOME="$HOME/Library/Android/sdk" GRADLE_USER_HOME="$HOME/.gradle" \
  python3 scripts/verify-zura.py deliverables/ZURA-arm64.apk
```

Install on a connected ARM64 Android device (after user approval; does not touch or uninstall NepTune):

```sh
adb install -r deliverables/ZURA-arm64.apk
```

---

## Rebuilding Locally (Intel Mac 8 GB Safe Profile)

```sh
# 1. Verify offline branding and manifest invariants
python3 scripts/check-zura.py

# 2. Build pinned ARM64 TDLib (idempotent; skips if already built)
ANDROID_HOME="$HOME/Library/Android/sdk" ANDROID_SDK_ROOT="$HOME/Library/Android/sdk" \
  bash third_party/tdlib/build-android.sh --jobs 2 arm64-v8a

# 3. Full recovery + build + verify pipeline
./scripts/recover-zura.sh
```

See [BUILD_RECOVERY.md](BUILD_RECOVERY.md) for full toolchain setup, memory flags, and CI alignment.

---

## Documentation Index

- [BUILD_RECOVERY.md](BUILD_RECOVERY.md): Toolchain recovery, compatibility matrix, native CMake/TDLib builds, and 8 GB host tuning.
- [DESIGN_SYSTEM.md](DESIGN_SYSTEM.md): ZURA 2.0 color tokens, Optical Liquid Glass architecture, typography, motion, and screen structure.
- [DEPENDENCY_REPORT.md](DEPENDENCY_REPORT.md): Complete dependency audit, upgrades, deliberate pins, and removed legacy plugins.
- [SECURITY_REPORT.md](SECURITY_REPORT.md): Manifest, signing, credential storage, network security, and privacy audit.
- [TEST_REPORT.md](TEST_REPORT.md): Unit tests, Android lint, live emulator visual QA, APK verification, and hardware test status.
- [KNOWN_ISSUES.md](KNOWN_ISSUES.md): Open hardware verification items, trade-offs, and known limitations.
- [CHANGELOG.md](CHANGELOG.md): ZURA 2.0 (`1.2.0` / `versionCode 48`) engineering and design changelog.

---

## Attribution & License

ZURA is derived from the upstream open-source **NepTune / OpenTune** project (`justshivv/Opentune`) and remains licensed under **GNU General Public License v3.0 (GPL-3.0)**. Upstream copyright notices, contributor attributions, and third-party notices are preserved in [LICENSE](LICENSE), [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md), and inside the app under **Settings > About ZURA > Open-source licenses**.

ZURA is an independent open-source client by Ngoprek Digital and is not affiliated with or endorsed by Google LLC, YouTube, Meta, Apple, Telegram, or Spotify.
