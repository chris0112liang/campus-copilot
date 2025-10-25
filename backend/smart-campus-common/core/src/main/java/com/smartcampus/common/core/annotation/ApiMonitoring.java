package com.smartcampus.common.core.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 接口性能监控注解
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 标注在Controller方法上，自动记录API性能数据
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ApiMonitoring {

    /**
     * API描述
     */
    String value() default "";

    /**
     * 是否记录请求参数
     */
    boolean recordRequest() default true;

    /**
     * 是否记录响应数据
     */
    boolean recordResponse() default false;

    /**
     * 是否异步保存
     */
    boolean async() default true;
}
