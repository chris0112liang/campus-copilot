package com.smartcampus.edu.vo;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 教师信息VO
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 教师详细信息视图对象，包含关联的用户信息
 */
@Data
public class TeacherVO {

    /**
     * 教师ID
     */
    private Long id;

    /**
     * 关联用户ID
     */
    private Long userId;

    /**
     * 用户名
     */
    private String username;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 教师工号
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
     * 职称名称
     */
    private String titleName;

    /**
     * 学历（1-本科，2-硕士，3-博士）
     */
    private Integer qualification;

    /**
     * 学历名称
     */
    private String qualificationName;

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
     * 在职状态名称
     */
    private String statusName;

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
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
