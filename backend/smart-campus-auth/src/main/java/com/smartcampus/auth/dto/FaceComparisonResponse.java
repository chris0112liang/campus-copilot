package com.smartcampus.auth.dto;

import lombok.Data;

/**
 * 人脸比对响应
 * 
 * @author BaSui
 * @date 2025-10-17
 */
@Data
public class FaceComparisonResponse {
    
    /**
     * 是否成功
     */
    private boolean success;
    
    /**
     * 是否为同一人
     */
    private boolean samePerson;
    
    /**
     * 相似度 (0.0-1.0)
     */
    private double similarity;
    
    /**
     * 错误消息
     */
    private String errorMessage;
}
