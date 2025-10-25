package com.smartcampus.enrollment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * 新生信息DTO
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "新生信息DTO")
public class FreshmanInfoDTO {

    @Schema(description = "姓名")
    @NotBlank(message = "姓名不能为空")
    private String name;

    @Schema(description = "身份证号")
    @NotBlank(message = "身份证号不能为空")
    private String idCard;

    @Schema(description = "性别")
    private Integer gender;

    @Schema(description = "出生日期")
    private LocalDate birthDate;

    @Schema(description = "高考准考证号")
    private String admissionTicketNo;

    @Schema(description = "录取年份")
    @NotNull(message = "录取年份不能为空")
    private Integer admissionYear;

    @Schema(description = "专业ID")
    @NotNull(message = "专业ID不能为空")
    private Long majorId;

    @Schema(description = "班级ID")
    private Long classId;

    @Schema(description = "学号")
    private String studentNo;

    @Schema(description = "手机号")
    @NotBlank(message = "手机号不能为空")
    private String phone;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "家庭地址")
    private String homeAddress;

    @Schema(description = "家长姓名")
    private String parentName;

    @Schema(description = "家长电话")
    private String parentPhone;

    @Schema(description = "家长关系")
    private String parentRelation;

    @Schema(description = "是否需要接站")
    private Boolean needPickup;

    @Schema(description = "到达车站")
    private String arrivalStation;

    @Schema(description = "到达日期")
    private LocalDate arrivalDate;

    @Schema(description = "到达时间")
    private LocalTime arrivalTime;

    @Schema(description = "备注")
    private String remark;
}
