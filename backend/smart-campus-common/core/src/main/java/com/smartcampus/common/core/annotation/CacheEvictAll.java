package com.smartcampus.common.core.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 清除所有指定缓存的注解
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 用于清除某个缓存的所有数据，常用于数据更新后清理整个缓存
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface CacheEvictAll {

    /**
     * 缓存名称
     */
    String[] value();

    /**
     * 是否在方法执行前清除缓存
     * 默认false，在方法执行后清除
     */
    boolean beforeInvocation() default false;

    /**
     * 条件表达式，满足条件才清除缓存
     */
    String condition() default "";
}