#!/bin/bash
set -e
export JAVA_HOME=$HOME/workspace/tools/jdk-17.0.21.1+2
export PATH=$JAVA_HOME/bin:$PATH
SDK=$HOME/workspace/tools/android-sdk
BT=$SDK/build-tools/34.0.0
AJ=$SDK/platforms/android-34/android.jar
cd $HOME/workspace/prayer-apk-v2
rm -rf build && mkdir -p build/gen build/classes build/dex
$BT/aapt2 compile --dir app/res -o build/res.zip
$BT/aapt2 link -o build/unsigned.apk -I $AJ --manifest app/AndroidManifest.xml \
  --java build/gen -A app/assets --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 2 --version-name 2.0 build/res.zip
find app/src build/gen -name '*.java' > build/sources.txt
javac -encoding UTF-8 -source 17 -target 17 -cp $AJ -d build/classes @build/sources.txt
$BT/d8 --lib $AJ --min-api 26 --output build/dex $(find build/classes -name '*.class')
cd build && zip -q unsigned.apk -j dex/classes.dex && cd ..
$BT/zipalign -f -p 4 build/unsigned.apk build/aligned.apk
if [ ! -f keystore.jks ]; then
  keytool -genkeypair -keystore keystore.jks -alias peso -keyalg RSA -keysize 2048 \
    -validity 10000 -storepass peso1234 -keypass peso1234 \
    -dname "CN=Peso Prayer, O=Peso, C=EG" >/dev/null 2>&1
fi
$BT/apksigner sign --ks keystore.jks --ks-pass pass:peso1234 --key-pass pass:peso1234 \
  --out $HOME/workspace/your_files/prayer-app/peso-prayer-v2.apk build/aligned.apk
echo BUILD_OK
