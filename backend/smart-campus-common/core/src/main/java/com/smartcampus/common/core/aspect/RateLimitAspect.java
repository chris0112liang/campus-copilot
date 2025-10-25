package com.smartcampus.common.core.aspect;

import com.smartcampus.common.core.annotation.RateLimit;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.common.util.security.SecurityUtils;
import com.smartcampus.common.util.web.IpUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;

/**
 * 限流切面
 *
 * 艹,这个切面处理API限流逻辑,防止接口被刷爆
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
@ConditionalOnBean(StringRedisTemplate.class)
public class RateLimitAspect {

    private final StringRedisTemplate stringRedisTemplate;

    /**
     * 限流前缀
     */
    private static final String RATE_LIMIT_PREFIX = "rate_limit:";

    /**
     * 限流切面
     *
     * 艹,拦截所有带@RateLimit注解的方法,执行限流检查
     *
     * @param joinPoint 切点
     * @param rateLimit 限流注解
     * @return 方法执行结果
     * @throws Throwable 异常
     */
    @Around("@annotation(rateLimit)")
    public Object around(ProceedingJoinPoint joinPoint, RateLimit rateLimit) throws Throwable {
        // 1. 获取限流维度（IP或用户ID）
        String limitKey = getLimitKey(rateLimit, joinPoint);

        // 2. 尝试获取访问许可
        boolean allowed = tryAcquire(limitKey, rateLimit.count(), rateLimit.time(), rateLimit.timeUnit());

        // 3. 如果被限流,抛出异常
        if (!allowed) {
            log.warn("接口被限流: key={}, maxCount={}, time={}{}", limitKey, rateLimit.count(), rateLimit.time(), rateLimit.timeUnit());
            throw new BusinessException(ErrorCode.RATE_LIMIT_EXCEEDED);
        }

        // 4. 执行方法
        return joinPoint.proceed();
    }

    /**
     * 获取限流Key
     *
     * 艹,根据限流类型生成Redis Key（IP限流或用户ID限流）
     *
     * @param rateLimit 限流注解
     * @param joinPoint 切点
     * @return 限流Key
     */
    private String getLimitKey(RateLimit rateLimit, ProceedingJoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        String className = method.getDeclaringClass().getName();
        String methodName = method.getName();

        // 根据限流类型生成Key
        String limitKey;
        switch (rateLimit.limitType()) {
            case IP:
                // IP限流：rate_limit:IP:ClassName:methodName:192.168.1.1
                String ip = IpUtils.getClientIp();
                limitKey = RATE_LIMIT_PREFIX + "IP:" + className + ":" + methodName + ":" + ip;
                break;
            case USER:
                // 用户限流：rate_limit:USER:ClassName:methodName:userId
                Long userId = getCurrentUserId();
                if (userId == null) {
                    // 未登录用户按IP限流
                    String userIp = IpUtils.getClientIp();
                    limitKey = RATE_LIMIT_PREFIX + "USER_IP:" + className + ":" + methodName + ":" + userIp;
                } else {
                    limitKey = RATE_LIMIT_PREFIX + "USER:" + className + ":" + methodName + ":" + userId;
                }
                break;
            case API:
                // 接口限流（全局限流）：rate_limit:API:ClassName:methodName
                limitKey = RATE_LIMIT_PREFIX + "API:" + className + ":" + methodName;
                break;
            default:
                throw new IllegalArgumentException("不支持的限流类型: " + rateLimit.limitType());
        }

        return limitKey;
    }

    /**
     * 尝试获取访问许可（令牌桶算法简化实现）
     *
     * 艹,使用Redis的INCR命令实现简单的计数限流
     *
     * @param key 限流Key
     * @param maxCount 最大访问次数
     * @param time 时间窗口
     * @param timeUnit 时间单位
     * @return true-允许访问,false-被限流
     */
    private boolean tryAcquire(String key, int maxCount, int time, TimeUnit timeUnit) {
        try {
            // 1. 获取当前计数
            Long count = stringRedisTemplate.opsForValue().increment(key, 1);

            // 2. 第一次访问,设置过期时间
            if (count != null && count == 1) {
                stringRedisTemplate.expire(key, time, timeUnit);
            }

            // 3. 判断是否超过限流阈值
            return count != null && count <= maxCount;
        } catch (Exception e) {
            // Redis异常时,允许访问（避免Redis故障导致服务不可用）
            log.error("限流异常,允许访问: key={}", key, e);
            return true;
        }
    }

    /**
     * 获取当前登录用户ID
     *
     * @return 用户ID（未登录返回null）
     */
    private Long getCurrentUserId() {
        // 从Spring Security上下文中获取当前登录用户ID
        // 如果用户未登录或无法获取,返回null,将按IP维度限流
        return SecurityUtils.getCurrentUserId();
    }
}
