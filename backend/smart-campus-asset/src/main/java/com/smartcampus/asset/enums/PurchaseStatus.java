package com.smartcampus.asset.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

/**
 * 采购申请状态枚举
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Getter
public enum PurchaseStatus {
    
    /**
     * 待审批
     */
    PENDING("PENDING", "待审批"),
    
    /**
     * 已通过
     */
    APPROVED("APPROVED", "已通过"),
    
    /**
     * 已驳回
     */
    REJECTED("REJECTED", "已驳回"),
    
    /**
     * 已撤回
     */
    WITHDRAWN("WITHDRAWN", "已撤回");
    
    @EnumValue
    @JsonValue
    private final String code;
    
    private final String description;
    
    PurchaseStatus(String code, String description) {
        this.code = code;
        this.description = description;
    }
}
