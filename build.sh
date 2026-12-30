#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")"
: "${BT:?set BT to absolute Android Build Tools path}"
: "${ANDROID_JAR:?set ANDROID_JAR to absolute android-34/android.jar path}"
: "${KS:?set KS to path of your own keystore}"
: "${KS_PASS:?set KS_PASS as an environment variable}"
mkdir -p build
work=$(mktemp -d "$PWD/build/work.XXXXXXXX")
trap 'rm -rf "$work"' EXIT
mkdir -p "$work/classes" "$work/dex"
"$BT/aapt2" compile --dir res -o "$work/resources.zip"
"$BT/aapt2" link -I "$ANDROID_JAR" --manifest AndroidManifest.xml -A assets -o "$work/app.apk" "$work/resources.zip"
java -m jdk.compiler/com.sun.tools.javac.Main -encoding UTF-8 -source 8 -target 8 -bootclasspath "$BT/core-lambda-stubs.jar:$ANDROID_JAR" -d "$work/classes" src/cn/handleonly/xperia/*.java
"$BT/d8" --min-api 34 --lib "$ANDROID_JAR" --output "$work/dex" "$work"/classes/cn/handleonly/xperia/*.class
(cd "$work/dex"; zip -q -0 "$work/app.apk" classes.dex)
"$BT/zipalign" -f 4 "$work/app.apk" "$work/aligned.apk"
out="$PWD/build/HandleOnly_XQ-CT72_v0.5.1.apk"
"$BT/apksigner" sign --ks "$KS" --ks-pass env:KS_PASS --v1-signing-enabled false --v2-signing-enabled true --v3-signing-enabled true --v4-signing-enabled false --out "$out" "$work/aligned.apk"
"$BT/apksigner" verify --verbose --print-certs "$out"
"$BT/zipalign" -c 4 "$out"
"$BT/aapt2" dump badging "$out" | head -25
