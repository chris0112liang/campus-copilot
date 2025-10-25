package com.smartcampus.edu.enums;

/**
 * 设备类型枚举
 *
 * @author BaSui
 * @date 2025-10-18
 * @description Phase 6: 教室资源管理增强
 */
public enum EquipmentType {
    
    /**
     * 投影仪
     */
    PROJECTOR("投影仪"),
    
    /**
     * 音响系统
     */
    SOUND_SYSTEM("音响系统"),
    
    /**
     * 计算机
     */
    COMPUTER("计算机"),
    
    /**
     * 电子白板
     */
    WHITEBOARD("电子白板"),
    
    /**
     * 空调
     */
    AIR_CONDITIONER("空调");
    
    private final String description;
    
    EquipmentType(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}
