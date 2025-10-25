package com.smartcampus.auth.controller;

import com.smartcampus.auth.dto.LoginRequest;
import com.smartcampus.auth.dto.RefreshTokenRequest;
import com.smartcampus.auth.service.AuthService;
import com.smartcampus.auth.vo.LoginResponse;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.common.util.web.IpUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证控制器
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 提供用户认证相关接口，包括登录、登出等功能
 */
@Tag(name = "认证管理", description = "用户登录、登出、刷新 Token 等接口")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * 用户登录
     *
     * @param loginRequest 登录请求参数
     * @param httpRequest HTTP请求（用于获取IP地址）
     * @return 登录响应（Token 和用户信息）
     */
    @Operation(summary = "用户登录", description = "通过用户名和密码登录，返回 JWT Token，失败3次后需要验证码")
    @PostMapping("/login")
    public ApiResult<LoginResponse> login(
            @Valid @RequestBody LoginRequest loginRequest,
            HttpServletRequest httpRequest) {
        // 填充客户端IP地址
        loginRequest.setIp(IpUtils.getClientIp(httpRequest));
        LoginResponse response = authService.login(loginRequest);
        return ApiResult.success(response);
    }

    /**
     * 用户登出
     *
     * @param request HTTP 请求
     * @return 操作结果
     */
    @Operation(summary = "用户登出", description = "用户主动登出系统，使当前 Token 失效")
    @PostMapping("/logout")
    public ApiResult<Boolean> logout(HttpServletRequest request) {
        String token = getTokenFromRequest(request);
        String refreshToken = request.getHeader("X-Refresh-Token");
        Boolean result = authService.logout(token, refreshToken);
        return ApiResult.success(result);
    }

    @Operation(summary = "刷新Token", description = "使用刷新Token获取新的访问Token")
    @PostMapping("/refresh")
    public ApiResult<LoginResponse> refresh(@Valid @RequestBody RefreshTokenRequest refreshRequest,
                                            HttpServletRequest httpRequest) {
        String ip = IpUtils.getClientIp(httpRequest);
        LoginResponse response = authService.refresh(refreshRequest.getRefreshToken(), ip);
        return ApiResult.success(response);
    }

    /**
     * 从请求中获取Token
     */
    private String getTokenFromRequest(HttpServletRequest request) {
        final String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }

}
