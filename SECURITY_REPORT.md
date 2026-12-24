# ZURA 2.0 Security & Privacy Audit Report

## Scope & Status

This report documents the static security, manifest, signing, credential storage, network policy, and privacy audit performed on ZURA `1.2.0` (`com.ngoprek.zura`, `versionCode 48`).

| Security Domain | Status | Evidence |
|---|---|---|
| Package & signing key isolation | **Implemented, Verified** | `com.ngoprek.zura` signed with private local RSA-3072 keystore outside repo (`apksigner` verified) |
| Upstream updater & APK replacement prevention | **Implemented, Verified** | `REQUEST_INSTALL_PACKAGES` removed; `Updater` & auto-check gated off for `com.ngoprek.zura` |
| Upstream usage telemetry & remote prompts | **Implemented, Verified** | `Usage.init`/`Usage.enabled` blocked on ZURA; NepTune remote banners & support dialogs suppressed |
| Exported components & FileProvider isolation | **Implemented, Verified** | Private authorities (`${applicationId}.share`, `${applicationId}.artwork`, `exported="false"`) |
| Credential storage & backup exclusion | **Implemented, Verified** | `KeystoreSealer` AES-GCM at rest + `backup_rules.xml` & `data_extraction_rules.xml` exclusions |
| APK metadata & dependency block | **Implemented, Verified** | `dependenciesInfo { includeInApk = false }`, non-debuggable Release manifest |
| Network security configuration | **Audited (documented trade-off)** | HTTPS for all upstream APIs; cleartext HTTP allowed for LAN Subsonic servers (see details below) |
| Live third-party OAuth / provider auth on physical device | **Blocked (awaiting device)** | Needs on-device verification for YouTube Music, Spotify, Telegram, Discord, Last.fm |

---

## 1. Package Identity, Signing & Supply-Chain Integrity

- **Separate Application ID:** `com.ngoprek.zura` installs side-by-side with original NepTune (`com.opentune`) with isolated Android app sandbox, SharedPreferences, databases, and private `FileProvider` authorities (`com.ngoprek.zura.share`, `com.ngoprek.zura.artwork`).
- **Private Signing Material Outside Repo:** Release builds sign with `$GRADLE_USER_HOME/zura-release.keystore` (`alias = zura`, RSA 3072, APK Signature Scheme v2, cert SHA-256 `996404e419f4974a0f78628a31168887a28aef5b7650743706f269824fa388a7`), separate from debug (`zura-debug.keystore`). Both `*.keystore` and `*.keystore.pass` are `.gitignore`d and stored with `0600` permissions outside the repository.
- **No Encrypted Google Dependency Block:** `dependenciesInfo { includeInApk = false; includeInBundle = false }` ensures reproducible/inspectable APK metadata.
- **Pinned Native Builds:** TDLib (`23383aef218a3123f02b744bfa91bde21056a814`) and OpenSSL (`45e844fa2a14ec92d146bd8f5778ac130b6625fb`) are fetched and strictly commit-verified before compiling.

---

## 2. Upstream Update & Telemetry Isolation

- **No Self-Replacement Risk:** `android.permission.REQUEST_INSTALL_PACKAGES` is absent from the merged Release manifest (verified by both `scripts/check-zura.py` and `scripts/verify-zura.py` via `aapt2 dump badging`). `AppSettings` sets `checkForUpdates = false` and `Updater.kt` refuses upstream self-update checks on `com.ngoprek.zura`.
- **No Upstream Telemetry:** `Core.kt` and `Usage.kt` block `Usage.init` and force `Usage.enabled = false` on `com.ngoprek.zura`; the Settings usage-counter switch is disabled on ZURA.
- **No Upstream Promotional Popups:** Upstream NepTune support dialogs (`Support.due()`) and remote promotional banners/festivals are suppressed on `com.ngoprek.zura`.

---

## 3. Exported Android Components & Deep Links (`AndroidManifest.xml`)

Audited every `android:exported="true"` component:

| Component | Purpose | Exposure Assessment |
|---|---|---|
| `MainActivity` | Handles YouTube/YouTube Music `https://` links, `opentune://` deep links (`pair`, `add-source`, `watch`, `tv`, `remote`, `connect`, `together`), `MEDIA_PLAY_FROM_SEARCH`, `ACTION_SEND` (`text/plain`). | Necessary for user-initiated media intents; pairing links require explicit user approval dialogs. |
| 14 `${applicationId}.icon.*` aliases | Dynamic launcher icon switcher (`Classic` enabled by default). | Standard launcher entrypoints. |
| `AddonApprovalActivity` | Handles `opentune://addon-approve` external addon authorization. | Requires interactive user approval in-app before granting addon access. |
| `PlaybackService` | Media3 `MediaSessionService` / `MediaLibraryService` / `MediaBrowserService` for lockscreen, Bluetooth, and Android Auto. | Standard Android media browser contract. |
| `RecognizeTileService` | Quick Settings tile guarded by `android.permission.BIND_QUICK_SETTINGS_TILE`. | System-permission protected. |
| `MediaButtonReceiver` | Handles headset `ACTION_MEDIA_BUTTON` events. | Standard Media3 headset resume receiver. |

All sensitive internal activities (`SignInActivity`, `SpotifyConnectActivity`, `ExportifyActivity`, `RecognizeShortcutActivity`), `RecognizeOverlayService`, widgets, `Updater$StatusReceiver`, and both content providers (`ArtworkProvider`, `FileProvider`) are explicitly `android:exported="false"`.

---

## 4. Credential Storage & Backup Exclusions

- **At-Rest Sealing:** `AccountStore` stores YouTube Music cookies and active profiles as a single JSON payload sealed via AndroidKeyStore AES-GCM (`KeystoreSealer`), migrating and clearing any legacy plaintext keys automatically. If keystore decryption fails (for example after restore onto another device), stored sessions are wiped rather than falling back to plaintext.
- **Backup & Device Transfer Exclusion:** Both `app/src/main/res/xml/backup_rules.xml` (Android 11 and older) and `app/src/main/res/xml/data_extraction_rules.xml` (Android 12+ cloud backup and device-to-device transfer) explicitly exclude `account.xml`, `lastfm.xml`, `subsonic.xml`, `telegram.xml`, `listenbrainz.xml`, `audio_addons.xml`, and `usage_v2.xml`.
- **No Hardcoded Secrets:** `LASTFM_API_KEY`, `LASTFM_API_SECRET`, and `DISCORD_APP_ID` are read exclusively from build-owner environment variables (`core/build.gradle.kts`) with format validation and default to empty strings when unset.

---

## 5. Network Security & Permissions Trade-Offs

- **Network Security Config (`app/src/main/res/xml/network_security_config.xml`):** Sets `cleartextTrafficPermitted="true"` in `<base-config>` so self-hosted Subsonic/Navidrome servers on private LANs (e.g., `http://192.168.x.x:4533`) continue working. All upstream YouTube Music, Lyrics, Radio, Spotify, Telegram, and Last.fm endpoints communicate over HTTPS/MTProto. A future hardening pass can replace blanket cleartext permission with explicit user-approved LAN host exceptions or local-network TLS.
- **Permissions:** Runtime permissions (`RECORD_AUDIO`, `CAMERA`, `ACCESS_COARSE_LOCATION`, `POST_NOTIFICATIONS`, `READ_MEDIA_AUDIO`, `SYSTEM_ALERT_WINDOW`, `WRITE_SETTINGS`) are requested only when the corresponding feature (song recognition, QR scanner, nearby radio, downloads/alerts, local library, floating lyrics, ringtone) is invoked by the user.
- **R8 & Logging:** Release builds retain `-dontobfuscate` intentionally so reflection-heavy stream extractors (NewPipe, Rhino, InnerTubeX, QuickJS, TDLib JNI) stay reliable and user-initiated bug logs stay readable. Credentials and auth cookies are not logged by `DebugLog`.
