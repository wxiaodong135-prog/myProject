package com.fileconverter.controller;

import com.fileconverter.service.ImageCompressionService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import java.io.ByteArrayOutputStream;

@RestController
@RequestMapping("/file-converter/api/compress")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class ImageCompressionController {

    private final ImageCompressionService imageCompressionService;

    @PostMapping("/images")
    public ResponseEntity<?> compressImages(
            @RequestParam("images") List<MultipartFile> images,
            @RequestParam(value = "quality", defaultValue = "80") int quality,
            @RequestParam(value = "maxWidth", required = false) Integer maxWidth,
            @RequestParam(value = "maxHeight", required = false) Integer maxHeight,
            @RequestParam(value = "outputFormat", defaultValue = "jpeg") String outputFormat) {
        
        try {
            if (images == null || images.isEmpty()) {
                return ResponseEntity.badRequest().body("请至少上传一张图片");
            }

            // 验证图片格式
            for (MultipartFile image : images) {
                if (!isValidImageFormat(image.getOriginalFilename())) {
                    return ResponseEntity.badRequest().body("不支持的图片格式");
                }
            }

            // 压缩图片
            List<byte[]> compressedImages = imageCompressionService.compressImages(
                    images, quality, maxWidth, maxHeight, outputFormat);

            // 如果只有一张图片，直接返回
            if (compressedImages.size() == 1) {
                ByteArrayResource resource = new ByteArrayResource(compressedImages.get(0));
                
                String extension = getFileExtension(outputFormat);
                String filename = "compressed_image." + extension;
                
                return ResponseEntity.ok()
                        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                        .contentType(getMediaType(outputFormat))
                        .contentLength(compressedImages.get(0).length)
                        .body(resource);
            }

            // 多张图片打包成zip
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            try (ZipOutputStream zos = new ZipOutputStream(baos)) {
                for (int i = 0; i < compressedImages.size(); i++) {
                    byte[] imageData = compressedImages.get(i);
                    String extension = getFileExtension(outputFormat);
                    String filename = "compressed_image_" + (i + 1) + "." + extension;
                    
                    ZipEntry zipEntry = new ZipEntry(filename);
                    zipEntry.setSize(imageData.length);
                    zos.putNextEntry(zipEntry);
                    zos.write(imageData);
                    zos.closeEntry();
                }
            }

            ByteArrayResource resource = new ByteArrayResource(baos.toByteArray());
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"compressed_images.zip\"")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .contentLength(baos.size())
                    .body(resource);

        } catch (IOException e) {
            return ResponseEntity.internalServerError().body("压缩失败: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("处理失败: " + e.getMessage());
        }
    }

    private boolean isValidImageFormat(String filename) {
        if (filename == null) return false;
        String lowerFilename = filename.toLowerCase();
        return lowerFilename.endsWith(".jpg") || lowerFilename.endsWith(".jpeg") ||
               lowerFilename.endsWith(".png") || lowerFilename.endsWith(".gif") ||
               lowerFilename.endsWith(".bmp") || lowerFilename.endsWith(".webp");
    }

    private String getFileExtension(String outputFormat) {
        switch (outputFormat.toLowerCase()) {
            case "jpeg":
                return "jpg";
            case "png":
                return "png";
            case "webp":
                return "webp";
            default:
                return "jpg";
        }
    }

    private MediaType getMediaType(String outputFormat) {
        switch (outputFormat.toLowerCase()) {
            case "jpeg":
                return MediaType.IMAGE_JPEG;
            case "png":
                return MediaType.IMAGE_PNG;
            case "webp":
                return MediaType.parseMediaType("image/webp");
            default:
                return MediaType.IMAGE_JPEG;
        }
    }
}