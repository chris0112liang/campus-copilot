package com.smartcampus.sfa.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 发放奖学金DTO
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "发放奖学金DTO")
public class PayScholarshipDTO {

    @NotEmpty(message = "申请ID列表不能为空")
    @Schema(description = "申请ID列表（批量发放）")
    private List<Long> applicationIds;

    @Schema(description = "发放金额（不填则使用奖学金设置的金额）")
    private BigDecimal payAmount;

    @Schema(description = "备注")
    private String remark;
}
