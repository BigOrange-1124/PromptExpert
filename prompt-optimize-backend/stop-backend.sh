#!/bin/bash

# Prompt Expert Backend 停止脚本
# Prompt Expert Backend Stop Script

PID_FILE="app.pid"

# 颜色输出
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo "================================"
echo "Prompt Expert Backend 停止中..."
echo "Stopping Prompt Expert Backend..."
echo "================================"

# 检查 PID 文件是否存在
if [ ! -f "$PID_FILE" ]; then
    echo -e "${YELLOW}No PID file found. Application may not be running.${NC}"
    exit 0
fi

# 读取 PID
PID=$(cat "$PID_FILE")

# 检查进程是否存在
if ! ps -p $PID > /dev/null 2>&1; then
    echo -e "${YELLOW}Process $PID is not running.${NC}"
    rm -f "$PID_FILE"
    exit 0
fi

echo -e "Stopping process with PID: $PID"

# 尝试优雅停止
kill $PID

# 等待进程结束（最多等待10秒）
for i in {1..10}; do
    if ! ps -p $PID > /dev/null 2>&1; then
        echo -e "${GREEN}✓ Application stopped successfully!${NC}"
        rm -f "$PID_FILE"
        exit 0
    fi
    sleep 1
    echo -n "."
done

echo ""

# 如果优雅停止失败，强制终止
if ps -p $PID > /dev/null 2>&1; then
    echo -e "${YELLOW}Graceful shutdown failed, forcing termination...${NC}"
    kill -9 $PID
    sleep 1

    if ! ps -p $PID > /dev/null 2>&1; then
        echo -e "${GREEN}✓ Application force stopped!${NC}"
        rm -f "$PID_FILE"
        exit 0
    else
        echo -e "${RED}✗ Failed to stop application!${NC}"
        exit 1
    fi
fi

echo "================================"
