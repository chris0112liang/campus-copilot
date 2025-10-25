package com.smartcampus.auth.service;

import com.smartcampus.auth.dto.*;

/**
 * 人脸识别服务接口
 * 
 * @author BaSui
 * @date 2025-10-17
 */
public interface FaceRecognitionService {
    
    /**
     * 人脸检测
     * 
     * @param request 检测请求
     * @return 检测响应
     */
    FaceDetectionResponse detectFace(FaceDetectionRequest request);
    
    /**
     * 活体检测
     * 
     * @param request 检测请求
     * @return 检测响应
     */
    LivenessDetectionResponse detectLiveness(LivenessDetectionRequest request);
    
    /**
     * 人脸比对
     * 
     * @param request 比对请求
     * @return 比对响应
     */
    FaceComparisonResponse compareFaces(FaceComparisonRequest request);
}
