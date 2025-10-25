package com.smartcampus.auth.service;
import com.smartcampus.auth.BaseTest;

import com.smartcampus.auth.dto.FaceComparisonRequest;
import com.smartcampus.auth.dto.FaceComparisonResponse;
import com.smartcampus.auth.dto.FaceDetectionRequest;
import com.smartcampus.auth.dto.FaceDetectionResponse;
import com.smartcampus.auth.dto.LivenessDetectionRequest;
import com.smartcampus.auth.dto.LivenessDetectionResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 人脸识别服务测试
 * TDD红阶段 - 测试驱动人脸识别功能实现
 * 
 * @author BaSui
 * @date 2025-10-17
 */
@DisplayName("人脸识别服务单元测试")
class FaceRecognitionServiceTest extends BaseTest {

    private FaceRecognitionService faceRecognitionService;

    // 模拟Base64图片数据（简化）
    private static final String VALID_FACE_IMAGE = "data:image/jpeg;base64,/9j/4AAQSkZJRg...";
    private static final String NO_FACE_IMAGE = "data:image/jpeg;base64,iVBORw0KGgo...";
    private static final String PHOTO_IMAGE = "data:image/jpeg;base64,R0lGODlhAQABAI...";

    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        // Mock实现，实际会替换为真实SDK
        faceRecognitionService = new MockFaceRecognitionService();
    }

    @Test
    @DisplayName("人脸检测 - 检测到单个人脸")
    void testDetectFace_SingleFace() {
        // Given
        FaceDetectionRequest request = new FaceDetectionRequest();
        request.setImage(VALID_FACE_IMAGE);

        // When
        FaceDetectionResponse response = faceRecognitionService.detectFace(request);

        // Then
        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals(1, response.getFaceCount());
        assertTrue(response.getConfidence() > 0.9);
    }

    @Test
    @DisplayName("人脸检测 - 未检测到人脸")
    void testDetectFace_NoFace() {
        // Given
        FaceDetectionRequest request = new FaceDetectionRequest();
        request.setImage(NO_FACE_IMAGE);

        // When
        FaceDetectionResponse response = faceRecognitionService.detectFace(request);

        // Then
        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals(0, response.getFaceCount());
    }

    @Test
    @DisplayName("人脸检测 - 检测到多个人脸")
    void testDetectFace_MultipleFaces() {
        // Given
        FaceDetectionRequest request = new FaceDetectionRequest();
        request.setImage("data:image/jpeg;base64,multiple-faces...");

        // When
        FaceDetectionResponse response = faceRecognitionService.detectFace(request);

        // Then
        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertTrue(response.getFaceCount() > 1);
    }

    @Test
    @DisplayName("人脸检测 - 图片为空")
    void testDetectFace_EmptyImage() {
        // Given
        FaceDetectionRequest request = new FaceDetectionRequest();
        request.setImage("");

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            faceRecognitionService.detectFace(request);
        });
    }

    @Test
    @DisplayName("活体检测 - 真人活体")
    void testLivenessDetection_RealPerson() {
        // Given
        LivenessDetectionRequest request = new LivenessDetectionRequest();
        request.setImage(VALID_FACE_IMAGE);

        // When
        LivenessDetectionResponse response = faceRecognitionService.detectLiveness(request);

        // Then
        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertTrue(response.isLive());
        assertTrue(response.getConfidence() > 0.95);
    }

    @Test
    @DisplayName("活体检测 - 照片攻击")
    void testLivenessDetection_PhotoAttack() {
        // Given
        LivenessDetectionRequest request = new LivenessDetectionRequest();
        request.setImage(PHOTO_IMAGE);

        // When
        LivenessDetectionResponse response = faceRecognitionService.detectLiveness(request);

        // Then
        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertFalse(response.isLive());
        assertEquals("照片攻击", response.getReason());
    }

    @Test
    @DisplayName("人脸比对 - 同一人（高相似度）")
    void testCompareFaces_SamePerson() {
        // Given
        FaceComparisonRequest request = new FaceComparisonRequest();
        request.setSourceImage(VALID_FACE_IMAGE);
        request.setTargetImage(VALID_FACE_IMAGE);

        // When
        FaceComparisonResponse response = faceRecognitionService.compareFaces(request);

        // Then
        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertTrue(response.isSamePerson());
        assertTrue(response.getSimilarity() > 0.8);
    }

    @Test
    @DisplayName("人脸比对 - 不同人（低相似度）")
    void testCompareFaces_DifferentPerson() {
        // Given
        FaceComparisonRequest request = new FaceComparisonRequest();
        request.setSourceImage(VALID_FACE_IMAGE);
        request.setTargetImage("data:image/jpeg;base64,different-face...");

        // When
        FaceComparisonResponse response = faceRecognitionService.compareFaces(request);

        // Then
        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertFalse(response.isSamePerson());
        assertTrue(response.getSimilarity() < 0.6);
    }

    @Test
    @DisplayName("人脸比对 - 源图片为空")
    void testCompareFaces_EmptySource() {
        // Given
        FaceComparisonRequest request = new FaceComparisonRequest();
        request.setSourceImage("");
        request.setTargetImage(VALID_FACE_IMAGE);

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            faceRecognitionService.compareFaces(request);
        });
    }

    @Test
    @DisplayName("人脸比对 - 目标图片为空")
    void testCompareFaces_EmptyTarget() {
        // Given
        FaceComparisonRequest request = new FaceComparisonRequest();
        request.setSourceImage(VALID_FACE_IMAGE);
        request.setTargetImage("");

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            faceRecognitionService.compareFaces(request);
        });
    }

    /**
     * Mock实现用于测试
     */
    private static class MockFaceRecognitionService implements FaceRecognitionService {
        @Override
        public FaceDetectionResponse detectFace(FaceDetectionRequest request) {
            if (request.getImage() == null || request.getImage().isEmpty()) {
                throw new IllegalArgumentException("图片不能为空");
            }

            FaceDetectionResponse response = new FaceDetectionResponse();
            response.setSuccess(true);

            if (request.getImage().contains("multiple-faces")) {
                response.setFaceCount(3);
                response.setConfidence(0.92);
            } else if (request.getImage().equals(NO_FACE_IMAGE)) {
                response.setFaceCount(0);
                response.setConfidence(0.0);
            } else {
                response.setFaceCount(1);
                response.setConfidence(0.95);
            }

            return response;
        }

        @Override
        public LivenessDetectionResponse detectLiveness(LivenessDetectionRequest request) {
            if (request.getImage() == null || request.getImage().isEmpty()) {
                throw new IllegalArgumentException("图片不能为空");
            }

            LivenessDetectionResponse response = new LivenessDetectionResponse();
            response.setSuccess(true);

            if (request.getImage().equals(PHOTO_IMAGE)) {
                response.setLive(false);
                response.setConfidence(0.3);
                response.setReason("照片攻击");
            } else {
                response.setLive(true);
                response.setConfidence(0.98);
            }

            return response;
        }

        @Override
        public FaceComparisonResponse compareFaces(FaceComparisonRequest request) {
            if (request.getSourceImage() == null || request.getSourceImage().isEmpty()) {
                throw new IllegalArgumentException("源图片不能为空");
            }
            if (request.getTargetImage() == null || request.getTargetImage().isEmpty()) {
                throw new IllegalArgumentException("目标图片不能为空");
            }

            FaceComparisonResponse response = new FaceComparisonResponse();
            response.setSuccess(true);

            if (request.getSourceImage().equals(request.getTargetImage())) {
                response.setSamePerson(true);
                response.setSimilarity(0.95);
            } else if (request.getTargetImage().contains("different-face")) {
                response.setSamePerson(false);
                response.setSimilarity(0.45);
            } else {
                response.setSamePerson(false);
                response.setSimilarity(0.60);
            }

            return response;
        }
    }
}
