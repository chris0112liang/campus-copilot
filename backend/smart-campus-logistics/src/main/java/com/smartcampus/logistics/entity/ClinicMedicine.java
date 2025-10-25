package com.smartcampus.logistics.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 药品库存实体
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("clinic_medicine")
public class ClinicMedicine extends BaseEntity {
    
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 药品名称
     */
    private String medicineName;
    
    /**
     * 药品编码
     */
    private String medicineCode;
    
    /**
     * 规格
     */
    private String specification;
    
    /**
     * 单位
     */
    private String unit;
    
    /**
     * 库存数量
     */
    private Integer quantity;
    
    /**
     * 安全库存
     */
    private Integer safetyStock;
    
    /**
     * 单价
     */
    private BigDecimal unitPrice;
    
    /**
     * 有效期
     */
    private LocalDate expiryDate;
    
    /**
     * 供应商
     */
    private String supplier;
}
