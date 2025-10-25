package com.smartcampus.edu.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 培养方案课程关联实体
 *
 * @author BaSui
 * @date 2025-10-10
 * @description 定义培养方案中包含的课程及课程属性
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("edu_training_program_course")
public class TrainingProgramCourse extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 关联ID
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 培养方案ID
     */
    @TableField("program_id")
    private Long programId;

    /**
     * 课程ID
     */
    @TableField("course_id")
    private Long courseId;

    /**
     * 课程类别（必修、选修、实践、创新）
     */
    @TableField("course_category")
    private String courseCategory;

    /**
     * 开课学期（1-8）
     */
    @TableField("semester")
    private Integer semester;

    /**
     * 课程学分
     */
    @TableField("credits")
    private BigDecimal credits;

    /**
     * 课程性质（公共基础、专业基础、专业核心、专业选修）
     */
    @TableField("course_nature")
    private String courseNature;

    /**
     * 先修课程要求（JSON格式存储课程ID列表）
     */
    @TableField("prerequisite_courses")
    private String prerequisiteCourses;

    /**
     * 考核方式（考试、考查）
     */
    @TableField("assessment_method")
    private String assessmentMethod;

    /**
     * 周学时
     */
    @TableField("weekly_hours")
    private Integer weeklyHours;

    /**
     * 总学时
     */
    @TableField("total_hours")
    private Integer totalHours;

    /**
     * 实验学时
     */
    @TableField("lab_hours")
    private Integer labHours;

    /**
     * 是否为学位课程
     */
    @TableField("is_degree_course")
    private Boolean isDegreeCourse;

    /**
     * 课程描述
     */
    @TableField("course_description")
    private String courseDescription;

    /**
     * 排序字段
     */
    @TableField("sort_order")
    private Integer sortOrder;

    /**
     * 状态（0-禁用，1-启用）
     */
    @TableField("status")
    private Integer status;
}