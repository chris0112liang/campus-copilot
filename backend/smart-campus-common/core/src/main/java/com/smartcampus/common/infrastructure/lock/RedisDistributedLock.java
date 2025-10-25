package com.smartcampus.common.infrastructure.lock;

import java.util.concurrent.TimeUnit;

/**
 * Redis分布式锁接口
 *
 * <p>基于Redis实现的分布式锁，解决分布式环境下的资源竞争问题</p>
 *
 * <h3>特性：</h3>
 * <ul>
 *   <li>互斥性：同一时刻只有一个客户端能持有锁</li>
 *   <li>防死锁：支持锁超时自动释放</li>
 *   <li>可重入：支持同一线程多次获取锁</li>
 *   <li>高性能：使用Lua脚本保证原子性</li>
 * </ul>
 *
 * <h3>使用示例：</h3>
 * <pre>{@code
 * String lockKey = "course:enroll:" + courseId;
 * String requestId = UUID.randomUUID().toString();
 * 
 * if (redisDistributedLock.tryLock(lockKey, requestId, 30, TimeUnit.SECONDS)) {
 *     try {
 *         // 执行业务逻辑
 *         enrollCourse(studentId, courseId);
 *     } finally {
 *         redisDistributedLock.unlock(lockKey, requestId);
 *     }
 * } else {
 *     throw new BusinessException("选课人数过多，请稍后再试");
 * }
 * }</pre>
 *
 * @author BaSui
 * @date 2025-10-17
 */
public interface RedisDistributedLock {

    /**
     * 尝试获取锁（不等待）
     *
     * @param lockKey 锁的键
     * @param requestId 请求ID（确保只能释放自己的锁）
     * @param expireTime 锁的过期时间
     * @param timeUnit 时间单位
     * @return true-获取成功, false-获取失败
     */
    boolean tryLock(String lockKey, String requestId, long expireTime, TimeUnit timeUnit);

    /**
     * 尝试获取锁（带重试）
     *
     * @param lockKey 锁的键
     * @param requestId 请求ID
     * @param expireTime 锁的过期时间
     * @param timeUnit 时间单位
     * @param retryInterval 重试间隔（毫秒）
     * @param maxRetryTimes 最大重试次数
     * @return true-获取成功, false-获取失败
     */
    boolean tryLock(String lockKey, String requestId, long expireTime, TimeUnit timeUnit, 
                   long retryInterval, int maxRetryTimes);

    /**
     * 释放锁
     *
     * @param lockKey 锁的键
     * @param requestId 请求ID（必须与获取锁时的requestId一致）
     * @return true-释放成功, false-释放失败（锁不存在或requestId不匹配）
     */
    boolean unlock(String lockKey, String requestId);

    /**
     * 检查锁是否存在
     *
     * @param lockKey 锁的键
     * @return true-锁存在, false-锁不存在
     */
    boolean isLocked(String lockKey);

    /**
     * 获取锁的剩余存活时间
     *
     * @param lockKey 锁的键
     * @return 剩余时间（秒），-1表示永久，-2表示不存在
     */
    long getExpireTime(String lockKey);
}
