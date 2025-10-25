package com.smartcampus.edu.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 课程开设规则实体
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 定义课程的选课限制规则，包括专业限制、年级限制、前置课程、互斥课程等
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("edu_course_offering_rule")
public class CourseOfferingRule extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 课程ID
     */
    private Long courseId;

    /**
     * 适用专业ID列表（JSON数组，如"[1,2,3]"，NULL表示不限专业）
     */
    private String targetMajorIds;

    /**
     * 适用年级列表（JSON数组，如"[1,2]"，NULL表示不限年级）
     */
    private String targetGrades;

    /**
     * 前置课程ID列表（JSON数组，如"[10,20]"）
     */
    private String prerequisiteCourseIds;

    /**
     * 前置课程逻辑（0-全部通过，1-任意一门通过）
     */
    private Integer prerequisiteLogic;

    /**
     * 每学期选课人数上限
     */
    private Integer maxStudentsPerSemester;

    /**
     * 选课所需最低学分
     */
    private Integer minCreditsRequired;

    /**
     * 互斥课程ID列表（JSON数组，如"[30,40]"，表示已选这些课程的学生不能再选本课程）
     */
    private String excludeCourseIds;

    /**
     * 特殊条件（JSON格式，扩展字段）
     */
    private String specialConditions;
}
