# Tesseract OCR 语言包配置

## 需要的语言包文件

### 1. 英文语言包
- 文件名：`eng.traineddata`
- 下载地址：https://github.com/tesseract-ocr/tessdata/raw/main/eng.traineddata

### 2. 简体中文语言包
- 文件名：`chi_sim.traineddata`
- 下载地址：https://github.com/tesseract-ocr/tessdata/raw/main/chi_sim.traineddata

## 下载步骤

### 方法1：直接下载
1. 打开上述链接下载文件
2. 将下载的 `.traineddata` 文件放入此 `tessdata` 目录

### 方法2：使用命令行下载
```bash
cd tessdata
# 下载英文语言包
curl -O https://github.com/tesseract-ocr/tessdata/raw/main/eng.traineddata
# 下载简体中文语言包
curl -O https://github.com/tesseract-ocr/tessdata/raw/main/chi_sim.traineddata
```

### 方法3：Windows PowerShell
```powershell
cd tessdata
# 下载英文语言包
Invoke-WebRequest -Uri "https://github.com/tesseract-ocr/tessdata/raw/main/eng.traineddata" -OutFile "eng.traineddata"
# 下载简体中文语言包
Invoke-WebRequest -Uri "https://github.com/tesseract-ocr/tessdata/raw/main/chi_sim.traineddata" -OutFile "chi_sim.traineddata"
```

## 验证安装
下载完成后，tessdata目录应该包含：
- eng.traineddata
- chi_sim.traineddata

文件大小应该在20-50MB之间。