package com.smartcampus.edu.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 成绩实体
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 表示学生的课程成绩，包括平时成绩、考试成绩、总评成绩和等级
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("edu_score")
public class Score extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 课程ID
     */
    private Long courseId;

    /**
     * 学生ID
     */
    private Long studentId;

    /**
     * 学期（如 "2025-1"）
     */
    private String semester;

    /**
     * 平时成绩（满分100）
     */
    private BigDecimal usualScore;

    /**
     * 考试成绩（满分100）
     */
    private BigDecimal examScore;

    /**
     * 总评成绩（平时*30% + 考试*70%）
     */
    private BigDecimal totalScore;

    /**
     * 成绩等级（A: ≥90, B: ≥80, C: ≥70, D: ≥60, F: <60）
     */
    private String grade;

    /**
     * 绩点（A:4.0, B:3.0, C:2.0, D:1.0, F:0）
     */
    private BigDecimal gpa;

    /**
     * 发布状态（0-未发布，1-已发布）
     */
    private Integer status;

    /**
     * 是否重修（0-否，1-是）
     */
    private Integer isRetake;

    /**
     * 教师评语
     */
    private String comment;

    /**
     * 备注
     */
    private String remark;

    /**
     * 考试ID（用于关联考试记录）
     */
    private Long examId;

    /**
     * 学号（冗余字段，便于查询）
     */
    private String studentNo;

    /**
     * 是否锁定（0-未锁定，1-已锁定）
     * 已锁定的成绩不允许修改，需要教务处解锁
     */
    private Integer isLocked;

    /**
     * 获取成绩分数（兼容方法，返回totalScore）
     *
     * @return 总评成绩
     */
    public BigDecimal getScore() {
        return this.totalScore;
    }

    /**
     * 设置成绩分数（兼容方法，设置totalScore）
     *
     * @param score 成绩分数
     */
    public void setScore(BigDecimal score) {
        this.totalScore = score;
    }
}
