@echo off
setlocal
title SmartQuiz Database Setup

echo ==========================================
echo        SmartQuiz Database Import
echo ==========================================
echo.
set /p MYSQL_USER=Enter MySQL username [root]:
if "%MYSQL_USER%"=="" set MYSQL_USER=root

echo.
echo This will create/update the local smartquiz database
echo and import the packaged quiz data.
echo.

"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u%MYSQL_USER% -p -e "CREATE DATABASE IF NOT EXISTS smartquiz;"
if errorlevel 1 (
    echo.
    echo Database creation failed.
    pause
    exit /b 1
)

"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u%MYSQL_USER% -p smartquiz ^< "%~dp0database\smartquiz_export.sql"
if errorlevel 1 (
    echo.
    echo Database import failed.
    pause
    exit /b 1
)

echo.
echo Database import completed successfully.
pause
