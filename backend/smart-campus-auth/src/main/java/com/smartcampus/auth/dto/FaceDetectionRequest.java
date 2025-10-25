package com.smartcampus.auth.dto;

import lombok.Data;

/**
 * 人脸检测请求
 * 
 * @author BaSui
 * @date 2025-10-17
 */
@Data
public class FaceDetectionRequest {
    
    /**
     * 图片Base64编码
     */
    private String image;
}
