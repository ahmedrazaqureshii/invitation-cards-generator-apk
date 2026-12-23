#!/usr/bin/env bash
# Build InvitationCardGenerator.apk without Gradle.
# Needs tools/jdk and tools/android-sdk (platform android-34, build-tools 34.0.0).
set -euo pipefail
cd "$(dirname "$0")"

export JAVA_HOME="$PWD/tools/jdk"
export PATH="$JAVA_HOME/bin:$PATH"

ANDROID_JAR="$PWD/tools/android-sdk/platforms/android-34/android.jar"
BT="$PWD/tools/android-sdk/build-tools/34.0.0"
BUILD="$PWD/build"

rm -rf "$BUILD"
mkdir -p "$BUILD/compiled" "$BUILD/classes" "$BUILD/dex" "$BUILD/gen"

echo "== Compile resources =="
"$BT/aapt2" compile --dir res -o "$BUILD/compiled/res.zip"

echo "== Link APK =="
"$BT/aapt2" link \
  -o "$BUILD/unsigned.apk" \
  -I "$ANDROID_JAR" \
  --manifest AndroidManifest.xml \
  --java "$BUILD/gen" \
  "$BUILD/compiled/res.zip"

echo "== Compile Java =="
find src "$BUILD/gen" -name '*.java' > "$BUILD/sources.txt"
javac -source 8 -target 8 -bootclasspath "$ANDROID_JAR" \
  -d "$BUILD/classes" @"$BUILD/sources.txt"

echo "== Make dex =="
find "$BUILD/classes" -name '*.class' > "$BUILD/classes.txt"
"$BT/d8" --lib "$ANDROID_JAR" --min-api 26 --output "$BUILD/dex" @"$BUILD/classes.txt"

echo "== Add dex to APK =="
cp "$BUILD/unsigned.apk" "$BUILD/with-dex.apk"
(cd "$BUILD/dex" && zip -q "$BUILD/with-dex.apk" classes.dex)

echo "== Align =="
"$BT/zipalign" -p -f 4 "$BUILD/with-dex.apk" "$BUILD/aligned.apk"

# Signing uses your own keystore, never committed to this repo.
# Set KEYSTORE_PATH, KEYSTORE_PASS, KEY_PASS and KEY_ALIAS first.
: "${KEYSTORE_PATH:?Set KEYSTORE_PATH to your keystore file}"
: "${KEYSTORE_PASS:?Set KEYSTORE_PASS}"
: "${KEY_PASS:?Set KEY_PASS}"
: "${KEY_ALIAS:?Set KEY_ALIAS}"

echo "== Sign =="
"$BT/apksigner" sign \
  --ks "$KEYSTORE_PATH" \
  --ks-pass "pass:$KEYSTORE_PASS" \
  --key-pass "pass:$KEY_PASS" \
  --ks-key-alias "$KEY_ALIAS" \
  --out InvitationCardGenerator.apk \
  "$BUILD/aligned.apk"

echo "== Verify =="
"$BT/apksigner" verify --verbose InvitationCardGenerator.apk
"$BT/aapt2" dump badging InvitationCardGenerator.apk | head -5
ls -lh InvitationCardGenerator.apk
