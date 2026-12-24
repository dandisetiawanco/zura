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
[[ -x "$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager" ]] || { echo "Missing Android SDK command-line tools" >&2; exit 1; }
./gradlew --version
packages=()
[[ -s "$ANDROID_HOME/platforms/android-37/android.jar" ]] || packages+=("platforms;android-37")
[[ -s "$ANDROID_HOME/ndk/27.2.12479018/source.properties" ]] || packages+=("ndk;27.2.12479018")
[[ -x "$ANDROID_HOME/cmake/3.22.1/bin/cmake" ]] || packages+=("cmake;3.22.1")
[[ -x "$ANDROID_HOME/build-tools/37.0.0/apksigner" ]] || packages+=("build-tools;37.0.0")
if (( ${#packages[@]} )); then
    "$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager" --sdk_root="$ANDROID_HOME" "${packages[@]}"
fi
# Catch plugin, dependency and Kotlin failures before the long native build.
./gradlew :app:compileDebugKotlin --max-workers=2 --no-daemon
# The upstream builder resets its own source trees. Never point it at a reused checkout.
work="$(mktemp -d "$PWD/third_party/tdlib/.work-zura.XXXXXXXX")"
echo "Isolated native scratch directory: $work"
third_party/tdlib/build-android.sh --jobs 1 --work "$work"
scripts/build-zura.sh
if command -v adb >/dev/null; then
    adb devices -l || echo "ADB unavailable. Device testing remains pending." >&2
fi
