package com.smartcampus.auth.dto;

import lombok.Data;

/**
 * 人脸比对请求
 * 
 * @author BaSui
 * @date 2025-10-17
 */
@Data
public class FaceComparisonRequest {
    
    /**
     * 源图片Base64编码
     */
    private String sourceImage;
    
    /**
     * 目标图片Base64编码
     */
    private String targetImage;
}
