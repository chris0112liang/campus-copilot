package com.smartcampus.edu.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

/**
 * 教师信息DTO
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 用于创建和更新教师信息的数据传输对象
 */
@Data
public class TeacherDTO {

    /**
     * 关联用户ID
     */
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    /**
     * 教师工号
     */
    @NotBlank(message = "教师工号不能为空")
    private String teacherNo;

    /**
     * 所属院系/部门
     */
    @NotBlank(message = "所属院系不能为空")
    private String department;

    /**
     * 职称（1-助教，2-讲师，3-副教授，4-教授）
     */
    @NotNull(message = "职称不能为空")
    private Integer title;

    /**
     * 学历（1-本科，2-硕士，3-博士）
     */
    @NotNull(message = "学历不能为空")
    private Integer qualification;

    /**
     * 专业方向
     */
    private String specialty;

    /**
     * 入职日期
     */
    @NotNull(message = "入职日期不能为空")
    private LocalDate hireDate;

    /**
     * 在职状态（1-在职，2-休假，3-离职）
     */
    @NotNull(message = "在职状态不能为空")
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
    @Email(message = "邮箱格式不正确")
    private String email;

    /**
     * 个人简介
     */
    private String profile;

    /**
     * 备注
     */
    private String remark;
}
