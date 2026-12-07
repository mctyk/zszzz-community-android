#!/system/bin/sh
# 无名小服社区 · 一键构建（Termux / Android 裸工具链）
# 依赖：aapt、javac、d8(r8.jar)、apksigner、android.jar
set -e

# ==== 按自己的环境修改 ====
T=/data/data/com.termux/files/usr/bin
AAPT=$T/aapt
JAR=$HOME/android/android.jar
R8=$HOME/android/r8.jar
KS=$HOME/keys/tykevin.jks          # 你的签名密钥
KS_ALIAS=tykevin
KS_PASS_FILE=$HOME/keys/key        # 密码文件（一行，不要提交到仓库）
OUT=build/app-release.apk
# ========================

ROOT=$(cd "$(dirname "$0")" && pwd)
P=$ROOT/build
rm -rf "$P"; mkdir -p "$P"/{classes,dex,gen}
export PATH=$T:$PATH

echo "[1/5] 编译资源"
$AAPT package -f -m -J "$P/gen" -M "$ROOT/AndroidManifest.xml" -S "$ROOT/res" \
  -A "$ROOT/assets" -I "$JAR" -F "$P/unsigned.apk"

echo "[2/5] 编译 Java"
$T/javac --release 8 -nowarn -encoding UTF-8 -cp "$JAR" -d "$P/classes" \
  $(find "$ROOT/src" "$P/gen" -name "*.java")

echo "[3/5] 转 dex"
$T/java -cp "$R8" com.android.tools.r8.D8 --release --min-api 21 --lib "$JAR" \
  --output "$P/dex" $(find "$P/classes" -name "*.class")

echo "[4/5] 打包"
( cd "$P/dex" && $AAPT add "$P/unsigned.apk" classes.dex >/dev/null )

echo "[5/5] 签名"
$T/apksigner sign --ks "$KS" --ks-key-alias "$KS_ALIAS" \
  --ks-pass "file:$KS_PASS_FILE" --out "$OUT" "$P/unsigned.apk"

echo "完成：$OUT"
