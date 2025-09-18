package com.fileconverter.service;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.usermodel.*;
import org.apache.poi.xwpf.usermodel.IBodyElement;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.beans.factory.annotation.Value;

import java.io.*;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Map;
import java.util.HashMap;

@Service
public class FileConversionService {
    
    @Value("${tessdata.prefix}")
    private String tessDataPrefix;

    // 定义文档模板关键词
    private static final Map<String, String[]> TEMPLATE_KEYWORDS = new HashMap<>();
    
    static {
        // 劳动合同模板关键词
        TEMPLATE_KEYWORDS.put("劳动合同", new String[]{
            "劳动合同", "甲方", "乙方", "劳动合同期限", "工作内容", 
            "工作地点", "工作时间", "劳动报酬", "社会保险", "劳动保护",
            "劳动条件", "职业危害防护", "合同变更", "合同解除", "合同终止",
            "违约责任", "争议处理", "签订日期", "签字盖章"
        });
        
        // 保密协议模板关键词
        TEMPLATE_KEYWORDS.put("保密协议", new String[]{
            "保密协议", "保密信息", "保密义务", "保密期限", "违约责任",
            "甲方", "乙方", "泄密", "赔偿", "协议期限"
        });
        
        // 服务合同模板关键词
        TEMPLATE_KEYWORDS.put("服务合同", new String[]{
            "服务合同", "服务内容", "服务期限", "服务费用", "双方权利义务",
            "甲方", "乙方", "付款方式", "违约责任", "争议解决"
        });
    }

    public byte[] convertPdfToWord(MultipartFile file) throws IOException {
        // 文件大小检查 - 限制最大100MB
        final long MAX_FILE_SIZE = 100 * 1024 * 1024; // 100MB
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("文件过大，请上传小于100MB的PDF文件");
        }
        
        try (PDDocument document = PDDocument.load(file.getInputStream())) {
            // 检查是否匹配特定模板
            String templateType = detectTemplateType(document);
            
            // 使用自定义的PDFTextStripper来保留格式
            CustomPDFTextStripper stripper = new CustomPDFTextStripper();
            stripper.setSortByPosition(true);
            stripper.setStartPage(1);
            stripper.setEndPage(document.getNumberOfPages());
            
            String text = stripper.getText(document);
            
            // 清理和验证提取的文本
            if (text == null) {
                text = "";
            }
            
            text = text.trim();
            
            // 如果提取到的文本为空或很少，尝试OCR处理
            if (text.isEmpty() || text.length() < 10) {
                text = performOcrOnPdf(document);
            }
            
            try (XWPFDocument wordDoc = new XWPFDocument()) {
                // 如果检测到特定模板类型，使用模板化处理
                if (templateType != null && !templateType.isEmpty()) {
                    // 添加模板识别说明
                    XWPFParagraph templateNote = wordDoc.createParagraph();
                    XWPFRun templateRun = templateNote.createRun();
                    templateRun.setText("【模板识别】检测到文档类型: " + templateType);
                    templateRun.setBold(true);
                    templateRun.addBreak();
                    templateRun.setText("已按照" + templateType + "模板格式进行优化转换");
                    templateRun.addBreak();
                    templateRun.addBreak();
                    
                    // 应用模板化处理
                    applyTemplateFormatting(wordDoc, text, templateType);
                } else {
                    // 使用通用处理方法
                    processGenericDocument(wordDoc, text);
                }
                
                // 添加OCR使用说明（如果适用）
                if (text.contains("[OCR处理]")) {
                    XWPFParagraph ocrNote = wordDoc.createParagraph();
                    XWPFRun ocrRun = ocrNote.createRun();
                    ocrRun.addBreak();
                    ocrRun.setText("--- OCR处理说明 ---");
                    ocrRun.setBold(true);
                    ocrRun.addBreak();
                    ocrRun.setText("原文档为扫描版PDF，已使用OCR技术提取文字");
                    ocrRun.addBreak();
                    ocrRun.setText("可能存在识别误差，建议人工校对");
                }
                
                // 添加文件信息
                XWPFParagraph footerParagraph = wordDoc.createParagraph();
                XWPFRun footerRun = footerParagraph.createRun();
                footerRun.addBreak();
                footerRun.addBreak();
                footerRun.setText("--- 转换信息 ---");
                footerRun.setBold(true);
                footerRun.addBreak();
                footerRun.setText("源文件: " + file.getOriginalFilename());
                footerRun.addBreak();
                if (templateType != null && !templateType.isEmpty()) {
                    footerRun.setText("文档类型: " + templateType + "（模板识别）");
                    footerRun.addBreak();
                }
                footerRun.setText("文件大小: " + (file.getSize() / 1024) + " KB");
                footerRun.addBreak();
                footerRun.setText("转换时间: " + java.time.LocalDateTime.now().toString());
                footerRun.addBreak();
                footerRun.setText("页数: " + document.getNumberOfPages());
                
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                wordDoc.write(outputStream);
                return outputStream.toByteArray();
            }
        }
    }
    
    /**
     * 检测文档模板类型
     * @param document PDF文档
     * @return 模板类型名称，如果未识别则返回null
     * @throws IOException
     */
    private String detectTemplateType(PDDocument document) throws IOException {
        PDFTextStripper stripper = new PDFTextStripper();
        stripper.setSortByPosition(true);
        String text = stripper.getText(document);
        
        if (text == null || text.isEmpty()) {
            return null;
        }
        
        text = text.toLowerCase();
        
        // 检查每个模板类型
        for (Map.Entry<String, String[]> entry : TEMPLATE_KEYWORDS.entrySet()) {
            String templateName = entry.getKey();
            String[] keywords = entry.getValue();
            
            int matchCount = 0;
            for (String keyword : keywords) {
                if (text.contains(keyword.toLowerCase())) {
                    matchCount++;
                }
            }
            
            // 如果匹配超过50%的关键词，则认为是该模板
            if (matchCount >= keywords.length / 2) {
                return templateName;
            }
        }
        
        return null;
    }
    
    /**
     * 应用模板格式化处理
     * @param wordDoc Word文档
     * @param text 文本内容
     * @param templateType 模板类型
     */
    private void applyTemplateFormatting(XWPFDocument wordDoc, String text, String templateType) {
        // 按换行符分割文本，保留原始格式
        String[] lines = text.split("\n");
        
        for (String line : lines) {
            XWPFParagraph paragraph = wordDoc.createParagraph();
            XWPFRun run = paragraph.createRun();
            run.setText(line);
            
            // 根据模板类型和内容特征应用格式化
            if ("劳动合同".equals(templateType)) {
                applyEmploymentContractFormatting(paragraph, run, line);
            } else if ("保密协议".equals(templateType)) {
                applyConfidentialityAgreementFormatting(paragraph, run, line);
            } else {
                // 通用标题识别
                String trimmedText = line.trim();
                if (trimmedText.length() > 0 && trimmedText.length() < 100 && 
                    (trimmedText.equals(trimmedText.toUpperCase()) || 
                     Character.isDigit(trimmedText.charAt(0)))) {
                    run.setBold(true);
                    run.setFontSize(14);
                }
            }
        }
    }
    
    /**
     * 处理通用文档
     * @param wordDoc Word文档
     * @param text 文本内容
     */
    private void processGenericDocument(XWPFDocument wordDoc, String text) {
        // 如果提取到有效文本，按段落处理
        if (!text.isEmpty()) {
            // 按换行符分割文本，保留原始格式
            String[] lines = text.split("\n");
            
            for (String line : lines) {
                XWPFParagraph paragraph = wordDoc.createParagraph();
                XWPFRun run = paragraph.createRun();
                run.setText(line);
                
                // 简单的标题识别
                String trimmedText = line.trim();
                if (trimmedText.length() > 0 && trimmedText.length() < 100 && 
                    (trimmedText.equals(trimmedText.toUpperCase()) || 
                     Character.isDigit(trimmedText.charAt(0)))) {
                    run.setBold(true);
                    run.setFontSize(14);
                }
                
                // 首行缩进处理
                if (!line.startsWith(" ") && trimmedText.length() > 20) {
                    paragraph.setIndentationFirstLine(200);
                }
            }
        } else {
            // 没有提取到文本，创建提示信息
            XWPFParagraph paragraph = wordDoc.createParagraph();
            XWPFRun run = paragraph.createRun();
            run.setText("PDF转Word转换结果");
            run.setBold(true);
            run.setFontSize(16);
            
            XWPFParagraph infoParagraph = wordDoc.createParagraph();
            XWPFRun infoRun = infoParagraph.createRun();
            infoRun.setText("未能从PDF文档中提取到可编辑的文本内容。");
            infoRun.addBreak();
            infoRun.addBreak();
            infoRun.setText("可能原因：");
            infoRun.addBreak();
            infoRun.setText("1. PDF为扫描版文档（图片型PDF），OCR处理失败");
            infoRun.addBreak();
            infoRun.setText("2. PDF内容受密码保护或加密");
            infoRun.addBreak();
            infoRun.setText("3. PDF文件损坏或格式不兼容");
            infoRun.addBreak();
            infoRun.addBreak();
            infoRun.setText("建议解决方案：");
            infoRun.addBreak();
            infoRun.setText("• 使用专业OCR工具手动处理扫描版PDF");
            infoRun.addBreak();
            infoRun.setText("• 检查PDF文件是否完整");
        }
    }
    
    /**
     * 应用劳动合同格式化
     * @param paragraph 段落
     * @param run 文本运行
     * @param line 行文本
     */
    private void applyEmploymentContractFormatting(XWPFParagraph paragraph, XWPFRun run, String line) {
        String trimmedLine = line.trim();
        
        // 标题格式化（更大字号+加粗+居中）
        if (trimmedLine.contains("劳动合同") && trimmedLine.length() < 20) {
            run.setBold(true);
            run.setFontSize(22);
            paragraph.setAlignment(org.apache.poi.xwpf.usermodel.ParagraphAlignment.CENTER);
            return;
        }
        
        // 章节标题格式化（加粗+稍大字号）
        if ((trimmedLine.contains("第一章") || trimmedLine.contains("第二章") || 
             trimmedLine.contains("第三章") || trimmedLine.contains("第四章") ||
             trimmedLine.contains("第五章") || trimmedLine.contains("第六章") ||
             trimmedLine.contains("第七章") || trimmedLine.contains("第八章") ||
             trimmedLine.contains("第九章") || trimmedLine.contains("第十章") ||
             trimmedLine.matches("第[一二三四五六七八九十]+章.*")) && trimmedLine.length() < 30) {
            run.setBold(true);
            run.setFontSize(16);
            paragraph.setAlignment(org.apache.poi.xwpf.usermodel.ParagraphAlignment.CENTER);
            paragraph.setSpacingAfter(200);
            return;
        }
        
        // 条款标题格式化（加粗）
        if ((trimmedLine.contains("第一条") || trimmedLine.contains("第二条") || 
             trimmedLine.contains("第三条") || trimmedLine.contains("第四条") ||
             trimmedLine.contains("第五条") || trimmedLine.contains("第六条") ||
             trimmedLine.contains("第七条") || trimmedLine.contains("第八条") ||
             trimmedLine.contains("第九条") || trimmedLine.contains("第十条") ||
             trimmedLine.matches("第[一二三四五六七八九十]+条.*")) && trimmedLine.length() < 50) {
            run.setBold(true);
            run.setFontSize(14);
            paragraph.setSpacingBefore(100);
            paragraph.setSpacingAfter(100);
            return;
        }
        
        // 甲方乙方标识格式化
        if (trimmedLine.startsWith("甲方") && trimmedLine.length() < 50) {
            run.setBold(true);
            paragraph.setSpacingBefore(100);
            return;
        }
        
        if (trimmedLine.startsWith("乙方") && trimmedLine.length() < 50) {
            run.setBold(true);
            return;
        }
        
        // 项目标识格式化（加粗）
        if ((trimmedLine.startsWith("一、") || trimmedLine.startsWith("二、") || 
             trimmedLine.startsWith("三、") || trimmedLine.startsWith("四、") ||
             trimmedLine.startsWith("五、") || trimmedLine.startsWith("六、") ||
             trimmedLine.startsWith("七、") || trimmedLine.startsWith("八、") ||
             trimmedLine.startsWith("九、") || trimmedLine.startsWith("十、")) && 
             trimmedLine.length() < 30) {
            run.setBold(true);
            return;
        }
        
        // 项目内容格式化（缩进）
        if ((trimmedLine.startsWith("（") || trimmedLine.startsWith("(") ||
             trimmedLine.matches("[0-9]+[、.．)]") || trimmedLine.matches("[①②③④⑤⑥⑦⑧⑨⑩]")) && 
             trimmedLine.length() > 5) {
            paragraph.setIndentationFirstLine(400); // 首行缩进
            return;
        }
        
        // 签字区域格式化
        if (trimmedLine.contains("签字") || trimmedLine.contains("盖章") || 
            trimmedLine.contains("日期") || trimmedLine.contains("法定代表人")) {
            paragraph.setSpacingBefore(100);
            return;
        }
        
        // 通用文本格式化
        paragraph.setIndentationFirstLine(200); // 一般段落首行缩进
    }
    
    /**
     * 应用保密协议格式化
     * @param paragraph 段落
     * @param run 文本运行
     * @param line 行文本
     */
    private void applyConfidentialityAgreementFormatting(XWPFParagraph paragraph, XWPFRun run, String line) {
        String trimmedLine = line.trim();
        
        // 标题格式化
        if (trimmedLine.contains("保密协议") && trimmedLine.length() < 20) {
            run.setBold(true);
            run.setFontSize(22);
            paragraph.setAlignment(org.apache.poi.xwpf.usermodel.ParagraphAlignment.CENTER);
            paragraph.setSpacingAfter(300);
            return;
        }
        
        // 条款标题格式化
        if ((trimmedLine.startsWith("第一条") || trimmedLine.startsWith("第二条") || 
             trimmedLine.startsWith("第三条") || trimmedLine.startsWith("第四条") ||
             trimmedLine.startsWith("第五条") || trimmedLine.startsWith("第六条") ||
             trimmedLine.startsWith("第七条") || trimmedLine.startsWith("第八条") ||
             trimmedLine.startsWith("第九条") || trimmedLine.startsWith("第十条") ||
             trimmedLine.matches("第[一二三四五六七八九十]+条.*")) && trimmedLine.length() < 50) {
            run.setBold(true);
            run.setFontSize(14);
            paragraph.setSpacingBefore(200);
            paragraph.setSpacingAfter(100);
            return;
        }
        
        // 甲方乙方标识格式化
        if (trimmedLine.startsWith("甲方") || trimmedLine.startsWith("乙方")) {
            run.setBold(true);
            paragraph.setSpacingBefore(100);
            return;
        }
        
        // 项目内容格式化
        if ((trimmedLine.startsWith("（") || trimmedLine.startsWith("(") ||
             trimmedLine.matches("[0-9]+[、.．)]") || trimmedLine.matches("[①②③④⑤⑥⑦⑧⑨⑩]")) && 
             trimmedLine.length() > 5) {
            paragraph.setIndentationFirstLine(400);
            return;
        }
        
        // 通用文本格式化
        paragraph.setIndentationFirstLine(200);
    }
    
    private String performOcrOnPdf(PDDocument document) {
        try {
            net.sourceforge.tess4j.ITesseract tesseract = new net.sourceforge.tess4j.Tesseract();
            
            // 配置tessdata目录路径 - 从配置文件读取
            String tessDataPath = tessDataPrefix;
            java.io.File tessDataDir = new java.io.File(tessDataPath);
            if (!tessDataDir.exists()) {
                tessDataDir.mkdirs();
            }
            tesseract.setDatapath(tessDataPath);
            
            // 设置语言 - 支持英文和简体中文
            tesseract.setLanguage("eng+chi_sim");
            
            // 优化OCR参数以提高识别准确率
            tesseract.setOcrEngineMode(1); // 使用LSTM OCR引擎
            tesseract.setPageSegMode(3); // 自动页面分割
            tesseract.setTessVariable("preserve_interword_spaces", "1"); // 保留单词间距
            tesseract.setTessVariable("debug_file", "/dev/null");
            
            StringBuilder fullText = new StringBuilder();
            fullText.append("[OCR处理]\n");
            
            // 设置超时时间（60秒）
            final long TIMEOUT_MS = 60000;
            
            // 处理每一页
            for (int page = 0; page < document.getNumberOfPages(); page++) {
                try {
                    long startTime = System.currentTimeMillis();
                    
                    org.apache.pdfbox.rendering.PDFRenderer renderer = new org.apache.pdfbox.rendering.PDFRenderer(document);
                    // 使用适中DPI平衡准确率和处理时间
                    java.awt.image.BufferedImage image = renderer.renderImageWithDPI(page, 200);
                    
                    // 图像预处理以提高OCR准确率
                    image = preprocessImageForOcr(image);
                    
                    // 检查超时
                    if (System.currentTimeMillis() - startTime > TIMEOUT_MS) {
                        fullText.append("[第").append(page + 1).append("页处理超时，跳过]\n");
                        continue;
                    }
                    
                    String result = tesseract.doOCR(image);
                    fullText.append("[第").append(page + 1).append("页开始]\n");
                    fullText.append(result.trim()).append("\n");
                    fullText.append("[第").append(page + 1).append("页结束]\n\n");
                } catch (Exception e) {
                    fullText.append("[第").append(page + 1).append("页OCR处理失败: ").append(e.getMessage()).append("]\n\n");
                }
            }
            
            return fullText.toString();
        } catch (Exception e) {
            return "[OCR处理失败: " + e.getMessage() + "]";
        }
    }
    
    /**
     * 图像预处理以提高OCR识别准确率
     * @param image 原始图像
     * @return 处理后的图像
     */
    private java.awt.image.BufferedImage preprocessImageForOcr(java.awt.image.BufferedImage image) {
        // 转换为灰度图像
        java.awt.image.BufferedImage grayImage = new java.awt.image.BufferedImage(
            image.getWidth(), image.getHeight(), java.awt.image.BufferedImage.TYPE_BYTE_GRAY);
        java.awt.Graphics2D g2d = grayImage.createGraphics();
        g2d.drawImage(image, 0, 0, null);
        g2d.dispose();
        
        // 应用阈值化以增强对比度
        java.awt.image.BufferedImage binaryImage = new java.awt.image.BufferedImage(
            grayImage.getWidth(), grayImage.getHeight(), java.awt.image.BufferedImage.TYPE_BYTE_BINARY);
        
        // 获取图像数据
        int[] pixels = new int[grayImage.getWidth() * grayImage.getHeight()];
        grayImage.getRaster().getPixels(0, 0, grayImage.getWidth(), grayImage.getHeight(), pixels);
        
        // 计算平均亮度作为阈值
        long sum = 0;
        for (int pixel : pixels) {
            sum += pixel;
        }
        int threshold = (int) (sum / pixels.length);
        
        // 应用自适应阈值
        int[] binaryPixels = new int[pixels.length];
        for (int i = 0; i < pixels.length; i++) {
            binaryPixels[i] = pixels[i] > threshold ? 255 : 0;
        }
        
        binaryImage.getRaster().setPixels(0, 0, binaryImage.getWidth(), binaryImage.getHeight(), binaryPixels);
        
        return binaryImage;
    }
    
    /**
     * 后处理OCR文本结果，改善文本质量
     * @param text OCR识别的文本
     * @return 处理后的文本
     */
    private String postProcessOcrText(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        
        // 修复常见的OCR错误
        // 修复数字0和字母O的混淆
        text = text.replaceAll("([0-9])O", "$10");
        text = text.replaceAll("O([0-9])", "0$1");
        
        // 修复数字1和字母I/l的混淆
        text = text.replaceAll("([0-9])I", "$11");
        text = text.replaceAll("I([0-9])", "1$1");
        
        // 修复常见中文字符混淆
        text = text.replace("吕", "占"); // 常见的OCR错误
        
        // 修复多余的换行和空格
        text = text.replaceAll("[ ]{2,}", " "); // 多个空格替换为单个空格
        text = text.replaceAll("([\\r\\n]){3,}", "$1$1"); // 多个换行符替换为两个
        
        return text;
    }
    
    public byte[] convertWordToPdf(MultipartFile file) throws IOException {
        try (XWPFDocument document = new XWPFDocument(file.getInputStream())) {
            try (PDDocument pdfDoc = new PDDocument()) {
                // 页面设置 - 模拟Word A4页面
                final float MARGIN_TOP = 72;  // 1英寸
                final float MARGIN_BOTTOM = 72;
                final float MARGIN_LEFT = 72;
                final float MARGIN_RIGHT = 72;
                final float FONT_SIZE = 12;
                final float LINE_HEIGHT = 14.4f; // Word标准行距1.2倍
                final float PARAGRAPH_SPACING = 12; // 段前段后间距
                
                // 使用支持中文的字体
                org.apache.pdfbox.pdmodel.font.PDFont font;
                try {
                    font = org.apache.pdfbox.pdmodel.font.PDType0Font.load(pdfDoc, 
                        new java.io.File("C:/Windows/Fonts/simhei.ttf"));
                } catch (Exception e) {
                    font = org.apache.pdfbox.pdmodel.font.PDType1Font.HELVETICA;
                }
                
                // 计算页面可用区域
                PDRectangle pageSize = PDRectangle.A4;
                float usableWidth = pageSize.getWidth() - MARGIN_LEFT - MARGIN_RIGHT;
                float usableHeight = pageSize.getHeight() - MARGIN_TOP - MARGIN_BOTTOM;
                
                // 创建内容收集器
                List<String> contentLines = new ArrayList<>();
                
                // 深度内容提取：处理所有BodyElements
                for (IBodyElement element : document.getBodyElements()) {
                    if (element instanceof XWPFParagraph) {
                        XWPFParagraph paragraph = (XWPFParagraph) element;
                        String text = paragraph.getText();
                        if (text != null && !text.trim().isEmpty()) {
                            // 按行分割，保持原始格式
                            String[] lines = text.split("\n");
                            for (String line : lines) {
                                if (!line.trim().isEmpty()) {
                                    contentLines.add(line.trim());
                                }
                            }
                            contentLines.add(""); // 段落间隔
                        }
                    } else if (element instanceof XWPFTable) {
                        XWPFTable table = (XWPFTable) element;
                        for (XWPFTableRow row : table.getRows()) {
                            List<String> cellContents = new ArrayList<>();
                            for (XWPFTableCell cell : row.getTableCells()) {
                                cellContents.add(cell.getText().trim());
                            }
                            contentLines.add(String.join(" | ", cellContents));
                        }
                        contentLines.add(""); // 表格间隔
                    }
                }
                
                // 如果没有内容，添加提示
                if (contentLines.isEmpty()) {
                    contentLines.add("文档内容为空");
                }
                
                // 预计算所有内容行，包括换行后的实际行数
                List<String> allDisplayLines = new ArrayList<>();
                for (String contentLine : contentLines) {
                    if (contentLine.trim().isEmpty()) {
                        allDisplayLines.add(""); // 空行占位
                    } else {
                        // 处理长文本换行，获取实际显示行数
                        String[] wrappedLines = wrapText(contentLine, font, FONT_SIZE, usableWidth, pdfDoc);
                        allDisplayLines.addAll(Arrays.asList(wrappedLines));
                    }
                }
                
                // 计算每页最大行数（留出适当边距）
                int maxLinesPerPage = (int) ((usableHeight - 20) / LINE_HEIGHT);
                maxLinesPerPage = Math.max(maxLinesPerPage, 1); // 确保至少有一行
                
                // 分页处理
                int currentDisplayLineIndex = 0;
                while (currentDisplayLineIndex < allDisplayLines.size()) {
                    // 创建新页面
                    org.apache.pdfbox.pdmodel.PDPage page = new org.apache.pdfbox.pdmodel.PDPage(pageSize);
                    pdfDoc.addPage(page);
                    
                    org.apache.pdfbox.pdmodel.PDPageContentStream contentStream = 
                        new org.apache.pdfbox.pdmodel.PDPageContentStream(pdfDoc, page);
                    contentStream.beginText();
                    contentStream.setFont(font, FONT_SIZE);
                    contentStream.setLeading(LINE_HEIGHT);
                    
                    float startX = MARGIN_LEFT;
                    float startY = pageSize.getHeight() - MARGIN_TOP;
                    contentStream.newLineAtOffset(startX, startY);
                    
                    // 填充当前页面
                    int linesOnCurrentPage = 0;
                    while (linesOnCurrentPage < maxLinesPerPage && currentDisplayLineIndex < allDisplayLines.size()) {
                        String displayLine = allDisplayLines.get(currentDisplayLineIndex);
                        
                        if (displayLine.trim().isEmpty()) {
                            // 空行处理
                            contentStream.newLineAtOffset(0, -LINE_HEIGHT);
                        } else {
                            // 替换特殊字符并显示文本
                            String filteredLine = displayLine.replaceAll("[^\\u0020-\\u007E\\u4E00-\\u9FFF\\u3000-\\u303F\\uFF01-\\uFF5E]", "?");
                            contentStream.showText(filteredLine);
                            contentStream.newLineAtOffset(0, -LINE_HEIGHT);
                        }
                        
                        linesOnCurrentPage++;
                        currentDisplayLineIndex++;
                    }
                    
                    contentStream.endText();
                    contentStream.close();
                }
                
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                pdfDoc.save(outputStream);
                return outputStream.toByteArray();
            }
        }
    }
    
    private String[] wrapText(String text, org.apache.pdfbox.pdmodel.font.PDFont font, float fontSize, 
                              float maxWidth, PDDocument pdfDoc) throws IOException {
        if (text == null || text.trim().isEmpty()) {
            return new String[]{""};
        }
        
        List<String> lines = new ArrayList<>();
        String[] words = text.split("\\s+");
        StringBuilder currentLine = new StringBuilder();
        
        for (String word : words) {
            String testLine = currentLine.length() == 0 ? word : 
                currentLine.toString() + " " + word;
            
            try {
                float textWidth = font.getStringWidth(testLine) / 1000 * fontSize;
                
                if (textWidth <= maxWidth) {
                    currentLine.append(currentLine.length() == 0 ? word : " " + word);
                } else {
                    if (currentLine.length() > 0) {
                        lines.add(currentLine.toString());
                        currentLine = new StringBuilder(word);
                    } else {
                        // 单个单词太长，强制拆分
                        lines.add(word);
                        currentLine = new StringBuilder();
                    }
                }
            } catch (IllegalArgumentException e) {
                // 处理字体不支持的特殊字符，跳过该字符
                continue;
            }
        }
        
        if (currentLine.length() > 0) {
            lines.add(currentLine.toString());
        }
        
        return lines.toArray(new String[0]);
    }

    public byte[] convertExcelToPdf(MultipartFile file) throws IOException {
        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            
            try (PDDocument pdfDoc = new PDDocument()) {
                // 页面设置
                final float MARGIN_TOP = 50;
                final float MARGIN_BOTTOM = 50;
                final float MARGIN_LEFT = 50;
                final float MARGIN_RIGHT = 50;
                final float FONT_SIZE = 10;
                final float LINE_HEIGHT = 12;
                final float CELL_PADDING = 5;
                
                // 使用支持中文的字体
                org.apache.pdfbox.pdmodel.font.PDFont font;
                try {
                    font = org.apache.pdfbox.pdmodel.font.PDType0Font.load(pdfDoc, 
                        new java.io.File("C:/Windows/Fonts/simhei.ttf"));
                } catch (Exception e) {
                    font = org.apache.pdfbox.pdmodel.font.PDType1Font.HELVETICA;
                }
                
                // 获取最大行数和列数
                int maxRowNum = sheet.getLastRowNum() + 1;
                int maxColNum = 0;
                for (Row row : sheet) {
                    if (row.getLastCellNum() > maxColNum) {
                        maxColNum = row.getLastCellNum();
                    }
                }
                
                // 计算每页可容纳的行数
                float pageHeight = PDRectangle.A4.getHeight();
                float usableHeight = pageHeight - MARGIN_TOP - MARGIN_BOTTOM;
                int linesPerPage = (int) (usableHeight / LINE_HEIGHT);
                
                int currentRow = 0;
                while (currentRow < maxRowNum) {
                    // 创建新页面
                    org.apache.pdfbox.pdmodel.PDPage page = new org.apache.pdfbox.pdmodel.PDPage();
                    pdfDoc.addPage(page);
                    
                    org.apache.pdfbox.pdmodel.PDPageContentStream contentStream = 
                        new org.apache.pdfbox.pdmodel.PDPageContentStream(pdfDoc, page);
                    contentStream.beginText();
                    contentStream.setFont(font, FONT_SIZE);
                    
                    float currentY = page.getMediaBox().getHeight() - MARGIN_TOP;
                    
                    // 处理当前页面的行
                    for (int i = 0; i < linesPerPage && currentRow < maxRowNum; i++, currentRow++) {
                        Row row = sheet.getRow(currentRow);
                        if (row == null) {
                            continue;
                        }
                        
                        StringBuilder rowContent = new StringBuilder();
                        for (int j = 0; j < maxColNum; j++) {
                            Cell cell = row.getCell(j, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
                            if (cell != null) {
                                String cellValue = getCellValueAsString(cell);
                                // 替换无法显示的特殊字符
                                cellValue = cellValue.replaceAll("[^\\u0020-\\u007E\\u4E00-\\u9FFF\\u3000-\\u303F\\uFF01-\\uFF5E]", "?");
                                rowContent.append(cellValue).append(" | ");
                            } else {
                                rowContent.append(" | ");
                            }
                        }
                        
                        String line = rowContent.toString();
                        if (!line.trim().isEmpty()) {
                            contentStream.newLineAtOffset(MARGIN_LEFT, currentY);
                            contentStream.showText(line);
                            contentStream.newLineAtOffset(-MARGIN_LEFT, 0);
                        }
                        
                        currentY -= LINE_HEIGHT;
                    }
                    
                    contentStream.endText();
                    contentStream.close();
                }
                
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                pdfDoc.save(outputStream);
                return outputStream.toByteArray();
            }
        }
    }
    
    private String getCellValueAsString(Cell cell) {
        if (cell == null) {
            return "";
        }
        
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                } else {
                    return String.valueOf(cell.getNumericCellValue());
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            default:
                return "";
        }
    }



    public byte[] convertWordToExcel(MultipartFile file) throws IOException {
        try (XWPFDocument document = new XWPFDocument(file.getInputStream())) {
            try (Workbook workbook = new XSSFWorkbook()) {
                Sheet sheet = workbook.createSheet("Sheet1");
                int rowNum = 0;
                
                for (XWPFParagraph paragraph : document.getParagraphs()) {
                    Row row = sheet.createRow(rowNum++);
                    Cell cell = row.createCell(0);
                    cell.setCellValue(paragraph.getText());
                }
                
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                workbook.write(outputStream);
                return outputStream.toByteArray();
            }
        }
    }

    public byte[] convertPdfToExcel(MultipartFile file) throws IOException {
        // 文件大小检查 - 限制最大100MB
        final long MAX_FILE_SIZE = 100 * 1024 * 1024; // 100MB
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("文件过大，请上传小于100MB的PDF文件");
        }
        
        // 页数检查 - 限制最大100页
        try (PDDocument tempDoc = PDDocument.load(file.getInputStream())) {
            if (tempDoc.getNumberOfPages() > 100) {
                throw new IllegalArgumentException("页数过多，请上传少于100页的PDF文件");
            }
        }
        
        try (PDDocument document = PDDocument.load(file.getInputStream())) {
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);
            
            try (Workbook workbook = new XSSFWorkbook()) {
                Sheet sheet = workbook.createSheet("Sheet1");
                String[] lines = text.split("\n");
                
                for (int i = 0; i < lines.length; i++) {
                    Row row = sheet.createRow(i);
                    String[] cells = lines[i].split("\t|\\s{2,}"); // 支持制表符或多个空格分隔
                    for (int j = 0; j < cells.length && j < 50; j++) { // 限制列数避免过宽
                        Cell cell = row.createCell(j);
                        cell.setCellValue(cells[j].trim());
                    }
                }
                
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                workbook.write(outputStream);
                return outputStream.toByteArray();
            }
        }
    }

    public byte[] convertExcelToWord(MultipartFile file) throws IOException {
        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            
            try (XWPFDocument wordDoc = new XWPFDocument()) {
                for (Row row : sheet) {
                    StringBuilder rowContent = new StringBuilder();
                    for (Cell cell : row) {
                        if (cell != null) {
                            rowContent.append(cell.toString()).append(" ");
                        }
                    }
                    
                    if (rowContent.toString().trim().length() > 0) {
                        XWPFParagraph paragraph = wordDoc.createParagraph();
                        XWPFRun run = paragraph.createRun();
                        run.setText(rowContent.toString().trim());
                    }
                }
                
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                wordDoc.write(outputStream);
                return outputStream.toByteArray();
            }
        }
    }

    public byte[] splitPdfByPages(MultipartFile file, int startPage, int endPage) throws IOException {
        try (PDDocument document = PDDocument.load(file.getInputStream())) {
            if (startPage < 1 || endPage > document.getNumberOfPages() || startPage > endPage) {
                throw new IllegalArgumentException("页码范围无效");
            }

            PDDocument newDocument = new PDDocument();
            for (int i = startPage - 1; i < endPage; i++) {
                newDocument.addPage(document.getPage(i));
            }

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            newDocument.save(outputStream);
            newDocument.close();
            return outputStream.toByteArray();
        }
    }

    public byte[] splitPdfByFixedPages(MultipartFile file, int pagesPerSplit) throws IOException {
        try (PDDocument document = PDDocument.load(file.getInputStream())) {
            if (pagesPerSplit <= 0) {
                throw new IllegalArgumentException("每份页数必须大于0");
            }

            int totalPages = document.getNumberOfPages();
            int startPage = 1;
            int endPage = Math.min(pagesPerSplit, totalPages);

            PDDocument newDocument = new PDDocument();
            for (int i = startPage - 1; i < endPage; i++) {
                newDocument.addPage(document.getPage(i));
            }

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            newDocument.save(outputStream);
            newDocument.close();
            return outputStream.toByteArray();
        }
    }

    public int getPdfPageCount(MultipartFile file) throws IOException {
        try (PDDocument document = PDDocument.load(file.getInputStream())) {
            return document.getNumberOfPages();
        }
    }

    public String getFileExtension(String filename) {
        if (filename == null || filename.lastIndexOf('.') == -1) {
            return "";
        }
        return filename.substring(filename.lastIndexOf('.') + 1).toLowerCase();
    }

    public boolean isSupportedFormat(String extension) {
        List<String> supportedFormats = new ArrayList<>();
        supportedFormats.add("pdf");
        supportedFormats.add("docx");
        supportedFormats.add("doc");
        supportedFormats.add("xlsx");
        supportedFormats.add("xls");
        return supportedFormats.contains(extension.toLowerCase());
    }
}