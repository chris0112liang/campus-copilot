package com.smartcampus.auth.dto;

import lombok.Data;

import java.util.HashMap;
import java.util.Map;

/**
 * CAS票据验证响应
 * 
 * @author BaSui
 * @date 2025-10-17
 */
@Data
public class CasValidationResponse {
    
    /**
     * 验证是否成功
     */
    private boolean success;
    
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 邮箱
     */
    private String email;
    
    /**
     * 显示名称
     */
    private String displayName;
    
    /**
     * 错误代码
     */
    private String errorCode;
    
    /**
     * 错误消息
     */
    private String errorMessage;
    
    /**
     * 扩展属性
     */
    private Map<String, String> attributes = new HashMap<>();
}
