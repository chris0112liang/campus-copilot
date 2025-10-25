package com.smartcampus.file.service;

import java.io.IOException;
import java.util.List;

/**
 * PDF预览服务接口
 *
 * @author BaSui
 * @date 2025-10-09
 * @description PDF在线预览、转图片等功能
 */
public interface PDFPreviewService {

    /**
     * 将PDF第一页转换为图片（用于预览缩略图）
     *
     * @param pdfPath PDF文件路径
     * @return 图片字节数组
     * @throws IOException IO异常
     */
    byte[] convertFirstPageToImage(String pdfPath) throws IOException;

    /**
     * 将PDF指定页转换为图片
     *
     * @param pdfPath   PDF文件路径
     * @param pageIndex 页码（从0开始）
     * @return 图片字节数组
     * @throws IOException IO异常
     */
    byte[] convertPageToImage(String pdfPath, int pageIndex) throws IOException;

    /**
     * 将PDF所有页转换为图片
     *
     * @param pdfPath PDF文件路径
     * @return 图片字节数组列表
     * @throws IOException IO异常
     */
    List<byte[]> convertAllPagesToImages(String pdfPath) throws IOException;

    /**
     * 获取PDF页数
     *
     * @param pdfPath PDF文件路径
     * @return 页数
     * @throws IOException IO异常
     */
    int getPageCount(String pdfPath) throws IOException;

    /**
     * 获取PDF文本内容
     *
     * @param pdfPath PDF文件路径
     * @return 文本内容
     * @throws IOException IO异常
     */
    String extractText(String pdfPath) throws IOException;

    /**
     * 判断文件是否为PDF
     *
     * @param contentType 文件MIME类型
     * @return true-是PDF，false-不是PDF
     */
    boolean isPDF(String contentType);
}
