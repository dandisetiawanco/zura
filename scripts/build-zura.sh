#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
export ANDROID_HOME="${ANDROID_HOME:-$HOME/Library/Android/sdk}"
export ANDROID_SDK_ROOT="$ANDROID_HOME"
[[ -s "$ANDROID_HOME/platforms/android-37.0/android.jar" || -s "$ANDROID_HOME/platforms/android-37/android.jar" ]] || { echo "Missing SDK platform 37.0" >&2; exit 1; }
ABI_FILTER_ARGS=()
if [[ -n "${ZURA_ABIS:-}" ]]; then
    IFS=',' read -ra TARGET_ABIS <<< "${ZURA_ABIS// /,}"
    for abi in "${TARGET_ABIS[@]}"; do
        [[ -s "third_party/tdlib/out/jniLibs/$abi/libtdjsonjava.so" ]] || {
            echo "Missing TDLib for $abi. Build third_party/tdlib/build-android.sh --jobs 2 $abi first." >&2
            exit 1
        }
    done
    ABI_FILTER_ARGS=("-PabiFilter=$(IFS=,; echo "${TARGET_ABIS[*]}")")
elif [[ -s "third_party/tdlib/out/jniLibs/arm64-v8a/libtdjsonjava.so" && -s "third_party/tdlib/out/jniLibs/armeabi-v7a/libtdjsonjava.so" && -s "third_party/tdlib/out/jniLibs/x86_64/libtdjsonjava.so" ]]; then
    ABI_FILTER_ARGS=()
elif [[ -s "third_party/tdlib/out/jniLibs/arm64-v8a/libtdjsonjava.so" ]]; then
    ABI_FILTER_ARGS=("-PabiFilter=arm64-v8a")
else
    echo "Missing TDLib for arm64-v8a. Build third_party/tdlib/build-android.sh --jobs 2 arm64-v8a first." >&2
    exit 1
fi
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
GRADLE_OPTS_SAFE="-Xmx2560m -XX:MaxMetaspaceSize=640m -Dfile.encoding=UTF-8 -Djava.net.preferIPv4Stack=true"
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:assembleRelease \
    --no-daemon --no-parallel --max-workers=2 \
    "-Dorg.gradle.jvmargs=$GRADLE_OPTS_SAFE" \
    -PrequireTdlib=true -PunsignedRelease=false -PuniversalOnly=false "${ABI_FILTER_ARGS[@]}"
apk=app/build/outputs/apk/release/app-arm64-v8a-release.apk
python3 scripts/verify-zura.py "$apk"
mkdir -p deliverables
cp "$apk" deliverables/ZURA-arm64.apk
(cd deliverables
 shasum -a 256 ZURA-arm64.apk > ZURA-arm64.apk.sha256
 shasum -a 256 -c ZURA-arm64.apk.sha256
 artifacts=(ZURA-arm64.apk)
 for file in zura.patch DESIGN_TOKENS.json; do
     if [[ -f "$file" ]]; then artifacts+=("$file"); fi
 done
 shasum -a 256 "${artifacts[@]}" > SHA256SUMS.txt
 shasum -a 256 -c SHA256SUMS.txt)
