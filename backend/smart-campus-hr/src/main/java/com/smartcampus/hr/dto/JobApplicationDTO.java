package com.smartcampus.hr.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 职位申请DTO
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "职位申请DTO")
public class JobApplicationDTO {

    @Schema(description = "申请ID")
    private Long id;

    @NotNull(message = "职位ID不能为空")
    @Schema(description = "职位ID")
    private Long jobPostingId;

    @NotBlank(message = "应聘者姓名不能为空")
    @Schema(description = "应聘者姓名")
    private String applicantName;

    @NotBlank(message = "手机号不能为空")
    @Schema(description = "手机号")
    private String phone;

    @Email(message = "邮箱格式不正确")
    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "简历附件URL")
    private String resumeUrl;
}
