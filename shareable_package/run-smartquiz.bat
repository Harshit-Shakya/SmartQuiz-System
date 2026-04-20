@echo off
setlocal
title SmartQuiz System
cd /d "%~dp0"
java -cp "SmartQuizSystem.jar;lib\mysql-connector-j-9.6.0.jar" Main
pause
