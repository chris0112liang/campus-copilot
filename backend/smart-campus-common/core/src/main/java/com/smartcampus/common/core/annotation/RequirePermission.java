package com.smartcampus.common.core.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 权限校验注解
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 用于校验用户是否具有指定权限，支持单个权限和多个权限（AND/OR逻辑）
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequirePermission {

    /**
     * 需要的权限标识（单个或多个）
     * 示例: "system:user:query" 或者 {"system:user:query", "system:user:create"}
     */
    String[] value() default {};

    /**
     * 权限校验逻辑（AND: 必须拥有所有权限, OR: 拥有任意一个权限即可）
     * 默认为AND逻辑
     */
    LogicType logic() default LogicType.AND;

    /**
     * 权限校验逻辑枚举
     */
    enum LogicType {
        /**
         * 必须拥有所有权限
         */
        AND,

        /**
         * 拥有任意一个权限即可
         */
        OR
    }

    /**
     * 提示信息（校验失败时返回）
     */
    String message() default "权限不足";
}