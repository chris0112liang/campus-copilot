package com.smartcampus.card.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Component;
import org.springframework.test.context.event.BeforeTestMethodEvent;
import org.springframework.lang.NonNull;

import javax.sql.DataSource;

/**
 * 测试数据库初始化器，确保每个测试用例前都重置内存数据库。
 *
 * <p>通过监听 {@link BeforeTestMethodEvent} 在每次测试方法执行前重新执行
 * {@code schema-h2.sql} 与 {@code data-h2.sql}，以消除数据残留导致的主键冲突。</p>
 *
 * @author BaSui
 * @date 2025-10-16
 */
@Slf4j
@Component
@RequiredArgsConstructor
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
        log.debug("测试数据库已重置，当前测试: {}", event.getTestContext().getTestMethod().getName());
    }
}
