package com.smartcampus.logistics.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 食堂菜品实体
 *
 * @author BaSui
 * @date 2025-10-19
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("canteen_menu")
public class CanteenMenu extends BaseEntity {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String dishName;
    private String category;
    private BigDecimal price;
    private String imageUrl;
    private String nutritionInfo;
    private String allergenInfo;
    private String status;
}
