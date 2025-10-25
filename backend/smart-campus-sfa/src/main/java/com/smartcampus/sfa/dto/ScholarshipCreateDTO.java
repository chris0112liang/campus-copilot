package com.smartcampus.sfa.dto;

import com.smartcampus.sfa.enums.ScholarshipLevel;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 创建奖学金DTO
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "创建奖学金DTO")
public class ScholarshipCreateDTO {

    @NotBlank(message = "奖学金名称不能为空")
    @Schema(description = "奖学金名称")
    private String name;

    @NotNull(message = "奖学金等级不能为空")
    @Schema(description = "奖学金等级")
    private ScholarshipLevel level;

    @NotNull(message = "奖学金金额不能为空")
    @DecimalMin(value = "0.01", message = "奖学金金额必须大于0")
    @Schema(description = "奖学金金额（元）")
    private BigDecimal amount;

    @NotBlank(message = "学年不能为空")
    @Schema(description = "学年")
    private String academicYear;

    @NotBlank(message = "学期不能为空")
    @Schema(description = "学期")
    private String semester;

    @Schema(description = "评定条件说明")
    private String criteria;

    @Schema(description = "绩点要求")
    private BigDecimal gpaRequirement;

    @Schema(description = "综合测评分数要求")
    private BigDecimal evaluationRequirement;

    @NotNull(message = "名额不能为空")
    @Min(value = 1, message = "名额必须大于0")
    @Schema(description = "名额")
    private Integer quota;

    @NotNull(message = "申请开始时间不能为空")
    @Schema(description = "申请开始时间")
    private LocalDateTime applicationStartTime;

    @NotNull(message = "申请截止时间不能为空")
    @Schema(description = "申请截止时间")
    private LocalDateTime applicationEndTime;

    @Schema(description = "备注")
    private String remark;
}
