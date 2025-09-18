# WebSocket 后端项目 Ubuntu Server 24.04 LTS 部署指南

## 1. 项目概述

这是一个基于Spring Boot的WebSocket聊天室后端项目，使用Java 8开发，需要部署到Ubuntu Server 24.04 LTS 64位系统。

### 项目技术栈
- **后端框架**: Spring Boot 2.7.0
- **WebSocket**: Spring Boot Starter WebSocket
- **Java版本**: Java 8
- **构建工具**: Maven 3.x
- **端口**: 8081 (WebSocket服务)

## 2. 本地打包准备

### 2.1 项目打包
在本地Windows环境执行：
```bash
cd d:/database/webSocket
mvn clean package -DskipTests
```

打包完成后，生成的JAR文件位于：
```
target/webSocket-1.0-SNAPSHOT.jar
```

### 2.2 检查打包结果
确认JAR文件已生成：
```bash
ls -la target/webSocket-1.0-SNAPSHOT.jar
```

## 3. Ubuntu服务器环境准备

### 3.1 系统更新
```bash
sudo apt update && sudo apt upgrade -y
```

### 3.2 安装Java 8
Ubuntu 24.04默认仓库可能不再提供Java 8，使用以下方法安装：

```bash
# 方法1: 使用OpenJDK 8
sudo apt install openjdk-8-jdk -y

# 方法2: 如果方法1不可用，使用Oracle JDK 8
sudo apt install wget -y
wget https://github.com/adoptium/temurin8-binaries/releases/download/jdk8u392-b08/OpenJDK8U-jdk_x64_linux_hotspot_8u392b08.tar.gz
sudo mkdir -p /opt/java
tar -xzf OpenJDK8U-jdk_x64_linux_hotspot_8u392b08.tar.gz -C /opt/java/
sudo ln -sf /opt/java/jdk8u392-b08/bin/java /usr/bin/java
```

### 3.3 验证Java安装
```bash
java -version
# 应该显示: openjdk version "1.8.0_392" 或类似版本
```

### 3.4 创建应用用户
```bash
sudo useradd -r -s /bin/false websocket
sudo mkdir -p /opt/websocket
sudo chown websocket:websocket /opt/websocket
```

## 4. 文件传输和部署

### 4.1 上传JAR文件到服务器
使用SCP或SFTP上传文件：

```bash
# 从本地Windows上传到Ubuntu服务器
scp target/webSocket-1.0-SNAPSHOT.jar username@your-server-ip:/opt/websocket/

# 或者使用WinSCP等图形化工具上传
```

### 4.2 设置文件权限
```bash
sudo chown websocket:websocket /opt/websocket/webSocket-1.0-SNAPSHOT.jar
sudo chmod 755 /opt/websocket/webSocket-1.0-SNAPSHOT.jar
```

### 4.3 创建配置文件
创建应用配置文件：
```bash
sudo mkdir -p /opt/websocket/config
sudo tee /opt/websocket/config/application.properties << EOF
# 服务端口配置
server.port=8081

# 允许Bean定义覆盖
spring.main.allow-bean-definition-overriding=true

# 日志配置
logging.file.name=/var/log/websocket/websocket.log
logging.level.root=INFO
logging.level.org.example.websocket=DEBUG

# 服务器配置
server.tomcat.max-connections=8192
server.tomcat.max-threads=200
EOF

sudo chown -R websocket:websocket /opt/websocket/config
```

## 5. 防火墙配置

### 5.1 开放端口
```bash
sudo ufw allow 8081/tcp
sudo ufw allow 8081/udp  # WebSocket可能需要UDP
sudo ufw reload
```

### 5.2 验证端口开放
```bash
sudo ufw status
```

## 6. 创建Systemd服务

### 6.1 创建服务文件
```bash
sudo tee /etc/systemd/system/websocket.service << EOF
[Unit]
Description=WebSocket Chat Server
After=network.target

[Service]
Type=simple
User=websocket
Group=websocket
WorkingDirectory=/opt/websocket
ExecStart=/usr/bin/java -jar /opt/websocket/webSocket-1.0-SNAPSHOT.jar --spring.config.location=/opt/websocket/config/application.properties
SuccessExitStatus=143
Restart=always
RestartSec=10
StandardOutput=journal
StandardError=journal

# 环境变量
Environment="JAVA_OPTS=-Xms512m -Xmx1024m"
Environment="SPRING_PROFILES_ACTIVE=prod"

[Install]
WantedBy=multi-user.target
EOF
```

### 6.2 启用并启动服务
```bash
sudo systemctl daemon-reload
sudo systemctl enable websocket.service
sudo systemctl start websocket.service
```

### 6.3 检查服务状态
```bash
sudo systemctl status websocket.service
```

## 7. 日志管理

### 7.1 创建日志目录
```bash
sudo mkdir -p /var/log/websocket
sudo chown websocket:websocket /var/log/websocket
```

### 7.2 查看日志
```bash
# 实时查看日志
sudo journalctl -u websocket.service -f

# 查看最近100行日志
sudo journalctl -u websocket.service -n 100

# 查看特定时间段的日志
sudo journalctl -u websocket.service --since "2024-01-01" --until "2024-12-31"
```

### 7.3 日志轮转配置
```bash
sudo tee /etc/logrotate.d/websocket << EOF
/var/log/websocket/*.log {
    daily
    missingok
    rotate 30
    compress
    delaycompress
    notifempty
    create 644 websocket websocket
    postrotate
        systemctl reload websocket.service
    endscript
}
EOF
```

## 8. 健康检查

### 8.1 服务健康检查
```bash
# 检查服务是否运行
sudo systemctl is-active websocket.service

# 检查服务是否启用
sudo systemctl is-enabled websocket.service
```

### 8.2 端口检查
```bash
# 检查端口是否监听
sudo netstat -tlnp | grep 8081
# 或者使用ss命令
sudo ss -tlnp | grep 8081
```

### 8.3 HTTP接口测试
```bash
# 测试HTTP接口
curl http://localhost:8081

# 测试WebSocket连接（需要安装websocat）
sudo apt install websocat
websocat ws://localhost:8081/websocket-handler
```

## 9. 监控和告警

### 9.1 创建监控脚本
```bash
sudo tee /opt/websocket/monitor.sh << 'EOF'
#!/bin/bash
# WebSocket服务监控脚本

SERVICE_NAME="websocket"
SERVICE_PORT=8081
LOG_FILE="/var/log/websocket/monitor.log"

check_service() {
    if ! systemctl is-active --quiet $SERVICE_NAME; then
        echo "$(date): $SERVICE_NAME service is down, restarting..." >> $LOG_FILE
        systemctl restart $SERVICE_NAME
    else
        # 检查端口
        if ! nc -z localhost $SERVICE_PORT; then
            echo "$(date): Port $SERVICE_PORT is not responding, restarting..." >> $LOG_FILE
            systemctl restart $SERVICE_NAME
        fi
    fi
}

# 主检查逻辑
check_service
EOF

sudo chmod +x /opt/websocket/monitor.sh
sudo chown websocket:websocket /opt/websocket/monitor.sh
```

### 9.2 设置定时任务
```bash
sudo crontab -e
# 添加以下行，每5分钟检查一次
*/5 * * * * /opt/websocket/monitor.sh
```

## 10. 备份和恢复

### 10.1 创建备份脚本
```bash
sudo tee /opt/websocket/backup.sh << 'EOF'
#!/bin/bash
# WebSocket项目备份脚本

BACKUP_DIR="/opt/websocket/backups"
DATE=$(date +%Y%m%d_%H%M%S)
JAR_FILE="/opt/websocket/webSocket-1.0-SNAPSHOT.jar"
CONFIG_DIR="/opt/websocket/config"

mkdir -p $BACKUP_DIR

# 备份JAR文件和配置
tar -czf $BACKUP_DIR/websocket_backup_$DATE.tar.gz -C /opt/websocket webSocket-1.0-SNAPSHOT.jar config/

# 删除7天前的备份
find $BACKUP_DIR -name "websocket_backup_*.tar.gz" -mtime +7 -delete

echo "Backup completed: websocket_backup_$DATE.tar.gz"
EOF

sudo chmod +x /opt/websocket/backup.sh
sudo mkdir -p /opt/websocket/backups
sudo chown -R websocket:websocket /opt/websocket/backups
```

### 10.2 设置自动备份
```bash
sudo crontab -e
# 添加以下行，每天凌晨2点备份
0 2 * * * /opt/websocket/backup.sh
```

## 11. 更新和升级

### 11.1 更新应用
```bash
# 停止服务
sudo systemctl stop websocket.service

# 备份当前版本
sudo cp /opt/websocket/webSocket-1.0-SNAPSHOT.jar /opt/websocket/webSocket-1.0-SNAPSHOT.jar.backup

# 上传新版本的JAR文件
scp new-version.jar username@your-server-ip:/opt/websocket/webSocket-1.0-SNAPSHOT.jar

# 设置权限
sudo chown websocket:websocket /opt/websocket/webSocket-1.0-SNAPSHOT.jar
sudo chmod 755 /opt/websocket/webSocket-1.0-SNAPSHOT.jar

# 启动服务
sudo systemctl start websocket.service

# 检查状态
sudo systemctl status websocket.service
```

### 11.2 回滚版本
```bash
# 如果新版本有问题，回滚到备份版本
sudo systemctl stop websocket.service
sudo cp /opt/websocket/webSocket-1.0-SNAPSHOT.jar.backup /opt/websocket/webSocket-1.0-SNAPSHOT.jar
sudo systemctl start websocket.service
```

## 12. 故障排除

### 12.1 常见问题

#### 端口被占用
```bash
# 查找占用端口的进程
sudo lsof -i :8081
sudo kill -9 <PID>
```

#### 内存不足
```bash
# 检查内存使用情况
free -h
# 调整JVM参数
sudo systemctl edit websocket.service
# 添加以下内容
[Service]
Environment="JAVA_OPTS=-Xms256m -Xmx512m"
```

#### 权限问题
```bash
# 修复权限
sudo chown -R websocket:websocket /opt/websocket
sudo chmod -R 755 /opt/websocket
```

### 12.2 调试模式
```bash
# 临时以调试模式运行
sudo systemctl stop websocket.service
sudo -u websocket java -jar /opt/websocket/webSocket-1.0-SNAPSHOT.jar --debug
```

## 13. 性能优化

### 13.1 JVM调优
```bash
# 编辑服务配置
sudo systemctl edit websocket.service

# 添加优化参数
[Service]
Environment="JAVA_OPTS=-Xms512m -Xmx1024m -XX:+UseG1GC -XX:+UseStringDeduplication -XX:+OptimizeStringConcat"
```

### 13.2 系统优化
```bash
# 增加文件描述符限制
echo "websocket soft nofile 65536" | sudo tee -a /etc/security/limits.conf
echo "websocket hard nofile 65536" | sudo tee -a /etc/security/limits.conf

# 优化内核参数
echo "net.core.somaxconn = 65535" | sudo tee -a /etc/sysctl.conf
echo "net.ipv4.tcp_max_syn_backlog = 65535" | sudo tee -a /etc/sysctl.conf
sudo sysctl -p
```

## 14. 安全加固

### 14.1 防火墙规则
```bash
# 只允许特定IP访问
sudo ufw allow from YOUR_IP to any port 8081
```

### 14.2 SSL/TLS配置（可选）
如需配置HTTPS/WSS，需要：
1. 获取SSL证书
2. 配置反向代理（Nginx）
3. 修改应用配置

## 15. 部署验证清单

部署完成后，请检查以下项目：

- [ ] Java 8已正确安装
- [ ] 服务文件已创建并启用
- [ ] 服务正在运行
- [ ] 端口8081正在监听
- [ ] 防火墙已开放端口
- [ ] 日志文件正常生成
- [ ] 可以通过curl访问http://localhost:8081
- [ ] WebSocket连接测试通过
- [ ] 监控脚本正常工作
- [ ] 备份脚本已配置

## 16. 一键部署脚本

创建一键部署脚本：
```bash
sudo tee /opt/websocket/deploy.sh << 'EOF'
#!/bin/bash
# WebSocket项目一键部署脚本

echo "开始部署WebSocket项目..."

# 1. 检查Java
if ! command -v java &> /dev/null; then
    echo "安装Java 8..."
    sudo apt update
    sudo apt install openjdk-8-jdk -y
fi

# 2. 创建用户和目录
sudo useradd -r -s /bin/false websocket 2>/dev/null || true
sudo mkdir -p /opt/websocket/{config,logs,backups}
sudo chown -R websocket:websocket /opt/websocket

# 3. 上传JAR文件（需要手动执行）
echo "请上传JAR文件到 /opt/websocket/webSocket-1.0-SNAPSHOT.jar"
echo "上传完成后运行: sudo systemctl start websocket"

# 4. 配置服务
sudo cp /opt/websocket/websocket.service /etc/systemd/system/
sudo systemctl daemon-reload
sudo systemctl enable websocket.service

echo "部署完成！"
echo "下一步: 上传JAR文件并启动服务"
EOF

sudo chmod +x /opt/websocket/deploy.sh
```

## 联系方式

如遇到问题，请检查日志文件：
```bash
sudo journalctl -u websocket.service -f
```

或使用调试模式：
```bash
sudo -u websocket java -jar /opt/websocket/webSocket-1.0-SNAPSHOT.jar --debug
```