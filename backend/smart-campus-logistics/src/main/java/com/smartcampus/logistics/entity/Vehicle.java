package com.smartcampus.logistics.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import com.smartcampus.logistics.enums.VehicleStatus;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 车辆档案实体
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("vehicle")
public class Vehicle extends BaseEntity {
    
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 车牌号
     */
    private String vehicleNo;
    
    /**
     * 车辆类型
     */
    private String vehicleType;
    
    /**
     * 品牌
     */
    private String brand;
    
    /**
     * 型号
     */
    private String model;
    
    /**
     * 座位数
     */
    private Integer seats;
    
    /**
     * 购置日期
     */
    private LocalDate purchaseDate;
    
    /**
     * 车辆状态
     */
    private VehicleStatus status;
    
    /**
     * 当前里程（公里）
     */
    private BigDecimal mileage;
    
    /**
     * 备注
     */
    private String remark;
}
