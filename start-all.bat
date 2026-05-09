@echo off
chcp 65001 >nul
setlocal EnableDelayedExpansion

title 老年人慢性病监测预警系统 - 启动控制台

set "ROOT=%~dp0"
cd /d "%ROOT%"

if exist "%~dp0.env.local.bat" (
    echo [INFO] 加载项目本地环境 .env.local.bat ...
    call "%~dp0.env.local.bat"
)

echo.
echo  ==========================================
echo   老年人慢性病监测预警系统  v2.0
echo  ==========================================
echo   后端    http://localhost:8081/api
echo   前端    默认 http://localhost:5173
echo           若 5173 被占用，Vite 会自动顺延到下一个端口
echo   AI服务  http://localhost:8010
echo  ==========================================
echo.

set "JAVA_CMD="
set "MAVEN_CMD="

:: ========== Java 环境 ==========
echo [INFO] 准备 Java 21 ...

:: 1. 优先使用项目本地 JDK
if exist "%~dp0backend\.jdk21\bin\java.exe" (
    set "JAVA_HOME=%~dp0backend\.jdk21"
    set "JAVA_CMD=!JAVA_HOME!\bin\java.exe"
    echo [INFO] 使用项目本地 JDK: backend\.jdk21
    goto :java_found
)

:: 2. 使用系统 JAVA_HOME
if exist "%JAVA_HOME%\bin\java.exe" (
    set "JAVA_CMD=%JAVA_HOME%\bin\java.exe"
    echo [INFO] 使用系统 JAVA_HOME
    goto :java_found
)

:: 3. 使用 PATH 中的 Java
where java >nul 2>&1
if !errorlevel! equ 0 (
    set "JAVA_CMD=java"
    echo [INFO] 使用 PATH 中的 Java
    goto :java_found
)

echo [ ERR] 未找到 Java，请安装 JDK 21 并配置 JAVA_HOME 或 PATH
echo        或放置到 backend\.jdk21 目录
goto :error_exit

:java_found
:: 更新 PATH 让子进程使用正确的 Java
if defined JAVA_HOME (
    set "PATH=%JAVA_HOME%\bin;%PATH%"
)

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
    for /f "tokens=1 delims=." %%m in ("!JAVA_VER!") do set "JAVA_VER=%%m"
)

if not "!JAVA_VER!"=="21" (
    echo [ ERR] 当前 Java 版本为 !JAVA_VER!，本项目需要 Java 21
    echo        请将 JDK 21 放置到 backend\.jdk21 目录
    goto :error_exit
)

if defined JAVA_HOME (
    echo [  OK] JAVA_HOME=!JAVA_HOME!
) else (
    echo [  OK] Java 来源: PATH
echo [  OK] Java Version=!JAVA_VER!

:: ========== Maven 环境 ==========
echo [INFO] 检查 Maven ...

:: 1. 优先使用项目本地 Maven
if exist "%~dp0tools\maven\bin\mvn.cmd" (
    set "MAVEN_HOME=%~dp0tools\maven"
    set "MAVEN_CMD=!MAVEN_HOME!\bin\mvn.cmd"
    set "PATH=!MAVEN_HOME!\bin;%PATH%"
    echo [  OK] 使用项目本地 Maven: tools\maven
    goto :maven_found
)

:: 2. 使用系统 Maven
where mvn >nul 2>&1
if !errorlevel! equ 0 (
    set "MAVEN_CMD=mvn"
    echo [  OK] 使用系统 Maven
    goto :maven_found
)

echo [ ERR] 未找到 mvn，请安装 Maven 并配置 PATH
echo        或放置到 tools\maven 目录
goto :error_exit

:maven_found

:: ========== Node.js 环境 ==========
echo [INFO] 检查 Node.js ...
where npm >nul 2>&1
if !errorlevel! neq 0 (
    echo [ ERR] 未找到 npm，请先安装 Node.js
    goto :error_exit
)
echo [  OK] npm 就绪

:: ========== Python 环境 ==========
echo [INFO] 检查 Python ...
where python >nul 2>&1
if !errorlevel! neq 0 (
    echo [ ERR] 未找到 python，请先安装 Python
    goto :error_exit
)
echo [  OK] Python 就绪

:: ========== 准备 Python 虚拟环境 ==========
echo [INFO] 准备 Python 虚拟环境 ...
if not exist "%~dp0.venv\Scripts\python.exe" (
    python -m venv "%~dp0.venv"
    if !errorlevel! neq 0 (
        echo [ ERR] 创建 .venv 失败
        goto :error_exit
    )
)
"%~dp0.venv\Scripts\python.exe" -m pip install -r "%~dp0ai-service\requirements.txt" -q
if !errorlevel! neq 0 (
    echo [ ERR] 安装 AI 服务依赖失败
    goto :error_exit
)
echo [  OK] Python 虚拟环境就绪

:: ========== 准备前端依赖 ==========
echo [INFO] 准备前端依赖 ...
if not exist "%~dp0frontend\node_modules" (
    cd /d "%~dp0frontend"
    call npm install
    if !errorlevel! neq 0 (
        echo [ ERR] npm install 失败
        cd /d "%~dp0"
        goto :error_exit
    )
    cd /d "%~dp0"
)
echo [  OK] 前端依赖就绪

echo.
echo [INFO] 按相对路径启动三项服务：
echo        1) backend  ^> mvn spring-boot:run -DskipTests
echo        2) frontend ^> npm run dev
echo        3) ai-service ^> python main.py
echo.

:: ========== 启动服务 ==========
echo [INFO] 启动后端服务 ...
start "后端服务 :8081" cmd /k "cd /d "%~dp0backend" && "!MAVEN_CMD!" spring-boot:run -DskipTests"

echo [INFO] 启动前端服务 ...
start "前端服务 :5173+" cmd /k "cd /d "%~dp0frontend" && npm run dev"

echo [INFO] 启动 AI 服务 ...
if exist "%~dp0.venv\Scripts\python.exe" (
    start "AI服务 :8010" cmd /k "cd /d "%~dp0ai-service" && "%~dp0.venv\Scripts\python.exe" .\main.py"
) else (
    start "AI服务 :8010" cmd /k "cd /d "%~dp0ai-service" && python .\main.py"
)

echo.
echo  ==========================================
echo   服务启动命令已发送：
echo     后端    http://localhost:8081/api
echo     前端    默认 http://localhost:5173
echo     AI文档  http://localhost:8010/docs
echo  ==========================================
echo   若前端 5173 被占用，请以 Vite 终端输出端口为准
echo  ==========================================
echo.
exit /b 0

:error_exit
echo.
echo [ ERR] 环境检查失败，启动中止
echo.
pause
exit /b 1
