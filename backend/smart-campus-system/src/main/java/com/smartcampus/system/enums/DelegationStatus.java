package com.smartcampus.system.enums;

/**
 * 委派状态枚举
 *
 * @author BaSui
 * @date 2025-10-17
 */
public enum DelegationStatus {
    
    /**
     * 待生效 - 开始时间未到
     */
    PENDING("PENDING", "待生效"),
    
    /**
     * 生效中 - 当前时间在开始和结束时间之间
     */
    ACTIVE("ACTIVE", "生效中"),
    
    /**
     * 已过期 - 超过结束时间
     */
    EXPIRED("EXPIRED", "已过期"),
    
    /**
     * 已撤销 - 委派人主动撤销
     */
    REVOKED("REVOKED", "已撤销");
    
    private final String code;
    private final String description;
    
    DelegationStatus(String code, String description) {
        this.code = code;
        this.description = description;
    }
    
    public String getCode() {
        return code;
    }
    
    public String getDescription() {
        return description;
    }
    
    /**
     * 根据code获取枚举
     */
    public static DelegationStatus fromCode(String code) {
        for (DelegationStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("未知的委派状态: " + code);
    }
}
