package com.smartcampus.auth.service;

import com.smartcampus.auth.dto.LoginRequest;
import com.smartcampus.auth.vo.LoginResponse;

/**
 * 认证服务接口
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 提供用户登录、登出、刷新 Token 等认证相关功能
 */
public interface AuthService {

    /**
     * 用户登录
     *
     * @param request 登录请求参数（用户名、密码）
     * @return 登录响应（Token、用户信息）
     * @throws com.smartcampus.common.core.exception.BusinessException 用户名或密码错误时抛出
     */
    LoginResponse login(LoginRequest request);

    /**
     * 用户登出
     *
     * @param token 当前用户的 JWT Token
     * @return 操作成功返回 true
     */
    Boolean logout(String token, String refreshToken);

    /**
     * 刷新 Token
     *
     * @param refreshToken 刷新 Token
     * @param ip 客户端 IP
     * @return 新的访问 Token 与刷新 Token
     */
    LoginResponse refresh(String refreshToken, String ip);

    /**
     * 为CAS认证用户生成Token
     * 
     * @param username CAS用户名
     * @return JWT Token
     */
    String generateTokenForCasUser(String username);
}
