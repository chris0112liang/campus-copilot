package com.smartcampus.card.sharding;

import lombok.extern.slf4j.Slf4j;
import org.apache.shardingsphere.sharding.api.sharding.standard.PreciseShardingValue;
import org.apache.shardingsphere.sharding.api.sharding.standard.RangeShardingValue;
import org.apache.shardingsphere.sharding.api.sharding.standard.StandardShardingAlgorithm;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.Properties;
import java.util.stream.Collectors;

/**
 * 按月分表算法 - C1任务
 *
 * @author BaSui
 * @date 2025-10-15
 * @description 根据transaction_time字段按月路由到不同分表
 */
@Slf4j
public class TransactionMonthShardingAlgorithm implements StandardShardingAlgorithm<LocalDateTime> {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyyMM");
    
    private Properties props;
    
    // 从配置读取的参数
    private boolean enableAutoCreate = false; // 是否自动创建分表
    private int maxMonths = 24; // 最多保留多少个月的分表

    @Override
    public void init(Properties props) {
        this.props = props;
        
        // 读取配置参数
        if (props != null) {
            this.enableAutoCreate = Boolean.parseBoolean(
                    props.getProperty("enable-auto-create", "false"));
            this.maxMonths = Integer.parseInt(
                    props.getProperty("max-months", "24"));
        }
        
        log.info("初始化按月分表算法，配置: {}, 自动创建: {}, 最大月数: {}", 
                props, enableAutoCreate, maxMonths);
    }

    /**
     * 精确分片（用于 = 和 IN 条件）
     */
    @Override
    public String doSharding(Collection<String> availableTargetNames, 
                            PreciseShardingValue<LocalDateTime> shardingValue) {
        LocalDateTime value = shardingValue.getValue();
        String suffix = value.format(FORMATTER);  // 格式化为yyyyMM，如202501
        String targetTable = "card_transaction_" + suffix;

        log.debug("精确分片：transaction_time={}, 路由到表: {}", value, targetTable);

        // 验证目标表是否存在
        if (!availableTargetNames.contains(targetTable)) {
            log.warn("目标分表不存在: {}, 可用分表: {}", targetTable, availableTargetNames);
            
            // 如果启用了自动创建，记录日志提示创建（实际创建需要在应用层处理）
            if (enableAutoCreate) {
                log.info("建议自动创建分表: {}", targetTable);
            }
            
            // 返回最近的一个分表（容错处理）
            return availableTargetNames.iterator().next();
        }

        return targetTable;
    }

    /**
     * 范围分片（用于 BETWEEN、>、< 等条件）
     */
    @Override
    public Collection<String> doSharding(Collection<String> availableTargetNames, 
                                        RangeShardingValue<LocalDateTime> shardingValue) {
        LocalDateTime lower = shardingValue.getValueRange().lowerEndpoint();
        LocalDateTime upper = shardingValue.getValueRange().upperEndpoint();

        log.debug("范围分片：时间范围 {} 至 {}", lower, upper);
        
        // 检查是否超过最大月数限制
        long monthsBetween = java.time.temporal.ChronoUnit.MONTHS.between(lower, upper);
        if (monthsBetween > maxMonths) {
            log.warn("查询跨度过大：{}个月，超过最大限制{}个月", monthsBetween, maxMonths);
        }

        // 计算范围内涉及的所有分表
        return availableTargetNames.stream()
                .filter(tableName -> {
                    // 提取表后缀（yyyyMM）
                    String suffix = tableName.replace("card_transaction_", "");
                    try {
                        int tableYearMonth = Integer.parseInt(suffix);
                        int lowerYearMonth = Integer.parseInt(lower.format(FORMATTER));
                        int upperYearMonth = Integer.parseInt(upper.format(FORMATTER));
                        
                        // 判断表是否在范围内
                        return tableYearMonth >= lowerYearMonth && tableYearMonth <= upperYearMonth;
                    } catch (Exception e) {
                        log.warn("解析分表后缀失败: {}", tableName, e);
                        return false;
                    }
                })
                .collect(Collectors.toList());
    }

    @Override
    public String getType() {
        return "TRANSACTION_MONTH";
    }
    
    /**
     * 获取配置属性（用于监控和调试）
     */
    public Properties getProps() {
        return props;
    }
    
    /**
     * 获取配置信息摘要
     */
    public String getConfigSummary() {
        if (props == null) {
            return "未配置";
        }
        return String.format("自动创建=%s, 最大月数=%d, 配置项数=%d", 
                enableAutoCreate, maxMonths, props.size());
    }
}
