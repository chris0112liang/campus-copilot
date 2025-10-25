package com.smartcampus.auth.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 登录响应 VO
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 封装用户登录成功后的响应数据，包含 Token 和用户基本信息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {

    /**
     * JWT Token
     */
    private String token;

    /**
     * 刷新 Token
     */
    private String refreshToken;

    /**
     * Token 类型（固定为 Bearer）
     */
    @Builder.Default
    private String tokenType = "Bearer";

    /**
     * Token 过期时间（时间戳，单位：毫秒）
     */
    private Long expiresIn;

    /**
     * 刷新 Token 过期时间（毫秒）
     */
    private Long refreshExpiresIn;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户名
     */
    private String username;

    /**
     * 真实姓名
     */
    private String realName;
}
