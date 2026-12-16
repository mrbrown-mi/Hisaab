#!/bin/bash
# Builds signed Android App Bundle (AAB) for Google Play without Gradle.
set -euo pipefail
cd "$(dirname "$0")"
[ -f res/drawable-nodpi/logo.png ] || ./restore-assets.sh
export JAVA_HOME="$HOME/workspace/tools/jdk"
export PATH="$JAVA_HOME/bin:$PATH"
SDK="$HOME/workspace/tools/android-sdk"
BT="$SDK/build-tools/36.0.0"
ANDROID_JAR="$SDK/platforms/android-36/android.jar"
BUNDLETOOL="$HOME/workspace/tools/bundletool.jar"
OUT_DIR="$HOME/workspace/your_files/hisaab-tracker-play-store"
mkdir -p "$OUT_DIR" build/aab/base/manifest build/aab/base/dex
rm -rf build/aab && mkdir -p build/aab/base/manifest build/aab/base/dex
"$BT/aapt2" compile --dir res -o build/compiled.zip
"$BT/aapt2" link --proto-format -o build/aab/base.apk -I "$ANDROID_JAR" --manifest AndroidManifest.xml \
  --min-sdk-version 26 --target-sdk-version 36 --version-code 22 --version-name 3.8 build/compiled.zip
cd build/aab && unzip -q base.apk -d extracted && cd ../..
cp build/aab/extracted/AndroidManifest.xml build/aab/base/manifest/
cp build/aab/extracted/resources.pb build/aab/base/
cp -r build/aab/extracted/res build/aab/base/
cp build/dex/classes.dex build/aab/base/dex/
cd build/aab/base && zip -qr ../base.zip manifest dex res resources.pb && cd ../../..
java -jar "$BUNDLETOOL" build-bundle --modules=build/aab/base.zip --output=build/aab/unsigned.aab --overwrite
PW="$(cat private/keystore-password.txt)"
jarsigner -keystore private/release.keystore -storepass "$PW" -keypass "$PW" \
  -signedjar "$OUT_DIR/Hisaab-3.5.aab" build/aab/unsigned.aab tracker >/dev/null
java -jar "$BUNDLETOOL" validate --bundle="$OUT_DIR/Hisaab-3.5.aab"
echo "Built: $OUT_DIR/Hisaab-3.5.aab"
