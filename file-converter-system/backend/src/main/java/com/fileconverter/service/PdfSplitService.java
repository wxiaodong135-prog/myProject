package com.fileconverter.service;

import org.apache.pdfbox.multipdf.Splitter;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class PdfSplitService {

    /**
     * 按页数分割PDF文件
     * @param file PDF文件
     * @param splitConfig 分割配置，key为起始页码，value为页数
     * @return 分割后的PDF文件列表
     * @throws IOException 当文件处理出错时
     */
    public List<byte[]> splitPdfByPages(MultipartFile file, Map<Integer, Integer> splitConfig) throws IOException {
        List<byte[]> result = new ArrayList<>();
        
        try (PDDocument document = PDDocument.load(file.getInputStream())) {
            int totalPages = document.getNumberOfPages();
            
            // 验证分割配置
            validateSplitConfig(splitConfig, totalPages);
            
            // 按配置分割PDF
            for (Map.Entry<Integer, Integer> entry : splitConfig.entrySet()) {
                int startPage = entry.getKey();
                int pageCount = entry.getValue();
                
                Splitter splitter = new Splitter();
                splitter.setStartPage(startPage);
                splitter.setEndPage(startPage + pageCount - 1);
                splitter.setSplitAtPage(pageCount);
                
                List<PDDocument> splitDocuments = splitter.split(document);
                
                for (PDDocument splitDoc : splitDocuments) {
                    try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                        splitDoc.save(baos);
                        result.add(baos.toByteArray());
                    } finally {
                        splitDoc.close();
                    }
                }
            }
        }
        
        return result;
    }

    /**
     * 按固定页数分割PDF文件
     * @param file PDF文件
     * @param pagesPerFile 每个文件的页数
     * @return 分割后的PDF文件列表
     * @throws IOException 当文件处理出错时
     */
    public List<byte[]> splitPdfByFixedPages(MultipartFile file, int pagesPerFile) throws IOException {
        List<byte[]> result = new ArrayList<>();
        
        try (PDDocument document = PDDocument.load(file.getInputStream())) {
            int totalPages = document.getNumberOfPages();
            
            if (pagesPerFile <= 0) {
                throw new IllegalArgumentException("每文件页数必须大于0");
            }
            
            int fileCount = (int) Math.ceil((double) totalPages / pagesPerFile);
            
            for (int i = 0; i < fileCount; i++) {
                int startPageIndex = i * pagesPerFile; // 0-based index
                int endPageIndex = Math.min((i + 1) * pagesPerFile, totalPages) - 1;
                
                try (PDDocument newDocument = new PDDocument()) {
                    // 复制指定范围的页面到新文档
                    for (int pageIndex = startPageIndex; pageIndex <= endPageIndex; pageIndex++) {
                        newDocument.addPage(document.getPage(pageIndex));
                    }
                    
                    try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                        newDocument.save(baos);
                        result.add(baos.toByteArray());
                    }
                }
            }
        }
        
        return result;
    }

    /**
     * 获取PDF文件信息
     * @param file PDF文件
     * @return PDF信息
     * @throws IOException 当文件处理出错时
     */
    public PdfInfo getPdfInfo(MultipartFile file) throws IOException {
        try (PDDocument document = PDDocument.load(file.getInputStream())) {
            PdfInfo info = new PdfInfo();
            info.setTotalPages(document.getNumberOfPages());
            info.setFileSize(file.getSize());
            info.setFileName(file.getOriginalFilename());
            return info;
        }
    }

    /**
     * 按自定义范围分割PDF文件
     * @param file PDF文件
     * @param ranges 自定义分割配置
     * @return 分割后的PDF文件列表
     * @throws IOException 当文件处理出错时
     */
    public List<byte[]> splitPdfByCustomRanges(MultipartFile file, Map<String, Map<String, Integer>> ranges) throws IOException {
        List<byte[]> result = new ArrayList<>();
        
        try (PDDocument document = PDDocument.load(file.getInputStream())) {
            int totalPages = document.getNumberOfPages();
            
            for (Map.Entry<String, Map<String, Integer>> entry : ranges.entrySet()) {
                Map<String, Integer> range = entry.getValue();
                int startPage = range.get("start");
                int endPage = range.get("end");
                
                // 验证页码范围
                if (startPage < 1 || endPage > totalPages || startPage > endPage) {
                    throw new IllegalArgumentException("无效的页码范围: " + startPage + "-" + endPage);
                }
                
                try (PDDocument newDocument = new PDDocument()) {
                    // 复制指定范围的页面到新文档 (页码从0开始)
                    for (int pageIndex = startPage - 1; pageIndex < endPage; pageIndex++) {
                        newDocument.addPage(document.getPage(pageIndex));
                    }
                    
                    try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                        newDocument.save(baos);
                        result.add(baos.toByteArray());
                    }
                }
            }
        }
        
        return result;
    }

    private void validateSplitConfig(Map<Integer, Integer> splitConfig, int totalPages) {
        for (Map.Entry<Integer, Integer> entry : splitConfig.entrySet()) {
            int startPage = entry.getKey();
            int pageCount = entry.getValue();
            
            if (startPage < 1 || startPage > totalPages) {
                throw new IllegalArgumentException("起始页码超出范围");
            }
            
            if (pageCount <= 0) {
                throw new IllegalArgumentException("页数必须大于0");
            }
            
            if (startPage + pageCount - 1 > totalPages) {
                throw new IllegalArgumentException("分割范围超出PDF总页数");
            }
        }
    }

    public static class PdfInfo {
        private String fileName;
        private int totalPages;
        private long fileSize;

        public String getFileName() {
            return fileName;
        }

        public void setFileName(String fileName) {
            this.fileName = fileName;
        }

        public int getTotalPages() {
            return totalPages;
        }

        public void setTotalPages(int totalPages) {
            this.totalPages = totalPages;
        }

        public long getFileSize() {
            return fileSize;
        }

        public void setFileSize(long fileSize) {
            this.fileSize = fileSize;
        }
    }
}