package com.smartcampus.asset.dto;

import com.smartcampus.asset.enums.PurchaseStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

/**
 * 采购申请查询DTO
 *
 * @author BaSui
 * @date 2025-10-19
 */
@Data
@Schema(description = "采购申请查询DTO")
public class PurchaseQueryDTO {
    
    @Schema(description = "采购单号")
    private String purchaseNo;
    
    @Schema(description = "采购名称")
    private String purchaseName;
    
    @Schema(description = "申请部门ID")
    private Long departmentId;
    
    @Schema(description = "申请人ID")
    private Long applicantId;
    
    @Schema(description = "采购状态")
    private PurchaseStatus status;
    
    @Schema(description = "申请开始日期")
    private LocalDate applyDateStart;
    
    @Schema(description = "申请结束日期")
    private LocalDate applyDateEnd;
}
