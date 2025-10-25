package com.smartcampus.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 登录请求 DTO
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 封装用户登录请求参数，包含用户名、密码和验证码
 */
@Data
public class LoginRequest {

    /**
     * 用户名（不能为空）
     */
    @NotBlank(message = "用户名不能为空")
    private String username;

    /**
     * 密码（不能为空）
     */
    @NotBlank(message = "密码不能为空")
    private String password;

    /**
     * 验证码UUID（失败3次后必填）
     */
    private String captchaUuid;

    /**
     * 验证码（失败3次后必填）
     */
    private String captchaCode;

    /**
     * 客户端IP地址（由服务端填充）
     */
    private String ip;

    /**
     * User-Agent（浏览器标识）
     */
    private String userAgent;

    /**
     * 设备ID（客户端生成的唯一标识）
     */
    private String deviceId;
}
