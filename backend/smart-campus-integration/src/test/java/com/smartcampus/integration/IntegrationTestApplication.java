package com.smartcampus.integration;

import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.ComponentScan;

/**
 * 集成模块测试配置
 *
 * @author BaSui
 * @date 2025-10-18
 */
@SpringBootConfiguration
@EnableAutoConfiguration
@ComponentScan(basePackages = "com.smartcampus.integration")
public class IntegrationTestApplication {
}
