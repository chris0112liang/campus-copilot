package com.smartcampus.edu.dto;

import com.smartcampus.edu.enums.EquipmentType;
import lombok.Data;

import java.time.LocalDate;

/**
 * 教室设备DTO
 *
 * @author BaSui
 * @date 2025-10-18
 * @description Phase 6: 教室资源管理增强
 */
@Data
public class ClassroomEquipmentDTO {
    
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
     * 购买日期
     */
    private LocalDate purchaseDate;
}
