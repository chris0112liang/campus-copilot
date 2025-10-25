package com.smartcampus.asset.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

/**
 * 维修状态枚举
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Getter
public enum MaintenanceStatus {
    
    /**
     * 待处理
     */
    PENDING("PENDING", "待处理"),
    
    /**
     * 维修中
     */
    IN_PROGRESS("IN_PROGRESS", "维修中"),
    
    /**
     * 已完成
     */
    COMPLETED("COMPLETED", "已完成"),
    
    /**
     * 已验收
     */
    ACCEPTED("ACCEPTED", "已验收");
    
    @EnumValue
    @JsonValue
    private final String code;
    
    private final String description;
    
    MaintenanceStatus(String code, String description) {
        this.code = code;
        this.description = description;
    }
}
