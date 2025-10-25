package com.smartcampus.asset.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 采购申请更新DTO
 *
 * @author BaSui
 * @date 2025-10-19
 */
@Data
@Schema(description = "采购申请更新DTO")
public class PurchaseUpdateDTO {
    
    @Schema(description = "采购申请ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "采购申请ID不能为空")
    private Long id;
    
    @Schema(description = "采购名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "采购名称不能为空")
    private String purchaseName;
    
    @Schema(description = "申请部门ID")
    private Long departmentId;
    
    @Schema(description = "总金额")
    private BigDecimal totalAmount;
    
    @Schema(description = "备注")
    private String remark;
}
