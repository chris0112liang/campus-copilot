package com.smartcampus.common.core.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.concurrent.TimeUnit;

/**
 * 幂等控制注解
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Idempotent {

    /**
     * 业务场景
     */
    String scene();

    /**
     * 自定义Key（SpEL），为空则根据用户和参数生成
     */
    String key() default "";

    /**
     * 锁定时长
     */
    long timeout() default 60L;

    /**
     * 超时单位
     */
    TimeUnit timeUnit() default TimeUnit.SECONDS;

    /**
     * 重复提交提示
     */
    String message() default "重复请求，请稍后再试";
}
