package com.smartcampus.edu.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 学生学分统计视图对象
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Data
public class StudentCreditsVO {

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 学生ID
     */
    private Long studentId;

    /**
     * 学生姓名
     */
    private String studentName;

    /**
     * 学号
     */
    private String studentCode;

    /**
     * 专业名称
     */
    private String majorName;

    /**
     * 年级
     */
    private String grade;

    /**
     * 学期
     */
    private String semester;

    /**
     * 已获总学分
     */
    private BigDecimal totalCreditsEarned;

    /**
     * 已获必修学分
     */
    private BigDecimal requiredCredits;

    /**
     * 已获选修学分
     */
    private BigDecimal electiveCredits;

    /**
     * 已获公共课学分
     */
    private BigDecimal publicCredits;

    /**
     * 已获专业课学分
     */
    private BigDecimal majorCredits;

    /**
     * 已获实践学分
     */
    private BigDecimal practiceCredits;

    /**
     * 平均GPA
     */
    private BigDecimal avgGpa;

    /**
     * 加权GPA
     */
    private BigDecimal weightedGpa;

    /**
     * 挂科门数
     */
    private Integer failedCourses;

    /**
     * 挂科学分
     */
    private BigDecimal failedCredits;

    /**
     * 重修通过学分
     */
    private BigDecimal retakePassedCredits;

    /**
     * 专业排名
     */
    private Integer majorRank;

    /**
     * 班级排名
     */
    private Integer classRank;

    /**
     * 毕业状态（0-未审核，1-符合条件，2-不符合条件，3-已毕业）
     */
    private Integer graduationStatus;

    /**
     * 毕业状态文本
     */
    private String graduationStatusText;

    /**
     * 是否符合毕业条件
     */
    private Boolean isEligible;

    /**
     * 最后计算时间
     */
    private LocalDateTime lastCalculatedTime;

    /**
     * 学分完成率（百分比）
     */
    private BigDecimal completionRate;

    /**
     * 应获学分（根据当前学期计算）
     */
    private BigDecimal expectedCredits;

    /**
     * 学分缺口
     */
    private BigDecimal creditGap;
}
