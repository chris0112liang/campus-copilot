package com.smartcampus.asset.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

/**
 * 盘点状态枚举
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Getter
public enum InventoryStatus {
    
    /**
     * 进行中
     */
    IN_PROGRESS("IN_PROGRESS", "进行中"),
    
    /**
     * 已完成
     */
    COMPLETED("COMPLETED", "已完成");
    
    @EnumValue
    @JsonValue
    private final String code;
    
    private final String description;
    
    InventoryStatus(String code, String description) {
        this.code = code;
        this.description = description;
    }
}
