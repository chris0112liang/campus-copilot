package com.smartcampus.logistics;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Logistics测试应用启动类
 *
 * @author BaSui
 * @date 2025-10-19
 */
@SpringBootApplication
@MapperScan("com.smartcampus.logistics.mapper")
public class LogisticsTestApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(LogisticsTestApplication.class, args);
    }
}
