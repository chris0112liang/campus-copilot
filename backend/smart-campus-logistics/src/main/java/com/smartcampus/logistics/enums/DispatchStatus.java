package com.smartcampus.logistics.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

/**
 * 车辆调度状态枚举
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Getter
public enum DispatchStatus {
    
    /**
     * 待审批
     */
    PENDING("PENDING", "待审批"),
    
    /**
     * 已批准
     */
    APPROVED("APPROVED", "已批准"),
    
    /**
     * 已拒绝
     */
    REJECTED("REJECTED", "已拒绝"),
    
    /**
     * 已派车
     */
    DISPATCHED("DISPATCHED", "已派车"),
    
    /**
     * 使用中
     */
    IN_USE("IN_USE", "使用中"),
    
    /**
     * 已完成
     */
    COMPLETED("COMPLETED", "已完成"),
    
    /**
     * 已归还
     */
    RETURNED("RETURNED", "已归还"),
    
    /**
     * 已取消
     */
    CANCELLED("CANCELLED", "已取消");
    
    @EnumValue
    @JsonValue
    private final String code;
    
    private final String description;
    
    DispatchStatus(String code, String description) {
        this.code = code;
        this.description = description;
    }
}
