package com.smartcampus.file.service;

import java.io.IOException;

/**
 * 图片预览服务接口
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 图片预览、缩略图生成、压缩等功能
 */
public interface ImagePreviewService {

    /**
     * 生成图片缩略图
     *
     * @param originalImagePath 原始图片路径
     * @param width             缩略图宽度
     * @param height            缩略图高度
     * @return 缩略图字节数组
     * @throws IOException IO异常
     */
    byte[] generateThumbnail(String originalImagePath, int width, int height) throws IOException;

    /**
     * 生成图片缩略图（按比例缩放）
     *
     * @param originalImagePath 原始图片路径
     * @param scale             缩放比例（0-1之间）
     * @return 缩略图字节数组
     * @throws IOException IO异常
     */
    byte[] generateThumbnailByScale(String originalImagePath, double scale) throws IOException;

    /**
     * 压缩图片
     *
     * @param originalImagePath 原始图片路径
     * @param quality           压缩质量（0-1之间，1为最高质量）
     * @return 压缩后的图片字节数组
     * @throws IOException IO异常
     */
    byte[] compressImage(String originalImagePath, double quality) throws IOException;

    /**
     * 压缩图片并限制文件大小
     *
     * @param originalImagePath 原始图片路径
     * @param maxSizeKB         最大文件大小（KB）
     * @return 压缩后的图片字节数组
     * @throws IOException IO异常
     */
    byte[] compressImageToSize(String originalImagePath, long maxSizeKB) throws IOException;

    /**
     * 判断文件是否为图片
     *
     * @param contentType 文件MIME类型
     * @return true-是图片，false-不是图片
     */
    boolean isImage(String contentType);

    /**
     * 获取图片信息（宽度、高度、格式）
     *
     * @param imagePath 图片路径
     * @return 图片信息JSON字符串
     * @throws IOException IO异常
     */
    String getImageInfo(String imagePath) throws IOException;
}
