package com.smartcampus.sfa.dto;

import com.smartcampus.sfa.enums.ScholarshipLevel;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 更新奖学金DTO
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "更新奖学金DTO")
public class ScholarshipUpdateDTO {

    @NotNull(message = "奖学金ID不能为空")
    @Schema(description = "奖学金ID")
    private Long id;

    @Schema(description = "奖学金名称")
    private String name;

    @Schema(description = "奖学金等级")
    private ScholarshipLevel level;

    @DecimalMin(value = "0.01", message = "奖学金金额必须大于0")
    @Schema(description = "奖学金金额（元）")
    private BigDecimal amount;

    @Schema(description = "评定条件说明")
    private String criteria;

    @Schema(description = "绩点要求")
    private BigDecimal gpaRequirement;

    @Schema(description = "综合测评分数要求")
    private BigDecimal evaluationRequirement;

    @Min(value = 1, message = "名额必须大于0")
    @Schema(description = "名额")
    private Integer quota;

    @Schema(description = "申请开始时间")
    private LocalDateTime applicationStartTime;

    @Schema(description = "申请截止时间")
    private LocalDateTime applicationEndTime;

    @Schema(description = "备注")
    private String remark;
}
