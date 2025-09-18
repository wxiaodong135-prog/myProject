# WebSocket 后端项目

这是一个基于 Java + Spring Boot 的 WebSocket 服务端示例项目。

## 项目结构

```
src/
├── main/
│   ├── java/
│   │   └── org/example/websocket/
│   │       ├── WebSocketApplication.java      # Spring Boot 启动类
│   │       ├── config/                        # 配置类目录
│   │       │   └── WebSocketConfig.java       # WebSocket 配置类
│   │       ├── controller/                    # 控制器目录
│   │       │   └── HomeController.java        # 首页控制器
│   │       ├── model/                         # 数据模型目录
│   │       │   └── Message.java               # 消息实体类
│   │       ├── service/                       # 服务类目录
│   │       │   └── WebSocketServer.java       # WebSocket 服务端点
│   │       └── util/                          # 工具类目录
│   │           └── MessageUtils.java          # 消息处理工具类
│   └── resources/                             # 资源文件目录
pom.xml                                        # Maven 配置文件
```

## 技术栈

- Java 8
- Spring Boot 2.7.0
- Spring WebSocket
- Jackson (JSON处理)
- Maven 3.x

## 功能特性

- 基于注解的 WebSocket 服务端点实现
- 支持多客户端连接
- 消息广播功能
- JSON格式消息处理
- 在线用户统计
- 简单的连接管理和错误处理

## 安装依赖

```bash
mvn clean compile
```

## 运行项目

```bash
mvn spring-boot:run
```

或者

```bash
mvn clean package
java -jar target/webSocket-1.0-SNAPSHOT.jar
```

## WebSocket 端点

- URL: `ws://129.204.45.65:8080/websocket`
- 协议: WebSocket

## 消息格式

服务端支持两种消息格式：

### 1. 文本消息
直接发送文本内容，服务端会进行简单处理：
- `@all 消息内容` - 群发消息
- `@count` - 查询在线人数

### 2. JSON消息
发送JSON格式的消息，包含以下字段：
```json
{
  "type": "消息类型(chat/system/onlineCount)",
  "content": "消息内容",
  "sender": "发送者(可选)",
  "receiver": "接收者(可选)",
  "timestamp": "时间戳(可选)"
}
```

## 包结构说明

- `config`: 存放配置类，如WebSocket配置
- `controller`: 存放控制器类，处理HTTP请求
- `model`: 存放数据模型类，如消息实体
- `service`: 存放业务逻辑类，如WebSocket服务端点
- `util`: 存放工具类，如消息处理工具

## WebSocketServer 类说明

`WebSocketServer` 类使用 `@ServerEndpoint` 注解标识为 WebSocket 端点，包含以下主要方法：

- `onOpen()`: 客户端连接时调用
- `onClose()`: 连接关闭时调用
- `onMessage()`: 收到客户端消息时调用
- `onError()`: 发生错误时调用
- `sendMessage()`: 向客户端发送消息的方法
- `sendAllMessage()`: 向所有客户端发送消息的方法

## MessageUtils 工具类

提供JSON消息的序列化和反序列化功能：
- `toJson()`: 将Message对象转换为JSON字符串
- `fromJson()`: 将JSON字符串转换为Message对象
- `createSystemMessage()`: 创建系统消息
- `createWelcomeMessage()`: 创建欢迎消息
- `createChatMessage()`: 创建聊天消息
- `createOnlineCountMessage()`: 创建在线人数消息

## 注意事项

- 服务默认运行在 8080 端口
- 可以通过修改 [WebSocketApplication.java](file:///D:/database/webSocket/src/main/java/org/example/websocket/WebSocketApplication.java#L3-L11) 中的 `server.port` 属性更改端口
- 当前实现为简单的消息广播，所有客户端会收到相同的消息
- 支持JSON格式和文本格式的消息