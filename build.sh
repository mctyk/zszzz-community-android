#!/system/bin/sh
# 无名小服社区 · 一键构建（Termux / Android 裸工具链）
# 依赖：aapt、javac、d8(r8.jar)、apksigner、android.jar
set -e

# ==== 按自己的环境修改 ====
T=/data/data/com.termux/files/usr/bin          # Termux 工具目录
AAPT=$T/aapt                                    # aapt 可执行
JAR=$HOME/android/android.jar                   # android.jar
R8=$HOME/android/r8.jar                         # r8.jar（含 D8）
KS=$HOME/keys/release.keystore                  # 签名密钥
KS_ALIAS=release
KS_PASS=changeit                                 # 改成你自己的密码
OUT=build/app.apk                               # 输出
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
  --ks-pass "pass:$KS_PASS" --key-pass "pass:$KS_PASS" --out "$OUT" "$P/unsigned.apk"

echo "完成：$OUT"
