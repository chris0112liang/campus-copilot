package com.smartcampus.edu.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 学生档案实体
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 扩展用户基础信息，包含学生的学籍信息、专业、年级等详细档案
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("student_profile")
public class StudentProfile extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 学生用户ID（关联sys_user.id）
     */
    private Long studentId;

    /**
     * 学号
     */
    private String studentNo;

    /**
     * 专业ID
     */
    private Long majorId;

    /**
     * 专业名称（冗余字段，方便显示）
     */
    private String majorName;

    /**
     * 年级（如2024表示2024级）
     */
    private Integer grade;

    /**
     * 班级ID
     */
    private Long classId;

    /**
     * 班级名称
     */
    private String className;

    /**
     * 入学年份
     */
    private Integer enrollmentYear;

    /**
     * 身份证号
     */
    private String idCard;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 家庭住址
     */
    private String familyAddress;

    /**
     * 紧急联系人
     */
    private String emergencyContact;

    /**
     * 紧急联系人电话
     */
    private String emergencyPhone;

    /**
     * 学籍状态（1-在读，2-休学，3-退学，4-毕业）
     */
    private Integer status;
}
