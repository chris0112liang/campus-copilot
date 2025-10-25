package com.smartcampus.auth.dto;

import lombok.Data;

/**
 * 活体检测响应
 * 
 * @author BaSui
 * @date 2025-10-17
 */
@Data
public class LivenessDetectionResponse {
    
    /**
     * 是否成功
     */
    private boolean success;
    
    /**
     * 是否为活体
     */
    private boolean live;
    
    /**
     * 置信度 (0.0-1.0)
     */
    private double confidence;
    
    /**
     * 原因（如果不是活体）
     */
    private String reason;
    
    /**
     * 错误消息
     */
    private String errorMessage;
}
