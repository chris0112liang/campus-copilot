package com.smartcampus.asset.dto;

import com.smartcampus.asset.enums.AssetCategory;
import com.smartcampus.asset.enums.AssetStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 资产查询DTO
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "资产查询DTO")
public class AssetQueryDTO {
    
    @Schema(description = "资产名称（模糊查询）")
    private String assetName;
    
    @Schema(description = "资产编码")
    private String assetCode;
    
    @Schema(description = "资产分类")
    private AssetCategory category;
    
    @Schema(description = "资产状态")
    private AssetStatus status;
    
    @Schema(description = "使用部门ID")
    private Long departmentId;
    
    @Schema(description = "存放位置")
    private String location;
    
    @Schema(description = "采购开始日期")
    private java.time.LocalDate startDate;
    
    @Schema(description = "采购结束日期")
    private java.time.LocalDate endDate;
}
