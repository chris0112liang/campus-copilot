package com.smartcampus.card.service;

import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;

/**
 * 流式导出服务接口 - A1任务
 *
 * @author BaSui
 * @date 2025-10-15
 * @description 提供大数据量流式导出功能，支持百万级数据导出且内存占用可控
 */
public interface StreamingExportService {

    /**
     * 流式导出大数据集
     *
     * @param startDate 开始日期（可选）
     * @param endDate   结束日期（可选）
     * @param response  HTTP响应对象
     * @throws IOException IO异常
     */
    void exportLargeDataset(LocalDate startDate, LocalDate endDate, 
                           HttpServletResponse response) throws IOException;

    /**
     * 流式导出大数据集（指定总行数）
     *
     * @param startDate 开始日期（可选）
     * @param endDate   结束日期（可选）
     * @param response  HTTP响应对象
     * @param totalRows 总行数
     * @throws IOException IO异常
     */
    void exportLargeDataset(LocalDate startDate, LocalDate endDate, 
                           HttpServletResponse response, int totalRows) throws IOException;

    /**
     * 获取最后导出的偏移量（用于断点恢复）
     *
     * @return 偏移量
     */
    Long getLastExportOffset();
}
