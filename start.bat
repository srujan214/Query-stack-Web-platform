@echo off
echo ===================================================
echo           QueryStack Platform Launcher
echo   Ask Better. Learn Faster. Build Together.
echo ===================================================
echo.
echo Choose launch mode:
echo [1] Docker Compose (Full Stack: MySQL, Redis, Backend, Frontend, Mailpit, MinIO)
echo [2] Local Dev: Start Backend (Java 25 Spring Boot)
echo [3] Local Dev: Start Frontend (React 19 Vite)
echo [4] Run All Automated Tests (Backend JUnit 5 + Frontend Vitest)
echo.
set /p choice="Enter choice [1-4]: "

if "%choice%"=="1" (
    echo Starting QueryStack via Docker Compose...
    docker compose up --build
    goto end
)
if "%choice%"=="2" (
    echo Starting QueryStack Backend on http://localhost:8080...
    cd backend
    mvn spring-boot:run
    goto end
)
if "%choice%"=="3" (
    echo Starting QueryStack Frontend on http://localhost:3000...
    cd frontend
    npm run dev
    goto end
)
if "%choice%"=="4" (
    echo Running Backend Tests...
    cd backend
    call mvn test
    echo Running Frontend Tests...
    cd ..\frontend
    call npm test
    goto end
)

:end
pause
