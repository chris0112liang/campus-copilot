package com.smartcampus.hr.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * 员工档案DTO
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "员工档案DTO")
public class EmployeeDTO {

    @Schema(description = "员工ID")
    private Long id;

    @NotBlank(message = "工号不能为空")
    @Schema(description = "工号")
    private String employeeCode;

    @NotBlank(message = "姓名不能为空")
    @Schema(description = "姓名")
    private String name;

    @NotBlank(message = "身份证号不能为空")
    @Schema(description = "身份证号")
    private String idCard;

    @NotBlank(message = "手机号不能为空")
    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "邮箱")
    private String email;

    @NotNull(message = "部门ID不能为空")
    @Schema(description = "部门ID")
    private Long departmentId;

    @NotNull(message = "岗位ID不能为空")
    @Schema(description = "岗位ID")
    private Long positionId;

    @NotNull(message = "入职日期不能为空")
    @Schema(description = "入职日期")
    private LocalDate hireDate;

    @Schema(description = "试用期结束日期")
    private LocalDate probationEndDate;

    @NotNull(message = "员工状态不能为空")
    @Schema(description = "员工状态（0-试用期，1-正式，2-离职）")
    private Integer employeeStatus;

    @NotNull(message = "员工类型不能为空")
    @Schema(description = "员工类型（0-全职，1-兼职，2-实习）")
    private Integer employeeType;

    @Schema(description = "合同开始日期")
    private LocalDate contractStartDate;

    @Schema(description = "合同结束日期")
    private LocalDate contractEndDate;

    @Schema(description = "备注")
    private String remark;
}
