@echo off
chcp 65001 >nul
title MORI 家具
echo.
echo 正在启动 MORI 家具网站，请稍等...
echo.
cd /d "D:\standalone site\furniture"
taskkill /F /IM java.exe >nul 2>&1
timeout /t 2 /nobreak >nul
mvn spring-boot:run
pause