package com.smartcampus.asset.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.asset.enums.InventoryStatus;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.util.List;

/**
 * 资产盘点任务实体
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("asset_inventory")
public class AssetInventory extends BaseEntity {
    
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 盘点编号
     */
    private String inventoryNo;
    
    /**
     * 盘点名称
     */
    private String inventoryName;
    
    /**
     * 盘点日期
     */
    private LocalDate inventoryDate;
    
    /**
     * 盘点部门ID
     */
    private Long departmentId;
    
    /**
     * 盘点状态
     */
    private InventoryStatus status;
    
    /**
     * 备注
     */
    private String remark;
    
    /**
     * 盘点明细列表（非数据库字段）
     */
    @TableField(exist = false)
    private List<AssetInventoryDetail> details;
}
