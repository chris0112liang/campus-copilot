package com.smartcampus.auth.controller;

import com.smartcampus.auth.dto.*;
import com.smartcampus.auth.service.FaceRecognitionService;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 人脸认证控制器
 * 
 * @author BaSui
 * @date 2025-10-17
 */
@Slf4j
@RestController
@RequestMapping("/api/auth/face")
@RequiredArgsConstructor
@Tag(name = "人脸认证", description = "实人认证接口，用于考试防作弊、重要操作二次验证")
@ConditionalOnProperty(name = "auth.face.enabled", havingValue = "true", matchIfMissing = true)
public class FaceAuthController {

    private final FaceRecognitionService faceRecognitionService;
    private final UserService userService;

    // 相似度阈值
    private static final double SIMILARITY_THRESHOLD = 0.8;

    @PostMapping("/detect")
    @Operation(summary = "人脸检测", description = "检测图片中是否有人脸及人脸数量")
    public ResponseEntity<?> detectFace(@RequestBody FaceDetectionRequest request) {
        log.info("收到人脸检测请求");

        FaceDetectionResponse response = faceRecognitionService.detectFace(request);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/liveness")
    @Operation(summary = "活体检测", description = "检测是否为真人活体，防止照片/视频攻击")
    public ResponseEntity<?> detectLiveness(@RequestBody LivenessDetectionRequest request) {
        log.info("收到活体检测请求");

        LivenessDetectionResponse response = faceRecognitionService.detectLiveness(request);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/compare")
    @Operation(summary = "人脸比对", description = "比对两张照片是否为同一人")
    public ResponseEntity<?> compareFaces(@RequestBody FaceComparisonRequest request) {
        log.info("收到人脸比对请求");

        FaceComparisonResponse response = faceRecognitionService.compareFaces(request);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/verify")
    @Operation(summary = "人脸认证", description = "验证用户身份，用于考试、重要操作等场景")
    public ResponseEntity<?> verifyFace(@RequestBody FaceVerificationRequest request) {
        log.info("收到人脸认证请求: userId={}, scene={}", request.getUserId(), request.getScene());

        // 参数校验
        if (request.getUserId() == null) {
            throw new IllegalArgumentException("用户ID不能为空");
        }
        if (!StringUtils.hasText(request.getImage())) {
            throw new IllegalArgumentException("图片不能为空");
        }

        // 1. 查询用户
        User user = userService.getUserById(request.getUserId());
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND, "用户不存在");
        }

        // 2. 获取用户头像（作为参考照片）
        String storedFaceImage = user.getAvatar();
        if (!StringUtils.hasText(storedFaceImage)) {
            FaceVerificationResponse response = new FaceVerificationResponse();
            response.setPassed(false);
            response.setReason("用户未上传头像，无法进行人脸认证");
            response.setScene(request.getScene());
            return ResponseEntity.ok(response);
        }

        // 3. 人脸比对
        FaceComparisonRequest comparisonRequest = new FaceComparisonRequest();
        comparisonRequest.setSourceImage(storedFaceImage);
        comparisonRequest.setTargetImage(request.getImage());

        FaceComparisonResponse comparisonResponse = faceRecognitionService.compareFaces(comparisonRequest);

        // 4. 构建响应
        FaceVerificationResponse response = new FaceVerificationResponse();
        response.setSimilarity(comparisonResponse.getSimilarity());
        response.setScene(request.getScene());

        if (comparisonResponse.isSuccess() && comparisonResponse.getSimilarity() >= SIMILARITY_THRESHOLD) {
            response.setPassed(true);
            log.info("人脸认证通过: userId={}, similarity={}", request.getUserId(), comparisonResponse.getSimilarity());
        } else {
            response.setPassed(false);
            response.setReason("人脸不匹配，相似度低于阈值");
            log.warn("人脸认证失败: userId={}, similarity={}", request.getUserId(), comparisonResponse.getSimilarity());
        }

        return ResponseEntity.ok(response);
    }
}
