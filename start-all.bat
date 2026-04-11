@echo off
chcp 65001 >nul
setlocal EnableDelayedExpansion

title 老年人慢性病监测预警系统 - 启动控制台

set "ROOT=%~dp0"
set "JAVA_CMD="
set "JAVA_VER="

cd /d "%ROOT%"

if exist "%ROOT%.env.local.bat" (
    echo [INFO] 加载项目本地环境 .env.local.bat ...
    call "%ROOT%.env.local.bat"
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

echo [INFO] 准备 Java 21 ...
if exist "%JAVA_HOME%\bin\java.exe" set "JAVA_CMD=%JAVA_HOME%\bin\java.exe"

if not defined JAVA_CMD (
    if exist "%ROOT%backend\.jdk21\bin\java.exe" (
        set "JAVA_HOME=%ROOT%backend\.jdk21"
        set "JAVA_CMD=%JAVA_HOME%\bin\java.exe"
    )
)

if not defined JAVA_CMD (
    if exist "%ROOT%tools\jdk-21\bin\java.exe" (
        set "JAVA_HOME=%ROOT%tools\jdk-21"
        set "JAVA_CMD=%JAVA_HOME%\bin\java.exe"
    )
)

if not defined JAVA_CMD (
    where java >nul 2>&1
    if !errorlevel! neq 0 (
        echo [ ERR] 未找到 Java，请安装 JDK 21 并配置 JAVA_HOME 或 PATH
        goto :error_exit
    )
    set "JAVA_CMD=java"
)

if defined JAVA_HOME (
    set "PATH=%JAVA_HOME%\bin;%PATH%"
)

for /f "tokens=2" %%v in ('"!JAVA_CMD!" --version 2^>nul') do (
    set "JAVA_VER=%%v"
    goto :java_ver_done
)

if not defined JAVA_VER (
    for /f "tokens=3" %%v in ('"!JAVA_CMD!" -version 2^>^&1 ^| findstr /i "version"') do (
        set "JAVA_VER=%%~v"
        goto :java_ver_done
    )
)

:java_ver_done
set "JAVA_VER=!JAVA_VER:"=!"
if not defined JAVA_VER (
    echo [ ERR] 无法识别 Java 版本，请确认 Java 安装是否正常
    goto :error_exit
)

for /f "tokens=1 delims=." %%m in ("!JAVA_VER!") do set "JAVA_VER=%%m"

if not "!JAVA_VER!"=="21" (
    echo [ ERR] 当前 Java 版本为 !JAVA_VER!，本项目需要 Java 21
    echo       请安装 JDK 21 并设置 JAVA_HOME，或放到 backend\.jdk21 / tools\jdk-21
    goto :error_exit
)

if defined JAVA_HOME (
    echo [  OK] JAVA_HOME=!JAVA_HOME!
) else (
    echo [  OK] Java 来源: PATH
)
echo [  OK] Java Version=!JAVA_VER!

echo [INFO] 检查基础命令 ...
if exist "%ROOT%tools\maven\bin\mvn.cmd" (
    set "MAVEN_HOME=%ROOT%tools\maven"
    set "PATH=%MAVEN_HOME%\bin;%PATH%"
)

where mvn >nul 2>&1
if !errorlevel! neq 0 (
    echo [ ERR] 未找到 mvn，请先安装 Maven 并配置 PATH，或放到 tools\maven
    goto :error_exit
)
where npm >nul 2>&1
if !errorlevel! neq 0 (
    echo [ ERR] 未找到 npm，请先安装 Node.js
    goto :error_exit
)
where python >nul 2>&1
if !errorlevel! neq 0 (
    echo [ ERR] 未找到 python，请先安装 Python
    goto :error_exit
)

echo [INFO] 准备 Python 虚拟环境 ...
if not exist "%ROOT%.venv\Scripts\python.exe" (
    python -m venv "%ROOT%.venv"
    if !errorlevel! neq 0 (
        echo [ ERR] 创建 .venv 失败
        goto :error_exit
    )
)
"%ROOT%.venv\Scripts\python.exe" -m pip install -r "%ROOT%ai-service\requirements.txt"
if !errorlevel! neq 0 (
    echo [ ERR] 安装 AI 服务依赖失败
    goto :error_exit
)

echo [INFO] 准备前端依赖 ...
if not exist "%ROOT%frontend\node_modules" (
    cd /d "%ROOT%frontend"
    call npm install
    if !errorlevel! neq 0 (
        echo [ ERR] npm install 失败
        cd /d "%ROOT%"
        goto :error_exit
    )
    cd /d "%ROOT%"
)

echo.
echo [INFO] 按相对路径启动三项服务：
echo        1) backend  ^> mvn spring-boot:run -DskipTests
echo        2) frontend ^> npm run dev
echo        3) ai-service ^> python main.py
echo.

echo [INFO] 启动后端服务 ...
start "后端服务 :8081" cmd /k "cd /d ""%ROOT%backend"" && mvn spring-boot:run -DskipTests"

echo [INFO] 启动前端服务 ...
start "前端服务 :5173+" cmd /k "cd /d ""%ROOT%frontend"" && npm run dev"

echo [INFO] 启动 AI 服务 ...
if exist "%ROOT%.venv\Scripts\python.exe" (
    start "AI服务 :8010" cmd /k "cd /d ""%ROOT%ai-service"" && ""%ROOT%.venv\Scripts\python.exe"" .\main.py"
) else (
    start "AI服务 :8010" cmd /k "cd /d ""%ROOT%ai-service"" && python .\main.py"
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
