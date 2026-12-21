"""Check the final Shuo bundle before uploading it to Play Console."""
import argparse
import json
from pathlib import Path
import struct
import subprocess
import xml.etree.ElementTree as ET
import zipfile


def require(condition, reason):
    if not condition:
        raise SystemExit(reason)


def check_elf(name, data):
    # Android ships little-endian ELF binaries. Check p_align for every PT_LOAD.
    require(data[:4] == b"\x7fELF" and data[5] == 1, f"Unexpected ELF header in {name}")
    wide = data[4] == 2
    word = "<Q" if wide else "<I"
    start, = struct.unpack_from(word, data, 32 if wide else 28)
    stride, count = struct.unpack_from("<HH", data, 54 if wide else 42)
    loads = []
    for i in range(count):
        offset = start + i * stride
        if struct.unpack_from("<I", data, offset)[0] == 1:
            loads.append(struct.unpack_from(word, data, offset + (48 if wide else 28))[0])
    require(loads and min(loads) >= 16384, f"Check 16 KB alignment of {name}")


parser = argparse.ArgumentParser(description=__doc__)
parser.add_argument("bundletool", type=Path, help="Path to the official bundletool-all JAR")
parser.add_argument("bundle", nargs="?", type=Path,
                    default="app/build/outputs/bundle/playRelease/app-play-release.aab")
args = parser.parse_args()


def run(*command):
    return subprocess.check_output(["java", "-jar", args.bundletool, *command,
                                    f"--bundle={args.bundle}"])


run("validate")
manifest = ET.fromstring(run("dump", "manifest"))
android = "{http://schemas.android.com/apk/res/android}"
package = "com.shuo.travel"
require(manifest.get("package") == package, "Unexpected application ID")
require(int(manifest.find("uses-sdk").get(android + "targetSdkVersion")) >= 36,
        "Shuo must target API 36 or newer")
app = manifest.find("application")
require(app.get(android + "debuggable", "false") == "false", "Debug bundle")
for item in manifest:
    if item.tag.startswith("uses-permission"):
        permission = item.get(android + "name")
        require(permission == package + ".DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION",
                f"Unexpected Play permission: {permission}")
for provider in app.findall("provider"):
    require(provider.get(android + "authorities") != package + ".updates", "APK update provider")
config = json.loads(run("dump", "config"))["optimizations"]
require(any(s["value"] == "LANGUAGE" and s.get("negate")
            for s in config["splitsConfig"]["splitDimension"]), "Language split enabled")
require(config["uncompressNativeLibraries"]["alignment"] == "PAGE_ALIGNMENT_16K",
        "Native libraries need 16 KB ZIP alignment")
with zipfile.ZipFile(args.bundle) as bundle:
    for name in bundle.namelist():
        if name.endswith(".so"):
            check_elf(name, bundle.read(name))
        elif name.endswith(".dex"):
            dex = bundle.read(name)
            for marker in (b"api.github.com/repos/", b"android.settings.MANAGE_UNKNOWN_APP_SOURCES",
                           b"application/vnd.android.package-archive"):
                require(marker not in dex, f"Possible updater in {name}: {marker!r}")
print("Play bundle checks passed for", package, manifest.get(android + "versionName"))
