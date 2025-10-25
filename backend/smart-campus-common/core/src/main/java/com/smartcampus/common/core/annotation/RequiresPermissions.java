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
 * @description 用于标记需要特定权限才能访问的方法
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequiresPermissions {

    /**
     * 需要的权限列表
     *
     * @return 权限数组
     */
    String[] value() default {};

    /**
     * 权限校验模式
     *
     * @return 校验模式
     */
    Logical logical() default Logical.AND;

    /**
     * 逻辑操作符
     */
    enum Logical {
        /**
         * 且：需要满足所有权限
         */
        AND,

        /**
         * 或：满足任意一个权限即可
         */
        OR
    }
}