package com.example.documentconverter.controller;

import com.example.documentconverter.service.DocumentConverterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import java.util.logging.Logger;

@RestController
@RequestMapping("/api/convert")
@CrossOrigin(origins = "*")
public class ConvertController {
    private static final Logger logger = Logger.getLogger(ConvertController.class.getName());
    
    @Autowired
    private DocumentConverterService documentConverterService;
    
    private final String TEMP_DIR = System.getProperty("java.io.tmpdir") + File.separator + "document-converter" + File.separator;
    
    public ConvertController() {
        // 创建临时目录
        File tempDir = new File(TEMP_DIR);
        if (!tempDir.exists()) {
            tempDir.mkdirs();
        }
    }
    
    /**
     * Word转PDF
     */
    @PostMapping("/word-to-pdf")
    public ResponseEntity<Resource> convertWordToPdf(@RequestParam("file") MultipartFile file) {
        FileInputStream fileInputStream = null;
        try {
            // 生成唯一文件名
            String uniqueId = UUID.randomUUID().toString();
            String outputPdfPath = TEMP_DIR + uniqueId + ".pdf";
            
            // 执行转换
            documentConverterService.convertWordToPdf(file, outputPdfPath);
            
            // 返回文件
            File pdfFile = new File(outputPdfPath);
            fileInputStream = new FileInputStream(pdfFile);
            InputStreamResource resource = new InputStreamResource(fileInputStream);
            
            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=converted.pdf");
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .contentLength(pdfFile.length())
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(resource);
        } catch (Exception e) {
            logger.severe("Word转PDF失败: " + e.getMessage());
            // 确保流被关闭
            if (fileInputStream != null) {
                try {
                    fileInputStream.close();
                } catch (IOException ioException) {
                    logger.severe("关闭文件流失败: " + ioException.getMessage());
                }
            }
            return ResponseEntity.status(500).build();
        }
    }
    
    /**
     * Excel转PDF
     */
    @PostMapping("/excel-to-pdf")
    public ResponseEntity<Resource> convertExcelToPdf(@RequestParam("file") MultipartFile file) {
        FileInputStream fileInputStream = null;
        try {
            // 生成唯一文件名
            String uniqueId = UUID.randomUUID().toString();
            String outputPdfPath = TEMP_DIR + uniqueId + ".pdf";
            
            // 执行转换
            documentConverterService.convertExcelToPdf(file, outputPdfPath);
            
            // 返回文件
            File pdfFile = new File(outputPdfPath);
            fileInputStream = new FileInputStream(pdfFile);
            InputStreamResource resource = new InputStreamResource(fileInputStream);
            
            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=converted.pdf");
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .contentLength(pdfFile.length())
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(resource);
        } catch (Exception e) {
            logger.severe("Excel转PDF失败: " + e.getMessage());
            // 确保流被关闭
            if (fileInputStream != null) {
                try {
                    fileInputStream.close();
                } catch (IOException ioException) {
                    logger.severe("关闭文件流失败: " + ioException.getMessage());
                }
            }
            return ResponseEntity.status(500).build();
        }
    }
    
    /**
     * PDF转Word
     */
    @PostMapping("/pdf-to-word")
    public ResponseEntity<Resource> convertPdfToWord(@RequestParam("file") MultipartFile file) {
        FileInputStream fileInputStream = null;
        try {
            // 生成唯一文件名
            String uniqueId = UUID.randomUUID().toString();
            String outputWordPath = TEMP_DIR + uniqueId + ".docx";
            
            // 执行转换
            documentConverterService.convertPdfToWord(file, outputWordPath);
            
            // 返回文件
            File wordFile = new File(outputWordPath);
            fileInputStream = new FileInputStream(wordFile);
            InputStreamResource resource = new InputStreamResource(fileInputStream);
            
            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=converted.docx");
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .contentLength(wordFile.length())
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(resource);
        } catch (Exception e) {
            logger.severe("PDF转Word失败: " + e.getMessage());
            // 确保流被关闭
            if (fileInputStream != null) {
                try {
                    fileInputStream.close();
                } catch (IOException ioException) {
                    logger.severe("关闭文件流失败: " + ioException.getMessage());
                }
            }
            return ResponseEntity.status(500).build();
        }
    }
}