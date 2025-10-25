package com.smartcampus.asset.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

/**
 * 资产分类枚举
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Getter
public enum AssetCategory {
    
    /**
     * 固定资产
     */
    FIXED_ASSET("FIXED_ASSET", "固定资产"),
    
    /**
     * 低值易耗品
     */
    LOW_VALUE_CONSUMABLE("LOW_VALUE_CONSUMABLE", "低值易耗品");
    
    @EnumValue
    @JsonValue
    private final String code;
    
    private final String description;
    
    AssetCategory(String code, String description) {
        this.code = code;
        this.description = description;
    }
}
