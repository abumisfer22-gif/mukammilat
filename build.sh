#!/usr/bin/env bash
# Builds Mukammilat.apk without Gradle, using the Android SDK command-line tools.
set -euo pipefail
SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-/opt/android}}"
BT="$SDK/build-tools/35.0.0"; PJ="$SDK/platforms/android-35/android.jar"
rm -rf build && mkdir -p build/classes build/dex build/assets && cp -r index.html img build/assets/
"$BT/aapt2" compile --dir res -o build/res.zip
"$BT/aapt2" link -o build/unsigned.apk -I "$PJ" --manifest AndroidManifest.xml -A build/assets \
  --java build/gen build/res.zip --auto-add-overlay \
  --version-code "${VERSION_CODE:-1}" --version-name "${VERSION_NAME:-1.0}"
javac -source 8 -target 8 -nowarn -classpath "$PJ" -d build/classes \
  $(find src build/gen -name '*.java')
"$BT/d8" --min-api 24 --lib "$PJ" --output build/dex $(find build/classes -name '*.class')
(cd build/dex && zip -q ../unsigned.apk classes.dex)
"$BT/zipalign" -f -p 4 build/unsigned.apk build/aligned.apk
KS="${KEYSTORE:-signing/release.jks}"; PASS="${KEYSTORE_PASSWORD:-android}"
if [ ! -f "$KS" ]; then
  keytool -genkeypair -keystore "$KS" -alias app -keyalg RSA -keysize 2048 -validity 10000 \
    -storepass "$PASS" -keypass "$PASS" -dname "CN=Mukammilat"
fi
"$BT/apksigner" sign --ks "$KS" --ks-pass "pass:$PASS" --out Mukammilat.apk build/aligned.apk
"$BT/apksigner" verify Mukammilat.apk && echo "Built Mukammilat.apk"
