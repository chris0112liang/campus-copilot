package com.smartcampus.asset.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.asset.enums.AssetCategory;
import com.smartcampus.asset.enums.AssetStatus;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 资产台账实体
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("asset")
public class Asset extends BaseEntity {
    
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 资产名称
     */
    private String assetName;
    
    /**
     * 资产编码（唯一）
     */
    private String assetCode;
    
    /**
     * 资产分类
     */
    private AssetCategory category;
    
    /**
     * 规格型号
     */
    private String specification;
    
    /**
     * 计量单位
     */
    private String unit;
    
    /**
     * 数量
     */
    private Integer quantity;
    
    /**
     * 单价
     */
    private BigDecimal unitPrice;
    
    /**
     * 总价
     */
    private BigDecimal totalPrice;
    
    /**
     * 采购日期
     */
    private LocalDate purchaseDate;
    
    /**
     * 供应商
     */
    private String supplier;
    
    /**
     * 使用部门ID
     */
    private Long departmentId;
    
    /**
     * 存放位置
     */
    private String location;
    
    /**
     * 资产状态
     */
    private AssetStatus status;
    
    /**
     * 使用年限（年）
     */
    private Integer serviceLife;
    
    /**
     * 残值
     */
    private BigDecimal residualValue;
    
    /**
     * 净值
     */
    private BigDecimal netValue;
    
    /**
     * 条形码
     */
    private String barcode;
    
    /**
     * RFID标签
     */
    private String rfidTag;
    
    /**
     * 备注
     */
    private String remark;
}
