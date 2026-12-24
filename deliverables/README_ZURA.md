# ZURA by Ngoprek Digital

Android source checkpoint 4634022f on redesign/liquid-edition, based on NepTune 1.2.0. No APK or screenshots yet. The complete source is the parent repository. The verified binary Git patch reproduces the source checkpoint on upstream 2d57701047b37d2a7603f1c5a23bbcd1db2d270c. Do not apply it again to this checkout.

## Rebuild

Run `./scripts/recover-zura.sh` from the project root in macOS Terminal. See BUILD_REPORT.md for required access and details. Keep the debug and release signing keys and their matching password files in a private Gradle home outside the repository. Back them up securely. A replacement signing key will not update an existing ZURA installation.

## Install only after a successful build and device approval

From deliverables, verify the checksum and inspect the device first. Replace SERIAL with the authorized device serial.

```sh
shasum -a 256 -c SHA256SUMS.txt
adb devices -l
adb -s SERIAL shell getprop ro.product.cpu.abilist
adb -s SERIAL shell pm path com.ngoprek.zura
```

Confirm arm64-v8a support and that ZURA is absent. After explicit approval for the selected device, run `adb -s SERIAL install ZURA-arm64.apk`. Stop on a conflicting package or signature. Keep official NepTune and its data intact.

## Attribution

ZURA is a modified build of NepTune. Original authors retain their rights. About contains upstream links, contributors and offline GPL and third-party notices. Keep LICENSE and THIRD_PARTY_NOTICES.md. Include complete corresponding source, build scripts, native sources and required notices with any future distribution. Verify rights for brand assets before publishing. Neither signing material nor provider secrets belong in source packages.
