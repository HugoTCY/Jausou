#!/usr/bin/env bash
# 建立 Android APK。用法：
#   ANDROID_HOME=… KEYSTORE=jausou.jks KEYPASS=… android/build.sh 輸出.apk [--debug]
# 需要 Android SDK（platforms;android-35、build-tools;35.0.0）、JDK 17 或以上和 npm。
set -euo pipefail
cd "$(dirname "$0")"
OUT=$(realpath -m "$1"); DEBUG=${2:+--debug-mode}
T="$ANDROID_HOME/build-tools/35.0.0"; JAR="$ANDROID_HOME/platforms/android-35/android.jar"
CODE=${VERSION_CODE:-$(git rev-list --count HEAD)}; NAME=${VERSION_NAME:-1.0.$CODE}
B=$(mktemp -d); trap 'rm -rf "$B"' EXIT
mkdir -p "$B"/{www,res,gen,cls,dex,npm}

# 網頁檔案；Google Fonts 改為 app 內的同一款字型
cp ../index.html ../manifest.json ../vue-3.3.4.js ../icon-*.png "$B/www/"; cp -r ../firebase-* "$B/www/"
(cd "$B/npm" && npm pack --silent @fontsource-variable/noto-sans-hk@5 >/dev/null && tar xzf ./*.tgz)
F="$B/npm/package"; mkdir "$B/www/files"
sed "s/'Noto Sans HK Variable'/'Noto Sans HK'/" "$F/index.css" > "$B/www/fonts.css"
cp "$F"/files/*-wght-normal.woff2 "$B/www/files/"; cp "$F/LICENSE" "$B/www/files/"
sed -i '/fonts\.gstatic\.com/d; s#<link rel="stylesheet" href="https://fonts.googleapis.com[^"]*">#<link rel="stylesheet" href="fonts.css">#' "$B/www/index.html"
grep -q 'href="fonts.css"' "$B/www/index.html"
if grep -q 'fonts\.g' "$B/www/index.html"; then echo '仍有外部字型連結' >&2; exit 1; fi

cp -r res/. "$B/res/"; mkdir -p "$B/res/drawable-nodpi"; cp ../icon-maskable-512.png "$B/res/drawable-nodpi/icon_art.png"
mkdir "$B/assets"; mv "$B/www" "$B/assets/www"
"$T/aapt2" compile --dir "$B/res" -o "$B/res.zip"
"$T/aapt2" link -o "$B/a.apk" -I "$JAR" --manifest AndroidManifest.xml -A "$B/assets" --java "$B/gen" --min-sdk-version 26 --target-sdk-version 34 \
  --version-code "$CODE" --version-name "$NAME" $DEBUG "$B/res.zip"
javac -nowarn -Xlint:-options --release 11 -encoding UTF-8 -cp "$JAR" -d "$B/cls" $(find src "$B/gen" -name '*.java')
"$T/d8" --release --min-api 26 --lib "$JAR" --output "$B/dex" $(find "$B/cls" -name '*.class')
(cd "$B/dex" && zip -q "$B/a.apk" classes.dex)
"$T/zipalign" -f -p 4 "$B/a.apk" "$B/b.apk"
"$T/apksigner" sign --ks "$KEYSTORE" --ks-pass env:KEYPASS --out "$OUT" "$B/b.apk"; rm -f "$OUT.idsig"
echo "$OUT  $NAME ($CODE)"
