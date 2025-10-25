package com.smartcampus.asset.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

/**
 * 资产状态枚举
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Getter
public enum AssetStatus {
    
    /**
     * 空闲
     */
    IDLE("IDLE", "空闲"),
    
    /**
     * 在用
     */
    IN_USE("IN_USE", "在用"),
    
    /**
     * 借用中
     */
    BORROWED("BORROWED", "借用中"),
    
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
    
    AssetStatus(String code, String description) {
        this.code = code;
        this.description = description;
    }
}
