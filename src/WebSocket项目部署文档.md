# WebSocket 项目部署文档

## 1. 概述

本文档详细描述了如何从零开始部署 WebSocket 聊天室项目，包括环境准备、项目构建、部署运行等完整流程。通过本文档，您可以快速在服务器上部署并运行该项目。

## 2. 环境准备

### 2.1 系统要求

- 操作系统：Windows/Linux/macOS
- 内存：至少 2GB RAM
- 硬盘空间：至少 500MB 可用空间

### 2.2 后端环境

#### Java 环境
1. 安装 JDK 8 或更高版本
   - 下载地址：[Oracle JDK](https://www.oracle.com/java/technologies/downloads/) 或 [OpenJDK](https://openjdk.org/)
   - 安装完成后配置环境变量：
     ```bash
     # Linux/macOS (在 ~/.bashrc 或 ~/.zshrc 中添加)
     export JAVA_HOME=/path/to/jdk
     export PATH=$JAVA_HOME/bin:$PATH
     
     # Windows (在系统环境变量中添加)
     JAVA_HOME=C:\Program Files\Java\jdk1.8.0_xxx
     Path=%JAVA_HOME%\bin;...
     ```

2. 验证安装：
   ```bash
   java -version
   javac -version
   ```

#### Maven 环境
1. 下载并安装 Maven 3.x
   - 下载地址：[Apache Maven](https://maven.apache.org/download.cgi)
   - 解压到指定目录

2. 配置环境变量：
   ```bash
   # Linux/macOS (在 ~/.bashrc 或 ~/.zshrc 中添加)
   export MAVEN_HOME=/path/to/maven
   export PATH=$MAVEN_HOME/bin:$PATH
   
   # Windows (在系统环境变量中添加)
   MAVEN_HOME=C:\apache-maven-3.x.x
   Path=%MAVEN_HOME%\bin;...
   ```

3. 验证安装：
   ```bash
   mvn -version
   ```

### 2.3 前端环境

#### Node.js 环境
1. 下载并安装 Node.js 12.x 或更高版本
   - 下载地址：[Node.js](https://nodejs.org/)
   - 推荐使用 LTS 版本

2. 验证安装：
   ```bash
   node -v
   npm -v
   ```

### 2.4 服务器环境（可选）

如果需要在服务器上部署，还需要：
- Web 服务器：Nginx 或 Apache（用于部署前端静态文件）
- 防火墙配置：开放相应端口（默认 8081 和 9001）

## 3. 项目获取

### 3.1 克隆项目代码

```bash
# 克隆项目代码
git clone <项目地址>
cd webSocket
```

### 3.2 项目结构说明

```
webSocket/
├── src/main/java/org/example/websocket/
│   ├── WebSocketApplication.java         # Spring Boot 启动类
│   ├── config/
│   │   └── WebSocketConfig.java          # WebSocket 配置类
│   ├── controller/
│   │   └── HomeController.java           # HTTP 控制器
│   ├── model/
│   │   └── Message.java                  # 消息模型类
│   ├── service/
│   │   └── WebSocketServer.java          # WebSocket 服务端点
│   └── util/
│       └── MessageUtils.java             # 消息工具类
├── src/main/resources/
│   └── application.properties            # 应用配置文件
├── frontend/
│   ├── public/
│   │   ├── index.html                    # 主页面模板
│   │   └── chat-test.html                # 双用户测试页面
│   ├── src/
│   │   ├── App.vue                       # 主聊天界面
│   │   └── main.js                       # Vue 应用入口
│   ├── webpack.config.js                 # Webpack 配置
│   └── package.json                      # 前端依赖配置
├── pom.xml                               # Maven 配置文件
└── README.md                             # 项目说明文档
```

## 4. 后端部署

### 4.1 项目构建

1. 进入项目根目录：
   ```bash
   cd webSocket
   ```

2. 清理并编译项目：
   ```bash
   mvn clean compile
   ```

3. 打包项目为 JAR 文件：
   ```bash
   mvn package
   ```

   构建完成后，会在 [target](file:///D:/database/webSocket/target/) 目录下生成 `webSocket-1.0-SNAPSHOT.jar` 文件。

### 4.2 配置文件修改

根据实际部署环境，可能需要修改 [application.properties](file:///D:/database/webSocket/src/main/resources/application.properties) 文件：

```properties
# 服务端口配置
server.port=8081

# 允许Bean定义覆盖（解决配置冲突）
spring.main.allow-bean-definition-overriding=true
```

### 4.3 运行后端服务

#### 开发环境运行
```bash
# 使用 Maven 运行
mvn spring-boot:run

# 或者直接运行 JAR 文件
java -jar target/webSocket-1.0-SNAPSHOT.jar
```

#### 生产环境运行
```bash
# 后台运行
nohup java -jar target/webSocket-1.0-SNAPSHOT.jar > websocket.log 2>&1 &

# 或者使用 systemd 服务（Linux）
# 创建 /etc/systemd/system/websocket.service 文件
```

#### systemd 服务配置示例（Linux）
创建服务文件：
```bash
sudo vim /etc/systemd/system/websocket.service
```

文件内容：
```ini
[Unit]
Description=WebSocket Chat Server
After=network.target

[Service]
Type=simple
User=www-data
WorkingDirectory=/path/to/webSocket
ExecStart=/usr/bin/java -jar target/webSocket-1.0-SNAPSHOT.jar
Restart=always
RestartSec=10

[Install]
WantedBy=multi-user.target
```

启用并启动服务：
```bash
sudo systemctl daemon-reload
sudo systemctl enable websocket.service
sudo systemctl start websocket.service
```

### 4.4 验证后端服务

访问以下地址验证服务是否正常运行：
- HTTP 服务：http://localhost:8081
- WebSocket 服务：ws://localhost:8081/websocket-handler

## 5. 前端部署

### 5.1 安装依赖

1. 进入前端目录：
   ```bash
   cd frontend
   ```

2. 安装项目依赖：
   ```bash
   npm install
   ```

   如果网络环境较差，可以使用国内镜像：
   ```bash
   npm install --registry=https://registry.npmmirror.com
   ```

### 5.2 构建生产版本

1. 构建前端项目：
   ```bash
   npm run build
   ```

   构建完成后，会在 [dist](file:///D:/database/webSocket/frontend/dist/) 目录下生成生产环境的静态文件。

### 5.3 部署前端静态文件

#### 使用 Node.js 服务器部署
1. 安装 serve 工具：
   ```bash
   npm install -g serve
   ```

2. 启动静态文件服务器：
   ```bash
   serve -s dist -p 9001
   ```

#### 使用 Nginx 部署（推荐）

1. 安装 Nginx：
   ```bash
   # Ubuntu/Debian
   sudo apt update
   sudo apt install nginx
   
   # CentOS/RHEL
   sudo yum install nginx
   ```

2. 配置 Nginx：
   ```bash
   sudo vim /etc/nginx/sites-available/websocket
   ```

   配置文件内容：
   ```nginx
   server {
       listen 80;
       server_name your-domain.com;  # 替换为你的域名或服务器IP
   
       location / {
           root /path/to/webSocket/frontend/dist;
           index index.html;
           try_files $uri $uri/ /index.html;
       }
   
       # 代理 WebSocket 连接
       location /websocket-handler {
           proxy_pass http://localhost:8081;
           proxy_http_version 1.1;
           proxy_set_header Upgrade $http_upgrade;
           proxy_set_header Connection "upgrade";
           proxy_set_header Host $host;
       }
   
       # 代理其他后端请求
       location / {
           proxy_pass http://localhost:8081;
           proxy_set_header Host $host;
           proxy_set_header X-Real-IP $remote_addr;
           proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
       }
   }
   ```

3. 启用配置：
   ```bash
   sudo ln -s /etc/nginx/sites-available/websocket /etc/nginx/sites-enabled/
   sudo nginx -t  # 测试配置文件
   sudo systemctl restart nginx  # 重启 Nginx
   ```

#### 使用 Apache 部署

1. 配置 Apache 虚拟主机：
   ```apache
   <VirtualHost *:80>
       ServerName your-domain.com
       
       DocumentRoot /path/to/webSocket/frontend/dist
       
       # 代理 WebSocket 连接
       ProxyPreserveHost On
       ProxyPass /websocket-handler ws://localhost:8081/websocket-handler
       ProxyPassReverse /websocket-handler ws://localhost:8081/websocket-handler
       
       # 代理其他后端请求
       ProxyPass / http://localhost:8081/
       ProxyPassReverse / http://localhost:8081/
   </VirtualHost>
   ```

## 6. 部署验证

### 6.1 本地验证

1. 启动后端服务：
   ```bash
   cd webSocket
   mvn spring-boot:run
   ```

2. 启动前端开发服务器：
   ```bash
   cd frontend
   npm run dev
   ```

3. 访问 http://localhost:9001 验证前端界面
4. 点击"连接"按钮测试 WebSocket 连接
5. 发送消息测试实时通信功能

### 6.2 生产环境验证

1. 访问部署的网站地址
2. 检查页面是否正常加载
3. 测试 WebSocket 连接是否成功建立
4. 验证消息发送和接收功能
5. 测试多用户聊天功能

## 7. 监控和日志

### 7.1 后端日志

Spring Boot 应用日志默认输出到控制台，生产环境建议配置日志文件：

在 [application.properties](file:///D:/database/webSocket/src/main/resources/application.properties) 中添加：
```properties
# 日志配置
logging.file.name=websocket.log
logging.file.path=/var/log/websocket/
logging.level.root=INFO
logging.level.org.example.websocket=DEBUG
```

### 7.2 前端监控

前端错误可以通过浏览器开发者工具查看：
1. 打开浏览器开发者工具 (F12)
2. 切换到 Console 标签查看错误信息
3. 切换到 Network 标签查看 WebSocket 连接状态

### 7.3 系统监控

使用系统命令监控应用运行状态：
```bash
# 查看进程
ps aux | grep java

# 查看端口占用
netstat -tlnp | grep 8081

# 查看系统资源使用情况
top
htop  # 如果已安装
```

## 8. 故障排除

### 8.1 常见问题

#### 1. 端口被占用
```bash
# 查找占用端口的进程
lsof -i :8081  # Linux/macOS
netstat -ano | findstr :8081  # Windows

# 结束进程
kill -9 <PID>  # Linux/macOS
taskkill /PID <PID> /F  # Windows
```

#### 2. 依赖安装失败
```bash
# 清理缓存并重新安装
npm cache clean --force
rm -rf node_modules package-lock.json
npm install
```

#### 3. WebSocket 连接失败
- 检查防火墙设置
- 确认后端服务正常运行
- 验证 WebSocket 地址是否正确
- 检查代理配置（如果使用 Nginx/Apache）

#### 4. 页面空白或加载失败
- 检查前端构建是否成功
- 验证静态文件路径配置
- 查看浏览器控制台错误信息

### 8.2 日志分析

查看后端日志：
```bash
# 实时查看日志
tail -f websocket.log

# 搜索特定关键字
grep "ERROR" websocket.log
```

## 9. 性能优化

### 9.1 后端优化

1. JVM 参数调优：
   ```bash
   java -Xms512m -Xmx1024m -jar target/webSocket-1.0-SNAPSHOT.jar
   ```

2. 连接数限制：
   在 [application.properties](file:///D:/database/webSocket/src/main/resources/application.properties) 中配置：
   ```properties
   # Tomcat 配置
   server.tomcat.max-connections=8192
   server.tomcat.max-threads=200
   ```

### 9.2 前端优化

1. 启用 gzip 压缩（Nginx）：
   ```nginx
   gzip on;
   gzip_types text/plain text/css application/json application/javascript text/xml application/xml;
   ```

2. 静态资源缓存：
   ```nginx
   location ~* \.(js|css|png|jpg|jpeg|gif|ico|svg)$ {
       expires 1y;
       add_header Cache-Control "public, immutable";
   }
   ```

## 10. 安全加固

### 10.1 WebSocket 安全

1. 使用 WSS（WebSocket Secure）：
   配置 SSL 证书并使用 `wss://` 协议

2. 验证 Origin 头：
   ```java
   registry.addHandler(...)
           .setAllowedOrigins("https://yourdomain.com");
   ```

### 10.2 服务器安全

1. 配置防火墙：
   ```bash
   # 只开放必要端口
   ufw allow 80
   ufw allow 443
   ufw allow 22
   ufw enable
   ```

2. 定期更新系统和依赖包

## 11. 备份和恢复

### 11.1 数据备份

```bash
# 备份项目代码
tar -czf websocket-backup-$(date +%Y%m%d).tar.gz webSocket

# 备份日志文件
tar -czf websocket-logs-$(date +%Y%m%d).tar.gz /var/log/websocket/
```

### 11.2 灾难恢复

1. 恢复项目代码：
   ```bash
   tar -xzf websocket-backup-xxxxxx.tar.gz
   ```

2. 重新部署应用

## 12. 版本升级

### 12.1 后端升级

1. 获取最新代码：
   ```bash
   git pull
   ```

2. 重新构建：
   ```bash
   mvn clean package
   ```

3. 重启服务：
   ```bash
   # 使用 systemd
   sudo systemctl restart websocket.service
   
   # 或手动重启
   pkill -f webSocket-1.0-SNAPSHOT.jar
   nohup java -jar target/webSocket-1.0-SNAPSHOT.jar > websocket.log 2>&1 &
   ```

### 12.2 前端升级

1. 获取最新代码并安装依赖：
   ```bash
   git pull
   cd frontend
   npm install
   ```

2. 重新构建：
   ```bash
   npm run build
   ```

3. 重启前端服务或重新加载 Nginx 配置

## 13. 总结

通过本文档，您可以完成 WebSocket 聊天室项目的完整部署流程。从环境准备到生产部署，从监控日志到故障排除，文档提供了详细的步骤和说明。

部署过程中需要注意的关键点包括：
1. 确保环境依赖正确安装和配置
2. 正确配置应用端口和 WebSocket 路径
3. 合理配置反向代理（如 Nginx）
4. 做好监控和日志管理
5. 定期进行安全加固和版本升级

按照本文档操作，您应该能够成功部署并运行 WebSocket 聊天室项目。