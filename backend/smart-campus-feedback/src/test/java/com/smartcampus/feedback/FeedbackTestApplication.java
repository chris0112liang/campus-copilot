package com.smartcampus.feedback;

import com.smartcampus.feedback.config.FeedbackTestConfig;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

/**
 * Feedback模块测试启动类
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 扫描feedback包 + 导入测试配置
 */
@SpringBootApplication(scanBasePackages = "com.smartcampus.feedback")
@MapperScan("com.smartcampus.feedback.mapper")
@Import(FeedbackTestConfig.class)
public class FeedbackTestApplication {
    public static void main(String[] args) {
        SpringApplication.run(FeedbackTestApplication.class, args);
    }
}
