@echo off
echo ========================================
echo   RESTARTING EXAM GENERATOR APP
echo ========================================
echo.

echo [1/3] Checking if MySQL is running...
docker ps | findstr exam_mysql
if errorlevel 1 (
    echo WARNING: MySQL container not found!
    echo Starting MySQL...
    docker-compose up -d
    timeout /t 5 /nobreak >nul
) else (
    echo MySQL is running OK
)

echo.
echo [2/3] Cleaning old compiled files...
if exist target\classes rmdir /s /q target\classes
if exist target\generated-sources rmdir /s /q target\generated-sources

echo.
echo [3/3] Compiling the application...
call mvnw.cmd clean compile

echo.
echo ========================================
echo   BUILD COMPLETE!
echo ========================================
echo.
echo Now please:
echo 1. Start your application from IntelliJ (Run ExamGenApplication)
echo 2. Wait for "Started ExamGenApplication" in console
echo 3. Open: http://localhost:8080/test/ping
echo 4. Open: http://localhost:8080/debug.html
echo.
echo If you still see a login page, press Ctrl+Shift+N (incognito mode)
echo.
pause

