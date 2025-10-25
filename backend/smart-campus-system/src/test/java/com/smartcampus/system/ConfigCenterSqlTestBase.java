package com.smartcampus.system;

/**
 * 配置中心相关测试的SQL脚本常量封装。
 *
 * <p>所有需要初始化配置中心数据表的集成测试，都应通过
 * {@link #CONFIG_CENTER_SCHEMA_SQL} 常量引用脚本路径，避免出现
 * 魔法字符串带来的路径误差。</p>
 *
 * @author BaSui
 * @date 2025-10-24
 */
public abstract class ConfigCenterSqlTestBase {

    /**
     * 配置中心Schema初始化脚本的类路径定位。
     */
    public static final String CONFIG_CENTER_SCHEMA_SQL = "classpath:sql/config-center-schema.sql";
}
