package com.smartcampus.card.config;

import lombok.extern.slf4j.Slf4j;
import org.apache.shardingsphere.driver.api.ShardingSphereDataSourceFactory;
import org.apache.shardingsphere.infra.config.algorithm.AlgorithmConfiguration;
import org.apache.shardingsphere.sharding.api.config.ShardingRuleConfiguration;
import org.apache.shardingsphere.sharding.api.config.rule.ShardingTableRuleConfiguration;
import org.apache.shardingsphere.sharding.api.config.strategy.sharding.StandardShardingStrategyConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * ShardingSphere分表配置类 - C1任务
 *
 * @author BaSui
 * @date 2025-10-15
 * @description 配置ShardingSphere按月自动分表策略
 */
@Slf4j
@Configuration
@ConditionalOnProperty(name = "sharding.enabled", havingValue = "true", matchIfMissing = false)
public class ShardingSphereConfig {

    /**
     * 配置ShardingSphere数据源
     */
    @Bean
    @Primary
    @ConfigurationProperties(prefix = "spring.datasource")
    public DataSource shardingDataSource() throws SQLException {
        log.info("初始化ShardingSphere分表配置...");

        // 1. 配置真实数据源
        Map<String, DataSource> dataSourceMap = new HashMap<>();
        dataSourceMap.put("ds0", createDataSource());

        // 2. 配置分表规则
        ShardingRuleConfiguration shardingRuleConfig = new ShardingRuleConfiguration();

        // 2.1 配置card_transaction表的分表规则
        ShardingTableRuleConfiguration transactionTableRule = new ShardingTableRuleConfiguration(
                "card_transaction",  // 逻辑表名
                "ds0.card_transaction_$->{202501..202612,202601..202612}"  // 实际表节点
        );

        // 2.2 配置分表策略（按transaction_time字段）
        StandardShardingStrategyConfiguration shardingStrategy = new StandardShardingStrategyConfiguration(
                "transaction_time",  // 分片键
                "transactionMonthShardingAlgorithm"  // 分片算法名称
        );
        transactionTableRule.setTableShardingStrategy(shardingStrategy);

        shardingRuleConfig.getTables().add(transactionTableRule);

        // 3. 配置分片算法
        Map<String, AlgorithmConfiguration> shardingAlgorithms = new HashMap<>();
        
        // 按月分表算法
        Properties algorithmProps = new Properties();
        algorithmProps.setProperty("sharding-count", "24"); // 2年共24个月
        algorithmProps.setProperty("datetime-pattern", "yyyy-MM-dd HH:mm:ss");
        algorithmProps.setProperty("datetime-lower", "2025-01-01 00:00:00");
        algorithmProps.setProperty("datetime-upper", "2026-12-31 23:59:59");
        algorithmProps.setProperty("sharding-suffix-pattern", "yyyyMM");
        
        AlgorithmConfiguration monthAlgorithm = new AlgorithmConfiguration(
                "INTERVAL",  // 使用ShardingSphere内置的INTERVAL算法
                algorithmProps
        );
        shardingAlgorithms.put("transactionMonthShardingAlgorithm", monthAlgorithm);

        shardingRuleConfig.setShardingAlgorithms(shardingAlgorithms);

        // 4. 配置属性
        Properties props = new Properties();
        props.setProperty("sql-show", "true");  // 打印SQL（开发环境）
        props.setProperty("sql-simple", "true");  // 简化SQL日志

        // 5. 创建ShardingSphere数据源
        DataSource dataSource = ShardingSphereDataSourceFactory.createDataSource(
                dataSourceMap,
                Collections.singleton(shardingRuleConfig),
                props
        );

        log.info("ShardingSphere分表配置初始化完成");
        return dataSource;
    }

    /**
     * 创建真实数据源
     */
    private DataSource createDataSource() {
        return DataSourceBuilder.create()
                .driverClassName("org.postgresql.Driver")
                .url("jdbc:postgresql://localhost:5432/smart_campus")
                .username("postgres")
                .password("postgres")
                .build();
    }
}
