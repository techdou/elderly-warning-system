@echo off
chcp 65001 >nul
setlocal EnableDelayedExpansion

title 老年人慢性病监测预警系统 - 后端构建

set "ROOT=%~dp0"
set "JAVA_CMD="
set "JAVA_VER="

cd /d "%ROOT%"

echo.
echo  ==========================================
echo   后端构建脚本 build.bat
echo  ==========================================
echo   作用：仅编译 backend
echo   不会启动前端、后端或 AI 服务
echo   日常启动项目请使用 start-all.bat
echo  ==========================================
echo.

if exist "%JAVA_HOME%\bin\java.exe" set "JAVA_CMD=%JAVA_HOME%\bin\java.exe"

if not defined JAVA_CMD (
    if exist "%ROOT%tools\jdk-21\bin\java.exe" (
        set "JAVA_HOME=%ROOT%tools\jdk-21"
        set "JAVA_CMD=%JAVA_HOME%\bin\java.exe"
    )
)

if not defined JAVA_CMD (
    where java >nul 2>&1
    if !errorlevel! neq 0 (
        echo [ERR] 未找到 Java，请安装 JDK 21 并配置 JAVA_HOME 或 PATH
        exit /b 1
    )
    set "JAVA_CMD=java"
)

if defined JAVA_HOME (
    set "PATH=%JAVA_HOME%\bin;%PATH%"
)

for /f "tokens=2" %%v in ('"!JAVA_CMD!" --version 2^>nul') do (
    set "JAVA_VER=%%v"
    goto :build_java_ver_done
)

if not defined JAVA_VER (
    for /f "tokens=3" %%v in ('"!JAVA_CMD!" -version 2^>^&1 ^| findstr /i "version"') do (
        set "JAVA_VER=%%~v"
        goto :build_java_ver_done
    )
)

:build_java_ver_done
set "JAVA_VER=!JAVA_VER:"=!"
if not defined JAVA_VER (
    echo [ERR] 无法识别 Java 版本，请确认 Java 安装是否正常
    exit /b 1
)

for /f "tokens=1 delims=." %%m in ("!JAVA_VER!") do set "JAVA_VER=%%m"

if not "!JAVA_VER!"=="21" (
    echo [ERR] 当前 Java 版本为 !JAVA_VER!，本项目需要 Java 21
    echo       请安装 JDK 21 并设置 JAVA_HOME，或放到 tools\jdk-21
    exit /b 1
)

where mvn >nul 2>&1
if !errorlevel! neq 0 (
    echo [ERR] 未找到 mvn，请先安装 Maven 并配置 PATH
    exit /b 1
)

echo [OK ] Java Version=!JAVA_VER!
echo [OK ] 开始编译 backend ...
cd /d "%ROOT%backend"
call mvn clean compile -DskipTests --batch-mode
set "BUILD_EXIT_CODE=%ERRORLEVEL%"

echo.
if "%BUILD_EXIT_CODE%"=="0" (
    echo [OK ] backend 编译成功
) else (
    echo [ERR] backend 编译失败，退出码：%BUILD_EXIT_CODE%
)
echo.
exit /b %BUILD_EXIT_CODE%
