#!/usr/bin/env bash
# Manual, Gradle-free build used to produce the delivered debug APK.
#
# Required environment variables:
#   JAVA_HOME     JRE/JDK 17+ (only the java and keytool launchers are used)
#   BUILD_TOOLS   Android build-tools directory containing aapt2, d8,
#                 zipalign and apksigner (35.0.0 was used)
#   ANDROID_JAR   android.jar from platform android-35
#   ECJ_JAR       Eclipse Compiler for Java jar (3.38.0 was used);
#                 a JDK's javac can be substituted, see README
#
# Output: build/privacy-keyboard-debug.apk (debug-signed, installable)
set -euo pipefail
cd "$(dirname "$0")"

: "${JAVA_HOME:?set JAVA_HOME}"
: "${BUILD_TOOLS:?set BUILD_TOOLS}"
: "${ANDROID_JAR:?set ANDROID_JAR}"
: "${ECJ_JAR:?set ECJ_JAR}"

export PATH="$JAVA_HOME/bin:$PATH"
JAVA="$JAVA_HOME/bin/java"
KEYTOOL="$JAVA_HOME/bin/keytool"
rm -rf build
mkdir -p build/compiled-res build/gen build/classes build/dex

"$BUILD_TOOLS/aapt2" compile --dir app/src/main/res -o build/compiled-res
"$BUILD_TOOLS/aapt2" link \
    -o build/base.apk \
    -I "$ANDROID_JAR" \
    --manifest app/src/main/AndroidManifest.xml \
    --java build/gen \
    --min-sdk-version 26 \
    --target-sdk-version 35 \
    --version-code 30 \
    --version-name 1.29 \
    build/compiled-res/*.flat

find app/src/main/java build/gen -name '*.java' > build/sources.txt
# android.jar must be the boot classpath: it contains its own java.* classes,
# which conflict with the host JRE modules if put on the plain classpath.
"$JAVA" -jar "$ECJ_JAR" \
    -1.8 -encoding UTF-8 \
    -bootclasspath "$ANDROID_JAR:$BUILD_TOOLS/core-lambda-stubs.jar" \
    -d build/classes \
    @build/sources.txt

"$BUILD_TOOLS/d8" \
    --lib "$ANDROID_JAR" \
    --min-api 26 \
    --output build/dex \
    $(find build/classes -name '*.class')

cp build/base.apk build/unsigned.apk
(cd build/dex && zip -q ../unsigned.apk classes.dex)
"$BUILD_TOOLS/zipalign" -f 4 build/unsigned.apk build/aligned.apk

# Set DEBUG_KEYSTORE to reuse an existing debug key (so updates install over
# the previous version); otherwise a fresh one is generated under build/.
KEYSTORE="${DEBUG_KEYSTORE:-build/debug.keystore}"
if [ ! -f "$KEYSTORE" ]; then
    "$KEYTOOL" -genkeypair -v \
        -keystore "$KEYSTORE" \
        -storepass android -keypass android \
        -alias androiddebugkey \
        -keyalg RSA -keysize 2048 -validity 10000 \
        -dname "CN=Android Debug,O=Privacy Keyboard,C=IT"
fi

"$BUILD_TOOLS/apksigner" sign \
    --ks "$KEYSTORE" \
    --ks-pass pass:android \
    --key-pass pass:android \
    --out build/privacy-keyboard-debug.apk \
    build/aligned.apk

"$BUILD_TOOLS/apksigner" verify --verbose build/privacy-keyboard-debug.apk
echo "Built build/privacy-keyboard-debug.apk"
