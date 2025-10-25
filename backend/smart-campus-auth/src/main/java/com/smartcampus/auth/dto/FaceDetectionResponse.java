package com.smartcampus.auth.dto;

import lombok.Data;

/**
 * 人脸检测响应
 * 
 * @author BaSui
 * @date 2025-10-17
 */
@Data
public class FaceDetectionResponse {
    
    /**
     * 是否成功
     */
    private boolean success;
    
    /**
     * 检测到的人脸数量
     */
    private int faceCount;
    
    /**
     * 置信度 (0.0-1.0)
     */
    private double confidence;
    
    /**
     * 错误消息
     */
    private String errorMessage;
}
