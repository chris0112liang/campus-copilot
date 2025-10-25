package com.smartcampus.edu.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 教师评价实体
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 学生对教师的课程教学评价，包括评分和评价内容
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("edu_teacher_evaluation")
public class TeacherEvaluation extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 教师ID
     */
    private Long teacherId;

    /**
     * 课程ID
     */
    private Long courseId;

    /**
     * 学生ID
     */
    private Long studentId;

    /**
     * 评分（1-5分，5分最高）
     */
    private Integer score;

    /**
     * 教学态度评分（1-5分）
     */
    private Integer attitudeScore;

    /**
     * 教学内容评分（1-5分）
     */
    private Integer contentScore;

    /**
     * 教学方法评分（1-5分）
     */
    private Integer methodScore;

    /**
     * 评价内容
     */
    private String comment;

    /**
     * 学期（如 "2025-1"）
     */
    private String semester;

    /**
     * 是否匿名（1-匿名，0-实名）
     */
    private Integer anonymous;

    /**
     * 备注
     */
    private String remark;
}
