package com.smartcampus.common.cache;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * 缓存治理配置
 */
@Data
@ConfigurationProperties(prefix = "cache.governance")
public class CacheGovernanceProperties {

    /**
     * Redis前缀
     */
    private String prefix = "smart-campus:cache:";

    /**
     * 提前刷新阈值
     */
    private Duration refreshAhead = Duration.ofSeconds(60);

    /**
     * 热点key统计窗口
     */
    private Duration hotKeyWindow = Duration.ofSeconds(60);

    /**
     * 热点阈值
     */
    private int hotKeyThreshold = 200;

    /**
     * 刷新线程最大并发
     */
    private int refreshConcurrency = 4;

    /**
     * 是否缓存空值
     */
    private boolean cacheNullValue = true;

    /**
     * 空值缓存过期时间
     */
    private Duration nullValueTtl = Duration.ofSeconds(30);

    /**
     * Redis连接失败熔断阈值
     */
    private int circuitFailureThreshold = 5;

    /**
     * 熔断恢复时间
     */
    private Duration circuitOpenDuration = Duration.ofSeconds(30);

    /**
     * 每批次刷新数量
     */
    private int refreshBatchSize = 50;

    /**
     * 缓存操作最大重试次数
     */
    private int maxRetry = 3;

    /**
     * 重试等待时间
     */
    private Duration retryBackoff = Duration.ofMillis(150);
}
