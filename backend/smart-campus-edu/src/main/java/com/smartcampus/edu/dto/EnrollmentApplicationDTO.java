package com.smartcampus.edu.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 选课申请DTO
 *
 * @author BaSui
 * @date 2025-10-18
 * @description Phase 2: 选课策略配置 - 封装学生的选课申请信息
 */
@Data
public class EnrollmentApplicationDTO {

    /**
     * 学生ID
     */
    private Long studentId;

    /**
     * 年级（入学年份，如2023）
     */
    private Integer grade;

    /**
     * 已获总学分
     */
    private Integer totalCredits;

    /**
     * GPA（平均学分绩点）
     */
    private BigDecimal gpa;

    /**
     * 申请时间（用于先到先得策略）
     */
    private LocalDateTime applyTime;

    /**
     * 优先级分数（计算后的综合分数，用于排序）
     */
    private BigDecimal priorityScore;
}
