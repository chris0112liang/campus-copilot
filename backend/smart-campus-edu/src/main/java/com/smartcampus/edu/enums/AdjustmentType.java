package com.smartcampus.edu.enums;

/**
 * 调停课类型枚举
 *
 * @author BaSui
 * @date 2025-10-18
 * @description Phase 5: 调停课管理
 */
public enum AdjustmentType {
    
    /**
     * 调课
     */
    ADJUSTMENT("调课"),
    
    /**
     * 停课
     */
    SUSPENSION("停课");
    
    private final String description;
    
    AdjustmentType(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}
