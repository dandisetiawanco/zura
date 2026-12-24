#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
export ANDROID_HOME="${ANDROID_HOME:-$HOME/Library/Android/sdk}"
tools="$ANDROID_HOME/build-tools/37.0.0"
[[ -f "$ANDROID_HOME/platforms/android-37/android.jar" ]] || { echo "Missing SDK platform 37" >&2; exit 1; }
[[ -s third_party/tdlib/out/jniLibs/arm64-v8a/libtdjsonjava.so ]] || {
    echo "Build third_party/tdlib/build-android.sh --jobs 2 arm64-v8a first" >&2
    exit 1
}
export GRADLE_USER_HOME="${GRADLE_USER_HOME:-$HOME/.gradle}"
key="$GRADLE_USER_HOME/neptune-liquid-debug.keystore"
if [[ ! -e "$key" ]]; then
    (umask 077
     mkdir -p "$GRADLE_USER_HOME"
     [[ ! -e "$key.pass" ]] || { echo "Restore the matching keystore before continuing" >&2; exit 1; }
     openssl rand -hex 32 > "$key.pass"
     keytool -genkeypair -keystore "$key" -storepass:file "$key.pass" -keypass:file "$key.pass" -alias androiddebugkey \
       -keyalg RSA -keysize 3072 -validity 10000 -dname "CN=NepTune Liquid Local Debug")
fi
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug --no-daemon --max-workers=2
apk=app/build/outputs/apk/debug/app-arm64-v8a-debug.apk
"$tools/apksigner" verify "$apk"
badging=$("$tools/aapt2" dump badging "$apk")
grep -q "^package: name='com.opentune.liquid'" <<<"$badging"
grep -q "^native-code: 'arm64-v8a' *$" <<<"$badging"
unzip -Z1 "$apk" | grep -Fx 'lib/arm64-v8a/libtdjsonjava.so'
mkdir -p deliverables
cp "$apk" deliverables/NepTune-Liquid-arm64.apk
(cd deliverables && shasum -a 256 NepTune-Liquid-arm64.apk > SHA256SUMS.txt)
