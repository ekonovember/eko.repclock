#!/usr/bin/env bash
# Builds the APK without Gradle: aapt2 -> javac -> d8 -> zipalign -> apksigner.
# Usage: ./build.sh            build build/eko.repclock.apk
#        ./build.sh install    build, install on the connected phone (adb) and launch
#
# Signing, first match wins:
#   1. KEYSTORE + KS_PASS + KEY_ALIAS from the environment (CI release builds),
#   2. ~/.config/eko.repclock/signing.env (the release key on the maintainer's machine),
#   3. ~/.android/debug.keystore (any other machine; such an APK won't update the installed app).
set -euo pipefail
cd "$(dirname "$0")"

SDK=${ANDROID_SDK_ROOT:-${ANDROID_HOME:-$HOME/Android/Sdk}}
BT=$SDK/build-tools/34.0.0
JAR=$SDK/platforms/android-34/android.jar
# d8 from build-tools 34 crashes on classes produced by javac 21; the cmdline-tools one works.
D8=${D8:-$SDK/cmdline-tools/latest/bin/d8}
[ -x "$D8" ] || { echo "missing $D8 — install the SDK package cmdline-tools;latest" >&2; exit 1; }
OUT=build/eko.repclock.apk
SIGNING_ENV=$HOME/.config/eko.repclock/signing.env
if [ -z "${KEYSTORE:-}" ] && [ -f "$SIGNING_ENV" ]; then
  # shellcheck disable=SC1090
  . "$SIGNING_ENV"
fi
if [ -n "${KEYSTORE:-}" ]; then
  KS=$KEYSTORE; : "${KS_PASS:?KS_PASS not set}"; : "${KEY_ALIAS:?KEY_ALIAS not set}"
else
  KS=$HOME/.android/debug.keystore; KS_PASS=android; KEY_ALIAS=androiddebugkey
  echo "warning: signing with the debug key — this APK will not update the release build" >&2
fi

rm -rf build && mkdir -p build/classes build/dex
"$BT/aapt2" compile --dir res -o build/res.zip
"$BT/aapt2" link -o build/base.apk --manifest AndroidManifest.xml -I "$JAR" build/res.zip --auto-add-overlay
javac --release 11 -Werror -Xlint:all,-options -d build/classes -classpath "$JAR" $(find src -name '*.java')
"$D8" --release --min-api 26 --lib "$JAR" --output build/dex $(find build/classes -name '*.class')
cp build/base.apk build/unsigned.apk && (cd build/dex && zip -q ../unsigned.apk classes.dex)
"$BT/zipalign" -f 4 build/unsigned.apk build/aligned.apk

if [ ! -f "$KS" ] && [ "$KEY_ALIAS" = androiddebugkey ]; then
  mkdir -p "$(dirname "$KS")"
  keytool -genkeypair -keystore "$KS" -storepass android -keypass android -alias androiddebugkey \
    -keyalg RSA -validity 10000 -dname "CN=Android Debug,O=Android,C=US" >/dev/null 2>&1
fi
export KS_PASS
"$BT/apksigner" sign --ks "$KS" --ks-key-alias "$KEY_ALIAS" --ks-pass env:KS_PASS --key-pass env:KS_PASS \
  --out "$OUT" build/aligned.apk
echo "built: $(pwd)/$OUT"

if [ "${1:-}" = install ]; then
  adb install -r "$OUT"
  adb shell monkey -p pl.eko.repclock -c android.intent.category.LAUNCHER 1 >/dev/null
fi
