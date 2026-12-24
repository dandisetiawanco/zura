> Historical Android baseline at `09e2d932`. Results below predate the Optical Blue changes.

# ZURA 2.0 Known Issues & Pending Hardware Verification

This list records genuine open items and unverified hardware areas transparently. No unmeasured claims are made.

---

## 1. Pending Physical Device Verification (POCO X6 5G)

- **Status:** **Blocked (awaiting physical device connection & user install approval)**
- **What still needs hardware testing on POCO X6 5G (Snapdragon 7s Gen 2, 12 GB RAM, AMOLED 120 Hz, HyperOS):**
  - Actual 120 Hz vs 60 Hz frame pacing (`gfxinfo` framestats), GPU shader cost across `Performance` / `Balanced` / `Ultra` Liquid Glass modes, RAM footprint, and battery drain during background playback.
  - Lockscreen MediaSession controls, Bluetooth headset buttons & audio focus transitions, USB DAC bit-perfect output, picture-in-picture video, and HyperOS gesture navigation / cutout insets.
  - Side-by-side coexistence verification with original NepTune installed.

## 2. Live Third-Party Provider & OAuth Flows Under `com.ngoprek.zura`

- **Status:** **Not yet verified on physical hardware**
- YouTube Music unauthenticated discovery, live stream playback, and synced lyrics were verified live on the Android 14 emulator.
- Authenticated account flows (YouTube Music sign-in/cookie refresh, Telegram via TDLib `libtdjsonjava.so`, Spotify Canvas/mixes, Discord presence, Last.fm, ListenBrainz, and Subsonic servers) and deep-link chooser routing under the new `com.ngoprek.zura` application ID and local release signing key should be validated interactively on device.
- `LASTFM_API_KEY`, `LASTFM_API_SECRET`, and `DISCORD_APP_ID` are not bundled in public source; build owners who want built-in Last.fm mobile auth or Discord Rich Presence must supply those environment variables at build time.

## 3. Network Security Config Cleartext Trade-Off

- `app/src/main/res/xml/network_security_config.xml` keeps `cleartextTrafficPermitted="true"` so users connecting to local LAN Subsonic/Navidrome servers (`http://192.168.x.x:4533`) are not broken. All built-in remote providers use HTTPS or MTProto. Restricting cleartext strictly to RFC1918/user-configured LAN endpoints is recommended for a future release.

## 4. Non-English Localization Coverage for New ZURA Strings

- Newly added ZURA 2.0 labels (`Liquid Glass`, `Ready for ZURA`, `Back to live`, `ZURA AMOLED`, `Open Downloads`, `Search music`, and `About ZURA` descriptions) are authored in English and fall back cleanly to English on non-English locales until translated.

## 5. Multi-ABI Local TDLib Builds

- Only `arm64-v8a` TDLib (`third_party/tdlib/out/jniLibs/arm64-v8a/libtdjsonjava.so`) was compiled on the 8 GB Intel Mac host to target the POCO X6 deliverable cleanly. Building a universal or multi-ABI release locally requires also compiling `armeabi-v7a` and `x86_64` via `bash third_party/tdlib/build-android.sh --jobs 2 armeabi-v7a x86_64` (handled automatically in CI).
