package com.smartcampus.asset.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

/**
 * 借用状态枚举
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Getter
public enum BorrowStatus {
    
    /**
     * 待审批
     */
    PENDING("PENDING", "待审批"),
    
    /**
     * 已借出
     */
    BORROWED("BORROWED", "已借出"),
    
    /**
     * 已归还
     */
    RETURNED("RETURNED", "已归还"),
    
    /**
     * 已逾期
     */
    OVERDUE("OVERDUE", "已逾期");
    
    @EnumValue
    @JsonValue
    private final String code;
    
    private final String description;
    
    BorrowStatus(String code, String description) {
        this.code = code;
        this.description = description;
    }
}
