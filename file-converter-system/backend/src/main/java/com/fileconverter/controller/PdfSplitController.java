package com.fileconverter.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fileconverter.service.PdfSplitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/file-converter/api/pdf-split")
@CrossOrigin(origins = "*")
public class PdfSplitController {

    @Autowired
    private PdfSplitService pdfSplitService;
    
    // 临时存储分割后的文件
    private final Map<String, byte[]> fileStorage = new ConcurrentHashMap<>();

    /**
     * 获取PDF文件信息
     */
    @PostMapping("/info")
    public ResponseEntity<?> getPdfInfo(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                Map<String, Object> err = new HashMap<>();
            err.put("error", "文件不能为空");
            return ResponseEntity.badRequest().body(err);
            }

            if (!file.getOriginalFilename().toLowerCase().endsWith(".pdf")) {
                Map<String, Object> err = new HashMap<>();
            err.put("error", "请上传PDF文件");
            return ResponseEntity.badRequest().body(err);
            }

            PdfSplitService.PdfInfo info = pdfSplitService.getPdfInfo(file);
            Map<String, Object> res = new HashMap<>();
            res.put("success", true);
            res.put("data", info);
            return ResponseEntity.ok(res);
        } catch (IOException e) {
            Map<String, Object> err = new HashMap<>();
            err.put("error", "读取PDF文件失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(err);
        } catch (Exception e) {
            Map<String, Object> err = new HashMap<>();
            err.put("error", "处理失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(err);
        }
    }

    /**
     * 按固定页数分割PDF
     */
    @PostMapping("/split/fixed")
    public ResponseEntity<?> splitPdfByFixedPages(
            @RequestParam("file") MultipartFile file,
            @RequestParam("pagesPerFile") int pagesPerFile) {
        try {
            if (file.isEmpty()) {
                Map<String, Object> err = new HashMap<>();
            err.put("error", "文件不能为空");
            return ResponseEntity.badRequest().body(err);
            }

            if (pagesPerFile <= 0) {
                Map<String, Object> err = new HashMap<>();
            err.put("error", "每文件页数必须大于0");
            return ResponseEntity.badRequest().body(err);
            }

            List<byte[]> splitFiles = pdfSplitService.splitPdfByFixedPages(file, pagesPerFile);
            
            // 获取原始文件名（不含扩展名）
            String originalFileName = file.getOriginalFilename();
            String baseName = "split_file";
            if (originalFileName != null && !originalFileName.trim().isEmpty()) {
                // 处理文件名，移除路径信息，处理特殊字符
                baseName = originalFileName;
                int lastSlashIndex = Math.max(baseName.lastIndexOf('/'), baseName.lastIndexOf('\\'));
                if (lastSlashIndex >= 0) {
                    baseName = baseName.substring(lastSlashIndex + 1);
                }
                if (baseName.toLowerCase().endsWith(".pdf")) {
                    baseName = baseName.substring(0, baseName.length() - 4);
                }
                // 移除特殊字符，保留字母、数字、中文、下划线和连字符
                baseName = baseName.replaceAll("[^\\u4e00-\\u9fa5a-zA-Z0-9_-]", "_");
                if (baseName.trim().isEmpty()) {
                    baseName = "split_file";
                }
            }
            
            // 存储文件并生成文件信息
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("fileCount", splitFiles.size());
            response.put("message", "PDF分割成功，共生成 " + splitFiles.size() + " 个文件");
            
            List<Map<String, Object>> files = new java.util.ArrayList<>();
            for (int i = 0; i < splitFiles.size(); i++) {
                byte[] bytes = splitFiles.get(i);
                String fileId = UUID.randomUUID().toString();
                fileStorage.put(fileId, bytes);
                Map<String, Object> fileInfo = new HashMap<>();
                fileInfo.put("fileId", fileId);
                fileInfo.put("fileName", baseName + "_part" + (i + 1) + ".pdf");
                fileInfo.put("fileSize", bytes.length);
                files.add(fileInfo);
            }
            
            response.put("files", files);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, Object> err = new HashMap<>();
            err.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(err);
        } catch (IOException e) {
            Map<String, Object> err = new HashMap<>();
            err.put("error", "PDF分割失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(err);
        } catch (Exception e) {
            Map<String, Object> err = new HashMap<>();
            err.put("error", "处理失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(err);
        }
    }

    /**
     * 自定义分割PDF
     */
    @PostMapping("/split/custom")
    public ResponseEntity<?> splitPdfCustom(
            @RequestParam("file") MultipartFile file,
            @RequestParam("config") String configJson) {
        try {
            if (file.isEmpty()) {
                Map<String, Object> err = new HashMap<>();
            err.put("error", "文件不能为空");
            return ResponseEntity.badRequest().body(err);
            }

            ObjectMapper mapper = new ObjectMapper();
            Map<String, Object> config = mapper.readValue(configJson, Map.class);
            Map<String, Map<String, Integer>> ranges = (Map<String, Map<String, Integer>>) config.get("ranges");
            if (ranges == null || ranges.isEmpty()) {
                Map<String, Object> err = new HashMap<>();
            err.put("error", "请提供分割配置");
            return ResponseEntity.badRequest().body(err);
            }

            List<byte[]> splitFiles = pdfSplitService.splitPdfByCustomRanges(file, ranges);
            
            // 获取原始文件名（不含扩展名）
            String originalFileName = file.getOriginalFilename();
            String baseName = "split_file";
            if (originalFileName != null && !originalFileName.trim().isEmpty()) {
                // 处理文件名，移除路径信息，处理特殊字符
                baseName = originalFileName;
                int lastSlashIndex = Math.max(baseName.lastIndexOf('/'), baseName.lastIndexOf('\\'));
                if (lastSlashIndex >= 0) {
                    baseName = baseName.substring(lastSlashIndex + 1);
                }
                if (baseName.toLowerCase().endsWith(".pdf")) {
                    baseName = baseName.substring(0, baseName.length() - 4);
                }
                // 移除特殊字符，保留字母、数字、中文、下划线和连字符
                baseName = baseName.replaceAll("[^\\u4e00-\\u9fa5a-zA-Z0-9_-]", "_");
                if (baseName.trim().isEmpty()) {
                    baseName = "split_file";
                }
            }
            
            // 存储文件并生成文件信息
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("fileCount", splitFiles.size());
            response.put("message", "PDF自定义分割成功");
            
            List<Map<String, Object>> files = new java.util.ArrayList<>();
            for (int i = 0; i < splitFiles.size(); i++) {
                byte[] bytes = splitFiles.get(i);
                String fileId = UUID.randomUUID().toString();
                fileStorage.put(fileId, bytes);
                Map<String, Object> fileInfo = new HashMap<>();
                fileInfo.put("fileId", fileId);
                fileInfo.put("fileName", baseName + "_custom_part" + (i + 1) + ".pdf");
                fileInfo.put("fileSize", bytes.length);
                files.add(fileInfo);
            }
            
            response.put("files", files);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, Object> err = new HashMap<>();
            err.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(err);
        } catch (IOException e) {
            Map<String, Object> err = new HashMap<>();
            err.put("error", "PDF分割失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(err);
        } catch (Exception e) {
            Map<String, Object> err = new HashMap<>();
            err.put("error", "处理失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(err);
        }
    }

    /**
     * 下载分割后的PDF文件（单个文件）
     */
    @GetMapping("/download/{fileId}")
    public ResponseEntity<byte[]> downloadSplitFile(@PathVariable String fileId) {
        try {
            byte[] fileData = fileStorage.get(fileId);
            if (fileData == null) {
                return ResponseEntity.notFound().build();
            }
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "split_file.pdf");
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(fileData);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}