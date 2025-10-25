package com.smartcampus.app.config;

import lombok.extern.slf4j.Slf4j;
import org.flywaydb.core.Flyway;
import org.springframework.boot.autoconfigure.flyway.FlywayMigrationStrategy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


/**
 * Flyway 手动配置
 * 修复 Spring Boot 自动配置无法识别迁移文件的问题
 *
 * @author BaSui
 * @date 2025-10-24
 */
@Slf4j
@Configuration
public class FlywayConfig {

    @Bean
    public FlywayMigrationStrategy flywayMigrationStrategy() {
        return flyway -> {
            log.info("========== 开始Flyway数据库迁移 ==========");
            log.info("Flyway原始locations数量: {}", flyway.getConfiguration().getLocations().length);
            
            // 手动指定locations
            Flyway customFlyway = Flyway.configure()
                    .dataSource(flyway.getConfiguration().getDataSource())
                    .locations("classpath:db/migration-postgresql")
                    .baselineOnMigrate(true)
                    .baselineVersion("0")
                    .table("flyway_schema_history")
                    .encoding("UTF-8")
                    .outOfOrder(true)
                    .placeholderReplacement(false)
                    .load();
            
            log.info("自定义Flyway locations数量: {}", customFlyway.getConfiguration().getLocations().length);
            log.info("开始执行迁移...");
            
            var result = customFlyway.migrate();
            
            log.info("========== Flyway数据库迁移完成 ==========");
            log.info("已应用 {} 个迁移脚本", result.migrationsExecuted);
        };
    }
}
