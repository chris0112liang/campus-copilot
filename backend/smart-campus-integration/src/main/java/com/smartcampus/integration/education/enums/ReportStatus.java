package com.smartcampus.integration.education.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 数据报送状态枚举
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Getter
@AllArgsConstructor
public enum ReportStatus {
    
    /**
     * 待报送
     */
    PENDING("待报送"),
    
    /**
     * 报送成功
     */
    SUCCESS("报送成功"),
    
    /**
     * 报送失败
     */
    FAILED("报送失败"),
    
    /**
     * 重试中
     */
    RETRYING("重试中"),
    
    /**
     * 已取消
     */
    CANCELLED("已取消");
    
    /**
     * 状态描述
     */
    private final String description;
}
