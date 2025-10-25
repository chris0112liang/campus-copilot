package com.smartcampus.attendance.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 签到码实体
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 存储教师发起的签到码及有效期（临时表）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("edu_sign_code")
public class SignCode extends BaseEntity {

    /**
     * 课程ID
     */
    private Long courseId;

    /**
     * 课程名称（冗余）
     */
    private String courseName;

    /**
     * 教师ID
     */
    private Long teacherId;

    /**
     * 教师姓名（冗余）
     */
    private String teacherName;

    /**
     * 6位签到码
     */
    private String signCode;

    /**
     * 有效开始时间
     */
    private LocalDateTime validStartTime;

    /**
     * 有效结束时间（通常5分钟）
     */
    private LocalDateTime validEndTime;

    /**
     * 是否激活
     */
    private Boolean isActive;

    /**
     * 应到学生数
     */
    private Integer totalStudents;

    /**
     * 已签到学生数
     */
    private Integer checkedStudents;
}
