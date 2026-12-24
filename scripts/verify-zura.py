"""Check the actual release APK, including signer identity and native ELF headers."""
from pathlib import Path
import hashlib
import os
import re
import struct
import subprocess
import sys
import zipfile


def require(ok, message):
    if not ok:
        raise SystemExit(message)


def verify_native(archive):
    require(archive.testzip() is None, "APK entry CRC failure")
    names = archive.namelist()
    require(len(set(names)) == len(names), "Duplicate APK entries")
    libs = {name for name in names if name.startswith("lib/") and name.endswith(".so")}
    for lib in ("libtdjsonjava.so", "libopentune_audio.so"):
        require("lib/arm64-v8a/" + lib in libs, f"Missing ARM64 library: {lib}")
    for name in sorted(libs):
        require(name.startswith("lib/arm64-v8a/"), f"Unexpected ABI: {name}")
        with archive.open(name) as stream:
            header = stream.read(64)
        require(len(header) == 64 and header[:6] == b"\x7fELF\x02\x01"
                and struct.unpack_from("<HH", header, 16) == (3, 183),
                f"Expected a little-endian AArch64 shared object: {name}")
    print(f"Verified {len(libs)} ARM64 shared objects")


def main(apk):
    tools = Path(os.environ["ANDROID_HOME"]) / "build-tools/37.0.0"
    key = Path(os.environ["GRADLE_USER_HOME"]) / "zura-release.keystore"
    require(apk.is_file() and apk.stat().st_size > 0, f"Missing APK: {apk}")
    cert = subprocess.check_output(["keytool", "-exportcert", "-keystore", key,
                                    "-storepass:file", str(key) + ".pass", "-alias", "zura"])
    expected = hashlib.sha256(cert).hexdigest()
    signed = subprocess.check_output([tools/"apksigner", "verify", "--print-certs", apk], text=True)
    signers = re.findall(
        r"^(?:Signer #\d+|V\d+(?:\.\d+)? Signer:) certificate SHA-256 digest: ([0-9a-fA-F]+)$",
        signed,
        re.M,
    )
    require(bool(signers) and set(s.lower() for s in signers) == {expected}, "APK signer differs from local ZURA release key")
    print(f"ZURA release certificate SHA-256: {expected}")
    badging = subprocess.check_output([tools/"aapt2", "dump", "badging", apk], text=True)
    require("package: name='com.ngoprek.zura'" in badging, "Wrong package")
    require("application-label:'ZURA'" in badging, "Wrong app label")
    require("android.permission.REQUEST_INSTALL_PACKAGES" not in badging, "APK requests installer permission")
    require("application-debuggable" not in badging, "Release is debuggable")
    subprocess.run([tools/"zipalign", "-c", "4", apk], check=True)
    with zipfile.ZipFile(apk) as archive:
        verify_native(archive)


if __name__ == "__main__":
    main(Path(sys.argv[1]))
