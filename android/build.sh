#!/bin/bash
# 설치 파일(APK) 만들기. 우분투: apt install aapt libandroid-23-java apksigner zipalign dalvik-exchange
# 사용: build.sh <key.jks 경로> [seed.json 경로]   (둘 다 저장소에 올리지 말 것)
set -e; KEY=$(realpath "$1"); SEED=${2:+$(realpath "$2")}; cd "$(dirname "$0")"; J=/usr/lib/android-sdk/platforms/android-23/android.jar
rm -rf o; mkdir -p o/c o/gen o/as; cp ../index.html ../version.txt o/as/; [ -z "$SEED" ] || cp "$SEED" o/as/seed.json
aapt package -f -m -J o/gen -M AndroidManifest.xml -S res -A o/as -I $J -0 arsc -F o/a.apk
javac -nowarn -source 8 -target 8 -encoding UTF-8 -bootclasspath $J -d o/c o/gen/kr/gym/note/R.java src/kr/gym/note/*.java
dalvik-exchange --dex --min-sdk-version=26 --output=o/classes.dex o/c
(cd o && aapt add a.apk classes.dex); zipalign -f 4 o/a.apk o/b.apk
apksigner sign --ks "$KEY" --ks-pass pass:healthnote --out o/health-note.apk o/b.apk; apksigner verify o/health-note.apk; zipalign -c 4 o/health-note.apk; echo OK
