package com.smartcampus.notice.enums;

import lombok.Getter;

/**
 * 推送状态枚举
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Getter
public enum PushStatus {
    
    /**
     * 待推送
     */
    PENDING("pending", "待推送"),
    
    /**
     * 推送中
     */
    SENDING("sending", "推送中"),
    
    /**
     * 推送成功
     */
    SUCCESS("success", "推送成功"),
    
    /**
     * 推送失败
     */
    FAILED("failed", "推送失败");

    /**
     * 状态代码
     */
    private final String code;

    /**
     * 状态名称
     */
    private final String name;

    /**
     * 构造函数
     */
    PushStatus(String code, String name) {
        this.code = code;
        this.name = name;
    }
}
