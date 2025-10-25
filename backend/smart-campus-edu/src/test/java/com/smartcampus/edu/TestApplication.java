package com.smartcampus.edu;

import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.ComponentScan;

/**
 * 测试配置类
 * <p>
 * 艹！为测试提供SpringBoot配置
 * 解决 "Unable to find a @SpringBootConfiguration" 问题
 *
 * 注意：
 * 1. 排除Redis自动配置（测试环境没有Redis）
 * 2. 排除Redisson自动配置（测试环境不需要分布式锁）
 * 3. @ComponentScan 扫描 edu 模块的所有组件
 * 4. TestConfig 提供 MyBatis 和跨模块依赖的 Mock
 *
 * @author BaSui
 * @date 2025-10-11
 */
@SpringBootConfiguration
@EnableAutoConfiguration(exclude = {
    org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration.class,
    org.springframework.boot.autoconfigure.data.redis.RedisRepositoriesAutoConfiguration.class,
    org.redisson.spring.starter.RedissonAutoConfigurationV2.class
})
@ComponentScan(basePackages = "com.smartcampus.edu")
public class TestApplication {
    // 这个类专门为测试准备，不需要main方法
    // 实际测试配置在 TestConfig.java 中
}
