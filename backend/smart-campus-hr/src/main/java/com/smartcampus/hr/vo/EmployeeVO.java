package com.smartcampus.hr.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

/**
 * 员工档案VO
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "员工档案VO")
public class EmployeeVO {

    @Schema(description = "员工ID")
    private Long id;

    @Schema(description = "工号")
    private String employeeCode;

    @Schema(description = "姓名")
    private String name;

    @Schema(description = "身份证号")
    private String idCard;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "部门ID")
    private Long departmentId;

    @Schema(description = "部门名称")
    private String departmentName;

    @Schema(description = "岗位ID")
    private Long positionId;

    @Schema(description = "岗位名称")
    private String positionName;

    @Schema(description = "入职日期")
    private LocalDate hireDate;

    @Schema(description = "试用期结束日期")
    private LocalDate probationEndDate;

    @Schema(description = "员工状态（0-试用期，1-正式，2-离职）")
    private Integer employeeStatus;

    @Schema(description = "员工类型（0-全职，1-兼职，2-实习）")
    private Integer employeeType;

    @Schema(description = "合同开始日期")
    private LocalDate contractStartDate;

    @Schema(description = "合同结束日期")
    private LocalDate contractEndDate;

    @Schema(description = "备注")
    private String remark;
}
