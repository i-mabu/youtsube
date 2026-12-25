#!/usr/bin/env bash
# 🏗️ ようつべ - オフライン手動ビルド
# Gradle/AGP を使わず、aapt2 + kotlinc + R8/D8 で APK を作る（yoru-clock と同方式）。
# 依存ライブラリは無し（Android 標準 View + Kotlin 標準ライブラリのみ）のため、
# Compose 版より工程が少ない。
#
# 💡 必要環境: JDK 21 (~/workspace/tools/jdk21 等)、Kotlin 2.0.21
#           (tools/kotlin-env.sh が解決)、Android SDK (platforms;android-34 /
#           build-tools;34.0.0、ANDROID_SDK_ROOT / ANDROID_HOME で上書き可)
set -euo pipefail
cd "$(dirname "$0")"
export LANG="${LANG:-C.UTF-8}" LC_ALL="${LC_ALL:-C.UTF-8}"
# ⚙️ JAVA_HOMEが未設定・無効なら共有JDK、次にPATH上のjavaへ退避する
if [ ! -x "${JAVA_HOME:-}/bin/java" ]; then
    if [ -x "$HOME/workspace/tools/jdk21/bin/java" ]; then
        JAVA_HOME="$HOME/workspace/tools/jdk21"
    elif [ -x "$HOME/workspace/tools/jdk-21/bin/java" ]; then
        JAVA_HOME="$HOME/workspace/tools/jdk-21"
    elif command -v java >/dev/null 2>&1; then
        JAVA_HOME="$(dirname "$(dirname "$(readlink -f "$(command -v java)")")")"
    fi
    export JAVA_HOME
fi
export PATH="$JAVA_HOME/bin:$PATH"

. "$(dirname "$0")/tools/kotlin-env.sh"

SDK="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-$HOME/workspace/tools/android/sdk}}"
BUILD_TOOLS="$SDK/build-tools/34.0.0"
ANDROID_JAR="$SDK/platforms/android-34/android.jar"
[ -f "$ANDROID_JAR" ] || { echo "android.jar が見つかりません: $ANDROID_JAR" >&2; exit 1; }
[ -x "$BUILD_TOOLS/aapt2" ] || { echo "aapt2 が見つかりません: $BUILD_TOOLS" >&2; exit 1; }

JAVAC="$JAVA_HOME/bin/javac"
KEYTOOL="$JAVA_HOME/bin/keytool"
command -v "$JAVAC" >/dev/null 2>&1 || JAVAC=javac
command -v "$KEYTOOL" >/dev/null 2>&1 || KEYTOOL=keytool

R8_JAR="tools/r8-8.7.18.jar"
[ -f "$R8_JAR" ] || { echo "R8 jar がありません: $R8_JAR" >&2; exit 1; }

WORK=build/manual
rm -rf "$WORK"
mkdir -p "$WORK/gen" "$WORK/classes" "$WORK/dex" "$WORK/libres"

echo "[1/5] aapt2 compile"
"$BUILD_TOOLS/aapt2" compile --dir app/src/main/res -o "$WORK/libres/app.zip"

echo "[2/5] aapt2 link"
sed 's|<manifest xmlns:android="http://schemas.android.com/apk/res/android"|<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="jp.mabu.youtsube"|' \
  app/src/main/AndroidManifest.xml > "$WORK/AndroidManifest.xml"
"$BUILD_TOOLS/aapt2" link -o "$WORK/app-unsigned.apk" -I "$ANDROID_JAR" \
  --manifest "$WORK/AndroidManifest.xml" "$WORK/libres/app.zip" \
  --java "$WORK/gen" --auto-add-overlay \
  --min-sdk-version 26 --target-sdk-version 34

echo "[3/5] kotlinc"
APP_SOURCES=()
while IFS= read -r file; do APP_SOURCES+=("$file"); done < <(find app/src/main/java -name '*.kt' | sort)
GENERATED_SOURCES=()
while IFS= read -r file; do GENERATED_SOURCES+=("$file"); done < <(find "$WORK/gen" -name '*.java' | sort)
kotlin_compile "$WORK/classes" "$ANDROID_JAR" "${APP_SOURCES[@]}" "${GENERATED_SOURCES[@]}"
if [ "${#GENERATED_SOURCES[@]}" -gt 0 ]; then
  "$JAVAC" --release 17 -encoding UTF-8 -cp "$ANDROID_JAR" -d "$WORK/classes" "${GENERATED_SOURCES[@]}"
fi

echo "[4/5] d8 (standalone R8 8.7.18)"
[ -f "$WORK/classes/jp/mabu/youtsube/MainActivity.class" ] || { echo "コンパイル成果物がありません: MainActivity.class" >&2; exit 1; }
CLASS_FILES=()
while IFS= read -r file; do CLASS_FILES+=("$file"); done < <(find "$WORK/classes" -name '*.class' | sort)
"$JAVA_HOME/bin/java" -Xmx2g -cp "$R8_JAR" com.android.tools.r8.D8 \
  --min-api 26 --thread-count 2 --lib "$ANDROID_JAR" --output "$WORK/dex" \
  "${CLASS_FILES[@]}" "$KOTLIN_STDLIB_JAR"
ls "$WORK/dex"

echo "[5/5] package + zipalign + sign"
cp "$WORK/app-unsigned.apk" "$WORK/app-with-dex.apk"
( cd "$WORK/dex" && zip -q -uj ../app-with-dex.apk classes*.dex )
"$BUILD_TOOLS/zipalign" -f -p 4 "$WORK/app-with-dex.apk" "$WORK/app-aligned.apk"

# 🔐 署名: ローカル既定は debug.keystore (無ければ自動生成、git管理外)。配布は正式鍵を環境変数で指定する。
# 自分の鍵で署名する場合は環境変数で指定する (値はファイルに書かない):
#   YOUTSUBE_KEYSTORE / YOUTSUBE_KEYSTORE_PASS / YOUTSUBE_KEY_ALIAS / YOUTSUBE_KEY_PASS
#   (RELEASE_KEYSTORE / RELEASE_KEYSTORE_PASS / RELEASE_KEY_ALIAS / RELEASE_KEY_PASS も可)
KEYSTORE="${YOUTSUBE_KEYSTORE:-${RELEASE_KEYSTORE:-debug.keystore}}"
KEYSTORE_PASS="${YOUTSUBE_KEYSTORE_PASS:-${RELEASE_KEYSTORE_PASS:-android}}"
KEY_ALIAS="${YOUTSUBE_KEY_ALIAS:-${RELEASE_KEY_ALIAS:-androiddebugkey}}"
KEY_PASS="${YOUTSUBE_KEY_PASS:-${RELEASE_KEY_PASS:-$KEYSTORE_PASS}}"
if [ ! -f "$KEYSTORE" ]; then
  if [ "$KEYSTORE" = "debug.keystore" ]; then
    "$KEYTOOL" -genkeypair -keystore "$KEYSTORE" -storepass android -keypass android \
      -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 \
      -dname "CN=Android Debug,O=Youtsube,C=JP" >/dev/null 2>&1
  else
    echo "鍵ストアが見つかりません: $KEYSTORE" >&2; exit 1
  fi
fi
"$BUILD_TOOLS/apksigner" sign --ks "$KEYSTORE" --ks-pass "pass:$KEYSTORE_PASS" \
  --key-pass "pass:$KEY_PASS" --ks-key-alias "$KEY_ALIAS" \
  --out "$WORK/youtsube.apk" "$WORK/app-aligned.apk"
CERT_REPORT="$("$BUILD_TOOLS/apksigner" verify --print-certs "$WORK/youtsube.apk")"
printf '%s\n' "$CERT_REPORT" | awk 'NR<=3'
mkdir -p dist
cp "$WORK/youtsube.apk" dist/youtsube.apk
echo "OK: dist/youtsube.apk"
