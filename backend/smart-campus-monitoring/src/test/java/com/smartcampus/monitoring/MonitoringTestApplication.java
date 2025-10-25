package com.smartcampus.monitoring;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;

/**
 * 监控模块测试启动类
 *
 * @author BaSui
 * @date 2025-10-18
 */
@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
public class MonitoringTestApplication {
    public static void main(String[] args) {
        SpringApplication.run(MonitoringTestApplication.class, args);
    }
}
