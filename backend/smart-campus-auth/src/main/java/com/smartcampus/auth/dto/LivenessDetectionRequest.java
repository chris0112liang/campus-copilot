package com.smartcampus.auth.dto;

import lombok.Data;

/**
 * 活体检测请求
 * 
 * @author BaSui
 * @date 2025-10-17
 */
@Data
public class LivenessDetectionRequest {
    
    /**
     * 图片Base64编码
     */
    private String image;
}
