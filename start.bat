@echo off
chcp 65001 >nul 2>&1
title 电商商城系统 - 一键启动
color 0A

echo ==========================================
echo        电商商城系统 - 一键启动
echo ==========================================
echo.

cd /d %~dp0

:: ========== 环境检查 ==========
echo [1/6] 环境检查...

:: 检查 Java
where java >nul 2>&1
if %errorlevel% neq 0 (
    echo   [错误] 未检测到 Java，请安装 JDK 17+
    echo   下载: https://adoptium.net/
    pause
    exit /b 1
)
for /f "tokens=3" %%i in ('java -version 2^>^&1 ^| findstr /i "version"') do echo   Java: %%~i

:: 检查 Maven
where mvn >nul 2>&1
if %errorlevel% neq 0 (
    echo   [错误] 未检测到 Maven，请安装 Maven 3.6+
    echo   下载: https://maven.apache.org/download.cgi
    pause
    exit /b 1
)
for /f "tokens=3" %%i in ('mvn -v 2^>^&1 ^| findstr /i "Apache Maven"') do echo   Maven: %%i

:: 检查 Node.js
where node >nul 2>&1
if %errorlevel% neq 0 (
    echo   [错误] 未检测到 Node.js，请安装 Node.js 16+
    echo   下载: https://nodejs.org/
    pause
    exit /b 1
)
for /f "tokens=*" %%i in ('node -v') do echo   Node.js: %%i

echo   环境检查通过!
echo.

:: ========== MySQL 服务 ==========
echo [2/6] 检查 MySQL 服务...
set MYSQL_STARTED=0

:: 尝试常见的 MySQL 服务名
for %%s in (MySQL MySQL80 MySQL57 MySql8) do (
    sc query %%s >nul 2>&1
    if !errorlevel! equ 0 (
        sc query %%s | findstr "RUNNING" >nul 2>&1
        if !errorlevel! neq 0 (
            echo   正在启动 MySQL 服务 [%%s]...
            net start %%s >nul 2>&1
        )
        echo   MySQL 服务 [%%s] 运行中
        set MYSQL_STARTED=1
        goto mysql_done
    )
)

:: 如果上面的循环没找到，用延迟扩展重试
setlocal enabledelayedexpansion
for %%s in (MySQL MySQL80 MySQL57 MySql8) do (
    sc query %%s >nul 2>&1
    if !errorlevel! equ 0 (
        sc query %%s | findstr "RUNNING" >nul 2>&1
        if !errorlevel! neq 0 (
            echo   正在启动 MySQL 服务 [%%s]...
            net start %%s >nul 2>&1
        )
        echo   MySQL 服务 [%%s] 运行中
        set MYSQL_STARTED=1
        goto mysql_done
    )
)
endlocal

:mysql_done
if "%MYSQL_STARTED%"=="0" (
    echo   [警告] 未找到 MySQL 系统服务，请确保 MySQL 已手动启动
    echo   数据库连接: localhost:3306, 用户名: root, 密码: 12345
    echo.
    set /p CONTINUE="  是否继续? (Y/N): "
    if /i not "%CONTINUE%"=="Y" exit /b 1
)
echo.

:: ========== 初始化数据库 ==========
echo [3/6] 数据库初始化...
echo   检查数据库是否已存在...
mysql -u root -p12345 -e "USE ecommerce;" >nul 2>&1
if %errorlevel% neq 0 (
    echo   正在创建数据库并导入数据...
    mysql -u root -p12345 < "%~dp0backend\src\main\resources\sql\schema.sql" 2>nul
    if %errorlevel% neq 0 (
        echo   [警告] 自动导入失败，请手动执行 SQL:
        echo   文件: backend\src\main\resources\sql\schema.sql
    ) else (
        echo   数据库初始化完成!
    )
) else (
    echo   数据库 ecommerce 已存在，跳过初始化
)
echo.

:: ========== 安装前端依赖 ==========
echo [4/6] 检查前端依赖...
cd /d "%~dp0frontend"
if not exist node_modules (
    echo   正在安装前端依赖 (首次需要几分钟)...
    call npm install
    if %errorlevel% neq 0 (
        echo   [错误] 前端依赖安装失败
        pause
        exit /b 1
    )
    echo   前端依赖安装完成!
) else (
    echo   前端依赖已就绪
)
echo.

:: ========== 启动后端 ==========
echo [5/6] 启动后端服务 (Spring Boot, 端口 8080)...
start "电商后端-SpringBoot" cmd /k "title 电商后端 - 端口8080 && cd /d %~dp0backend && mvn spring-boot:run -DskipTests"

echo   等待后端启动...
:wait_backend
timeout /t 3 /nobreak >nul
curl -s http://localhost:8080/api/categories >nul 2>&1
if %errorlevel% neq 0 (
    echo   ... 后端启动中，请稍候
    goto wait_backend
)
echo   后端启动成功!
echo.

:: ========== 启动前端 ==========
echo [6/6] 启动前端服务 (Vite, 端口 3000)...
cd /d "%~dp0frontend"
start "电商前端-Vite" cmd /k "title 电商前端 - 端口3000 && cd /d %~dp0frontend && npx vite --host"
timeout /t 3 /nobreak >nul
echo.

echo ==========================================
echo   启动完成!
echo.
echo   前端地址: http://localhost:3000
echo   后端接口: http://localhost:8080
echo.
echo   测试账号:
echo     管理员  admin / 123456
echo     用户    user1 / 123456
echo.
echo   关闭方式: 关掉弹出的两个命令行窗口即可
echo ==========================================
echo.
pause
