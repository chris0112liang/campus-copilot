package com.smartcampus.common.core.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 审计日志注解
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 标注在方法上，自动记录审计日志（不可篡改）
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface AuditLog {

    /**
     * 模块名称（system, edu, auth等）
     */
    String module();

    /**
     * 操作类型（INSERT, UPDATE, DELETE, SELECT）
     */
    String operationType() default "UPDATE";

    /**
     * 操作描述
     */
    String description();

    /**
     * 实体类型（User, StudentScore等）
     */
    String entityType() default "";

    /**
     * 是否记录旧值
     */
    boolean recordOldValue() default true;

    /**
     * 是否记录新值
     */
    boolean recordNewValue() default true;

    /**
     * 是否异步保存
     */
    boolean async() default true;
}
