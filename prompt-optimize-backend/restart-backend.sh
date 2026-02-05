#!/bin/bash

# Prompt Expert Backend 重启脚本
# Prompt Expert Backend Restart Script

# 颜色输出
GREEN='\033[0;32m'
NC='\033[0m' # No Color

echo "================================"
echo "Prompt Expert Backend 重启中..."
echo "Restarting Prompt Expert Backend..."
echo "================================"

# 停止应用
if [ -f "stop-backend.sh" ]; then
    sh stop-backend.sh
else
    echo "Error: stop-backend.sh not found!"
    exit 1
fi

# 等待2秒
sleep 2

echo ""
echo "Starting application..."
echo ""

# 启动应用
if [ -f "start-backend.sh" ]; then
    sh start-backend.sh
else
    echo "Error: start-backend.sh not found!"
    exit 1
fi
