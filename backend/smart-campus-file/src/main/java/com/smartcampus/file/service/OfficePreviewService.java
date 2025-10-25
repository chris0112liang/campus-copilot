package com.smartcampus.file.service;

import java.io.IOException;

/**
 * Office文档预览服务接口
 *
 * @author BaSui
 * @date 2025-10-09
 * @description Office文档预览、文本提取等功能
 */
public interface OfficePreviewService {

    /**
     * 从Word文档提取文本
     *
     * @param docPath Word文档路径
     * @return 文本内容
     * @throws IOException IO异常
     */
    String extractTextFromWord(String docPath) throws IOException;

    /**
     * 从Excel文档提取文本
     *
     * @param excelPath Excel文档路径
     * @return 文本内容（CSV格式）
     * @throws IOException IO异常
     */
    String extractTextFromExcel(String excelPath) throws IOException;

    /**
     * 从PowerPoint文档提取文本
     *
     * @param pptPath PowerPoint文档路径
     * @return 文本内容
     * @throws IOException IO异常
     */
    String extractTextFromPowerPoint(String pptPath) throws IOException;

    /**
     * 判断文件是否为Word文档
     *
     * @param contentType 文件MIME类型
     * @return true-是Word文档，false-不是Word文档
     */
    boolean isWord(String contentType);

    /**
     * 判断文件是否为Excel文档
     *
     * @param contentType 文件MIME类型
     * @return true-是Excel文档，false-不是Excel文档
     */
    boolean isExcel(String contentType);

    /**
     * 判断文件是否为PowerPoint文档
     *
     * @param contentType 文件MIME类型
     * @return true-是PowerPoint文档，false-不是PowerPoint文档
     */
    boolean isPowerPoint(String contentType);

    /**
     * 判断文件是否为Office文档
     *
     * @param contentType 文件MIME类型
     * @return true-是Office文档，false-不是Office文档
     */
    boolean isOfficeDocument(String contentType);
}
