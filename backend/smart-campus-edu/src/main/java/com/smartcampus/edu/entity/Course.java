package com.smartcampus.edu.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 课程实体
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 表示系统中的课程信息，包括课程基本信息、授课教师、学分学时、容量、选课时间控制等
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("edu_course")
public class Course extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 课程名称
     */
    private String courseName;

    /**
     * 课程编码（唯一标识）
     */
    private String courseCode;

    /**
     * 授课教师ID
     */
    private Long teacherId;

    /**
     * 学分
     */
    private Integer credit;

    /**
     * 总学时
     */
    private Integer totalHours;

    /**
     * 学期（如 "2025-1" 表示2025年第1学期）
     */
    private String semester;

    /**
     * 课程容量（最大选课人数）
     */
    private Integer capacity;

    /**
     * 已选人数
     */
    private Integer enrolled;

    /**
     * 课程状态（0-未开课，1-开课中，2-已结课）
     */
    private Integer status;

    /**
     * 课程简介
     */
    private String description;

    /**
     * 备注
     */
    private String remark;

    /**
     * 选课开始时间（NULL表示不限制）
     */
    private LocalDateTime enrollStartTime;

    /**
     * 选课结束时间（NULL表示不限制）
     */
    private LocalDateTime enrollEndTime;

    /**
     * 退课截止时间（NULL表示不限制）
     */
    private LocalDateTime dropEndTime;

    /**
     * 版本号（乐观锁，用于并发控制）
     */
    @Version
    private Integer version;

    /**
     * 课程类型（THEORY-理论课/LAB-实验课/PRACTICE-实习课）
     */
    private String courseType;

    /**
     * 课程难度（BASIC-基础课/MAJOR-专业课/CORE-核心课）
     */
    private String courseLevel;
}
