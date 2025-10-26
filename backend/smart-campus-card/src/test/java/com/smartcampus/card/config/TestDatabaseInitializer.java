package com.smartcampus.card.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.event.EventListener;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Component;
import org.springframework.test.context.event.BeforeTestMethodEvent;
import org.springframework.lang.NonNull;

import javax.sql.DataSource;

/**
 * 测试数据库初始化器（性能优化：默认禁用）
 *
 * <p>❌ 原设计：每个测试方法前都重置数据库，导致测试慢（2分13秒）
 * <p>✅ 优化方案：默认禁用，依赖 @Transactional 自动回滚
 * <p>如需启用，请在测试类上添加：@TestPropertySource(properties = "test.db.reset.enabled=true")
 *
 * @author BaSui
 * @date 2025-10-25 (优化)
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "test.db.reset.enabled", havingValue = "true", matchIfMissing = false)
public class TestDatabaseInitializer {

    private final DataSource dataSource;

    @EventListener
    public void resetDatabase(@NonNull BeforeTestMethodEvent event) {
        ResourceDatabasePopulator populator = new ResourceDatabasePopulator(
                new ClassPathResource("schema-h2.sql"),
                new ClassPathResource("data-h2.sql")
        );
        populator.setContinueOnError(false);
        populator.execute(dataSource);
        try (var connection = dataSource.getConnection();
             var statement = connection.createStatement();
             var resultSet = statement.executeQuery("SELECT COUNT(*) FROM campus_card")) {
            int count = 0;
            if (resultSet.next()) {
                count = resultSet.getInt(1);
            }
            log.debug("测试数据库已重置，当前测试: {}, campus_card 总数: {}",
                    event.getTestContext().getTestMethod().getName(), count);
        } catch (Exception e) {
            log.error("统计测试数据失败", e);
        }
    }
}
