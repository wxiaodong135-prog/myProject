package com.example.documentconverter.service;

import fr.opensagres.xdocreport.itext.extension.font.ITextFontRegistry;
import org.apache.poi.xwpf.converter.pdf.PdfConverter;
import org.apache.poi.xwpf.converter.pdf.PdfOptions;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.xwpf.usermodel.XWPFDocument;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.pdmodel.PDPage;

import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Logger;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;

// OCR相关导入
import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;

@Service
public class DocumentConverterService {
    private static final Logger logger = Logger.getLogger(DocumentConverterService.class.getName());

    /**
     * 将Word文档转换为PDF
     * @param wordFile Word文件
     * @param outputPdfPath 输出PDF路径
     * @throws Exception 转换异常
     */
    public void convertWordToPdf(MultipartFile wordFile, String outputPdfPath) throws Exception {
        logger.info("开始转换Word到PDF: " + wordFile.getOriginalFilename());
        
        InputStream inputStream = null;
        FileOutputStream outputStream = null;
        try {
            inputStream = wordFile.getInputStream();
            outputStream = new FileOutputStream(outputPdfPath);
            
            // 创建PDF选项
            PdfOptions options = PdfOptions.create();
            
            // 转换Word到PDF
            XWPFDocument document = new XWPFDocument(inputStream);
            PdfConverter.getInstance().convert(document, outputStream, options);
            
            logger.info("Word到PDF转换完成: " + outputPdfPath);
        } finally {
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (IOException e) {
                    logger.warning("关闭输入流时出错: " + e.getMessage());
                }
            }
            if (outputStream != null) {
                try {
                    outputStream.close();
                } catch (IOException e) {
                    logger.warning("关闭输出流时出错: " + e.getMessage());
                }
            }
        }
    }

    /**
     * 将Excel文档转换为PDF
     * @param excelFile Excel文件
     * @param outputPdfPath 输出PDF路径
     * @throws Exception 转换异常
     */
    public void convertExcelToPdf(MultipartFile excelFile, String outputPdfPath) throws Exception {
        logger.info("开始转换Excel到PDF: " + excelFile.getOriginalFilename());
        
        InputStream inputStream = null;
        Workbook workbook = null;
        FileOutputStream outputStream = null;
        try {
            inputStream = excelFile.getInputStream();
            workbook = getWorkbook(inputStream, excelFile.getOriginalFilename());
            outputStream = new FileOutputStream(outputPdfPath);
            
            // 创建PDF文档
            PdfDocument pdfDoc = new PdfDocument(new PdfWriter(outputStream));
            Document document = new Document(pdfDoc);
            
            // 获取第一个工作表
            Sheet sheet = workbook.getSheetAt(0);
            
            // 计算列数
            int columnCount = 0;
            Row headerRow = sheet.getRow(0);
            if (headerRow != null) {
                columnCount = headerRow.getLastCellNum();
            }
            
            // 如果没有列，设置默认列数
            if (columnCount <= 0) {
                columnCount = 5;
            }
            
            // 创建表格
            Table table = new Table(columnCount);
            
            // 遍历行和单元格
            for (Row row : sheet) {
                for (int i = 0; i < columnCount; i++) {
                    Cell cell = new Cell();
                    org.apache.poi.ss.usermodel.Cell poiCell = row.getCell(i);
                    
                    if (poiCell != null) {
                        switch (poiCell.getCellType()) {
                            case STRING:
                                cell.add(new Paragraph(poiCell.getStringCellValue()));
                                break;
                            case NUMERIC:
                                if (DateUtil.isCellDateFormatted(poiCell)) {
                                    cell.add(new Paragraph(poiCell.getDateCellValue().toString()));
                                } else {
                                    cell.add(new Paragraph(String.valueOf(poiCell.getNumericCellValue())));
                                }
                                break;
                            case BOOLEAN:
                                cell.add(new Paragraph(String.valueOf(poiCell.getBooleanCellValue())));
                                break;
                            case FORMULA:
                                cell.add(new Paragraph(poiCell.getCellFormula()));
                                break;
                            default:
                                cell.add(new Paragraph(""));
                                break;
                        }
                    } else {
                        cell.add(new Paragraph(""));
                    }
                    
                    table.addCell(cell);
                }
            }
            
            document.add(table);
            document.close();
            
            logger.info("Excel到PDF转换完成: " + outputPdfPath);
        } finally {
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (IOException e) {
                    logger.warning("关闭输入流时出错: " + e.getMessage());
                }
            }
            if (workbook != null) {
                try {
                    workbook.close();
                } catch (IOException e) {
                    logger.warning("关闭工作簿时出错: " + e.getMessage());
                }
            }
            if (outputStream != null) {
                try {
                    outputStream.close();
                } catch (IOException e) {
                    logger.warning("关闭输出流时出错: " + e.getMessage());
                }
            }
        }
    }

    /**
     * 将PDF文档转换为Word
     * @param pdfFile PDF文件
     * @param outputWordPath 输出Word路径
     * @throws Exception 转换异常
     */
    public void convertPdfToWord(MultipartFile pdfFile, String outputWordPath) throws Exception {
        logger.info("开始转换PDF到Word: " + pdfFile.getOriginalFilename());
        
        PDDocument document = null;
        FileOutputStream outputStream = null;
        try {
            // 加载PDF文档
            document = PDDocument.load(pdfFile.getInputStream());
            
            // 创建Word文档
            outputStream = new FileOutputStream(outputWordPath);
            org.apache.poi.xwpf.usermodel.XWPFDocument wordDocument = 
                new org.apache.poi.xwpf.usermodel.XWPFDocument();
            
            try {
                // 提取PDF文本
                PDFTextStripper pdfStripper = new PDFTextStripper();
                String text = pdfStripper.getText(document);
                
                // 检查是否有提取到文本
                if (text != null && !text.trim().isEmpty()) {
                    // 添加提取到的文本内容
                    addTextToWordDocument(wordDocument, text);
                } else {
                    // 如果没有提取到文本，可能是图像型PDF，尝试OCR
                    logger.info("未提取到文本内容，尝试使用OCR处理图像型PDF");
                    String ocrText = "";
                    
                    try {
                        ocrText = extractTextWithOCR(document);
                    } catch (UnsatisfiedLinkError e) {
                        logger.severe("OCR处理过程中发生严重错误: " + e.getMessage());
                        ocrText = "OCR处理过程中发生严重错误：缺少必要的本地库文件\n" +
                                 "请按照以下步骤解决此问题：\n" +
                                 "1. 安装Tesseract OCR引擎 (https://github.com/tesseract-ocr/tesseract)\n" +
                                 "2. 确保系统PATH环境变量包含Tesseract安装路径\n" +
                                 "3. 下载并安装中文语言包\n" +
                                 "4. 重启系统使环境变量生效\n";
                    } catch (Throwable e) { // 捕获所有可能的异常，包括Error
                        logger.severe("OCR处理过程中发生错误: " + e.getMessage());
                        ocrText = "OCR处理过程中发生错误: " + e.getMessage();
                    }
                    
                    if (ocrText != null && !ocrText.trim().isEmpty() && 
                        !ocrText.contains("严重错误") && 
                        !ocrText.contains("发生错误")) {
                        // 添加OCR识别的文本内容
                        addTextToWordDocument(wordDocument, ocrText);
                        
                        // 添加OCR说明
                        org.apache.poi.xwpf.usermodel.XWPFParagraph paragraph = 
                            wordDocument.createParagraph();
                        org.apache.poi.xwpf.usermodel.XWPFRun run = paragraph.createRun();
                        run.addBreak();
                        run.addBreak();
                        run.setText("注意：以上内容是通过OCR（光学字符识别）技术从图像型PDF中提取的。");
                        run.addBreak();
                        run.setText("由于图像质量和OCR技术限制，识别结果可能与原内容存在差异。");
                    } else {
                        // OCR也未能提取到内容或出现错误 - 简化错误提示，不包含技术细节
                        org.apache.poi.xwpf.usermodel.XWPFParagraph paragraph = 
                            wordDocument.createParagraph();
                        org.apache.poi.xwpf.usermodel.XWPFRun run = paragraph.createRun();
                        run.setText("该PDF文档暂无法转换为可编辑的Word格式。");
                        run.addBreak();
                        run.addBreak();
                        run.setText("建议：");
                        run.addBreak();
                        run.setText("- 请确保PDF文件包含可选择的文本内容");
                        run.addBreak();
                        run.setText("- 如为扫描版PDF，建议使用专业OCR工具预处理");
                    }
                }
                
                // 写入Word文件
                wordDocument.write(outputStream);
            } finally {
                try {
                    wordDocument.close();
                } catch (IOException e) {
                    logger.warning("关闭Word文档时出错: " + e.getMessage());
                }
            }
        } finally {
            if (document != null) {
                try {
                    document.close();
                } catch (IOException e) {
                    logger.warning("关闭PDF文档时出错: " + e.getMessage());
                }
            }
            if (outputStream != null) {
                try {
                    outputStream.close();
                } catch (IOException e) {
                    logger.warning("关闭输出流时出错: " + e.getMessage());
                }
            }
        }
        
        logger.info("PDF到Word转换完成: " + outputWordPath);
    }

    /**
     * 将文本添加到Word文档
     * @param wordDocument Word文档
     * @param text 要添加的文本
     */
    private void addTextToWordDocument(org.apache.poi.xwpf.usermodel.XWPFDocument wordDocument, String text) {
        // 将文本按段落分割并添加到Word文档
        String[] paragraphs = text.split("\\r?\\n");
        for (String paragraphText : paragraphs) {
            // 跳过空段落
            if (!paragraphText.trim().isEmpty()) {
                org.apache.poi.xwpf.usermodel.XWPFParagraph paragraph = 
                    wordDocument.createParagraph();
                org.apache.poi.xwpf.usermodel.XWPFRun run = paragraph.createRun();
                run.setText(paragraphText);
            }
        }
    }

    /**
     * 使用OCR技术从PDF中提取文本
     * @param document PDF文档
     * @return 提取到的文本
     */
    private String extractTextWithOCR(PDDocument document) {
        StringBuilder result = new StringBuilder();
        PDFRenderer pdfRenderer = new PDFRenderer(document);
        
        try {
            // 创建Tesseract实例
            ITesseract tesseract = new Tesseract();
            
            // 尝试设置tessdata路径
            String tessDataPath = findTessDataPath();
            if (tessDataPath != null) {
                tesseract.setDatapath(tessDataPath);
                logger.info("设置Tessdata路径: " + tessDataPath);
            } else {
                logger.warning("未找到Tessdata路径，使用默认配置");
                // 不添加警告信息到结果中
            }
            
            // 尝试设置语言（如果可用）
            try {
                tesseract.setLanguage("chi_sim+eng");
                logger.info("设置OCR语言: 中文+英文");
            } catch (Exception e) {
                logger.warning("设置OCR语言失败，使用默认语言: " + e.getMessage());
                // 不添加警告信息到结果中
            }
            
            int pageCount = document.getNumberOfPages();
            logger.info("PDF页面数量: " + pageCount);
            
            // 对每一页进行OCR处理
            for (int i = 0; i < pageCount; i++) {
                try {
                    // 渲染PDF页面为图像
                    BufferedImage image = pdfRenderer.renderImageWithDPI(i, 300);
                    
                    // 检查图像是否为空
                    if (image == null) {
                        logger.warning("第" + (i+1) + "页渲染为图像失败：图像为空");
                        result.append("警告：第").append(i+1).append("页渲染为图像失败（图像为空）\n\n");
                        continue;
                    }
                    
                    // 使用Tesseract进行OCR识别
                    String pageText = tesseract.doOCR(image);
                    
                    if (pageText != null && !pageText.trim().isEmpty()) {
                        result.append(pageText).append("\n\n");
                        logger.info("第" + (i+1) + "页OCR识别成功");
                    } else {
                        logger.info("第" + (i+1) + "页未识别到文本内容");
                        // 不添加警告信息到结果中
                    }
                } catch (Exception e) {
                    logger.warning("第" + (i+1) + "页OCR处理失败: " + e.getMessage());
                    // 不添加警告信息到结果中，继续处理下一页
                }
            }
        } catch (UnsatisfiedLinkError e) {
            logger.severe("OCR处理过程中发生链接错误: " + e.getMessage());
            // 返回空字符串，让上层方法处理错误提示
            return "";
        } catch (Throwable e) { // 捕获所有可能的异常，包括Error
            logger.severe("OCR处理过程中发生严重错误: " + e.getMessage());
            // 返回空字符串，让上层方法处理错误提示
            return "";
        }
        
        return result.toString();
    }
    
    /**
     * 查找Tessdata路径
     * @return tessdata路径，如果未找到则返回null
     */
    private String findTessDataPath() {
        // 常见的tessdata路径
        String[] possiblePaths = {
            System.getenv("TESSDATA_PREFIX"),
            System.getProperty("user.dir") + File.separator + "tessdata",
            System.getProperty("user.home") + File.separator + "tessdata",
            "C:" + File.separator + "Program Files" + File.separator + "Tesseract-OCR" + File.separator + "tessdata",
            "C:" + File.separator + "Program Files (x86)" + File.separator + "Tesseract-OCR" + File.separator + "tessdata"
        };
        
        for (String path : possiblePaths) {
            if (path != null) {
                File tessDataFolder = new File(path);
                if (tessDataFolder.exists() && tessDataFolder.isDirectory()) {
                    // 验证必要的语言文件是否存在
                    File chiSimFile = new File(tessDataFolder, "chi_sim.traineddata");
                    File engFile = new File(tessDataFolder, "eng.traineddata");
                    if (chiSimFile.exists() && engFile.exists()) {
                        return path;
                    }
                }
            }
        }
        
        return null;
    }

    /**
     * 根据文件扩展名获取合适的Workbook实例
     * @param inputStream 文件输入流
     * @param fileName 文件名
     * @return Workbook实例
     * @throws IOException IO异常
     */
    private Workbook getWorkbook(InputStream inputStream, String fileName) throws IOException {
        if (fileName.endsWith(".xlsx")) {
            return new XSSFWorkbook(inputStream);
        } else if (fileName.endsWith(".xls")) {
            return new HSSFWorkbook(inputStream);
        } else {
            throw new IllegalArgumentException("不支持的Excel文件格式");
        }
    }
}