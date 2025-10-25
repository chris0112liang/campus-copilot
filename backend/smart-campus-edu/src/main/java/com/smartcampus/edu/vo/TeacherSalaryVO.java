package com.smartcampus.edu.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 教师工资信息VO
 *
 * @author BaSui
 * @date 2025-10-18
 * @description 教师工资详细信息，包括基础工资、课时费、绩效奖金等
 */
@Data
public class TeacherSalaryVO {

    /**
     * 教师ID
     */
    private Long teacherId;

    /**
     * 教师工号
     */
    private String teacherNo;

    /**
     * 教师姓名
     */
    private String teacherName;

    /**
     * 月份（格式：2025-01）
     */
    private String month;

    /**
     * 学期（格式：2025-1）
     */
    private String semester;

    /**
     * 授课门数
     */
    private Integer courseCount;

    /**
     * 总学时
     */
    private BigDecimal totalHours;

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
     * 计算后的工作量
     */
    private BigDecimal workload;

    /**
     * 基础工资
     */
    private BigDecimal baseSalary;

    /**
     * 课时费（工作量 × 课时费标准）
     */
    private BigDecimal hourlyPay;

    /**
     * 绩效奖金
     */
    private BigDecimal performance;

    /**
     * 总工资（基础工资 + 课时费 + 绩效）
     */
    private BigDecimal totalSalary;

    /**
     * 工作量排名
     */
    private Integer ranking;

    /**
     * 绩效系数
     */
    private BigDecimal performanceCoefficient;

    /**
     * 备注
     */
    private String remark;
}
