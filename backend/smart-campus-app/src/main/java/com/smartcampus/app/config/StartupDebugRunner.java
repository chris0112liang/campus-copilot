package com.smartcampus.app.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.core.annotation.Order;
import org.springframework.core.env.Environment;
import lombok.extern.slf4j.Slf4j;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;

@Slf4j
//@Configuration  // 暂时禁用调试
public class StartupDebugRunner {
    
    @Bean
    @Order(1)
    public CommandLineRunner debugRunner(Environment env, DataSource dataSource) {
        return args -> {
            try {
                log.error("========== STARTUP DEBUG INFO ==========");
                
                // 打印环境信息
                log.error("Active Profiles: {}", String.join(",", env.getActiveProfiles()));
                log.error("Flyway Enabled: {}", env.getProperty("spring.flyway.enabled"));
                log.error("Database URL: {}", env.getProperty("spring.datasource.url"));
                log.error("Database Driver: {}", env.getProperty("spring.datasource.driver-class-name"));
                
                // 测试数据源连接
                try (Connection conn = dataSource.getConnection()) {
                    DatabaseMetaData metaData = conn.getMetaData();
                    log.error("Database Connected Successfully!");
                    log.error("Database Product: {} {}", 
                        metaData.getDatabaseProductName(), 
                        metaData.getDatabaseProductVersion());
                    log.error("JDBC Driver: {} {}", 
                        metaData.getDriverName(), 
                        metaData.getDriverVersion());
                    log.error("Connection URL: {}", metaData.getURL());
                    log.error("Username: {}", metaData.getUserName());
                } catch (Exception dbEx) {
                    log.error("Database Connection Failed!", dbEx);
                    throw dbEx;
                }
                
                log.error("========== STARTUP DEBUG COMPLETE ==========");
                
            } catch (Exception e) {
                log.error("Critical startup error detected!", e);
                // 异常已通过log.error记录，无需printStackTrace
                throw new RuntimeException("Startup failed", e);
            }
        };
    }
}