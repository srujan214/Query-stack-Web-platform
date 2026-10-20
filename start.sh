#!/usr/bin/env bash
# QueryStack Platform Launcher for Linux/macOS/WSL

echo "==================================================="
echo "          QueryStack Platform Launcher"
echo "  Ask Better. Learn Faster. Build Together."
echo "==================================================="
echo ""
echo "Choose launch mode:"
echo "[1] Docker Compose (Full Stack: MySQL, Redis, Backend, Frontend, Mailpit, MinIO)"
echo "[2] Local Dev: Start Backend (Java 25 Spring Boot)"
echo "[3] Local Dev: Start Frontend (React 19 Vite)"
echo "[4] Run All Automated Tests (Backend JUnit 5 + Frontend Vitest)"
echo ""
read -p "Enter choice [1-4]: " choice

case $choice in
    1)
        echo "Starting QueryStack via Docker Compose..."
        docker compose up --build
        ;;
    2)
        echo "Starting QueryStack Backend on http://localhost:8080..."
        cd backend && mvn spring-boot:run
        ;;
    3)
        echo "Starting QueryStack Frontend on http://localhost:3000..."
        cd frontend && npm run dev
        ;;
    4)
        echo "Running Backend Tests..."
        (cd backend && mvn test)
        echo "Running Frontend Tests..."
        (cd frontend && npm test)
        ;;
    *)
        echo "Invalid option."
        ;;
esac
