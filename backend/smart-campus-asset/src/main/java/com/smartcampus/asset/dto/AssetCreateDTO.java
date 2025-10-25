package com.smartcampus.asset.dto;

import com.smartcampus.asset.enums.AssetCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 资产创建DTO
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "资产创建DTO")
public class AssetCreateDTO {
    
    @Schema(description = "资产名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "资产名称不能为空")
    private String assetName;
    
    @Schema(description = "资产编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "资产编码不能为空")
    private String assetCode;
    
    @Schema(description = "资产分类", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "资产分类不能为空")
    private AssetCategory category;
    
    @Schema(description = "规格型号")
    private String specification;
    
    @Schema(description = "计量单位")
    private String unit;
    
    @Schema(description = "数量", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "数量不能为空")
    @Positive(message = "数量必须大于0")
    private Integer quantity;
    
    @Schema(description = "单价")
    private BigDecimal unitPrice;
    
    @Schema(description = "总价")
    private BigDecimal totalPrice;
    
    @Schema(description = "采购日期")
    private LocalDate purchaseDate;
    
    @Schema(description = "供应商")
    private String supplier;
    
    @Schema(description = "使用部门ID")
    private Long departmentId;
    
    @Schema(description = "存放位置")
    private String location;
    
    @Schema(description = "使用年限（年）")
    private Integer serviceLife;
    
    @Schema(description = "备注")
    private String remark;
}
