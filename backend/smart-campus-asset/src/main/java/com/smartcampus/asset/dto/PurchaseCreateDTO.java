package com.smartcampus.asset.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 采购申请创建DTO
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Data
@Schema(description = "采购申请创建DTO")
public class PurchaseCreateDTO {
    
    @Schema(description = "采购名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "采购名称不能为空")
    private String purchaseName;
    
    @Schema(description = "申请部门ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "申请部门ID不能为空")
    private Long departmentId;
    
    @Schema(description = "申请人ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "申请人ID不能为空")
    private Long applicantId;
    
    @Schema(description = "总金额", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "总金额不能为空")
    private BigDecimal totalAmount;
    
    @Schema(description = "备注")
    private String remark;
}
