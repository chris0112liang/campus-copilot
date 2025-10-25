package com.smartcampus.common;

import com.smartcampus.common.core.aspect.LogAspect;
import com.smartcampus.common.core.config.TestMockConfig;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.datasource.init.DataSourceInitializer;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

import javax.sql.DataSource;

/**
 * Common模块测试应用配置（作为@SpringBootConfiguration供@SpringBootTest加载）
 */
@SpringBootConfiguration
@EnableAutoConfiguration
@MapperScan({"com.smartcampus.common.persistence.mapper", "com.smartcampus.common.audit"})
@ComponentScan(basePackages = "com.smartcampus.common",
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = {LogAspect.class}
        ))
@Import(TestMockConfig.class)
public class CommonTestApplication {

    /** 初始化H2数据库表结构 */
    @Bean
    public DataSourceInitializer dataSourceInitializer(DataSource dataSource) {
        DataSourceInitializer initializer = new DataSourceInitializer();
        initializer.setDataSource(dataSource);

        ResourceDatabasePopulator populator = new ResourceDatabasePopulator();
        populator.addScript(new org.springframework.core.io.ClassPathResource("schema-h2.sql"));
        initializer.setDatabasePopulator(populator);
        return initializer;
    }

    /** 提供一个简单的CacheManager用于测试 */
    @Bean
    public org.springframework.cache.CacheManager cacheManager() {
        return new org.springframework.cache.support.NoOpCacheManager();
    }
}
