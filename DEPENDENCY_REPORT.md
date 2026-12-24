# ZURA 2.0 Dependency Audit & Modernization Report

## Audit Methodology

Every plugin, library, native SDK, and pinned extractor across `:app`, `:core`, `:shared`, `:wear`, and `:tv` was audited for AGP 9.3.3 / Gradle 9.5.0 / Kotlin 2.4.10 / `compileSdk = 37` (`android-37.0`) compatibility, stability, runtime correctness, and upstream provider preservation. Dependencies were upgraded only where stable and verified against the full test suite (`:shared:jvmTest`, `:core:testDebugUnitTest`, `:app:testDebugUnitTest`, `:app:lintDebug`, and `:app:assembleRelease`).

---

## Upgraded Dependencies & Tooling

| Artifact / Tool | Previous | Updated | Reason & Verification |
|---|---|---|---|
| `com.android.application` / `library` (AGP) | `8.10.1` | `9.3.3` | Required for Kotlin 2.4.10 + `android-37.0` + built-in Kotlin support. Verified via full Debug/Release builds & lint. |
| Gradle Wrapper | `8.11.1` | `9.5.0` | Required by AGP 9.3.3; verified with official SHA-256 checksum. |
| `androidx.compose:compose-bom` | Legacy 2025/2026 | `2026.09.00` (Compose `1.12.1`) | Modern Compose runtime/UI performance & API 37 alignment. |
| `androidx.compose.material3:material3` | Alpha / older | `1.5.0` | Stabilizes Material 3 Expressive APIs on `compileSdk = 37`. |
| `io.coil-kt.coil3:*` (`compose`, `network-okhttp`, `svg`, `test`) | Older 3.x | `3.6.3` | Improved image decoding/caching reliability and Compose 1.12 compatibility. |
| `io.github.kyant0:backdrop` | Older 2.x | `2.0.1` | Latest stable optical Liquid Glass backdrop refraction library. |
| `dev.chrisbanes.haze:haze` | Older 1.x | `1.7.3` | Latest stable Compose blur engine for API 31+ fallback surfaces. |
| `com.materialkolor:material-kolor` | Older 4.x | `4.1.1` | Dynamic HCT artwork palette quantization compatible with Compose 1.12. |
| `androidx.media3:*` (`exoplayer`, `session`, `common`, `datasource-okhttp`, `database`, `hls`, `dash`) | Older 1.x | `1.11.2` | Latest stable Media3 playback, MediaSession, HLS/DASH, and Android Auto compatibility. |
| `androidx.activity:activity-compose` | Older 1.x | `1.13.1` | Edge-to-edge & gesture navigation compatibility on Android 15/16/17. |
| `androidx.navigation:navigation-compose` | Older 2.x | `2.10.2` | Stable navigation transitions and back-stack handling. |
| `androidx.lifecycle:*` (`runtime-ktx`, `viewmodel-compose`) | Older 2.x | `2.11.1` | Lifecycle-aware Compose collection & state restoration. |
| `androidx.core:core-ktx` | Older 1.x | `1.20.0` | Latest AndroidX Core helpers; fixed eager `Uri.parse` in `LocalMusic.ALBUM_ART` via `by lazy`. |
| `androidx.work:work-runtime-ktx` | Older 2.x | `2.12.0` | Foreground download WorkManager reliability on Android 14–16. |
| `androidx.camera:camera-*` (`camera2`, `lifecycle`, `view`) | Older 1.x | `1.7.0` | Updated CameraX QR scanning stack (no Google Play Services). |
| `org.robolectric:robolectric` | Older 4.x | `4.17` | API 35/36/37 unit-test rendering support with JDK 21 `--add-exports`. |
| `androidx.wear.compose:*` | Older 1.x | `1.6.2` | Kept `:wear` module aligned with Compose BOM `2026.09.00`. |

---

## Deliberately Pinned Dependencies (Preserving Providers & Playback)

| Artifact | Pinned Version | Rationale |
|---|---|---|
| `com.github.MetrolistGroup.innertubex:innertubex-android` | `v0.8.6` | Verified YouTube Music stream extraction, client catalog, cipher tiers, and PoToken support. |
| `io.ktor:ktor-*` (`core`, `okhttp`, `content-negotiation`, `serialization-kotlinx-json`) | `3.5.2` | Binary-matched to `innertubex-android:v0.8.6`. |
| `org.jetbrains.kotlinx:kotlinx-serialization-json` | `1.11.0` | Binary-matched to Kotlin `2.4.10` and `innertubex-android:v0.8.6`. |
| `org.jetbrains.kotlinx:kotlinx-coroutines-guava` | `1.11.0` | Matched to Kotlin `2.4.10` and Media3 `ListenableFuture` bridges. |
| `com.github.TeamNewPipe:NewPipeExtractor` | `v0.26.3` | **Pinned deliberately:** `v0.26.4`'s player-JS parser regresses on current YouTube deobfuscation functions. Custom `stripNewPipeExtractorUtils` task removes duplicate `Utils.class` before D8/R8 dexing. |
| `org.mozilla:rhino` / `rhino-engine` | `1.8.1` | Required by NewPipeExtractor player-JS execution. |
| `org.jsoup:jsoup` / `protobuf-javalite` / `nanojson` | `1.22.2` / `4.35.0` / pinned commit | Explicit transitive set for stripped NewPipeExtractor JAR. |
| `com.google.zxing:core` | `3.5.4` | Pure-JVM QR encoding/decoding for Listen Together & TV pairing. |
| TDLib + OpenSSL (native source pin) | `1.8.70` (`23383aef218a`) + `3.5.9` (`45e844fa2a14`) | Verified commit hashes in `third_party/tdlib/build-android.sh`; `JsonClient.java` verified byte-identical. |

---

## Removed / Cleaned Configuration & Obsolete Artifacts

- **Removed plugin:** `org.jetbrains.kotlin.android` across all Android modules (replaced by AGP 9.3.3 built-in Kotlin).
- **Removed deprecated flags:** `android.builtInKotlin=false` and `android.newDsl=false` from `gradle.properties`.
- **Removed obsolete duplicate reports:** Consolidated pre-recovery blocker reports (`deliverables/BUILD_REPORT.md`, `deliverables/README_ZURA.md`, `deliverables/SOURCE_AUDIT.md`, `deliverables/PERFORMANCE_REPORT.md`, `deliverables/ROLLBACK_GUIDE.md`, `deliverables/logs/*`, and stale `deliverables/zura.patch`) into the 8 canonical root reports.
- **Preserved untouched:** `:desktop` Compose Multiplatform configuration (`1.12.2`), upstream `LICENSE`, and `THIRD_PARTY_NOTICES.md`.
