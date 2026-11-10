@echo off
cd /d "%~dp0"
title ��ϰ��ԤԼϵͳ - һ������

REM ---------- ��ɱ���ɽ��̣�ʵ�� reload ----------
for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":8080 " ^| findstr "LISTENING"') do taskkill /F /PID %%a >nul 2>nul
for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":3000 " ^| findstr "LISTENING"') do taskkill /F /PID %%a >nul 2>nul

echo [1/3] ������ˣ��´��ڣ��˿� 8080��...
start "���-8080" /D "%~dp0springboot" cmd /k ""%~dp0springboot\mvnw.cmd" -s "%~dp0settings.xml" spring-boot:run"

echo [2/3] ���������ˣ��´��ڣ��˿� 3000��...
start "������-3000" /D "%~dp0vue-admin" cmd /k npm run dev

echo [3/3] �ȴ�������򿪹�����ҳ��...
timeout /t 12 >nul
start "" http://localhost:3000

echo.
echo ============================================================
echo  ���
echo    ���   : http://localhost:8080/api
echo    ������ : http://localhost:3000   (admin / admin123)
echo    ѧ���� : �� HBuilderX ѡ�� vue ��Ŀ�� Alt+P Ԥ��
echo  �ٴ�˫�����ű� = �����������ͷ� 8080 / 3000 �˿ڣ�
echo ============================================================
pause