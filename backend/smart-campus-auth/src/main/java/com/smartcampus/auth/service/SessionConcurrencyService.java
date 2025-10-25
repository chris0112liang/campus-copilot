package com.smartcampus.auth.service;

import java.util.List;

/**
 * 会话并发控制服务
 *
 * @author BaSui
 * @date 2025-10-16
 * @description 管理用户会话并发，防止账号共享，支持踢出旧设备登录
 */
public interface SessionConcurrencyService {

    /**
     * 注册用户会话
     * 如果超过最大并发数，则踢出最早的会话
     *
     * @param userId 用户ID
     * @param token Token
     * @return 被踢出的Token，如果没有则返回null
     */
    String registerSession(Long userId, String token);

    /**
     * 验证会话是否有效
     *
     * @param userId 用户ID
     * @param token Token
     * @return 是否有效
     */
    boolean isSessionValid(Long userId, String token);

    /**
     * 撤销指定会话
     *
     * @param userId 用户ID
     * @param token Token
     */
    void revokeSession(Long userId, String token);

    /**
     * 撤销用户所有会话
     *
     * @param userId 用户ID
     */
    void revokeAllSessions(Long userId);

    /**
     * 获取用户所有活跃会话
     *
     * @param userId 用户ID
     * @return Token列表
     */
    List<String> getUserSessions(Long userId);

    /**
     * 获取用户活跃会话数量
     *
     * @param userId 用户ID
     * @return 会话数量
     */
    int getActiveSessionCount(Long userId);

    /**
     * 获取最大并发会话数
     *
     * @return 最大并发数
     */
    int getMaxConcurrentSessions();
}
