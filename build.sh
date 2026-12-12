#!/bin/bash
# NukeAutoReply 编译脚本
# 使用方法: chmod +x build.sh && ./build.sh

set -e

PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$PROJECT_DIR"

echo "========================================"
echo "  NukeAutoReply - 傲娇自动回复模块编译"
echo "========================================"
echo ""

# 检查Java
if ! command -v java &> /dev/null; then
    echo "❌ 未找到Java，请安装JDK 17+"
    exit 1
fi

JAVA_VERSION=$(java -version 2>&1 | head -1 | cut -d'"' -f2 | cut -d'.' -f1)
if [ "$JAVA_VERSION" -lt 17 ]; then
    echo "⚠️  Java版本过低 ($JAVA_VERSION)，建议JDK 17+"
fi

# 检查Android SDK
if [ -z "$ANDROID_HOME" ] && [ -z "$ANDROID_SDK_ROOT" ]; then
    echo "⚠️  未设置ANDROID_HOME，尝试默认路径"
    export ANDROID_HOME="$HOME/Android/Sdk"
fi

# 给gradlew执行权限
chmod +x gradlew 2>/dev/null || true

echo "📦 开始编译 Release 版本..."
echo ""

# 编译
./gradlew :app:assembleRelease --no-daemon

echo ""
echo "========================================"
echo "  编译完成！"
echo "========================================"

APK_PATH="app/build/outputs/apk/release/app-release.apk"
if [ -f "$APK_PATH" ]; then
    echo "📱 APK位置: $PROJECT_DIR/$APK_PATH"
    echo "📏 大小: $(du -h "$APK_PATH" | cut -f1)"
    echo ""
    echo "安装命令:"
    echo "  adb install -r $APK_PATH"
else
    echo "❌ 未找到生成的APK"
    exit 1
fi