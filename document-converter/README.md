# 文档格式转换工具

这是一个支持 Word、Excel 和 PDF 格式之间相互转换的工具。使用 Java 后端和 HTML 前端实现，支持拖拽上传和文件转换功能。

## 功能特性

1. Word (.doc, .docx) 转 PDF
2. Excel (.xls, .xlsx) 转 PDF
3. PDF 转 Word (.docx)

## 技术栈

### 后端
- Java 11+
- Spring Boot 2.7
- Apache POI - 用于处理 Word 和 Excel 文档
- iText 7 - 用于 PDF 处理
- Maven - 项目构建工具

### 前端
- HTML5
- CSS3
- JavaScript (原生，无框架依赖)
- Fetch API - 用于与后端通信

## 项目结构

```
document-converter/
├── backend/           # 后端代码
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── com/example/documentconverter/
│   │       │       ├── DocumentConverterApplication.java
│   │       │       ├── controller/
│   │       │       │   └── ConvertController.java
│   │       │       └── service/
│   │       │           └── DocumentConverterService.java
│   │       └── resources/
│   │           └── application.properties
│   └── pom.xml
├── frontend/          # 前端代码
│   └── index.html
└── README.md
```

## 安装和运行

### 后端

1. 确保已安装 Java 11+ 和 Maven
2. 进入后端目录:
   ```
   cd backend
   ```
3. 构建项目:
   ```
   mvn clean install
   ```
4. 运行应用:
   ```
   mvn spring-boot:run
   ```
   或者
   ```
   java -jar target/document-converter-1.0-SNAPSHOT.jar
   ```

后端服务将在 `http://localhost:8080` 启动。

### 前端

1. 在浏览器中打开 [frontend/index.html](frontend/index.html) 文件
2. 或者部署到 Web 服务器进行访问

## 使用说明

1. 打开前端页面
2. 选择要转换的文件类型对应的区域
3. 通过点击选择文件或拖拽文件到指定区域上传文件
4. 点击相应转换按钮开始转换
5. 转换完成后文件将自动下载

## API 接口

### Word 转 PDF
```
POST /api/convert/word-to-pdf
Content-Type: multipart/form-data
参数: file (上传的Word文件)
返回: 转换后的PDF文件
```

### Excel 转 PDF
```
POST /api/convert/excel-to-pdf
Content-Type: multipart/form-data
参数: file (上传的Excel文件)
返回: 转换后的PDF文件
```

### PDF 转 Word
```
POST /api/convert/pdf-to-word
Content-Type: multipart/form-data
参数: file (上传的PDF文件)
返回: 转换后的Word文件
```

## 注意事项

1. 文件大小限制：默认最大支持 10MB 文件
2. PDF 转 Word 功能为简化实现，复杂 PDF 转换需要更专业的处理
3. 转换过程在服务器端进行，需要网络连接
4. 临时文件会存储在系统临时目录中，转换完成后自动清理

## 扩展功能建议

1. 添加更多格式支持（如 PowerPoint）
2. 实现 PDF 转 Excel 功能
3. 增加批量转换功能
4. 添加转换历史记录
5. 支持转换进度显示
6. 添加文件预览功能
7. 实现更复杂的 PDF 解析和转换