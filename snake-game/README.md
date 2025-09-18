# 贪吃蛇多人游戏

这是一个基于 WebSocket 的多人贪吃蛇游戏，支持多个玩家同时在线游戏。

## 项目结构

```
snake-game/
├── backend/           # 后端项目
│   ├── src/
│   │   ├── main/java/com/example/snakegame/
│   │   │   ├── SnakeGameApplication.java    # Spring Boot 启动类
│   │   │   ├── config/                      # 配置类
│   │   │   ├── model/                       # 数据模型
│   │   │   ├── service/                     # 游戏逻辑服务
│   │   │   └── handler/                     # WebSocket 处理器
│   │   └── resources/
│   │       └── application.properties       # 应用配置
│   └── pom.xml                              # Maven 配置
└── frontend/          # 前端项目
    ├── public/
    ├── src/
    │   ├── App.vue                          # 主页面组件
    │   └── main.js                          # 应用入口
    ├── package.json                         # npm 配置
    └── webpack.config.js                    # Webpack 配置
```

## 技术栈

### 后端
- Java 8
- Spring Boot 2.7.0
- Spring WebSocket
- Maven

### 剑桥
- Vue.js 2.6
- Element UI
- HTML5 Canvas
- Webpack 5

## 运行项目

### 后端运行

1. 进入后端目录：
   ```bash
   cd backend
   ```

2. 编译项目：
   ```bash
   mvn clean compile
   ```

3. 运行项目：
   ```bash
   mvn spring-boot:run
   ```

   后端服务将在 `http://localhost:8082` 启动。

### 前端运行

1. 进入前端目录：
   ```bash
   cd frontend
   ```

2. 安装依赖：
   ```bash
   npm install
   ```

3. 启动开发服务器：
   ```bash
   npm run dev
   ```

   前端将在 `http://localhost:9002` 启动。

## 游戏玩法

1. 打开浏览器访问 `http://localhost:9002`
2. 输入玩家名称并点击"连接游戏"
3. 点击"开始游戏"按钮开始游戏
4. 使用方向键控制蛇的移动：
   - ↑ 向上移动
   - ↓ 向下移动
   - ← 向左移动
   - → 向右移动
5. 控制蛇吃红色食物来增加长度和得分
6. 避免撞墙或撞到自己和其他玩家的蛇

## 功能特点

- 多人同时在线游戏
- 实时同步游戏状态
- 玩家碰撞检测
- 食物随机生成
- 得分统计
- 玩家区分（不同颜色的蛇）

## API 接口

### WebSocket 地址
```
ws://129.204.45.65:8082/game
```

### 消息格式

#### 客户端发送消息

1. 加入游戏：
   ```json
   {
     "type": "join",
     "name": "玩家名称"
   }
   ```

2. 控制方向：
   ```json
   {
     "type": "direction",
     "direction": "UP|DOWN|LEFT|RIGHT"
   }
   ```

3. 开始游戏：
   ```json
   {
     "type": "start"
   }
   ```

#### 服务端发送消息

1. 欢迎消息：
   ```json
   {
     "type": "welcome",
     "message": "欢迎信息"
   }
   ```

2. 加入确认：
   ```json
   {
     "type": "joined",
     "snakeId": "玩家ID",
     "name": "玩家名称"
   }
   ```

3. 游戏状态：
   ```json
   {
     "type": "gameState",
     "state": {
       "snakes": {
         "玩家ID": {
           "id": "玩家ID",
           "name": "玩家名称",
           "body": [{"x": 10, "y": 10}],
           "direction": "RIGHT",
           "alive": true,
           "score": 0
         }
       },
       "foods": [
         {"position": {"x": 5, "y": 5}, "value": 10}
       ],
       "width": 30,
       "height": 20,
       "gameRunning": true
     }
   }
   ```

4. 错误消息：
   ```json
   {
     "type": "error",
     "message": "错误信息"
   }
   ```

## 扩展建议

1. 添加游戏房间功能
2. 实现排行榜系统
3. 增加游戏难度等级
4. 添加音效和背景音乐
5. 实现聊天功能
6. 添加游戏回放功能
7. 增加道具系统
8. 实现观战模式