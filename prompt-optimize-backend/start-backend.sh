#!/bin/bash

# Prompt Expert Backend 启动脚本
# Prompt Expert Backend Startup Script

JAR_FILE="prompt-expert-backend-1.0.0.jar"
LOG_FILE="prompt.log"
PID_FILE="app.pid"

# 颜色输出
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo "================================"
echo "Prompt Expert Backend 启动中..."
echo "Starting Prompt Expert Backend..."
echo "================================"

# 检查 JAR 文件是否存在
if [ ! -f "$JAR_FILE" ]; then
    echo -e "${RED}Error: JAR file $JAR_FILE not found!${NC}"
    echo -e "${YELLOW}Please run 'mvn clean package' first to build the JAR file.${NC}"
    exit 1
fi

# 检查是否已经在运行
if [ -f "$PID_FILE" ]; then
    OLD_PID=$(cat "$PID_FILE")
    if ps -p $OLD_PID > /dev/null 2>&1; then
        echo -e "${YELLOW}Warning: Application is already running with PID $OLD_PID${NC}"
        echo -e "${YELLOW}Use 'sh stop-backend.sh' to stop it first.${NC}"
        exit 1
    else
        echo -e "${YELLOW}Removing stale PID file${NC}"
        rm -f "$PID_FILE"
    fi
fi

# 设置环境变量（推荐方式：使用环境变量或外部配置）
export SPRING_AI_OPENAI_API_KEY="sk-491ca01090084184b45694748bfa1bdd"
export SPRING_AI_OPENAI_BASE_URL="https://dashscope.aliyuncs.com/compatible-mode"
export SPRING_AI_OPENAI_CHAT_OPTIONS_MODEL="qwen3-max-2026-01-23"

# JVM 参数配置
JVM_OPTS="-Xms512m -Xmx1024m"
JVM_OPTS="$JVM_OPTS -XX:+UseG1GC"
JVM_OPTS="$JVM_OPTS -XX:MaxGCPauseMillis=200"
JVM_OPTS="$JVM_OPTS -XX:+HeapDumpOnOutOfMemoryError"
JVM_OPTS="$JVM_OPTS -XX:HeapDumpPath=heap_dump.hprof"

# 启动 Java 应用程序
echo -e "${GREEN}Starting application with JAR file: $JAR_FILE${NC}"
echo -e "Log file: $LOG_FILE"
echo ""

nohup java $JVM_OPTS \
    -Dspring.ai.openai.api-key="$SPRING_AI_OPENAI_API_KEY" \
    -Dspring.ai.openai.base-url="$SPRING_AI_OPENAI_BASE_URL" \
    -Dspring.ai.openai.chat.options.model="$SPRING_AI_OPENAI_CHAT_OPTIONS_MODEL" \
    -jar "$JAR_FILE" \
    > "$LOG_FILE" 2>&1 &

# 获取进程ID
PID=$!

# 保存进程ID到文件
echo $PID > "$PID_FILE"

# 等待几秒检查应用是否成功启动
sleep 3

if ps -p $PID > /dev/null; then
    echo -e "${GREEN}✓ Application started successfully!${NC}"
    echo -e "${GREEN}✓ PID: $PID${NC}"
    echo -e "${GREEN}✓ Log file: $LOG_FILE${NC}"
    echo ""
    echo "查看日志: tail -f $LOG_FILE"
    echo "View logs: tail -f $LOG_FILE"
    echo ""
    echo "停止应用: kill $PID 或 sh stop-backend.sh"
    echo "Stop application: kill $PID or sh stop-backend.sh"
    echo "================================"
else
    echo -e "${RED}✗ Failed to start application!${NC}"
    echo -e "${RED}Check log file: $LOG_FILE${NC}"
    rm -f "$PID_FILE"
    exit 1
fi
