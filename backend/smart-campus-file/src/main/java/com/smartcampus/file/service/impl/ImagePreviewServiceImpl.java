package com.smartcampus.file.service.impl;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.file.service.ImagePreviewService;
import lombok.extern.slf4j.Slf4j;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * 图片预览服务实现类
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 基于Thumbnailator实现图片预览、缩略图生成、压缩等功能
 */
@Slf4j
@Service
public class ImagePreviewServiceImpl implements ImagePreviewService {

    /**
     * 支持的图片类型
     */
    private static final String[] SUPPORTED_IMAGE_TYPES = {
            "image/jpeg", "image/jpg", "image/png", "image/gif", "image/bmp", "image/webp"
    };

    @Override
    public byte[] generateThumbnail(String originalImagePath, int width, int height) throws IOException {
        validateImagePath(originalImagePath);

        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            Thumbnails.of(new File(originalImagePath))
                    .size(width, height)
                    .outputFormat("jpg")
                    .toOutputStream(outputStream);

            log.debug("生成缩略图成功：path={}, width={}, height={}", originalImagePath, width, height);
            return outputStream.toByteArray();
        } catch (IOException e) {
            log.error("生成缩略图失败：path={}, width={}, height={}", originalImagePath, width, height, e);
            throw new IOException("生成缩略图失败：" + e.getMessage(), e);
        }
    }

    @Override
    public byte[] generateThumbnailByScale(String originalImagePath, double scale) throws IOException {
        validateImagePath(originalImagePath);

        if (scale <= 0 || scale > 1) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "缩放比例必须在0-1之间");
        }

        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            Thumbnails.of(new File(originalImagePath))
                    .scale(scale)
                    .outputFormat("jpg")
                    .toOutputStream(outputStream);

            log.debug("生成缩略图成功（按比例）：path={}, scale={}", originalImagePath, scale);
            return outputStream.toByteArray();
        } catch (IOException e) {
            log.error("生成缩略图失败（按比例）：path={}, scale={}", originalImagePath, scale, e);
            throw new IOException("生成缩略图失败：" + e.getMessage(), e);
        }
    }

    @Override
    public byte[] compressImage(String originalImagePath, double quality) throws IOException {
        validateImagePath(originalImagePath);

        if (quality <= 0 || quality > 1) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "压缩质量必须在0-1之间");
        }

        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            Thumbnails.of(new File(originalImagePath))
                    .scale(1.0) // 保持原始尺寸
                    .outputQuality(quality)
                    .outputFormat("jpg")
                    .toOutputStream(outputStream);

            log.debug("压缩图片成功：path={}, quality={}", originalImagePath, quality);
            return outputStream.toByteArray();
        } catch (IOException e) {
            log.error("压缩图片失败：path={}, quality={}", originalImagePath, quality, e);
            throw new IOException("压缩图片失败：" + e.getMessage(), e);
        }
    }

    @Override
    public byte[] compressImageToSize(String originalImagePath, long maxSizeKB) throws IOException {
        validateImagePath(originalImagePath);

        if (maxSizeKB <= 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "最大文件大小必须大于0");
        }

        long maxSizeBytes = maxSizeKB * 1024;
        double quality = 0.9;
        byte[] result = null;

        // 逐步降低质量，直到文件大小符合要求
        while (quality > 0.1) {
            try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
                Thumbnails.of(new File(originalImagePath))
                        .scale(1.0)
                        .outputQuality(quality)
                        .outputFormat("jpg")
                        .toOutputStream(outputStream);

                result = outputStream.toByteArray();

                if (result.length <= maxSizeBytes) {
                    log.debug("压缩图片成功（指定大小）：path={}, targetSize={}KB, actualSize={}KB, quality={}",
                            originalImagePath, maxSizeKB, result.length / 1024.0, quality);
                    return result;
                }

                // 如果还是太大，降低质量
                quality -= 0.1;
            }
        }

        // 如果质量降到最低还是太大，尝试缩小尺寸
        double scale = 0.9;
        while (scale > 0.1) {
            try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
                Thumbnails.of(new File(originalImagePath))
                        .scale(scale)
                        .outputQuality(0.8)
                        .outputFormat("jpg")
                        .toOutputStream(outputStream);

                result = outputStream.toByteArray();

                if (result.length <= maxSizeBytes) {
                    log.debug("压缩图片成功（缩小尺寸）：path={}, targetSize={}KB, actualSize={}KB, scale={}",
                            originalImagePath, maxSizeKB, result.length / 1024.0, scale);
                    return result;
                }

                scale -= 0.1;
            }
        }

        log.warn("无法将图片压缩到指定大小：path={}, targetSize={}KB", originalImagePath, maxSizeKB);
        return result; // 返回最小压缩结果
    }

    @Override
    public boolean isImage(String contentType) {
        if (contentType == null || contentType.isEmpty()) {
            return false;
        }

        for (String type : SUPPORTED_IMAGE_TYPES) {
            if (type.equalsIgnoreCase(contentType)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String getImageInfo(String imagePath) throws IOException {
        validateImagePath(imagePath);

        try {
            BufferedImage image = ImageIO.read(new File(imagePath));
            if (image == null) {
                throw new IOException("无法读取图片信息");
            }

            Map<String, Object> info = new HashMap<>();
            info.put("width", image.getWidth());
            info.put("height", image.getHeight());
            info.put("format", getImageFormat(imagePath));
            
            File file = new File(imagePath);
            info.put("size", file.length());
            info.put("sizeKB", file.length() / 1024.0);

            log.debug("获取图片信息成功：path={}, info={}", imagePath, info);
            return info.toString();
        } catch (IOException e) {
            log.error("获取图片信息失败：path={}", imagePath, e);
            throw new IOException("获取图片信息失败：" + e.getMessage(), e);
        }
    }

    /**
     * 验证图片路径
     */
    private void validateImagePath(String imagePath) {
        if (imagePath == null || imagePath.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "图片路径不能为空");
        }

        File file = new File(imagePath);
        if (!file.exists()) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "图片文件不存在");
        }

        if (!file.isFile()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "路径不是文件");
        }
    }

    /**
     * 获取图片格式
     */
    private String getImageFormat(String imagePath) {
        String fileName = new File(imagePath).getName();
        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex > 0 && lastDotIndex < fileName.length() - 1) {
            return fileName.substring(lastDotIndex + 1).toUpperCase();
        }
        return "UNKNOWN";
    }
}
