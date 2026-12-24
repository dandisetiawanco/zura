# ZURA build recovery · source 4634022f

No APK was built. The macOS host is Intel x86_64 on 15.8.4 with Temurin 21.0.13.1, CMake 3.22.1, SDK Build Tools 37.0.0 and the TDLib host tools. The native builder supports darwin-x86_64. Gradle is limited to two workers, in-process Kotlin and a 2304 MiB heap. The recovery helper uses one TDLib job.

## Exact local command

Run in a normal macOS Terminal with outbound DNS/HTTPS and write access to the Android SDK, Gradle user home and existing checkout.

```sh
cd "$HOME/Documents/neptune/NepTune-Liquid" && ./scripts/recover-zura.sh
```

Review SDK licenses when prompted. The script uses the existing Gradle user home or ~/.gradle. Keep the local signing files and matching password files there private and backed up. No root access, Git push, installation or device changes are requested.

The helper checks prerequisites, fetches the pinned Gradle distribution, installs only missing SDK packages, checks Kotlin compilation, builds the pinned native dependencies for all three upstream ABIs in an isolated scratch directory, then runs scripts/build-zura.sh. On this Mac the missing SDK command is:

```sh
"$HOME/Library/Android/sdk/cmdline-tools/latest/bin/sdkmanager" --sdk_root="$HOME/Library/Android/sdk" "platforms;android-37" "ndk;27.2.12479018"
```

The Gradle wrapper checks the binary ZIP against [Gradle's official 8.11.1 checksum](https://gradle.org/release-checksums/). The build helper provisions separate local debug and release keys if absent. It runs :app:assembleDebug, :app:testDebugUnitTest, :app:lintDebug and :app:assembleRelease. Deployment requires a signed release, matching local release certificate, correct package and label, non-debuggable manifest, ZIP integrity and alignment, and ARM64 ELF libraries including TDLib and opentune_audio. On success the output is deliverables/ZURA-arm64.apk. The helper prints its SHA-256 and lists ADB devices without installing. See README_ZURA.md for approval and installation steps.

## Observed blockers

- The Gradle 8.11.1 partial ZIP is zero bytes. Only 9.5.0 is cached. DNS failed for services.gradle.org, dl.google.com, github.com and repo.maven.apache.org. All four task attempts exited 1 in the wrapper before configuration. Their logs match the files under logs/.
- Installed platforms are 36 and 36.1. NDK 28.2.13676358 is installed. No compatible substitute was used. The two builders independently stopped at missing platform 37 and missing NDK 27.2.12479018. TDLib libraries are absent.
- This session disallows sandbox escalation and writes to the external SDK. ADB failed to bind the local listener with Operation not permitted. In Terminal retry with adb start-server and adb devices -l. Device presence is unknown.
- The recovery command itself reached the Gradle download and stopped on DNS. No end-to-end build, provider sign-in, installation, screenshots, performance measurements or runtime QA occurred.
