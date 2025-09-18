# WebSocket 前端项目

这是一个基于 uniapp + Vue + Element UI 的 WebSocket 客户端示例项目。

## 项目结构

```
frontend/
├── public/              # 静态资源文件
│   └── index.html      # HTML模板
├── src/                # 源代码目录
│   ├── components/     # 组件目录
│   ├── App.vue         # 主组件
│   └── main.js         # 入口文件
├── package.json        # 项目配置文件
└── webpack.config.js   # webpack配置文件
```

## 功能特性

- 使用 WebSocket 与后端建立连接
- 实时发送和接收消息
- 显示消息历史记录
- 使用 Element UI 组件库构建用户界面

## 安装依赖

```bash
npm install
```

## 开发运行

```bash
npm run dev
```

## 构建项目

```bash
npm run build
```

## 使用说明

1. 启动后端 WebSocket 服务
2. 修改 App.vue 中的 WebSocket 服务器地址（如果需要）
3. 运行前端项目
4. 在界面中点击"连接"按钮建立 WebSocket 连接
5. 输入消息内容并点击"发送消息"按钮发送消息
6. 在消息记录区域查看发送和接收的消息

## 注意事项

- 确保后端 WebSocket 服务正在运行
- 默认连接地址为 `ws://localhost:8080/websocket`
- 可以根据实际部署情况修改连接地址