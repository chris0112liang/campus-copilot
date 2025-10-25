package com.smartcampus.edu.config;

import org.springframework.boot.test.context.TestConfiguration;

/**
 * WebMvcTest 配置类
 * 
 * @author BaSui
 * @date 2025-10-20
 * @description 解决 @WebMvcTest 加载时的 MyBatis 配置问题
 * 
 * 问题说明：
 * - @WebMvcTest 会自动扫描所有 Controller
 * - Controller 依赖 Service，Service 依赖 Mapper
 * - 但 @WebMvcTest 不会自动配置 MyBatis 的 SqlSessionFactory
 * - 导致报错：Property 'sqlSessionFactory' or 'sqlSessionTemplate' are required
 * 
 * 解决方案：
 * - Controller 测试使用 @MockBean 来 Mock Service
 * - 这样就不需要真实的 Mapper 和 SqlSessionFactory
 * - 本配置类仅作为占位符，确保测试环境正确
 */
@TestConfiguration
public class WebMvcTestConfig {
    
    // WebMvcTest 不需要真实的 MyBatis 配置
    // 所有依赖都通过 @MockBean 来 Mock
    // 这个类仅用于标记测试配置
}
