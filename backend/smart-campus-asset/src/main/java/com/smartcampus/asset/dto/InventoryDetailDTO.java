package com.smartcampus.asset.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 盘点明细DTO
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Data
@Schema(description = "盘点明细DTO")
public class InventoryDetailDTO {
    
    @Schema(description = "资产ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "资产ID不能为空")
    private Long assetId;
    
    @Schema(description = "账面数量", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "账面数量不能为空")
    private Integer expectedQuantity;
    
    @Schema(description = "实际数量", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "实际数量不能为空")
    private Integer actualQuantity;
    
    @Schema(description = "备注")
    private String remark;
}
