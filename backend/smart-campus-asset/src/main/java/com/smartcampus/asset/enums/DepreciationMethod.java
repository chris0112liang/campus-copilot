package com.smartcampus.asset.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

/**
 * 折旧方法枚举
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Getter
public enum DepreciationMethod {
    
    /**
     * 平均年限法（直线法）
     */
    STRAIGHT_LINE("STRAIGHT_LINE", "平均年限法"),
    
    /**
     * 工作量法
     */
    WORKLOAD("WORKLOAD", "工作量法"),
    
    /**
     * 双倍余额递减法
     */
    DOUBLE_DECLINING_BALANCE("DOUBLE_DECLINING_BALANCE", "双倍余额递减法");
    
    @EnumValue
    @JsonValue
    private final String code;
    
    private final String description;
    
    DepreciationMethod(String code, String description) {
        this.code = code;
        this.description = description;
    }
}
