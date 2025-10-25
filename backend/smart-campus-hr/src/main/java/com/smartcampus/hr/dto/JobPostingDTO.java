package com.smartcampus.hr.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * 招聘职位DTO
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "招聘职位DTO")
public class JobPostingDTO {

    @Schema(description = "职位ID")
    private Long id;

    @NotBlank(message = "职位名称不能为空")
    @Schema(description = "职位名称")
    private String jobTitle;

    @NotNull(message = "部门ID不能为空")
    @Schema(description = "部门ID")
    private Long departmentId;

    @Schema(description = "岗位ID")
    private Long positionId;

    @NotBlank(message = "职位描述不能为空")
    @Schema(description = "职位描述")
    private String jobDescription;

    @Schema(description = "任职要求")
    private String requirements;

    @NotNull(message = "招聘人数不能为空")
    @Schema(description = "招聘人数")
    private Integer headcount;

    @Schema(description = "薪资范围")
    private String salaryRange;

    @Schema(description = "发布日期")
    private LocalDate postingDate;

    @Schema(description = "截止日期")
    private LocalDate closingDate;
}
