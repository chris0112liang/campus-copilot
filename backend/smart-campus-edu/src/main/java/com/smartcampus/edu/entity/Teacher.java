package com.smartcampus.edu.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 教师实体
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 教师基本信息，扩展sys_user表，专门存储教师的职业属性信息
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("edu_teacher")
public class Teacher extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 关联用户ID（sys_user表）
     */
    private Long userId;

    /**
     * 教师工号（唯一标识）
     */
    private String teacherNo;

    /**
     * 所属院系/部门
     */
    private String department;

    /**
     * 职称（1-助教，2-讲师，3-副教授，4-教授）
     */
    private Integer title;

    /**
     * 学历（1-本科，2-硕士，3-博士）
     */
    private Integer qualification;

    /**
     * 专业方向
     */
    private String specialty;

    /**
     * 入职日期
     */
    private LocalDate hireDate;

    /**
     * 在职状态（1-在职，2-休假，3-离职）
     */
    private Integer status;

    /**
     * 研究方向
     */
    private String researchDirection;

    /**
     * 办公室位置
     */
    private String officeLocation;

    /**
     * 办公电话
     */
    private String officePhone;

    /**
     * 电子邮箱
     */
    private String email;

    /**
     * 个人简介
     */
    private String profile;

    /**
     * 偏好时间段（JSON数组，如 ["MON_MORNING", "TUE_AFTERNOON"]）
     * 用于智能排考时优先安排教师偏好的时间段
     */
    private String preferredTimeSlots;

    /**
     * 不可用时间段（JSON数组，如 ["2025-10-20_09:00", "2025-10-21_14:00"]）
     * 教师明确不可监考的时间段
     */
    private String unavailableTimeSlots;

    /**
     * 备注
     */
    private String remark;
}
