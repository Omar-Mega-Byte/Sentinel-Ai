@echo off
REM ============================================================================
REM Sentinel AI - Start All Services Script
REM This script starts the infrastructure (PostgreSQL + RabbitMQ) via Podman
REM and then starts all Spring Boot microservices locally
REM ============================================================================

echo ========================================
echo  Sentinel AI - Starting All Services
echo ========================================
echo.

REM Check if .env file exists
if not exist ".env" (
    echo [ERROR] .env file not found!
    echo Please copy .env.example to .env and configure it.
    pause
    exit /b 1
)

REM Load environment variables from .env
for /f "usebackq tokens=1,2 delims==" %%a in (".env") do (
    set %%a=%%b
)

echo [1/3] Starting Infrastructure (PostgreSQL + RabbitMQ)...
echo.

echo Ensuring Podman machine is ready...
podman machine init >nul 2>&1
podman machine start

cd infrastructure
podman compose up -d
if errorlevel 1 (
    echo [ERROR] Failed to start infrastructure!
    pause
    exit /b 1
)
cd ..

echo.
echo [2/3] Waiting for infrastructure to be healthy (30 seconds)...
timeout /t 30 /nobreak

echo.
echo [3/3] Starting Microservices...
echo.

REM Start Ticket Ingestion Service
echo Starting Ticket Ingestion Service on port %TICKET_INGESTION_PORT%...
start "Ticket Ingestion Service" cmd /k "cd ticket-ingestion-service && mvn spring-boot:run -Dspring-boot.run.profiles=dev"

timeout /t 5 /nobreak

REM Start AI Classification Service
echo Starting AI Classification Service on port %AI_CLASSIFICATION_PORT%...
start "AI Classification Service" cmd /k "cd ai-classification-service && mvn spring-boot:run -Dspring-boot.run.profiles=dev"

timeout /t 5 /nobreak

echo Starting Routing Service on port %ROUTING_SERVICE_PORT%...
start "Routing Service" cmd /k "cd routing-service && mvn spring-boot:run -Dspring-boot.run.profiles=dev"

timeout /t 5 /nobreak

REM echo Starting Ticket Query Service on port %TICKET_QUERY_PORT%...
REM start "Ticket Query Service" cmd /k "cd ticket-query-service && mvn spring-boot:run -Dspring-boot.run.profiles=dev"

REM timeout /t 5 /nobreak

REM echo Starting Web UI Service on port %WEB_UI_PORT%...
REM start "Web UI Service" cmd /k "cd web-ui-service && mvn spring-boot:run -Dspring-boot.run.profiles=dev"

echo.
echo ========================================
echo  All Services Started!
echo ========================================
echo.
echo Infrastructure:
echo   - PostgreSQL: http://localhost:5432
echo   - RabbitMQ Management: http://localhost:15672 (user: %RABBITMQ_USERNAME%)
echo.
echo Services:
echo   - Ticket Ingestion: http://localhost:%TICKET_INGESTION_PORT%
echo   - AI Classification: http://localhost:%AI_CLASSIFICATION_PORT%
echo   - Routing Service: http://localhost:%ROUTING_SERVICE_PORT%
echo   - Swagger UI (Ingestion): http://localhost:%TICKET_INGESTION_PORT%/swagger-ui.html
echo   - Swagger UI (Classification): http://localhost:%AI_CLASSIFICATION_PORT%/swagger-ui.html
echo   - Swagger UI (Routing): http://localhost:%ROUTING_SERVICE_PORT%/swagger-ui.html
echo.
echo Press any key to view logs or close this window...
pause
