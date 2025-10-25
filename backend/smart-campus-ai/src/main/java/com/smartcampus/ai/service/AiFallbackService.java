package com.smartcampus.ai.service;

import com.smartcampus.ai.entity.AiModel;

import java.util.List;
import java.util.Map;
import lombok.Data;

/**
 * AI智能降级服务接口
 *
 * @author BaSui 
 * @date 2025-10-10
 */
public interface AiFallbackService {

    /**
     * 智能模型选择
     * 根据请求类型、用户偏好、服务商状态等选择最优模型
     * @param requestType 请求类型
     * @param preferredModel 首选模型
     * @param userId 用户ID
     * @return 选中的模型
     */
    AiModel selectOptimalModel(String requestType, String preferredModel, Long userId);

    /**
     * 执行智能降级策略
     * 当主模型失败时，自动选择备用模型
     * @param preferredModel 首选模型
     * @param messages 对话消息
     * @param request 请求对象
     * @return 降级后的响应
     */
    String executeFallbackStrategy(String preferredModel, List<ChatMessage> messages, Object request);

    /**
     * 获取降级路径
     * @param startModel 起始模型
     * @param requestType 请求类型
     * @return 降级路径
     */
    List<String> getFallbackPath(String startModel, String requestType);

    /**
     * 检查模型可用性
     * @param modelId 模型ID
     * @return 可用性信息
     */
    ModelAvailability checkModelAvailability(String modelId);

    /**
     * 获取服务商健康状态
     * @param providerId 服务商ID
     * @return 健康状态
     */
    ProviderHealthStatus getProviderHealthStatus(Long providerId);

    /**
     * 更新模型使用统计
     * @param modelId 模型ID
     * @param success 是否成功
     * @param responseTime 响应时间
     * @param errorType 错误类型
     */
    void updateModelStatistics(String modelId, boolean success, Long responseTime, String errorType);

    /**
     * 获取模型性能统计
     * @param modelId 模型ID
     * @return 性能统计
     */
    ModelPerformanceStats getModelPerformanceStats(String modelId);

    /**
     * 预测模型成功率
     * @param modelId 模型ID
     * @param requestType 请求类型
     * @return 成功率预测
     */
    Double predictModelSuccessRate(String modelId, String requestType);

    /**
     * 动态调整降级优先级
     * 根据实时性能数据调整模型降级优先级
     */
    void adjustFallbackPriorities();

    /**
     * 获取推荐的降级配置
     * @param requestType 请求类型
     * @return 推荐配置
     */
    FallbackConfiguration getRecommendedFallbackConfig(String requestType);

    /**
     * 设置降级配置
     * @param config 降级配置
     * @return 是否成功
     */
    boolean setFallbackConfiguration(FallbackConfiguration config);

    /**
     * 获取全局降级策略
     * @return 降级策略
     */
    GlobalFallbackStrategy getGlobalFallbackStrategy();

    /**
     * 重置模型统计信息
     * @param modelId 模型ID
     */
    void resetModelStatistics(String modelId);

    /**
     * 获取降级历史记录
     * @param modelId 模型ID
     * @param limit 限制数量
     * @return 降级历史
     */
    List<FallbackEvent> getFallbackHistory(String modelId, Integer limit);

    /**
     * 模型可用性
     */
    @Data
    class ModelAvailability {
        private String modelId;
        private boolean available;
        private String reason;
        private Long lastChecked;
        private Integer consecutiveFailures;
        private Double successRate;
}

    /**
     * 服务商健康状态
     */
    @Data
    class ProviderHealthStatus {
        private Long providerId;
        private String providerCode;
        private boolean healthy;
        private String status;
        private Long lastCheck;
        private Double avgResponseTime;
        private Double successRate;
        private Integer activeConnections;
}

    /**
     * 模型性能统计
     */
    @Data
    class ModelPerformanceStats {
        private String modelId;
        private Long totalRequests;
        private Long successfulRequests;
        private Long failedRequests;
        private Double successRate;
        private Double avgResponseTime;
        private Double p95ResponseTime;
        private Double p99ResponseTime;
        private Long lastRequestTime;
        private Map<String, Integer> errorCounts;
}

    /**
     * 降级配置
     */
    @Data
    class FallbackConfiguration {
        private String requestType;
        private List<String> fallbackModels;
        private Map<String, Object> thresholds;
        private boolean enabled;
        private String strategy; // SEQUENTIAL, PARALLEL, WEIGHTED
}

    /**
     * 全局降级策略
     */
    @Data
    class GlobalFallbackStrategy {
        private boolean enabled;
        private Integer maxRetries;
        private Long timeoutMs;
        private String strategy;
        private Map<String, FallbackConfiguration> configurations;
        private Boolean enableHealthCheck;
        private Integer healthCheckInterval;
}

    /**
     * 降级事件
     */
    @Data
    class FallbackEvent {
        private String eventId;
        private String originalModel;
        private String fallbackModel;
        private String reason;
        private Long timestamp;
        private Long userId;
        private String requestType;
        private Integer attemptCount;
        private Boolean success;

        public boolean isSuccess() {
            return Boolean.TRUE.equals(success);
        }
}

    /**
     * 对话消息
     */
    @Data
    class ChatMessage {
        private String role;
        private String content;
}
}