> Historical Android baseline at `09e2d932`. Results below predate the Optical Blue changes.

# ZURA 2.0 Build Recovery & Toolchain Guide

## Summary

The pre-recovery workspace failed to configure and build due to AGP 8.10.1 / Gradle 8.11.1 incompatibility with Kotlin 2.4.10, `android-37.0` SDK packaging, missing pinned NDK 27.2.12479018, outdated `apksigner` output parsing in `scripts/verify-zura.py`, and missing ARM64 TDLib native artifacts.

All build blockers are resolved. The entire Android toolchain now configures, compiles, lints, unit-tests, compiles CMake/TDLib native libraries, and packages a verified signed ARM64 Release APK on an Intel MacBook Pro (8 GB RAM, macOS Sequoia).

---

## Verified Compatibility Matrix

| Component | Previous Checkpoint | Final Verified Version | Status |
|---|---|---|---|
| Android Gradle Plugin (AGP) | `8.10.1` | `9.3.3` (built-in Kotlin enabled) | **Compiled, Tested** |
| Gradle Wrapper | `8.11.1` | `9.5.0` (official SHA-256 verified in `gradle-wrapper.properties`) | **Compiled, Tested** |
| Kotlin Compiler & Plugins | `2.4.10` | `2.4.10` (compose, serialization, jvm, multiplatform) | **Compiled, Tested** |
| Compose Multiplatform | `1.12.2` | `1.12.2` (`:desktop` preserved untouched) | **Configured** |
| Compose BOM | Older 2025/2026 pin | `androidx.compose:compose-bom:2026.09.00` (Compose `1.12.1`) | **Compiled, Tested** |
| Material 3 | `1.5.0-alpha` | `androidx.compose.material3:material3:1.5.0` | **Compiled, Tested** |
| Java Runtime / Bytecode Target | JDK 21 / JVM 17 | Temurin JDK `21.0.13.1` / `jvmTarget = JVM_17` | **Compiled, Tested** |
| Android SDK Platform | `android-37` (missing) | `platforms;android-37.0` (`compileSdk = 37`, `targetSdk = 36`, `minSdk = 26`) | **Compiled, Tested** |
| Android Build Tools | `37.0.0` | `build-tools;37.0.0` | **Compiled, Verified** |
| Android NDK | `28.x` mismatch | `ndk;27.2.12479018` (pinned for CMake + TDLib) | **Compiled, Verified** |
| CMake & Ninja | `3.22.1` | SDK `cmake;3.22.1` (`libopentune_audio.so` + TDLib Ninja) | **Compiled, Verified** |
| TDLib + OpenSSL | Missing `.so` | TDLib `1.8.70` (`23383aef218a`) + OpenSSL `3.5.9` (`45e844fa2a14`) | **Compiled, Verified** |
| InnerTubeX | `v0.8.6` | `v0.8.6` (pinned with Ktor `3.5.2`, Serialization `1.11.0`) | **Compiled, Tested** |
| NewPipeExtractor | `v0.26.3` | `v0.26.3` (pinned; `Utils.class` stripped via `:core:stripNewPipeExtractorUtils`) | **Compiled, Tested** |
| R8 / ProGuard | Enabled (no obfuscation) | AGP 9.3.3 R8 (`isMinifyEnabled = true`, `isShrinkResources = true`, `-dontobfuscate`) | **Compiled, Verified** |

---

## Root Causes & Fixes Implemented

1. **AGP 9.3.3 Built-in Kotlin Migration:**
   - Removed the obsolete `org.jetbrains.kotlin.android` plugin from `build.gradle.kts`, `app/build.gradle.kts`, `core/build.gradle.kts`, `wear/build.gradle.kts`, and `tv/build.gradle.kts`.
   - Removed deprecated temporary flags (`android.builtInKotlin=false`, `android.newDsl=false`) from `gradle.properties`.
   - Migrated `kotlinOptions` to top-level `kotlin { compilerOptions { jvmTarget.set(JvmTarget.JVM_17) } }`.
2. **Gradle 9.5.0 Wrapper & Official Checksum:**
   - Updated `gradle/wrapper/gradle-wrapper.properties` to Gradle `9.5.0` with its official `distributionSha256Sum`.
3. **Android SDK `android-37.0` Detection:**
   - Updated `scripts/build-zura.sh`, `scripts/recover-zura.sh`, and CI workflows (`.github/workflows/ci.yml`, `.github/workflows/release.yml`) to detect and install `platforms;android-37.0` cleanly without re-downloading installed packages.
4. **Robolectric 4.17 on JDK 21 + API 36/37:**
   - Added `unitTests.all { it.jvmArgs("--add-exports=java.base/jdk.internal.access=ALL-UNNAMED") }` in `app`, `core`, `wear`, and `tv` build scripts to resolve `IllegalAccessException` on `SharedSecrets`.
5. **AGP 9.3.3 Lint Fixes:**
   - Resolved all 5 lint errors in `Haptics.kt`, `WrappedSlides.kt`, and `TogetherScreen.kt`, restoring `:app:lintDebug` and `:app:lintVitalRelease` to 0 errors.
6. **Optional Local ABI Filtering (`-PabiFilter`):**
   - Added optional `-PabiFilter=arm64-v8a` / `x86_64` support to `app/build.gradle.kts` (`splits.abi` and `checkTdlibLibraries`) while keeping full multi-ABI (`arm64-v8a`, `armeabi-v7a`, `x86_64` + universal) default for CI.
7. **Build-Tools 37.0.0 `apksigner` Output Parser Fix:**
   - Build-Tools `37.0.0` prints `V2 Signer: certificate SHA-256 digest:` instead of `Signer #1 certificate SHA-256 digest:`. Updated `scripts/verify-zura.py` to accept both formats strictly while requiring exact digest equality with the local release keystore.

---

## Native Compilation Details

### 1. `libopentune_audio.so` (`:core` CMake)
- Built automatically by Gradle via `core/src/main/cpp/CMakeLists.txt` with NDK `27.2.12479018` and CMake `3.22.1` (`-std=c++17`).
- Compiled cleanly for Debug (`arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64`) and Release (`arm64-v8a` packaged into `deliverables/ZURA-arm64.apk`, 390,000 bytes).

### 2. `libtdjsonjava.so` (TDLib 1.8.70 + OpenSSL 3.5.9)
- Built from pinned upstream commits via `third_party/tdlib/build-android.sh`:
  - TDLib: `23383aef218a3123f02b744bfa91bde21056a814` (v1.8.70)
  - OpenSSL: `openssl-3.5.9` (`45e844fa2a14ec92d146bd8f5778ac130b6625fb`)
  - Flags: `ANDROID_API=26`, `c++_static`, `ANDROID_SUPPORT_FLEXIBLE_PAGE_SIZES=ON`, `-Wl,-z,max-page-size=16384` (16 KB page alignment ready).
- Build duration on Intel MacBook Pro (8 GB RAM, `--jobs 2`, solo with emulator stopped): **37m 26s**.
- Output artifact: `third_party/tdlib/out/jniLibs/arm64-v8a/libtdjsonjava.so` (19 MB, SHA-256 `51e32ec80f1753f28b13150f13ae25fc12095154885ad1bbcfe31919eec51773`).
- Verified `third_party/tdlib/java/org/drinkless/tdlib/JsonClient.java` matches TDLib at `23383aef218a3123f02b744bfa91bde21056a814` via `--check-java`.

---

## Conservative 8 GB Intel Mac Build Flags

Because a user's `~/.gradle/gradle.properties` may override project heap/parallel settings, invoke Gradle with explicit safe flags on 8 GB hosts:

```sh
ANDROID_HOME="$HOME/Library/Android/sdk" \
ANDROID_SDK_ROOT="$HOME/Library/Android/sdk" \
GRADLE_USER_HOME="$HOME/.gradle" \
./gradlew :app:assembleRelease \
  --no-daemon --no-parallel --max-workers=2 \
  -Dorg.gradle.jvmargs="-Xmx2560m -XX:MaxMetaspaceSize=640m -Dfile.encoding=UTF-8 -Djava.net.preferIPv4Stack=true" \
  -PrequireTdlib=true -PunsignedRelease=false -PabiFilter=arm64-v8a
```

Both `scripts/build-zura.sh` and `scripts/recover-zura.sh` apply these exact flags automatically and remain idempotent across re-runs.
