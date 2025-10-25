package com.smartcampus.common.cache;

import com.github.benmanes.caffeine.cache.stats.CacheStats;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 缓存监控服务
 * 
 * 定时输出缓存统计信息，监控缓存健康度
 * 
 * 监控指标：
 * - 请求次数
 * - 命中次数/未命中次数
 * - 命中率（目标>80%）
 * - 加载时间
 * - 驱逐次数
 * 
 * @author BaSui
 * @date 2025-10-25
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "cache.monitor.enabled", havingValue = "true", matchIfMissing = true)
public class CacheMonitorService {

    private final MultiLevelCacheManager cacheManager;

    /**
     * 命中率告警阈值（低于此值告警）
     */
    private static final double HIT_RATE_THRESHOLD = 0.8;

    /**
     * 定时输出缓存统计（每5分钟）
     */
    @Scheduled(fixedRate = 300000)  // 5分钟
    public void monitorCache() {
        try {
            CacheStats stats = cacheManager.getLocalCacheStats();

            // 计算命中率
            double hitRate = stats.hitRate();
            double missRate = stats.missRate();

            log.info("===========================================");
            log.info("缓存监控统计（本地缓存）");
            log.info("===========================================");
            log.info("请求次数: {}", stats.requestCount());
            log.info("命中次数: {}", stats.hitCount());
            log.info("未命中次数: {}", stats.missCount());
            log.info("命中率: {}%", formatPercent(hitRate));
            log.info("未命中率: {}%", formatPercent(missRate));
            log.info("加载成功: {}", stats.loadSuccessCount());
            log.info("加载失败: {}", stats.loadFailureCount());
            log.info("平均加载时间: {}ms", formatDecimal(stats.averageLoadPenalty() / 1_000_000.0));
            log.info("驱逐次数: {}", stats.evictionCount());
            log.info("===========================================");

            // 命中率告警
            if (hitRate < HIT_RATE_THRESHOLD && stats.requestCount() > 100) {
                log.warn("⚠️ 缓存命中率过低: {}% (阈值: {}%)", 
                        formatPercent(hitRate), formatPercent(HIT_RATE_THRESHOLD));
                log.warn("建议检查缓存策略或增加缓存容量");
            }

        } catch (Exception e) {
            log.error("缓存监控失败", e);
        }
    }

    /**
     * 手动触发监控（可用于接口调用）
     */
    public void triggerMonitor() {
        cacheManager.printCacheStats();
    }


    /**
     * 百分比格式化，两位小数
     */
    private String formatPercent(double ratio) {
        return String.format("%.2f", ratio * 100);
    }

    /**
     * 数值格式化，两位小数
     */
    private String formatDecimal(double value) {
        return String.format("%.2f", value);
    }

}
