#!/bin/sh
# Builds and signs build/Day2Day.apk without Gradle.
# Needs (Debian/Ubuntu): apt install default-jdk aapt apksigner zipalign dalvik-exchange android-sdk-platform-23
# Signing: uses ./release.keystore, created on the first build if missing.
# Keep that file and never commit it: Android only installs an update signed with the same key.
set -e
cd "$(dirname "$0")"
PASS="${KEYSTORE_PASS:-day2day-local}"
J=/usr/lib/android-sdk/platforms/android-23/android.jar
rm -rf build && mkdir -p build/classes
javac --release 8 -nowarn -encoding UTF-8 -cp $J -d build/classes src/fr/day2day/journal/*.java
dalvik-exchange --dex --min-sdk-version=24 --output=build/classes.dex build/classes
aapt package -f -M AndroidManifest.xml -S res -A assets -I $J -F build/unsigned.apk
(cd build && aapt add unsigned.apk classes.dex >/dev/null)
zipalign -f -p 4 build/unsigned.apk build/aligned.apk
[ -f release.keystore ] || keytool -genkeypair -keystore release.keystore -storepass "$PASS" -keypass "$PASS" -alias d2d -keyalg RSA -keysize 2048 -validity 10000 -dname CN=Day2Day
apksigner sign --ks release.keystore --ks-pass "pass:$PASS" --out build/Day2Day.apk build/aligned.apk
apksigner verify --print-certs build/Day2Day.apk | head -2
