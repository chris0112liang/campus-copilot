package com.smartcampus.enrollment.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Email;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * 新生信息提交DTO
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Data
public class FreshmanSubmitDTO {

    /**
     * 姓名
     */
    @NotBlank(message = "姓名不能为空")
    private String name;

    /**
     * 身份证号
     */
    @NotBlank(message = "身份证号不能为空")
    @Pattern(regexp = "^\\d{17}[\\dXx]$", message = "身份证号格式不正确")
    private String idCard;

    /**
     * 性别 (0-女 1-男)
     */
    @NotNull(message = "性别不能为空")
    private Integer gender;

    /**
     * 出生日期
     */
    @NotNull(message = "出生日期不能为空")
    private LocalDate birthDate;

    /**
     * 高考准考证号
     */
    @NotBlank(message = "高考准考证号不能为空")
    private String admissionTicketNo;

    /**
     * 录取年份
     */
    @NotNull(message = "录取年份不能为空")
    private Integer admissionYear;

    /**
     * 专业ID
     */
    @NotNull(message = "专业ID不能为空")
    private Long majorId;

    /**
     * 手机号
     */
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    /**
     * 邮箱
     */
    @Email(message = "邮箱格式不正确")
    private String email;

    /**
     * 家庭地址
     */
    @NotBlank(message = "家庭地址不能为空")
    private String homeAddress;

    /**
     * 家长姓名
     */
    @NotBlank(message = "家长姓名不能为空")
    private String parentName;

    /**
     * 家长电话
     */
    @NotBlank(message = "家长电话不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "家长电话格式不正确")
    private String parentPhone;

    /**
     * 家长关系
     */
    @NotBlank(message = "家长关系不能为空")
    private String parentRelation;

    /**
     * 是否需要接站
     */
    private Boolean needPickup;

    /**
     * 到达车站
     */
    private String arrivalStation;

    /**
     * 到达日期
     */
    private LocalDate arrivalDate;

    /**
     * 到达时间
     */
    private LocalTime arrivalTime;
}
