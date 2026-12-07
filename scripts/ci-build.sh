#!/usr/bin/env bash
# Linux CI 构建：使用 Android SDK 自带的 aapt / d8 / java
set -euo pipefail

SDK=${ANDROID_SDK_ROOT:?need ANDROID_SDK_ROOT}
BT=$(ls -d "$SDK"/build-tools/* | sort -V | tail -1)
PLATFORM=$(ls -d "$SDK"/platforms/* | sort -V | tail -1)
AAPT=$BT/aapt
JAR=$PLATFORM/android.jar
D8=$BT/d8
ROOT=$(cd "$(dirname "$0")/.." && pwd)
P=$ROOT/build

rm -rf "$P"; mkdir -p "$P"/{classes,dex,gen}

echo "[1/4] resources"
$AAPT package -f -m -J "$P/gen" -M "$ROOT/AndroidManifest.xml" \
  -S "$ROOT/res" -A "$ROOT/assets" -I "$JAR" -F "$P/unsigned.apk"

echo "[2/4] javac"
javac --release 8 -nowarn -encoding UTF-8 -cp "$JAR" -d "$P/classes" \
  $(find "$ROOT/src" "$P/gen" -name "*.java")

echo "[3/4] d8"
$D8 --release --min-api 21 --lib "$JAR" --output "$P/dex" \
  $(find "$P/classes" -name "*.class")

echo "[4/4] package"
( cd "$P/dex" && $AAPT add "$P/unsigned.apk" classes.dex >/dev/null )

echo "OK: $P/unsigned.apk"
