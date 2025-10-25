package com.smartcampus.asset.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 资产更新DTO
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "资产更新DTO")
public class AssetUpdateDTO {
    
    @Schema(description = "资产名称")
    private String assetName;
    
    @Schema(description = "规格型号")
    private String specification;
    
    @Schema(description = "存放位置")
    private String location;
    
    @Schema(description = "使用部门ID")
    private Long departmentId;
    
    @Schema(description = "单价")
    private BigDecimal unitPrice;
    
    @Schema(description = "总价")
    private BigDecimal totalPrice;
    
    @Schema(description = "备注")
    private String remark;
}
