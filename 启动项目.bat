@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion
cd /d "%~dp0"
title 校园自习室预约系统 - 一键启动

REM ---------- 清理旧进程 ----------
for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":8080 " ^| findstr "LISTENING"') do taskkill /F /PID %%a >nul 2>nul
for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":3000 " ^| findstr "LISTENING"') do taskkill /F /PID %%a >nul 2>nul

REM ---------- 启动后端 ----------
echo [1/3] 启动后端服务，等待端口 8080...
start "后端-8080" /D "%~dp0springboot" cmd /c ""%~dp0springboot\mvnw.cmd" -s "%~dp0settings.xml" spring-boot:run"

REM 轮询等待 8080 监听
set BACKEND_READY=0
for /L %%i in (1,1,90) do (
    timeout /t 2 >nul
    netstat -ano | findstr ":8080 " | findstr "LISTENING" >nul 2>nul
    if !errorlevel!==0 (
        set BACKEND_READY=1
        goto :backend_ok
    )
)
echo   ⚠ 后端启动超时，可能仍在编译，请手动确认
:backend_ok

REM ---------- 启动前端 ----------
echo [2/3] 启动管理端，等待端口 3000...
start "管理端-3000" /D "%~dp0vue-admin" cmd /c "npm run dev"

set FRONTEND_READY=0
for /L %%i in (1,1,30) do (
    timeout /t 1 >nul
    netstat -ano | findstr ":3000 " | findstr "LISTENING" >nul 2>nul
    if !errorlevel!==0 (
        set FRONTEND_READY=1
        goto :frontend_ok
    )
)
echo   ⚠ 前端启动超时
:frontend_ok

REM ---------- 打开浏览器 ----------
echo [3/3] 打开浏览器...
timeout /t 3 >nul
start "" http://localhost:3000

echo.
echo ============================================================
echo  ✅ 服务已启动
echo     后端   : http://localhost:8080/api
echo     管理端 : http://localhost:3000   (admin / admin123)
echo     学生端 : 用 HBuilderX 打开 vue 项目运行到微信开发者工具
echo.
echo  ⚠ 关闭方式：直接关闭两个黑色命令行窗口即可
echo ============================================================
echo.
echo 正在监听 Ctrl+C / 关闭请求... (也可以直接关闭窗口)

REM 阻塞当前进程，让用户可 Ctrl+C 触发 cleanup
echo.
choice /c CN /m "按 [C] 关闭所有服务，或 [N] 保持运行"
if %errorlevel%==1 goto :cleanup
goto :end

:cleanup
echo.
echo 🔌 正在关闭所有服务...
for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":8080 " ^| findstr "LISTENING"') do (
    taskkill /F /T /PID %%a >nul 2>nul && echo   ✅ 已关闭后端 (PID %%a)
)
for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":3000 " ^| findstr "LISTENING"') do (
    taskkill /F /T /PID %%a >nul 2>nul && echo   ✅ 已关闭前端 (PID %%a)
)
timeout /t 1 >nul
netstat -ano | findstr ":8080 :3000" | findstr "LISTENING" >nul 2>nul
if %errorlevel%==0 (
    echo   ⚠ 部分端口仍被占用，已强行清理
    for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":8080 :3000" ^| findstr "LISTENING"') do taskkill /F /T /PID %%a >nul 2>nul
) else (
    echo   ✅ 所有服务已关闭
)
echo.
pause
exit /b 0

:end
echo 保持运行中，按任意键不做操作后再次运行本脚本可关闭旧进程...
pause
