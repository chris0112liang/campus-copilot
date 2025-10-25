package com.smartcampus.hr.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 绩效KPI实体
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("hr_performance_kpi")
public class PerformanceKPI extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * KPI名称
     */
    private String kpiName;

    /**
     * 描述
     */
    private String description;

    /**
     * 权重（0-100）
     */
    private BigDecimal weight;

    /**
     * 目标值
     */
    private BigDecimal targetValue;

    /**
     * 计量单位
     */
    private String unitOfMeasure;

    /**
     * 考核周期（0-月度，1-季度，2-年度）
     */
    private Integer evaluationCycle;

    /**
     * 状态（0-禁用，1-启用）
     */
    private Integer status;
}
