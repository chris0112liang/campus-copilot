package com.smartcampus.data.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 学生风险画像实体
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 记录学生的风险评估数据，用于预警分析
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("data_student_risk_profile")
public class StudentRiskProfile extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 学生ID
     */
    private Long studentId;

    /**
     * 学期（如2025-1）
     */
    private String semester;

    /**
     * 挂科风险分数（0-100，越高风险越大）
     */
    private BigDecimal failRiskScore;

    /**
     * 辍学风险分数（0-100，越高风险越大）
     */
    private BigDecimal dropoutRiskScore;

    /**
     * 就业困难分数（0-100，越高风险越大）
     */
    private BigDecimal employmentRiskScore;

    /**
     * 综合风险等级（LOW-低风险，MEDIUM-中风险，HIGH-高风险，CRITICAL-极高风险）
     */
    private String riskLevel;

    /**
     * 当前GPA
     */
    private BigDecimal currentGpa;

    /**
     * 累计挂科门数
     */
    private Integer totalFailedCourses;

    /**
     * 本学期挂科门数
     */
    private Integer semesterFailedCourses;

    /**
     * 平均出勤率（百分比）
     */
    private BigDecimal averageAttendanceRate;

    /**
     * 平均课程完成度（百分比）
     */
    private BigDecimal averageCompletionRate;

    /**
     * 风险因素分析（JSON格式）
     */
    private String riskFactors;

    /**
     * 建议措施（JSON格式）
     */
    private String recommendations;

    /**
     * 预警生成时间
     */
    private LocalDateTime assessmentTime;

    /**
     * 下次评估时间
     */
    private LocalDateTime nextAssessmentTime;
}
