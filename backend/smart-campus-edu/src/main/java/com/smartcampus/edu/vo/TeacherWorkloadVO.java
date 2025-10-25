package com.smartcampus.edu.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 教师工作量VO
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 教师工作量统计信息视图对象
 */
@Data
public class TeacherWorkloadVO {

    /**
     * 教师ID
     */
    private Long teacherId;

    /**
     * 教师姓名
     */
    private String teacherName;

    /**
     * 教师工号
     */
    private String teacherNo;

    /**
     * 学期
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
     * 计算后的工作量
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
}
