package com.smartcampus.common.persistence.service;

/**
 * 在线用户服务接口
 *
 * <p>管理在线用户的会话信息，用于监控系统、单点登录、会话管理等场景</p>
 *
 * <h3>核心功能：</h3>
 * <ul>
 *   <li>添加在线用户：用户登录时调用</li>
 *   <li>移除在线用户：用户退出登录或会话过期时调用</li>
 *   <li>刷新活跃时间：用户访问API时调用，延长会话有效期</li>
 *   <li>获取在线用户数：实时统计在线用户数量</li>
 *   <li>检查用户是否在线：判断用户当前是否在线</li>
 *   <li>清理过期用户：定时任务清理过期会话</li>
 * </ul>
 *
 * <h3>技术实现：</h3>
 * <ul>
 *   <li>存储：Redis Hash（key: online:user:{sessionId}, value: OnlineUserDTO）</li>
 *   <li>索引：Redis Set（key: online:user:index:{userId}, value: sessionIds）</li>
 *   <li>过期策略：Redis TTL（自动过期）+ 定时任务（手动清理）</li>
 * </ul>
 *
 * @author BaSui
 * @date 2025-10-20
 */
public interface OnlineUserService {

    /**
     * 添加在线用户
     *
     * <p>用户登录成功后调用，记录会话信息到Redis</p>
     *
     * @param userDTO 在线用户信息（必填：userId, username, sessionId, token）
     * @return 是否添加成功
     * @throws IllegalArgumentException 参数为空或必填字段缺失时抛出
     */
    boolean addOnlineUser(OnlineUserDTO userDTO);

    /**
     * 移除在线用户（通过SessionId）
     *
     * <p>用户主动退出登录时调用</p>
     *
     * @param sessionId 会话ID
     * @return 是否移除成功
     */
    boolean removeOnlineUserBySessionId(String sessionId);

    /**
     * 移除在线用户（通过UserId）
     *
     * <p>踢出用户或强制下线时调用，会移除该用户的所有会话</p>
     *
     * @param userId 用户ID
     * @return 移除的会话数量
     */
    int removeOnlineUserByUserId(Long userId);

    /**
     * 刷新用户最后访问时间
     *
     * <p>用户访问API时调用，更新lastAccessTime，延长会话有效期</p>
     *
     * @param sessionId 会话ID
     * @return 是否刷新成功
     */
    boolean refreshLastAccessTime(String sessionId);

    /**
     * 获取在线用户总数
     *
     * <p>用于Prometheus监控指标、管理后台统计等场景</p>
     *
     * @return 在线用户数量
     */
    long getOnlineUserCount();

    /**
     * 检查用户是否在线
     *
     * <p>用于单点登录检测、重复登录校验等场景</p>
     *
     * @param userId 用户ID
     * @return 是否在线
     */
    boolean isUserOnline(Long userId);

    /**
     * 清理过期的在线用户
     *
     * <p>定时任务调用（建议每5分钟执行一次），清理expireTime已过期但未被Redis自动清理的会话</p>
     *
     * @return 清理的用户数量
     */
    int cleanExpiredUsers();
}
