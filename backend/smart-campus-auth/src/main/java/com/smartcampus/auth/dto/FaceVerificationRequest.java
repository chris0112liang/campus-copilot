package com.smartcampus.auth.dto;

import lombok.Data;

/**
 * 人脸认证请求
 * 
 * @author BaSui
 * @date 2025-10-17
 */
@Data
public class FaceVerificationRequest {
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 图片Base64编码
     */
    private String image;
    
    /**
     * 场景（EXAM-考试, PASSWORD_RESET-密码重置, FINANCE-财务操作）
     */
    private String scene;
}
