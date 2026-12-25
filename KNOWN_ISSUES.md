# ZURA 4.0.0 Known Limitations & Signing Requirements

This document transparently tracks genuine platform limitations, signing requirements, and pending hardware verification for ZURA 4.0.0 (ZURA Flow).

---

## 1. macOS Code Signing & Apple Notarization

- **Current state:** `ZURA.app`, `ZURA-4.0.0-macos-intel.dmg`, and `ZURA-4.0.0-macos-arm64.dmg` are validly **ad-hoc signed** (`codesign --verify --deep --strict` passes) because no Apple Developer ID Application certificate is installed on the build host.
- **User impact:** On first launch on another Mac, macOS Gatekeeper will warn that the app is from an unidentified developer until opened via Finder right-click -> **Open** or approved in **System Settings -> Privacy & Security**. Never disable Gatekeeper or SIP.
- **To enable full Developer ID distribution:** Configure `Developer ID Application` certificate, Apple ID / App Store Connect API credentials, and `notarytool` stapling in local or GitHub Actions release secrets.

## 2. Apple Silicon macOS Runtime Verification

- `ZURA-4.0.0-macos-intel.dmg` was built, installed into `/Applications/ZURA.app`, and functionally tested live on an Intel MacBook Pro 13-inch (2019, Core i5, 8 GB RAM, macOS Sequoia 15.8.4).
- `ZURA-4.0.0-macos-arm64.dmg` contains a genuine `arm64` Mach-O executable verified structurally (`file`, `lipo -info`, `codesign --verify`) and packaged via Apple Silicon runner workflow, but interactive audio/UI runtime has not been tested on physical Apple Silicon hardware from this Intel machine.

## 3. Windows Packaging & Code Signing

- Windows installers (`ZURA-4.0.0-windows-x64.exe` and `ZURA-4.0.0-windows-arm64.exe`) are compiled and packaged natively on `windows-latest` via `.github/workflows/electron-desktop.yml` (never cross-renamed from macOS or Android).
- Installers are unsigned unless an Authenticode code-signing certificate is configured in CI secrets; Windows SmartScreen may display an unknown-publisher prompt on first install.

## 4. iOS Signed IPA & TestFlight Distribution

- The native SwiftUI iOS application (`ios/OpenTune` + `ios/OpenTuneCore`) builds cleanly for the iOS Simulator on Xcode 26.3 (`4.0.0`, build `52`, `com.ngoprek.zura`), launches on iOS 26.3 Simulator, and passes 84/84 `OpenTuneCore` Swift unit tests.
- **What remains for TestFlight / App Store Connect:**
  1. Enrolled Apple Developer Program membership (`DEVELOPMENT_TEAM` ID in `ios/project.yml`).
  2. Registered App ID `com.ngoprek.zura` with Background Audio capability.
  3. Apple Distribution certificate and App Store provisioning profile.
  4. `xcodebuild archive` -> `xcodebuild -exportArchive` to produce a signed `.ipa`, uploaded via `xcrun altool` / `notarytool` / Xcode Organizer to App Store Connect for TestFlight.
- No unsigned or fabricated `.ipa` is attached to the GitHub Release.

## 5. Android Network Security & Provider Credentials

- `app/src/main/res/xml/network_security_config.xml` allows cleartext HTTP for local LAN Subsonic/Navidrome servers (`http://192.168.x.x:4533`); all built-in remote providers use HTTPS or MTProto.
- Optional third-party API keys (`LASTFM_API_KEY`, `LASTFM_API_SECRET`, `DISCORD_APP_ID`) are never committed to source; users can supply their own or configure them at build time.
- Newly authored ZURA V4 strings default to English where non-English translations are not yet contributed.
