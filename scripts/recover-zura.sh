#!/usr/bin/env bash
# Run locally from the checked-out project. No device installation or publication.
set -euo pipefail
cd "$(dirname "$0")/.."
export ANDROID_HOME="${ANDROID_HOME:-$HOME/Library/Android/sdk}"
export ANDROID_SDK_ROOT="$ANDROID_HOME"
export CMAKE_BUILD_PARALLEL_LEVEL=2
export GRADLE_USER_HOME="${GRADLE_USER_HOME:-$HOME/.gradle}"
if [[ "$(uname -s)" == Darwin ]]; then
    JAVA_HOME="$(/usr/libexec/java_home -v 21)"
    export JAVA_HOME
fi
export PATH="${JAVA_HOME:?Set JAVA_HOME}/bin:$ANDROID_HOME/cmake/3.22.1/bin:$ANDROID_HOME/platform-tools:$PATH"
for tool in java keytool git python3 make perl php gperf cc c++ shasum openssl; do
    command -v "$tool" >/dev/null || { echo "Missing host tool: $tool" >&2; exit 1; }
done
python3 scripts/check-zura.py
SDK_BIN="$ANDROID_HOME/cmdline-tools/latest/bin"
[[ -x "$SDK_BIN/android" || -x "$SDK_BIN/sdkmanager" ]] || { echo "Missing Android SDK command-line tools" >&2; exit 1; }
./gradlew --version
packages=()
[[ -s "$ANDROID_HOME/platforms/android-37.0/android.jar" ]] || packages+=("platforms;android-37.0")
[[ -s "$ANDROID_HOME/ndk/27.2.12479018/source.properties" ]] || packages+=("ndk;27.2.12479018")
[[ -x "$ANDROID_HOME/cmake/3.22.1/bin/cmake" ]] || packages+=("cmake;3.22.1")
[[ -x "$ANDROID_HOME/build-tools/37.0.0/apksigner" ]] || packages+=("build-tools;37.0.0")
if (( ${#packages[@]} )); then
    if [[ -x "$SDK_BIN/android" ]]; then
        cli_pkgs=()
        for p in "${packages[@]}"; do cli_pkgs+=("${p//;//}"); done
        "$SDK_BIN/android" --sdk="$ANDROID_HOME" sdk install "${cli_pkgs[@]}"
    else
        "$SDK_BIN/sdkmanager" --sdk_root="$ANDROID_HOME" "${packages[@]}"
    fi
fi
# Catch plugin, dependency and Kotlin failures before the long native build.
GRADLE_OPTS_SAFE="-Xmx2560m -XX:MaxMetaspaceSize=640m -Dfile.encoding=UTF-8 -Djava.net.preferIPv4Stack=true"
./gradlew :app:compileDebugKotlin --no-daemon --no-parallel --max-workers=2 "-Dorg.gradle.jvmargs=$GRADLE_OPTS_SAFE"
# Use the gitignored default work directory so TDLib/OpenSSL sources are fetched once and reused idempotently.
work="$PWD/third_party/tdlib/.work"
mkdir -p "$work"
echo "TDLib native build directory: $work"
IFS=',' read -ra tdlib_abis <<< "${ZURA_ABIS:-arm64-v8a}"
third_party/tdlib/build-android.sh --jobs "${ZURA_TDLIB_JOBS:-2}" --work "$work" "${tdlib_abis[@]}"
scripts/build-zura.sh
if command -v adb >/dev/null; then
    adb devices -l || echo "ADB unavailable. Device testing remains pending." >&2
fi
