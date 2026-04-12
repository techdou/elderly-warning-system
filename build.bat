@echo off
chcp 65001 >nul
setlocal EnableDelayedExpansion

title 老年人慢性病监测预警系统 - 后端构建

set "ROOT=%~dp0"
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

set "JAVA_CMD="
set "MAVEN_CMD="

:: 1. 查找项目本地 JDK (优先)
if exist "%~dp0backend\.jdk21\bin\java.exe" (
    set "JAVA_HOME=%~dp0backend\.jdk21"
    set "JAVA_CMD=!JAVA_HOME!\bin\java.exe"
    echo [INFO] 使用项目本地 JDK: !JAVA_HOME!
    goto :java_found
)

:: 2. 查找系统 JAVA_HOME
if exist "%JAVA_HOME%\bin\java.exe" (
    set "JAVA_CMD=%JAVA_HOME%\bin\java.exe"
    echo [INFO] 使用系统 JAVA_HOME: %JAVA_HOME%
    goto :java_found
)

:: 3. 查找 PATH 中的 java
where java >nul 2>&1
if !errorlevel! equ 0 (
    set "JAVA_CMD=java"
    echo [INFO] 使用 PATH 中的 Java
    goto :java_found
)

echo [ERR] 未找到 Java，请安装 JDK 21 并配置 JAVA_HOME 或 PATH
echo       或放置到 backend\.jdk21 目录
exit /b 1

:java_found
:: 检查 Java 版本
for /f "tokens=2" %%v in ('"!JAVA_CMD!" --version 2^>nul') do (
    set "JAVA_VER=%%v"
    goto :java_ver_done
)
for /f "tokens=3" %%v in ('"!JAVA_CMD!" -version 2^>^&1 ^| findstr /i "version"') do (
    set "JAVA_VER=%%~v"
    goto :java_ver_done
)
:java_ver_done

if defined JAVA_VER (
    set "JAVA_VER=!JAVA_VER:"=!"
    for /f "tokens=1 delims=." %%m in ("!JAVA_VER!") do set "JAVA_VER_MAJOR=%%m"
)

if not "!JAVA_VER_MAJOR!"=="21" (
    echo [ERR] 当前 Java 版本为 !JAVA_VER_MAJOR!，本项目需要 Java 21
    echo       请将 JDK 21 放置到 backend\.jdk21 目录
    exit /b 1
)

echo [  OK] Java 版本: !JAVA_VER_MAJOR!

:: 设置 PATH 让子进程使用正确的 Java
if defined JAVA_HOME (
    set "PATH=%JAVA_HOME%\bin;%PATH%"
)

:: 查找 Maven (优先项目本地)
if exist "%~dp0tools\maven\bin\mvn.cmd" (
    set "MAVEN_HOME=%~dp0tools\maven"
    set "MAVEN_CMD=!MAVEN_HOME!\bin\mvn.cmd"
    set "PATH=!MAVEN_HOME!\bin;%PATH%"
    echo [INFO] 使用项目本地 Maven: !MAVEN_HOME!
    goto :maven_found
)

:: 查找系统 Maven
where mvn >nul 2>&1
if !errorlevel! equ 0 (
    set "MAVEN_CMD=mvn"
    echo [INFO] 使用系统 Maven
    goto :maven_found
)

echo [ERR] 未找到 mvn，请安装 Maven 并配置 PATH
echo       或放置到 tools\maven 目录
exit /b 1

:maven_found
echo [  OK] Maven 就绪

echo.
echo [INFO] 开始编译 backend ...
cd /d "%~dp0backend"
call !MAVEN_CMD! clean compile -DskipTests --batch-mode
set "BUILD_EXIT_CODE=%ERRORLEVEL%"

echo.
if "%BUILD_EXIT_CODE%"=="0" (
    echo [  OK] backend 编译成功
) else (
    echo [ ERR] backend 编译失败，退出码：%BUILD_EXIT_CODE%
)
echo.
exit /b %BUILD_EXIT_CODE%
