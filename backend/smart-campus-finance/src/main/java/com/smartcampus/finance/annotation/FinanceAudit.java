package com.smartcampus.finance.annotation;

import com.smartcampus.finance.enums.AuditOperationType;

import java.lang.annotation.*;

/**
 * 财务审计注解
 * 用于标记需要记录审计日志的方法
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface FinanceAudit {

    /**
     * 操作类型
     */
    AuditOperationType operationType();

    /**
     * 操作的表名
     */
    String tableName();

    /**
     * 操作描述
     */
    String description();
}
