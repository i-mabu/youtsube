#!/usr/bin/env bash
# 🧪 ようつべの純ロジック単体テスト (Kotlin をコンパイルして JVM で実行する)
set -euo pipefail
cd "$(dirname "$0")/.."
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
JAVA_BIN="$JAVA_HOME/bin/java"
export PATH="$JAVA_HOME/bin:$PATH"

. "$(pwd)/tools/kotlin-env.sh"

OUT_DIR="$(mktemp -d)"
trap 'rm -rf "$OUT_DIR"' EXIT
kotlin_compile "$OUT_DIR" "" \
  app/src/main/java/jp/mabu/youtsube/Channel.kt \
  app/src/main/java/jp/mabu/youtsube/ChannelLogic.kt \
  tests/TestMain.kt

"$JAVA_BIN" -Dfile.encoding=UTF-8 -Duser.timezone=Asia/Tokyo -cp "$OUT_DIR:$KOTLIN_STDLIB_JAR" TestMain
