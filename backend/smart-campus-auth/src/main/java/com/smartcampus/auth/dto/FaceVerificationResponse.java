package com.smartcampus.auth.dto;

import lombok.Data;

/**
 * 人脸认证响应
 * 
 * @author BaSui
 * @date 2025-10-17
 */
@Data
public class FaceVerificationResponse {
    
    /**
     * 是否通过认证
     */
    private boolean passed;
    
    /**
     * 相似度 (0.0-1.0)
     */
    private double similarity;
    
    /**
     * 原因（如果未通过）
     */
    private String reason;
    
    /**
     * 场景
     */
    private String scene;
}
