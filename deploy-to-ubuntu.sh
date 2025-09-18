#!/bin/bash
# WebSocket项目一键部署到Ubuntu Server 24.04 LTS脚本
# 请在Ubuntu服务器上运行此脚本

set -e

# 颜色输出
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 配置变量
APP_NAME="websocket"
APP_USER="websocket"
APP_DIR="/opt/websocket"
JAR_NAME="webSocket-1.0-SNAPSHOT.jar"
SERVICE_PORT=8081
JAVA_VERSION=8

# 日志函数
log_info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

log_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# 检查是否为root用户
check_root() {
    if [[ $EUID -ne 0 ]]; then
        log_error "此脚本需要以root权限运行"
        exit 1
    fi
}

# 检查操作系统版本
check_os() {
    if [[ ! -f /etc/os-release ]]; then
        log_error "无法确定操作系统版本"
        exit 1
    fi
    
    source /etc/os-release
    if [[ "$ID" != "ubuntu" ]] || [[ "$VERSION_ID" != "24.04" ]]; then
        log_warn "此脚本专为Ubuntu 24.04 LTS设计，当前系统: $NAME"
        read -p "是否继续? (y/n): " -n 1 -r
        echo
        if [[ ! $REPLY =~ ^[Yy]$ ]]; then
            exit 1
        fi
    fi
}

# 安装Java 8
install_java() {
    log_info "检查Java $JAVA_VERSION 安装..."
    
    if command -v java &> /dev/null; then
        JAVA_VER=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | cut -d'.' -f1-2)
        if [[ "$JAVA_VER" == "1.8" ]]; then
            log_info "Java 8 已安装: $JAVA_VER"
            return 0
        fi
    fi
    
    log_info "正在安装Java 8..."
    
    # 尝试安装OpenJDK 8
    if apt list --installed | grep -q openjdk-8-jdk; then
        log_info "OpenJDK 8 已安装"
    else
        apt update
        apt install -y openjdk-8-jdk
    fi
    
    # 验证安装
    if ! command -v java &> /dev/null; then
        log_error "Java 8 安装失败"
        exit 1
    fi
    
    log_info "Java 8 安装完成"
}

# 创建应用用户和目录
setup_directories() {
    log_info "创建应用用户和目录..."
    
    # 创建用户（如果不存在）
    if ! id "$APP_USER" &>/dev/null; then
        useradd -r -s /bin/false "$APP_USER"
        log_info "用户 $APP_USER 已创建"
    else
        log_info "用户 $APP_USER 已存在"
    fi
    
    # 创建目录结构
    mkdir -p "$APP_DIR"/{config,logs,backups,scripts}
    chown -R "$APP_USER:$APP_USER" "$APP_DIR"
    
    log_info "目录结构创建完成"
}

# 配置防火墙
setup_firewall() {
    log_info "配置防火墙..."
    
    if command -v ufw &> /dev/null; then
        ufw allow "$SERVICE_PORT/tcp"
        ufw reload
        log_info "防火墙端口 $SERVICE_PORT 已开放"
    else
        log_warn "UFW未安装，跳过防火墙配置"
    fi
}

# 创建配置文件
create_config() {
    log_info "创建应用配置文件..."
    
    cat > "$APP_DIR/config/application.properties" << EOF
# 服务端口配置
server.port=$SERVICE_PORT

# 允许Bean定义覆盖
spring.main.allow-bean-definition-overriding=true

# 日志配置
logging.file.name=$APP_DIR/logs/websocket.log
logging.level.root=INFO
logging.level.org.example.websocket=DEBUG
logging.pattern.console=%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n
logging.pattern.file=%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n

# 服务器配置
server.tomcat.max-connections=8192
server.tomcat.max-threads=200
server.tomcat.accept-count=100

# WebSocket配置
spring.websocket.max-text-message-size=8192
spring.websocket.max-binary-message-size=8192
EOF
    
    chown "$APP_USER:$APP_USER" "$APP_DIR/config/application.properties"
    log_info "配置文件创建完成"
}

# 创建systemd服务
create_service() {
    log_info "创建systemd服务..."
    
    cat > "/etc/systemd/system/$APP_NAME.service" << EOF
[Unit]
Description=WebSocket Chat Server
After=network.target
Wants=network.target

[Service]
Type=simple
User=$APP_USER
Group=$APP_USER
WorkingDirectory=$APP_DIR
ExecStart=/usr/bin/java -jar $APP_DIR/$JAR_NAME --spring.config.location=$APP_DIR/config/application.properties
SuccessExitStatus=143
Restart=always
RestartSec=10
StandardOutput=journal
StandardError=journal

# 环境变量
Environment="JAVA_OPTS=-Xms512m -Xmx1024m -XX:+UseG1GC -XX:+UseStringDeduplication"
Environment="SPRING_PROFILES_ACTIVE=prod"

# 安全限制
NoNewPrivileges=true
PrivateTmp=true
ProtectSystem=strict
ReadWritePaths=$APP_DIR/logs
ReadWritePaths=$APP_DIR/config

[Install]
WantedBy=multi-user.target
EOF
    
    systemctl daemon-reload
    log_info "systemd服务创建完成"
}

# 创建管理脚本
create_scripts() {
    log_info "创建管理脚本..."
    
    # 启动脚本
    cat > "$APP_DIR/scripts/start.sh" << EOF
#!/bin/bash
echo "启动WebSocket服务..."
systemctl start $APP_NAME
echo "服务已启动"
EOF
    
    # 停止脚本
    cat > "$APP_DIR/scripts/stop.sh" << EOF
#!/bin/bash
echo "停止WebSocket服务..."
systemctl stop $APP_NAME
echo "服务已停止"
EOF
    
    # 重启脚本
    cat > "$APP_DIR/scripts/restart.sh" << EOF
#!/bin/bash
echo "重启WebSocket服务..."
systemctl restart $APP_NAME
echo "服务已重启"
EOF
    
    # 状态脚本
    cat > "$APP_DIR/scripts/status.sh" << EOF
#!/bin/bash
echo "WebSocket服务状态:"
systemctl status $APP_NAME --no-pager
EOF
    
    # 日志脚本
    cat > "$APP_DIR/scripts/logs.sh" << EOF
#!/bin/bash
echo "查看实时日志..."
journalctl -u $APP_NAME -f
EOF
    
    # 备份脚本
    cat > "$APP_DIR/scripts/backup.sh" << EOF
#!/bin/bash
BACKUP_DIR="$APP_DIR/backups"
DATE=\$(date +%Y%m%d_%H%M%S)
mkdir -p \$BACKUP_DIR
tar -czf \$BACKUP_DIR/websocket_backup_\$DATE.tar.gz -C $APP_DIR $JAR_NAME config/
find \$BACKUP_DIR -name "websocket_backup_*.tar.gz" -mtime +7 -delete
echo "备份完成: websocket_backup_\$DATE.tar.gz"
EOF
    
    chmod +x "$APP_DIR/scripts/"*.sh
    chown -R "$APP_USER:$APP_USER" "$APP_DIR/scripts"
    
    log_info "管理脚本创建完成"
}

# 上传JAR文件提示
upload_jar() {
    log_info "准备上传JAR文件..."
    
    echo ""
    echo "=========================================="
    echo "请上传JAR文件到以下路径:"
    echo "$APP_DIR/$JAR_NAME"
    echo ""
    echo "上传方法:"
    echo "1. 使用scp命令:"
    echo "   scp webSocket-1.0-SNAPSHOT.jar root@your-server:$APP_DIR/"
    echo ""
    echo "2. 使用sftp工具:"
    echo "   连接到服务器后，上传到 $APP_DIR/"
    echo ""
    echo "3. 使用WinSCP等图形化工具"
    echo "=========================================="
    echo ""
    
    read -p "上传完成后按Enter键继续..."
}

# 设置JAR文件权限
set_permissions() {
    if [[ -f "$APP_DIR/$JAR_NAME" ]]; then
        chown "$APP_USER:$APP_USER" "$APP_DIR/$JAR_NAME"
        chmod 755 "$APP_DIR/$JAR_NAME"
        log_info "JAR文件权限设置完成"
    else
        log_error "JAR文件未找到: $APP_DIR/$JAR_NAME"
        exit 1
    fi
}

# 启动服务
start_service() {
    log_info "启动WebSocket服务..."
    
    systemctl enable "$APP_NAME"
    systemctl start "$APP_NAME"
    
    sleep 5
    
    if systemctl is-active --quiet "$APP_NAME"; then
        log_info "服务启动成功！"
    else
        log_error "服务启动失败，请检查日志"
        journalctl -u "$APP_NAME" --no-pager -n 50
        exit 1
    fi
}

# 健康检查
health_check() {
    log_info "进行健康检查..."
    
    # 检查服务状态
    if ! systemctl is-active --quiet "$APP_NAME"; then
        log_error "服务未运行"
        return 1
    fi
    
    # 检查端口
    if ! nc -z localhost "$SERVICE_PORT" 2>/dev/null; then
        log_error "端口 $SERVICE_PORT 未监听"
        return 1
    fi
    
    # 检查HTTP接口
    if ! curl -f http://localhost:$SERVICE_PORT &>/dev/null; then
        log_warn "HTTP接口检查失败，但这可能是正常的"
    fi
    
    log_info "健康检查通过！"
}

# 显示使用说明
show_usage() {
    echo ""
    echo "=========================================="
    echo "部署完成！"
    echo ""
    echo "服务管理命令:"
    echo "  启动:   systemctl start $APP_NAME"
    echo "  停止:   systemctl stop $APP_NAME"
    echo "  重启:   systemctl restart $APP_NAME"
    echo "  状态:   systemctl status $APP_NAME"
    echo "  日志:   journalctl -u $APP_NAME -f"
    echo ""
    echo "管理脚本:"
    echo "  启动:   $APP_DIR/scripts/start.sh"
    echo "  停止:   $APP_DIR/scripts/stop.sh"
    echo "  重启:   $APP_DIR/scripts/restart.sh"
    echo "  状态:   $APP_DIR/scripts/status.sh"
    echo "  日志:   $APP_DIR/scripts/logs.sh"
    echo "  备份:   $APP_DIR/scripts/backup.sh"
    echo ""
    echo "访问地址:"
    echo "  HTTP:   http://$(hostname -I | awk '{print $1}'):$SERVICE_PORT"
    echo "  WebSocket: ws://$(hostname -I | awk '{print $1}'):$SERVICE_PORT/websocket-handler"
    echo ""
    echo "配置文件:"
    echo "  应用配置: $APP_DIR/config/application.properties"
    echo "  日志文件: $APP_DIR/logs/websocket.log"
    echo "=========================================="
}

# 主函数
main() {
    log_info "开始部署WebSocket项目到Ubuntu Server..."
    
    check_root
    check_os
    install_java
    setup_directories
    setup_firewall
    create_config
    create_service
    create_scripts
    upload_jar
    set_permissions
    start_service
    health_check
    show_usage
    
    log_info "部署完成！"
}

# 运行主函数
main "$@"