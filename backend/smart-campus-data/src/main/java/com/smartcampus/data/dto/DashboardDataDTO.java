package com.smartcampus.data.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 看板数据DTO
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardDataDTO {

    /**
     * 看板编码
     */
    private String dashboardCode;

    /**
     * 看板名称
     */
    private String dashboardName;

    /**
     * 看板类型
     */
    private String dashboardType;

    /**
     * 总计数据（如总人数、总金额等）
     */
    private Map<String, Object> totalData;

    /**
     * 统计数据（如各类别的统计）
     */
    private Map<String, Object> statisticsData;

    /**
     * 趋势数据（时间序列数据）
     */
    private Map<String, Object> trendData;

    /**
     * 同比数据
     */
    private Map<String, BigDecimal> yearOverYearData;

    /**
     * 环比数据
     */
    private Map<String, BigDecimal> monthOverMonthData;

    /**
     * 数据生成时间
     */
    private Long timestamp;
}
