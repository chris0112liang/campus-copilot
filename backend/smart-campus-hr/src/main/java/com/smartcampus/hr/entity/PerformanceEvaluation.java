package com.smartcampus.hr.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 绩效考核实体
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("hr_performance_evaluation")
public class PerformanceEvaluation extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 员工ID
     */
    private Long employeeId;

    /**
     * 考核周期（0-月度，1-季度，2-年度）
     */
    private Integer evaluationCycle;

    /**
     * 考核年份
     */
    private Integer evaluationYear;

    /**
     * 考核期数（1-12月或1-4季度）
     */
    private Integer evaluationPeriod;

    /**
     * 自评分
     */
    private BigDecimal selfScore;

    /**
     * 上级评分
     */
    private BigDecimal supervisorScore;

    /**
     * 最终得分
     */
    private BigDecimal finalScore;

    /**
     * 考核状态（0-待自评，1-待上级评分，2-已完成）
     */
    private Integer evaluationStatus;

    /**
     * 评语
     */
    private String comments;

    /**
     * 上级ID
     */
    private Long supervisorId;
}
