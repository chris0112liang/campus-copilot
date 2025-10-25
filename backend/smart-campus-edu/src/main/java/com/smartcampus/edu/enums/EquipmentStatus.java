package com.smartcampus.edu.enums;

/**
 * 设备状态枚举
 *
 * @author BaSui
 * @date 2025-10-18
 * @description Phase 6: 教室资源管理增强
 */
public enum EquipmentStatus {
    
    /**
     * 正常
     */
    NORMAL("正常"),
    
    /**
     * 维修中
     */
    MAINTENANCE("维修中"),
    
    /**
     * 损坏
     */
    DAMAGED("损坏"),
    
    /**
     * 报废
     */
    SCRAPPED("报废");
    
    private final String description;
    
    EquipmentStatus(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}
