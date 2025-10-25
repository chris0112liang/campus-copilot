package com.smartcampus.edu.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 教师工作量实体
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 记录教师每学期的教学工作量统计信息，包括授课门数、学生数、总学时、工作量等
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("edu_teacher_workload")
public class TeacherWorkload extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 教师ID
     */
    private Long teacherId;

    /**
     * 学期（如 "2025-1" 表示2025年第1学期）
     */
    private String semester;

    /**
     * 授课门数
     */
    private Integer courseCount;

    /**
     * 授课学生总数
     */
    private Integer studentCount;

    /**
     * 总学时
     */
    private BigDecimal totalHours;

    /**
     * 工作量系数
     */
    private BigDecimal workloadCoefficient;

    /**
     * 计算后的工作量（总学时 × 系数）
     */
    private BigDecimal workload;

    /**
     * 统计日期
     */
    private String statisticsDate;

    /**
     * 备注
     */
    private String remark;

    /**
     * 理论课时
     */
    private Integer theoryHours;

    /**
     * 实验课时
     */
    private Integer labHours;

    /**
     * 实习课时
     */
    private Integer practiceHours;

    /**
     * 班级人数系数
     */
    private BigDecimal classSizeCoefficient;

    /**
     * 课程难度系数
     */
    private BigDecimal courseLevelCoefficient;

    /**
     * 课程类型系数
     */
    private BigDecimal courseTypeCoefficient;

    /**
     * 基础工资
     */
    private BigDecimal baseSalary;

    /**
     * 课时费
     */
    private BigDecimal hourlyPay;

    /**
     * 绩效奖金
     */
    private BigDecimal performance;

    /**
     * 总工资
     */
    private BigDecimal totalSalary;
}
