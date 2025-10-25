package com.smartcampus.edu.enums;

/**
 * 调停课状态枚举
 *
 * @author BaSui
 * @date 2025-10-18
 * @description Phase 5: 调停课管理
 */
public enum AdjustmentStatus {
    
    /**
     * 待审批
     */
    PENDING("待审批"),
    
    /**
     * 已通过
     */
    APPROVED("已通过"),
    
    /**
     * 已驳回
     */
    REJECTED("已驳回"),
    
    /**
     * 已取消
     */
    CANCELLED("已取消");
    
    private final String description;
    
    AdjustmentStatus(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}
