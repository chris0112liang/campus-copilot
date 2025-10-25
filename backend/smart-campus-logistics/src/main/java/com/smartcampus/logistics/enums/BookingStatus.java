package com.smartcampus.logistics.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

/**
 * 预约状态枚举
 *
 * @author BaSui
 * @date 2025-10-19
 */
@Getter
public enum BookingStatus {
    
    /**
     * 待审批
     */
    PENDING("PENDING", "待审批"),
    
    /**
     * 已通过
     */
    APPROVED("APPROVED", "已通过"),
    
    /**
     * 已拒绝
     */
    REJECTED("REJECTED", "已拒绝"),
    
    /**
     * 使用中
     */
    IN_USE("IN_USE", "使用中"),
    
    /**
     * 已完成
     */
    COMPLETED("COMPLETED", "已完成"),
    
    /**
     * 已取消
     */
    CANCELLED("CANCELLED", "已取消");
    
    @EnumValue
    private final String code;
    private final String description;
    
    BookingStatus(String code, String description) {
        this.code = code;
        this.description = description;
    }
}
