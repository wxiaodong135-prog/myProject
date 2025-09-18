package com.fileconverter.controller;

import com.fileconverter.service.FileConversionService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/file-converter/api/convert")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class FileConverterController {

    private final FileConversionService conversionService;

    @PostMapping("/pdf-to-word")
    public ResponseEntity<ByteArrayResource> convertPdfToWord(@RequestParam("file") MultipartFile file) {
        try {
            byte[] convertedData = conversionService.convertPdfToWord(file);
            
            ByteArrayResource resource = new ByteArrayResource(convertedData);
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=converted.docx")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(resource);
        } catch (IOException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/word-to-pdf")
    public ResponseEntity<ByteArrayResource> convertWordToPdf(@RequestParam("file") MultipartFile file) {
        try {
            byte[] convertedData = conversionService.convertWordToPdf(file);
            
            ByteArrayResource resource = new ByteArrayResource(convertedData);
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=converted.pdf")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(resource);
        } catch (IOException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/excel-to-pdf")
    public ResponseEntity<ByteArrayResource> convertExcelToPdf(@RequestParam("file") MultipartFile file) {
        try {
            byte[] convertedData = conversionService.convertExcelToPdf(file);
            
            ByteArrayResource resource = new ByteArrayResource(convertedData);
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=converted.pdf")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(resource);
        } catch (IOException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/pdf-to-excel")
    public ResponseEntity<ByteArrayResource> convertPdfToExcel(@RequestParam("file") MultipartFile file) {
        try {
            byte[] convertedData = conversionService.convertPdfToExcel(file);
            
            ByteArrayResource resource = new ByteArrayResource(convertedData);
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=converted.xlsx")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(resource);
        } catch (IOException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/word-to-excel")
    public ResponseEntity<ByteArrayResource> convertWordToExcel(@RequestParam("file") MultipartFile file) {
        try {
            byte[] convertedData = conversionService.convertWordToExcel(file);
            
            ByteArrayResource resource = new ByteArrayResource(convertedData);
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=converted.xlsx")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(resource);
        } catch (IOException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/excel-to-word")
    public ResponseEntity<ByteArrayResource> convertExcelToWord(@RequestParam("file") MultipartFile file) {
        try {
            byte[] convertedData = conversionService.convertExcelToWord(file);
            
            ByteArrayResource resource = new ByteArrayResource(convertedData);
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=converted.docx")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(resource);
        } catch (IOException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/supported-formats")
    public ResponseEntity<String[]> getSupportedFormats() {
        return ResponseEntity.ok(new String[]{"pdf", "docx", "doc", "xlsx", "xls"});
    }
}