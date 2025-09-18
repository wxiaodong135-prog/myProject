# 文件转换器系统

一个功能完整的PDF、Word、Excel文件相互转换工具，基于Spring Boot后端和Vue.js前端实现。

## 功能特性

- ✅ PDF转Word
- ✅ PDF转Excel
- ✅ Word转PDF
- ✅ Word转Excel
- ✅ Excel转PDF
- ✅ Excel转Word
- ✅ 拖拽文件上传
- ✅ 实时转换进度
- ✅ 响应式设计

## 技术栈

### 后端
- **Spring Boot 3.2.0** - 后端框架
- **Apache POI** - 处理Excel和Word文件
- **iText/PDFBox** - 处理PDF文件
- **Maven** - 构建工具

### 前端
- **Vue.js 3** - 前端框架
- **Axios** - HTTP客户端
- **Webpack** - 构建工具

## 快速开始

### 1. 启动后端服务

```bash
cd file-converter-system/backend
mvn spring-boot:run
```

后端服务将在 http://localhost:8080 启动

### 2. 启动前端服务

```bash
cd file-converter-system/frontend
npm install
npm run dev
```

前端服务将在 http://localhost:3000 启动

### 3. 使用应用

1. 打开浏览器访问 http://localhost:3000
2. 选择要转换的文件（支持PDF、DOC、DOCX、XLS、XLSX格式）
3. 选择目标转换格式
4. 点击转换按钮
5. 下载转换后的文件

## 支持的文件格式

| 源格式 | 目标格式 |
|--------|----------|
| PDF    | DOCX, XLSX |
| DOCX   | PDF, XLSX |
| DOC    | PDF, XLSX |
| XLSX   | PDF, DOCX |
| XLS    | PDF, DOCX |

## 项目结构

```
file-converter-system/
├── backend/
│   ├── src/main/java/com/fileconverter/
│   │   ├── controller/    # REST API控制器
│   │   ├── service/       # 业务逻辑服务
│   │   ├── config/        # 配置类
│   │   └── model/         # 数据模型
│   ├── src/main/resources/
│   │   └── application.properties
│   └── pom.xml
├── frontend/
│   ├── src/
│   │   ├── components/    # Vue组件
│   │   ├── assets/        # 静态资源
│   │   └── utils/         # 工具函数
│   ├── public/
│   ├── package.json
│   └── webpack.config.js
└── README.md
```

## 开发说明

### 后端开发
- 主要转换逻辑在 `FileConversionService.java` 中
- REST API端点在 `FileConverterController.java` 中定义
- 支持最大50MB文件上传

### 前端开发
- 主组件在 `App.vue` 中
- 支持拖拽上传和进度显示
- 响应式设计，支持移动端

## 注意事项

1. 确保Java 17+已安装
2. 确保Node.js 16+已安装
3. 大文件转换可能需要较长时间
4. 建议在稳定的网络环境下使用

## 许可证

MIT License