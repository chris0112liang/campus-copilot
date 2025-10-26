package com.smartcampus.edu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.edu.enums.EquipmentStatus;
import com.smartcampus.edu.enums.EquipmentType;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 教室设备实体
 *
 * @author BaSui
 * @date 2025-10-18
 * @description Phase 6: 教室资源管理增强
 */
@Data
@TableName("classroom_equipment")
public class ClassroomEquipment implements Serializable {

    private static final long serialVersionUID = 1L;
    
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 教室ID
     */
    private Long classroomId;
    
    /**
     * 设备类型
     */
    private EquipmentType type;
    
    /**
     * 设备型号
     */
    private String model;
    
    /**
     * 数量
     */
    private Integer quantity;
    
    /**
     * 状态
     */
    private EquipmentStatus status;
    
    /**
     * 购买日期
     */
    private LocalDate purchaseDate;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
