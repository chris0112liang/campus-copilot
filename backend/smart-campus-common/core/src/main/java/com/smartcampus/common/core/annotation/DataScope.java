package com.smartcampus.common.core.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 数据权限过滤注解
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 用于数据范围权限控制，支持部门数据权限过滤
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface DataScope {

    /**
     * 部门表别名（SQL中的表别名）
     * 示例: "d" 或 "dept"
     */
    String deptAlias() default "d";

    /**
     * 用户表别名（SQL中的表别名）
     * 示例: "u" 或 "user"
     */
    String userAlias() default "u";

    /**
     * 权限字段名（部门ID字段名）
     * 示例: "dept_id" 或 "department_id"
     */
    String deptField() default "dept_id";

    /**
     * 用户字段名（用户ID字段名）
     * 示例: "user_id" 或 "create_by"
     */
    String userField() default "user_id";

    /**
     * 数据权限类型
     */
    DataScopeType value() default DataScopeType.DEPT;

    /**
     * 数据权限类型枚举
     */
    enum DataScopeType {
        /**
         * 部门数据权限（只能查看本部门数据）
         */
        DEPT,

        /**
         * 部门及子部门数据权限（可以查看本部门及所有子部门数据）
         */
        DEPT_AND_CHILD,

        /**
         * 仅本人数据权限（只能查看自己创建的数据）
         */
        SELF,

        /**
         * 自定义数据权限（根据用户角色配置的部门范围）
         */
        CUSTOM
    }
}