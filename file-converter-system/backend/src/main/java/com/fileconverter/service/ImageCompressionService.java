package com.fileconverter.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ImageCompressionService {

    public List<byte[]> compressImages(List<MultipartFile> images, int quality, 
                                     Integer maxWidth, Integer maxHeight, String outputFormat) throws IOException {
        return images.stream()
                .map(image -> {
                    try {
                        return compressImage(image, quality, maxWidth, maxHeight, outputFormat);
                    } catch (IOException e) {
                        throw new RuntimeException("压缩图片失败: " + image.getOriginalFilename(), e);
                    }
                })
                .collect(Collectors.toList());
    }

    private byte[] compressImage(MultipartFile imageFile, int quality, 
                               Integer maxWidth, Integer maxHeight, String outputFormat) throws IOException {
        // 读取原始图片
        BufferedImage originalImage = ImageIO.read(imageFile.getInputStream());
        if (originalImage == null) {
            throw new IOException("无法读取图片文件");
        }

        // 计算目标尺寸
        Dimension targetSize = calculateTargetSize(
                originalImage.getWidth(), 
                originalImage.getHeight(), 
                maxWidth, 
                maxHeight);

        // 调整图片尺寸
        BufferedImage resizedImage = resizeImage(originalImage, targetSize.width, targetSize.height);

        // 压缩并转换格式
        return compressImage(resizedImage, quality, outputFormat);
    }

    private Dimension calculateTargetSize(int originalWidth, int originalHeight, 
                                        Integer maxWidth, Integer maxHeight) {
        if (maxWidth == null && maxHeight == null) {
            // 如果没有指定尺寸限制，根据图片大小自动调整
            int maxDimension = Math.max(originalWidth, originalHeight);
            if (maxDimension > 2000) {
                double ratio = 2000.0 / maxDimension;
                return new Dimension(
                    Math.max((int) Math.round(originalWidth * ratio), 1),
                    Math.max((int) Math.round(originalHeight * ratio), 1)
                );
            }
            return new Dimension(originalWidth, originalHeight);
        }
        
        double widthRatio = maxWidth != null ? (double) maxWidth / originalWidth : Double.MAX_VALUE;
        double heightRatio = maxHeight != null ? (double) maxHeight / originalHeight : Double.MAX_VALUE;
        
        double ratio = Math.min(widthRatio, heightRatio);
        
        if (ratio >= 1.0) {
            return new Dimension(originalWidth, originalHeight);
        }
        
        int newWidth = (int) Math.round(originalWidth * ratio);
        int newHeight = (int) Math.round(originalHeight * ratio);
        
        return new Dimension(Math.max(newWidth, 1), Math.max(newHeight, 1));
    }

    private BufferedImage resizeImage(BufferedImage originalImage, int targetWidth, int targetHeight) {
        Image resultingImage = originalImage.getScaledInstance(targetWidth, targetHeight, Image.SCALE_SMOOTH);
        BufferedImage outputImage = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_RGB);
        
        Graphics2D graphics2D = outputImage.createGraphics();
        graphics2D.drawImage(resultingImage, 0, 0, null);
        graphics2D.dispose();
        
        return outputImage;
    }

    private byte[] compressImage(BufferedImage image, int quality, String outputFormat) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        
        // 处理不同的输出格式
        switch (outputFormat.toLowerCase()) {
            case "jpeg":
            case "jpg":
                compressJpeg(image, baos, quality);
                break;
            case "png":
                compressPng(image, baos, quality);
                break;
            case "webp":
                compressWebp(image, baos, quality);
                break;
            default:
                compressJpeg(image, baos, quality);
        }
        
        return baos.toByteArray();
    }

    private void compressJpeg(BufferedImage image, ByteArrayOutputStream outputStream, int quality) throws IOException {
        Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpg");
        if (!writers.hasNext()) {
            throw new IOException("不支持JPEG格式");
        }

        ImageWriter writer = writers.next();
        ImageWriteParam param = writer.getDefaultWriteParam();
        param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
        param.setCompressionQuality(quality / 100.0f);

        try (ImageOutputStream ios = ImageIO.createImageOutputStream(outputStream)) {
            writer.setOutput(ios);
            writer.write(null, new IIOImage(image, null, null), param);
        } finally {
            writer.dispose();
        }
    }

    private void compressPng(BufferedImage image, ByteArrayOutputStream outputStream, int quality) throws IOException {
        // PNG是无损格式，质量参数影响有限
        ImageIO.write(image, "png", outputStream);
    }

    private void compressWebp(BufferedImage image, ByteArrayOutputStream outputStream, int quality) throws IOException {
        try {
            // 使用ImageIO写入WebP（需要WebP支持）
            ImageIO.write(image, "webp", outputStream);
        } catch (Exception e) {
            // 如果WebP不受支持，回退到JPEG
            compressJpeg(image, outputStream, quality);
        }
    }

    private static class Dimension {
        final int width;
        final int height;

        Dimension(int width, int height) {
            this.width = width;
            this.height = height;
        }
    }
}