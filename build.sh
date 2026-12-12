#!/bin/bash
set -euo pipefail
# Restore binary icon/logo assets if missing (GitHub text-only upload)
if [ ! -f res/mipmap-mdpi/ic_launcher.png ] && [ -f restore-assets.sh ]; then
  sh restore-assets.sh
fi

cd "$(dirname "$0")"
export JAVA_HOME="$HOME/workspace/tools/jdk"
export PATH="$JAVA_HOME/bin:$PATH"
SDK="$HOME/workspace/tools/android-sdk"
BT="$SDK/build-tools/34.0.0"
ANDROID_JAR="$SDK/platforms/android-34/android.jar"
rm -rf build && mkdir -p build/gen build/classes build/dex
"$BT/aapt2" compile --dir res -o build/compiled.zip
"$BT/aapt2" link -o build/unsigned.apk -I "$ANDROID_JAR" --manifest AndroidManifest.xml --java build/gen \
  --min-sdk-version 26 --target-sdk-version 34 --version-code 13 --version-name 2.9 build/compiled.zip
find src build/gen -name '*.java' > build/sources.txt
javac -encoding UTF-8 -source 8 -target 8 -bootclasspath "$ANDROID_JAR" -d build/classes @build/sources.txt
"$BT/d8" --lib "$ANDROID_JAR" --min-api 26 --output build/dex $(find build/classes -name '*.class')
cd build/dex && zip -q ../unsigned.apk classes.dex && cd ../..
"$BT/zipalign" -f 4 build/unsigned.apk build/aligned.apk
if [ ! -f private/release.keystore ]; then
  mkdir -p private
  if [ ! -f private/keystore-password.txt ]; then
    python3 -c "import secrets,string; print(''.join(secrets.choice(string.ascii_letters+string.digits) for _ in range(24)))" > private/keystore-password.txt
    chmod 600 private/keystore-password.txt
  fi
  keytool -genkeypair -keystore private/release.keystore -alias tracker -keyalg RSA -keysize 2048 -validity 10000 \
    -storepass "$(cat private/keystore-password.txt)" -keypass "$(cat private/keystore-password.txt)" \
    -dname "CN=Daily Expense Tracker, O=Personal, C=SA"
fi
"$BT/apksigner" sign --ks private/release.keystore --ks-key-alias tracker \
  --ks-pass "file:private/keystore-password.txt" \
  --out build/HisaabTracker.apk build/aligned.apk
mkdir -p "$HOME/workspace/your_files/daily-expense-tracker-apk"
cp build/HisaabTracker.apk "$HOME/workspace/your_files/daily-expense-tracker-apk/HisaabTracker.apk"
cp build/HisaabTracker.apk "$HOME/workspace/your_files/daily-expense-tracker-apk/DailyExpenseTracker.apk"
echo "Built: $HOME/workspace/your_files/daily-expense-tracker-apk/HisaabTracker.apk"
