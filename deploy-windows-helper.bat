@echo off
REM WebSocket项目Windows到Ubuntu部署助手
REM 在Windows上运行，帮助准备部署文件

title WebSocket项目部署助手

echo.
echo ==============================================
echo    WebSocket项目部署助手
echo    从Windows到Ubuntu Server 24.04 LTS
echo ==============================================
echo.

REM 检查Java和Maven
set JAVA_CMD=java
set MVN_CMD=mvn

where /q java
if %errorlevel% neq 0 (
    echo [ERROR] Java未找到，请确保已安装JDK 8
    pause
    exit /b 1
)

where /q mvn
if %errorlevel% neq 0 (
    echo [ERROR] Maven未找到，请确保已安装Maven 3.x
    pause
    exit /b 1
)

echo [INFO] 检查环境...
java -version
mvn -version
echo.

REM 项目打包
echo [INFO] 开始打包项目...
call mvn clean package -DskipTests

if %errorlevel% neq 0 (
    echo [ERROR] 项目打包失败
    pause
    exit /b 1
)

REM 检查JAR文件
if exist target\webSocket-1.0-SNAPSHOT.jar (
    echo [SUCCESS] 项目打包完成
    echo.
    echo [INFO] 生成的文件:
    dir target\webSocket-1.0-SNAPSHOT.jar
    echo.
) else (
    echo [ERROR] JAR文件未找到
    pause
    exit /b 1
)

REM 创建部署包
echo [INFO] 创建部署包...
if not exist deploy-package mkdir deploy-package

copy target\webSocket-1.0-SNAPSHOT.jar deploy-package\
copy deploy-to-ubuntu.sh deploy-package\
copy ubuntu-deploy-guide.md deploy-package\

REM 创建部署说明
echo [INFO] 创建部署说明...
echo > deploy-package\README.txt (
echo ==============================================
echo    WebSocket项目部署包
echo ==============================================
echo.
echo 文件说明：
echo - webSocket-1.0-SNAPSHOT.jar: 后端服务JAR包
echo - deploy-to-ubuntu.sh: Ubuntu部署脚本
echo - ubuntu-deploy-guide.md: 完整部署文档
echo.
echo 部署步骤：
echo 1. 将此文件夹上传到Ubuntu服务器
echo 2. 运行：chmod +x deploy-to-ubuntu.sh
echo 3. 运行：sudo ./deploy-to-ubuntu.sh
echo.
echo 详细文档请参考：ubuntu-deploy-guide.md
echo.
echo 部署完成后访问：
echo - HTTP: http://服务器IP:8081
echo - WebSocket: ws://服务器IP:8081/websocket-handler
echo.
echo ==============================================
)

echo.
echo [SUCCESS] 部署包创建完成！
echo [INFO] 部署包位置：deploy-package\
echo [INFO] 请将此文件夹上传到Ubuntu服务器
echo.
echo 按任意键打开部署包文件夹...
pause
start explorer deploy-package