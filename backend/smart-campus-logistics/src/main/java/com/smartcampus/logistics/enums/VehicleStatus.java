package com.smartcampus.logistics.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

/**
 * 车辆状态枚举
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Getter
public enum VehicleStatus {
    
    /**
     * 可用/空闲
     */
    AVAILABLE("AVAILABLE", "可用"),
    
    /**
     * 空闲（别名）
     */
    IDLE("IDLE", "空闲"),
    
    /**
     * 使用中
     */
    IN_USE("IN_USE", "使用中"),
    
    /**
     * 维修中
     */
    MAINTENANCE("MAINTENANCE", "维修中"),
    
    /**
     * 已报废
     */
    SCRAPPED("SCRAPPED", "已报废");
    
    @EnumValue
    @JsonValue
    private final String code;
    
    private final String description;
    
    VehicleStatus(String code, String description) {
        this.code = code;
        this.description = description;
    }
}
