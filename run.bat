@echo off
echo ================================
echo WebSocket Chat Application
echo ================================
echo.

REM Check if Maven is installed
where mvn >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo Maven khong duoc cai dat. Vui long cai Maven truoc.
    pause
    exit /b 1
)

echo [OK] Maven: OK
echo [OK] Java: OK
echo.

REM Build the project
echo Dang build project...
call mvn clean package -DskipTests

if %ERRORLEVEL% EQU 0 (
    echo.
    echo [OK] Build thanh cong!
    echo.
    echo Dang khoi dong ung dung...
    echo.
    echo Mo trinh duyet va truy cap: http://localhost:8080
    echo H2 Console: http://localhost:8080/h2-console
    echo.
    
    REM Run the application
    call mvn spring-boot:run
) else (
    echo [ERROR] Build that bai. Vui long kiem tra loi o tren.
    pause
    exit /b 1
)
