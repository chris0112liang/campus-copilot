package com.smartcampus.asset.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.asset.enums.DepreciationMethod;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 资产折旧记录实体
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@TableName("asset_depreciation")
public class AssetDepreciation {
    
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 资产ID
     */
    private Long assetId;
    
    /**
     * 折旧方法
     */
    private DepreciationMethod depreciationMethod;
    
    /**
     * 折旧金额
     */
    private BigDecimal depreciationAmount;
    
    /**
     * 累计折旧
     */
    private BigDecimal accumulatedDepreciation;
    
    /**
     * 净值
     */
    private BigDecimal netValue;
    
    /**
     * 折旧日期
     */
    private LocalDate depreciationDate;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
}
