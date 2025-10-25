package com.smartcampus.system.config;

import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.stereotype.Service;

/**
 * WebMvcTest 专用测试配置
 * 
 * @WebMvcTest 只加载 Web 层组件，不需要完整的组件扫描
 * 这个配置类避免了 TestConfig 中的 @ComponentScan 导致的问题
 * 
 * 艹，@WebMvcTest需要一个独立的@SpringBootConfiguration
 * 只扫描Controller，排除Service和Mapper，避免加载数据库层
 * 这样@WebMvcTest就不会尝试加载需要数据库的Bean
 * 
 * @author BaSui
 * @date 2025-10-19
 */
@SpringBootConfiguration
@EnableAutoConfiguration
@ComponentScan(
    basePackages = "com.smartcampus.system.controller",
    excludeFilters = @ComponentScan.Filter(
        type = FilterType.ANNOTATION,
        classes = {Service.class}
    )
)
public class WebMvcTestConfig {
    
    /**
     * 配置测试环境的 Security Filter Chain
     * 禁用 CSRF 并允许所有请求（测试环境）
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
        return http.build();
    }
}
