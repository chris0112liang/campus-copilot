package com.smartcampus.common.core.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.concurrent.TimeUnit;

/**
 * API限流注解
 *
 * <p>使用Redis + Lua脚本实现分布式限流，防止DDoS攻击和接口滥用</p>
 *
 * <h3>限流算法：</h3>
 * <ul>
 *   <li>采用滑动窗口算法，精确控制时间窗口内的请求数量</li>
 *   <li>支持按IP限流、按用户限流、按接口限流</li>
 *   <li>使用Lua脚本保证原子性操作</li>
 * </ul>
 *
 * <h3>使用示例：</h3>
 * <pre>
 * {@code
 * @RateLimit(count = 10, time = 60)  // 60秒内最多10次请求
 * @GetMapping("/api/users")
 * public ApiResult<List<User>> list() {
 *     return ApiResult.success(userService.list());
 * }
 * }
 * </pre>
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RateLimit {

    /**
     * 限流Key前缀（默认：rate_limit:api）
     * <p>完整Key格式：{prefix}:{ip}:{api}</p>
     */
    String prefix() default "rate_limit:api";

    /**
     * 时间窗口内允许的最大请求数（默认：10次）
     */
    int count() default 10;

    /**
     * 时间窗口大小（默认：60秒）
     */
    int time() default 60;

    /**
     * 时间单位（默认：秒）
     */
    TimeUnit timeUnit() default TimeUnit.SECONDS;

    /**
     * 限流类型
     */
    LimitType limitType() default LimitType.IP;

    /**
     * 限流类型枚举
     */
    enum LimitType {
        /**
         * 按IP限流
         */
        IP,

        /**
         * 按用户限流
         */
        USER,

        /**
         * 按接口限流（全局限流）
         */
        API
    }
}
