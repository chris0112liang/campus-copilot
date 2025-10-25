package com.smartcampus.auth.controller;

import com.smartcampus.auth.service.PasswordResetService;
import com.smartcampus.common.model.dto.response.ApiResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;

import jakarta.validation.Valid;

/**
 * 密码重置控制器
 *
 * @author BaSui
 * @date 2025-10-16
 * @description 处理忘记密码/找回密码功能
 */
@Tag(name = "密码重置", description = "忘记密码、找回密码相关接口")
@RestController
@RequestMapping("/api/auth/password-reset")
@RequiredArgsConstructor
public class PasswordResetController {

    private final PasswordResetService passwordResetService;

    @Operation(summary = "发送重置验证码", description = "通过邮箱或短信发送密码重置验证码")
    @PostMapping("/send-code")
    public ApiResult<Boolean> sendResetCode(@Valid @RequestBody SendCodeRequest request) {
        boolean result = passwordResetService.sendResetCode(
                request.getUsername(),
                request.getChannel()
        );
        return ApiResult.success(result);
    }

    @Operation(summary = "验证重置验证码", description = "验证用户输入的验证码是否正确")
    @PostMapping("/verify-code")
    public ApiResult<Boolean> verifyCode(@Valid @RequestBody VerifyCodeRequest request) {
        boolean result = passwordResetService.verifyResetCode(
                request.getUsername(),
                request.getCode()
        );
        return ApiResult.success(result);
    }

    @Operation(summary = "重置密码", description = "使用验证码重置密码")
    @PostMapping("/reset")
    public ApiResult<Boolean> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        boolean result = passwordResetService.resetPassword(
                request.getUsername(),
                request.getCode(),
                request.getNewPassword()
        );
        return ApiResult.success(result);
    }

    @Operation(summary = "生成重置链接", description = "生成密码重置链接并发送到邮箱")
    @PostMapping("/generate-link")
    public ApiResult<String> generateResetLink(
            @Parameter(description = "用户名") @RequestParam String username) {
        String resetLink = passwordResetService.generateResetLink(username);
        return ApiResult.success(resetLink);
    }

    @Operation(summary = "验证重置链接", description = "验证密码重置链接是否有效")
    @GetMapping("/verify-token")
    public ApiResult<String> verifyToken(
            @Parameter(description = "重置Token") @RequestParam String token) {
        String username = passwordResetService.verifyResetToken(token);
        return ApiResult.success(username);
    }

    /**
     * 发送验证码请求
     */
    @Data
    public static class SendCodeRequest {
        @NotBlank(message = "用户名不能为空")
        private String username;

        @NotBlank(message = "发送渠道不能为空（email/sms）")
        private String channel;
    }

    /**
     * 验证验证码请求
     */
    @Data
    public static class VerifyCodeRequest {
        @NotBlank(message = "用户名不能为空")
        private String username;

        @NotBlank(message = "验证码不能为空")
        private String code;
    }

    /**
     * 重置密码请求
     */
    @Data
    public static class ResetPasswordRequest {
        @NotBlank(message = "用户名不能为空")
        private String username;

        @NotBlank(message = "验证码不能为空")
        private String code;

        @NotBlank(message = "新密码不能为空")
        private String newPassword;
    }
}
