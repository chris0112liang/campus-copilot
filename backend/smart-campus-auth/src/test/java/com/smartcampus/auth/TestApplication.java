package com.smartcampus.auth;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * 测试环境启动类
 *
 * @description 为测试提供完整的 Spring Boot 上下文
 */
@SpringBootApplication
@ComponentScan(basePackages = {
        "com.smartcampus.auth",
        "com.smartcampus.common.core.exception",
        "com.smartcampus.common.core.config"
})
public class TestApplication {
    public static void main(String[] args) {
        // This is not intended to be run, but it's a good practice to have a main method.
    }
}