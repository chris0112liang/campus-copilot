package com.smartcampus.asset.vo;

import com.smartcampus.asset.enums.DepreciationMethod;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 折旧配置查询VO
 *
 * @author BaSui
 * @date 2025-10-19
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "折旧配置查询VO")
public class DepreciationConfigVO {
    
    @Schema(description = "资产ID")
    private Long assetId;
    
    @Schema(description = "资产名称")
    private String assetName;
    
    @Schema(description = "折旧方法")
    private DepreciationMethod depreciationMethod;
    
    @Schema(description = "原值")
    private BigDecimal totalPrice;
    
    @Schema(description = "残值")
    private BigDecimal residualValue;
    
    @Schema(description = "使用年限（年）")
    private Integer serviceLife;
    
    @Schema(description = "当前净值")
    private BigDecimal netValue;
    
    @Schema(description = "累计折旧")
    private BigDecimal accumulatedDepreciation;
}
