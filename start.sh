#!/bin/bash

# Prompt Optimizer - Development Startup Script
# This script starts both backend and frontend services

echo "========================================"
echo "  Prompt Optimizer - Development"
echo "========================================"
echo ""

# Check if Java is installed
if ! command -v java &> /dev/null; then
    echo "[ERROR] Java is not installed or not in PATH"
    echo "Please install Java 17+ and add it to your PATH"
    exit 1
fi

# Check if Node.js is installed
if ! command -v node &> /dev/null; then
    echo "[ERROR] Node.js is not installed or not in PATH"
    echo "Please install Node.js 18+ and add it to your PATH"
    exit 1
fi

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
    echo "[ERROR] Maven is not installed or not in PATH"
    echo "Please install Maven 3.8+ and add it to your PATH"
    exit 1
fi

echo "[INFO] Starting Backend Service..."
cd prompt-optimize-backend
mvn spring-boot:run &
BACKEND_PID=$!

# Wait for backend to start
echo "[INFO] Waiting for backend to start..."
sleep 15

echo "[INFO] Starting Frontend Service..."
cd ../prompt-optimize-frontend

# Check if node_modules exists
if [ ! -d "node_modules" ]; then
    echo "[INFO] Installing frontend dependencies..."
    npm install
fi

npm run dev &
FRONTEND_PID=$!

cd ..

echo ""
echo "========================================"
echo "  Services Started Successfully!"
echo "========================================"
echo ""
echo "Backend:  http://localhost:8080"
echo "Frontend: http://localhost:5173"
echo ""
echo "Press Ctrl+C to stop all services"
echo ""

# Handle Ctrl+C to stop both services
trap "echo 'Stopping services...'; kill $BACKEND_PID $FRONTEND_PID; exit" INT TERM

# Wait for any process to exit
wait
