package com.smartcampus.ai;

import com.smartcampus.ai.config.TestConfig;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;

/**
 * Test Application for AI Module.
 * 只扫描核心包（adapter、service等），避免加载依赖其他模块的bean
 * 使用TestConfig提供Mock的依赖bean
 *
 * @author BaSui
 * @date 2025-10-16
 */
@SpringBootApplication
@ComponentScan(basePackages = {
    "com.smartcampus.ai.adapter",
    "com.smartcampus.ai.service",
    "com.smartcampus.ai.config",
    "com.smartcampus.common.core.config"
})
@MapperScan({
    "com.smartcampus.ai.mapper",
    "com.smartcampus.common.persistence.mapper"
})
@Import(TestConfig.class)
public class AiTestApplication {
    public static void main(String[] args) {
        // This is not meant to be run directly, but it's good practice to have a main method.
    }
}