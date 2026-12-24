# Build blocked before compilation

Debug assembly, app unit tests, lint and release assembly each exited 1 while resolving services.gradle.org for Gradle 8.11.1. Logs are under logs/. No Gradle tasks executed. Local Gradle 9.5.0 was used only for its bundled Kotlin parser and JVM compiler. No SDK or dependency downgrade was made.

Installed on this Intel Mac are Java 21.0.13, Build Tools 37.0.0, CMake 3.22.1, SDK platforms 36 and 36.1, NDK 28.2.13676358 and host tools. Platform 37, NDK 27.2.12479018, the Gradle 8.11.1 distribution and TDLib binaries are absent. The helper stopped at its SDK preflight before generating keys. No APK exists.

## Recovery commands

Use a session with DNS and outbound HTTPS to official Android, Gradle, dependency and upstream native Git hosts. SDK installation needs write permission to the SDK. Gradle needs a private writable user home. This session disallows sandbox escalation. No write access to ~/Developer is needed. From the existing checkout use:

```sh
cd "$HOME/Documents/neptune/NepTune-Liquid"
export JAVA_HOME="$(/usr/libexec/java_home -v 21)"
export ANDROID_HOME="$HOME/Library/Android/sdk"
export ANDROID_SDK_ROOT="$ANDROID_HOME"
export PATH="$ANDROID_HOME/cmake/3.22.1/bin:$ANDROID_HOME/platform-tools:$PATH"
export GRADLE_USER_HOME="$HOME/.gradle"
"$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager" --sdk_root="$ANDROID_HOME" "platforms;android-37" "ndk;27.2.12479018"
./gradlew --version
python3 scripts/check-zura.py
third_party/tdlib/build-android.sh --jobs 2
scripts/build-zura.sh
```

Review any SDK license prompt. The pinned TDLib script needs Git, CMake, make, Perl, PHP, gperf and C/C++ tools. It builds all three upstream ABIs. The packaging helper provisions separate local debug and release keys when absent, runs the tasks below, verifies the signature, application ID, ABI and TDLib entry, then writes deliverables/ZURA-arm64.apk and refreshes checksums. The helper has not run end to end. No upstream keys are used.

```sh
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:assembleRelease --no-daemon --max-workers=2 -PrequireTdlib=true -PunsignedRelease=false -PuniversalOnly=false
```

ADB requires permission to bind its local listener and access an authorized physical device. Run `adb start-server` and `adb devices -l` in an environment with those permissions. Installation requires separate approval.
