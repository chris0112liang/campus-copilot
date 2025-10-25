package com.smartcampus.system.enums;

/**
 * 委派类型枚举
 *
 * @author BaSui
 * @date 2025-10-17
 */
public enum DelegationType {
    
    /**
     * 全权委派 - 委派人的所有角色权限
     */
    ALL("ALL", "全权委派"),
    
    /**
     * 部分权限委派 - 委派人的部分角色权限
     */
    PARTIAL("PARTIAL", "部分权限委派");
    
    private final String code;
    private final String description;
    
    DelegationType(String code, String description) {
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
    public static DelegationType fromCode(String code) {
        for (DelegationType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("未知的委派类型: " + code);
    }
}
