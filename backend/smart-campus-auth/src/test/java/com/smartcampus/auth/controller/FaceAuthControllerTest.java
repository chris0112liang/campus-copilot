package com.smartcampus.auth.controller;

import com.smartcampus.auth.dto.*;
import com.smartcampus.auth.service.FaceRecognitionService;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 人脸认证控制器测试
 * TDD红阶段 - 测试人脸认证API
 * 
 * @author BaSui
 * @date 2025-10-17
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("人脸认证控制器单元测试")
@ExtendWith(MockitoExtension.class)
class FaceAuthControllerTest {

    @Mock
    private FaceRecognitionService faceRecognitionService;

    @Mock
    private UserService userService;

    private FaceAuthController faceAuthController;

    private static final String VALID_FACE_IMAGE = "data:image/jpeg;base64,/9j/4AAQSkZJRg...";

    @BeforeEach
    public void setUp() {
        faceAuthController = new FaceAuthController(faceRecognitionService, userService);
    }

    @Test
    @DisplayName("人脸检测接口 - 成功")
    void testDetectFace_Success() {
        // Given
        FaceDetectionRequest request = new FaceDetectionRequest();
        request.setImage(VALID_FACE_IMAGE);

        FaceDetectionResponse mockResponse = new FaceDetectionResponse();
        mockResponse.setSuccess(true);
        mockResponse.setFaceCount(1);
        mockResponse.setConfidence(0.95);

        when(faceRecognitionService.detectFace(any(FaceDetectionRequest.class)))
            .thenReturn(mockResponse);

        // When
        ResponseEntity<?> response = faceAuthController.detectFace(request);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        verify(faceRecognitionService, times(1)).detectFace(any(FaceDetectionRequest.class));
    }

    @Test
    @DisplayName("活体检测接口 - 真人")
    void testDetectLiveness_RealPerson() {
        // Given
        LivenessDetectionRequest request = new LivenessDetectionRequest();
        request.setImage(VALID_FACE_IMAGE);

        LivenessDetectionResponse mockResponse = new LivenessDetectionResponse();
        mockResponse.setSuccess(true);
        mockResponse.setLive(true);
        mockResponse.setConfidence(0.98);

        when(faceRecognitionService.detectLiveness(any(LivenessDetectionRequest.class)))
            .thenReturn(mockResponse);

        // When
        ResponseEntity<?> response = faceAuthController.detectLiveness(request);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        verify(faceRecognitionService, times(1)).detectLiveness(any(LivenessDetectionRequest.class));
    }

    @Test
    @DisplayName("活体检测接口 - 照片攻击")
    void testDetectLiveness_PhotoAttack() {
        // Given
        LivenessDetectionRequest request = new LivenessDetectionRequest();
        request.setImage("photo-attack-image");

        LivenessDetectionResponse mockResponse = new LivenessDetectionResponse();
        mockResponse.setSuccess(true);
        mockResponse.setLive(false);
        mockResponse.setReason("照片攻击");

        when(faceRecognitionService.detectLiveness(any(LivenessDetectionRequest.class)))
            .thenReturn(mockResponse);

        // When
        ResponseEntity<?> response = faceAuthController.detectLiveness(request);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(faceRecognitionService, times(1)).detectLiveness(any(LivenessDetectionRequest.class));
    }

    @Test
    @DisplayName("人脸比对接口 - 同一人")
    void testCompareFaces_SamePerson() {
        // Given
        FaceComparisonRequest request = new FaceComparisonRequest();
        request.setSourceImage(VALID_FACE_IMAGE);
        request.setTargetImage(VALID_FACE_IMAGE);

        FaceComparisonResponse mockResponse = new FaceComparisonResponse();
        mockResponse.setSuccess(true);
        mockResponse.setSamePerson(true);
        mockResponse.setSimilarity(0.95);

        when(faceRecognitionService.compareFaces(any(FaceComparisonRequest.class)))
            .thenReturn(mockResponse);

        // When
        ResponseEntity<?> response = faceAuthController.compareFaces(request);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        verify(faceRecognitionService, times(1)).compareFaces(any(FaceComparisonRequest.class));
    }

    @Test
    @DisplayName("人脸认证接口 - 验证成功")
    void testVerifyFace_Success() {
        // Given
        FaceVerificationRequest request = new FaceVerificationRequest();
        request.setUserId(1L);
        request.setImage(VALID_FACE_IMAGE);
        request.setScene("EXAM"); // 考试场景

        User mockUser = new User();
        mockUser.setId(1L);
        mockUser.setAvatar("stored-face-image-url");

        when(userService.getUserById(1L)).thenReturn(mockUser);

        FaceComparisonResponse comparisonResponse = new FaceComparisonResponse();
        comparisonResponse.setSuccess(true);
        comparisonResponse.setSamePerson(true);
        comparisonResponse.setSimilarity(0.92);

        when(faceRecognitionService.compareFaces(any(FaceComparisonRequest.class)))
            .thenReturn(comparisonResponse);

        // When
        ResponseEntity<?> response = faceAuthController.verifyFace(request);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        verify(userService, times(1)).getUserById(1L);
        verify(faceRecognitionService, times(1)).compareFaces(any(FaceComparisonRequest.class));
    }

    @Test
    @DisplayName("人脸认证接口 - 用户不存在")
    void testVerifyFace_UserNotFound() {
        // Given
        FaceVerificationRequest request = new FaceVerificationRequest();
        request.setUserId(999L);
        request.setImage(VALID_FACE_IMAGE);

        when(userService.getUserById(999L)).thenReturn(null);

        // When & Then
        assertThrows(BusinessException.class, () -> {
            faceAuthController.verifyFace(request);
        });

        verify(userService, times(1)).getUserById(999L);
        verify(faceRecognitionService, never()).compareFaces(any());
    }

    @Test
    @DisplayName("人脸认证接口 - 验证失败（低相似度）")
    void testVerifyFace_LowSimilarity() {
        // Given
        FaceVerificationRequest request = new FaceVerificationRequest();
        request.setUserId(1L);
        request.setImage("different-face-image");

        User mockUser = new User();
        mockUser.setId(1L);
        mockUser.setAvatar("stored-face-image-url");

        when(userService.getUserById(1L)).thenReturn(mockUser);

        FaceComparisonResponse comparisonResponse = new FaceComparisonResponse();
        comparisonResponse.setSuccess(true);
        comparisonResponse.setSamePerson(false);
        comparisonResponse.setSimilarity(0.45);

        when(faceRecognitionService.compareFaces(any(FaceComparisonRequest.class)))
            .thenReturn(comparisonResponse);

        // When
        ResponseEntity<?> response = faceAuthController.verifyFace(request);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        // 验证结果中应包含失败信息
        verify(faceRecognitionService, times(1)).compareFaces(any(FaceComparisonRequest.class));
    }

    @Test
    @DisplayName("人脸认证接口 - 缺少用户ID")
    void testVerifyFace_MissingUserId() {
        // Given
        FaceVerificationRequest request = new FaceVerificationRequest();
        request.setImage(VALID_FACE_IMAGE);
        // userId为null

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            faceAuthController.verifyFace(request);
        });

        verify(userService, never()).getUserById(any());
    }

    @Test
    @DisplayName("人脸认证接口 - 缺少图片")
    void testVerifyFace_MissingImage() {
        // Given
        FaceVerificationRequest request = new FaceVerificationRequest();
        request.setUserId(1L);
        // image为null

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            faceAuthController.verifyFace(request);
        });

        verify(userService, never()).getUserById(any());
    }
}
