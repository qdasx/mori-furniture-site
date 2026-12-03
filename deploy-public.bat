@echo off
chcp 65001 >nul
title MORI 家具 · 公网部署
echo.
echo 正在启动 MORI 家具并开启公网隧道，请稍候...
echo.
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0deploy-public.ps1"
echo.
pause
