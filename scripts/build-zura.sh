#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
export ANDROID_HOME="${ANDROID_HOME:-$HOME/Library/Android/sdk}"
tools="$ANDROID_HOME/build-tools/37.0.0"
[[ -f "$ANDROID_HOME/platforms/android-37/android.jar" ]] || { echo "Missing SDK platform 37" >&2; exit 1; }
for abi in arm64-v8a armeabi-v7a x86_64; do
    [[ -s "third_party/tdlib/out/jniLibs/$abi/libtdjsonjava.so" ]] || {
        echo "Missing TDLib for $abi. Build third_party/tdlib/build-android.sh --jobs 2 first." >&2
        exit 1
    }
done
export GRADLE_USER_HOME="${GRADLE_USER_HOME:-$HOME/.gradle}"
provision_key() {
    local key="$GRADLE_USER_HOME/zura-$1.keystore"
    if [[ -e "$key" || -e "$key.pass" ]]; then
        [[ -s "$key" && -s "$key.pass" ]] || { echo "Restore the matching local $1 signing files" >&2; exit 1; }
        return
    fi
    (umask 077
     mkdir -p "$GRADLE_USER_HOME"
     openssl rand -hex 32 > "$key.pass"
     keytool -genkeypair -keystore "$key" -storepass:file "$key.pass" -keypass:file "$key.pass" -alias "$2" \
       -keyalg RSA -keysize 3072 -validity 10000 -dname "CN=ZURA Local $1")
}
provision_key debug androiddebugkey
provision_key release zura
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:assembleRelease --no-daemon --max-workers=2 -PrequireTdlib=true -PunsignedRelease=false -PuniversalOnly=false
apk=app/build/outputs/apk/release/app-arm64-v8a-release.apk
"$tools/apksigner" verify "$apk"
badging=$("$tools/aapt2" dump badging "$apk")
grep -Fq "package: name='com.ngoprek.zura'" <<<"$badging"
grep -q "^native-code: 'arm64-v8a' *$" <<<"$badging"
unzip -Z1 "$apk" | grep -Fx 'lib/arm64-v8a/libtdjsonjava.so'
mkdir -p deliverables
if [[ -e deliverables/ZURA-arm64.apk ]]; then
    cmp -s "$apk" deliverables/ZURA-arm64.apk || { echo "Archive the previous ZURA APK before packaging." >&2; exit 1; }
else
    cp "$apk" deliverables/ZURA-arm64.apk
fi
(cd deliverables
 artifacts=(ZURA-arm64.apk)
 for file in zura.patch DESIGN_TOKENS.json; do
     if [[ -f "$file" ]]; then artifacts+=("$file"); fi
 done
 shasum -a 256 "${artifacts[@]}" > SHA256SUMS.txt)
