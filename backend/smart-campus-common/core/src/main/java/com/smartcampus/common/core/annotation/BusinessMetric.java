package com.smartcampus.common.core.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 业务指标注解
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 标注在方法上，自动记录业务指标
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface BusinessMetric {

    /**
     * 指标名称
     */
    String name();

    /**
     * 指标描述
     */
    String description() default "";

    /**
     * 指标类型（COUNTER, GAUGE, TIMER, SUMMARY）
     */
    MetricType type() default MetricType.COUNTER;

    /**
     * 标签
     */
    String[] tags() default {};

    /**
     * 指标类型枚举
     */
    enum MetricType {
        COUNTER,   // 计数器（只增不减）
        GAUGE,     // 仪表（可增可减）
        TIMER,     // 计时器
        SUMMARY    // 摘要
    }
}
