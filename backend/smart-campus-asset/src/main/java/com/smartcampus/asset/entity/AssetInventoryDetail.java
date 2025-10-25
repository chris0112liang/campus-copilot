package com.smartcampus.asset.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 资产盘点明细实体
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("asset_inventory_detail")
public class AssetInventoryDetail extends BaseEntity {
    
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 盘点任务ID
     */
    private Long inventoryId;
    
    /**
     * 资产ID
     */
    private Long assetId;
    
    /**
     * 账面数量
     */
    private Integer expectedQuantity;
    
    /**
     * 实际数量
     */
    private Integer actualQuantity;
    
    /**
     * 差异数量（实际-账面）
     */
    private Integer difference;
    
    /**
     * 备注
     */
    private String remark;
}
