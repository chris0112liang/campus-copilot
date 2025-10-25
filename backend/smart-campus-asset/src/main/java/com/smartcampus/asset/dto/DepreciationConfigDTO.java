package com.smartcampus.asset.dto;

import com.smartcampus.asset.enums.DepreciationMethod;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 折旧配置DTO
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Data
@Schema(description = "折旧配置DTO")
public class DepreciationConfigDTO {
    
    @Schema(description = "资产ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "资产ID不能为空")
    private Long assetId;
    
    @Schema(description = "折旧方法", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "折旧方法不能为空")
    private DepreciationMethod depreciationMethod;
    
    @Schema(description = "备注")
    private String remark;
}
