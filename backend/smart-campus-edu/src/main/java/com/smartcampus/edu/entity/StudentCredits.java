package com.smartcampus.edu.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 学生学分统计实体
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 记录学生的学分完成情况、GPA、挂科情况、毕业资格等
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("edu_student_credits")
public class StudentCredits extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 学生ID
     */
    private Long studentId;

    /**
     * 学期（如：2025-1）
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
     * 平均GPA（0-4.0）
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
     * 是否符合毕业条件
     */
    private Boolean isEligible;

    /**
     * 最后计算时间
     */
    private LocalDateTime lastCalculatedTime;
}
