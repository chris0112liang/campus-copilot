package com.smartcampus.ai.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartcampus.ai.entity.AiFallbackEvent;
import com.smartcampus.ai.entity.AiModel;
import com.smartcampus.ai.entity.AiProvider;
import com.smartcampus.ai.mapper.AiFallbackEventMapper;
import com.smartcampus.ai.mapper.AiModelMapper;
import com.smartcampus.ai.mapper.AiProviderMapper;
import com.smartcampus.ai.service.AiConfigService;
import com.smartcampus.ai.service.AiFallbackService;
import com.smartcampus.ai.service.AiModelService;
import com.smartcampus.common.util.security.SecurityUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * AI智能降级服务实现类
 *
 * @author BaSui 
 * @date 2025-10-10
 */
@Service
@Slf4j
public class AiFallbackServiceImpl implements AiFallbackService {

    private final AiProviderMapper providerMapper;
    private final AiModelMapper modelMapper;
    private AiModelService modelService;
    private final AiConfigService configService;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;
    private final AiFallbackEventMapper fallbackEventMapper;

    public AiFallbackServiceImpl(AiProviderMapper providerMapper, AiModelMapper modelMapper, AiConfigService configService, RedisTemplate<String, Object> redisTemplate, ObjectMapper objectMapper, AiFallbackEventMapper fallbackEventMapper) {
        this.providerMapper = providerMapper;
        this.modelMapper = modelMapper;
        this.configService = configService;
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.fallbackEventMapper = fallbackEventMapper;
    }

    @Autowired
    public void setModelService(@Lazy AiModelService modelService) {
        this.modelService = modelService;
    }

    @Value("${ai.fallback.enabled:true}")
    private boolean fallbackEnabled;

    @Value("${ai.fallback.max-retries:3}")
    private int maxRetries;

    @Value("${ai.fallback.timeout:30000}")
    private long fallbackTimeoutMs;

    // 缓存键前缀
    private static final String CACHE_PREFIX = "ai:fallback:";
    private static final String MODEL_STATS_PREFIX = "ai:stats:model:";
    private static final String PROVIDER_HEALTH_PREFIX = "ai:health:provider:";

    // 内存缓存

    // 默认降级路径配置
    private static final Map<String, List<String>> DEFAULT_FALLBACK_PATHS = Map.of(
        "gpt-4", Arrays.asList("gpt-3.5-turbo", "deepseek-chat", "z-ai"),
        "gpt-3.5-turbo", Arrays.asList("deepseek-chat", "z-ai"),
        "deepseek-chat", Arrays.asList("z-ai"),
        "gemini-pro", Arrays.asList("gpt-3.5-turbo", "deepseek-chat", "z-ai"),
        "z-ai", Arrays.asList()
    );

    @Override
    public AiModel selectOptimalModel(String requestType, String preferredModel, Long userId) {
        if (!fallbackEnabled) {
            return getModelById(preferredModel);
        }

        try {
            // 1. 检查首选模型是否可用
            AiModel preferred = getModelById(preferredModel);
            if (preferred != null && isModelAvailable(preferred.getModelId())) {
                log.debug("使用首选模型: {}", preferredModel);
                return preferred;
            }

            // 2. 获取可用的降级路径
            List<String> fallbackPath = getFallbackPath(preferredModel, requestType);

            // 3. 遍历降级路径，找到第一个可用的模型
            for (String modelId : fallbackPath) {
                AiModel model = getModelById(modelId);
                if (model != null && isModelAvailable(modelId)) {
                    log.info("使用降级模型: original={}, fallback={}", preferredModel, modelId);
                    return model;
                }
            }

            // 4. 如果降级路径都不可用，尝试获取任何可用模型
            AiModel anyAvailable = getAnyAvailableModel(requestType);
            if (anyAvailable != null) {
                log.warn("使用随机可用模型: original={}, selected={}", preferredModel, anyAvailable.getModelId());
                return anyAvailable;
            }

            log.error("没有可用的AI模型");
            return null;

        } catch (Exception e) {
            log.error("选择最优模型失败: preferredModel={}", preferredModel, e);
            return null;
        }
    }

    @Override
    public String executeFallbackStrategy(String preferredModel, List<ChatMessage> messages, Object request) {
        if (!fallbackEnabled) {
            return null;
        }

        int attempt = 0;
        String lastError = null;
        List<String> attemptedModels = new ArrayList<>();

        try {
            // 尝试首选模型
            attemptedModels.add(preferredModel);
            String response = attemptModel(preferredModel, messages, request);
            if (response != null) {
                updateModelStatistics(preferredModel, true, System.currentTimeMillis(), null);
                return response;
            }

            // 尝试降级模型
            List<String> fallbackPath = getFallbackPath(preferredModel, "chat");
            for (String fallbackModel : fallbackPath) {
                if (attemptedModels.contains(fallbackModel)) {
                    continue;
                }

                attemptedModels.add(fallbackModel);
                attempt++;

                try {
                    response = attemptModel(fallbackModel, messages, request);
                    if (response != null) {
                        log.info("降级成功: original={}, fallback={}, attempts={}",
                                preferredModel, fallbackModel, attempt);

                        // 更新统计
                        updateModelStatistics(fallbackModel, true, System.currentTimeMillis(), null);

                        // 记录降级事件
                        recordFallbackEvent(preferredModel, fallbackModel, "主模型失败", attempt);

                        return response;
                    }
                } catch (Exception e) {
                    lastError = e.getMessage();
                    updateModelStatistics(fallbackModel, false, 0L, e.getClass().getSimpleName());
                }

                if (attempt >= maxRetries) {
                    break;
                }
            }

            log.error("所有降级模型都失败: original={}, attempted={}, lastError={}",
                    preferredModel, attemptedModels, lastError);
            return "AI服务暂时不可用，请稍后再试";

        } catch (Exception e) {
            log.error("执行降级策略失败: preferredModel={}", preferredModel, e);
            return "AI服务出现异常，请稍后再试";
        }
    }

    @Override
    public List<String> getFallbackPath(String startModel, String requestType) {
        // 获取配置的降级路径
        String configKey = "ai_fallback_path_" + requestType + "_" + startModel;
        String configPath = configService.getConfig(configKey);

        if (configPath != null && !configPath.trim().isEmpty()) {
            try {
                // 解析配置的路径
                return Arrays.asList(configPath.split(","));
            } catch (Exception e) {
                log.warn("解析降级路径配置失败: configKey={}, value={}", configKey, configPath);
            }
        }

        // 使用默认降级路径
        return DEFAULT_FALLBACK_PATHS.getOrDefault(startModel, Arrays.asList());
    }

    @Override
    public ModelAvailability checkModelAvailability(String modelId) {
        ModelAvailability availability = new ModelAvailability();
        availability.setModelId(modelId);
        availability.setLastChecked(System.currentTimeMillis());

        try {
            AiModel model = getModelById(modelId);
            if (model == null) {
                availability.setAvailable(false);
                availability.setReason("模型不存在");
                return availability;
            }

            // 检查模型状态
            if (!model.isAvailable()) {
                availability.setAvailable(false);
                availability.setReason("模型已禁用");
                return availability;
            }

            // 检查服务商状态
            AiProvider provider = providerMapper.selectById(model.getProviderId());
            if (provider == null || !provider.isAvailable()) {
                availability.setAvailable(false);
                availability.setReason("服务商不可用");
                return availability;
            }

            // 检查API密钥
            String apiKey = configService.getConfig(provider.getProviderCode() + "_api_key");
            if (apiKey == null || apiKey.trim().isEmpty()) {
                availability.setAvailable(false);
                availability.setReason("API密钥未配置");
                return availability;
            }

            // 获取统计信息
            ModelPerformanceStats stats = getModelPerformanceStats(modelId);
            availability.setSuccessRate(stats.getSuccessRate());
            availability.setConsecutiveFailures(getConsecutiveFailures(modelId));

            // 判断是否可用
            if (stats.getSuccessRate() != null && stats.getSuccessRate() < 0.5) {
                availability.setAvailable(false);
                availability.setReason("成功率过低: " + String.format("%.1f%%", stats.getSuccessRate() * 100));
            } else if (getConsecutiveFailures(modelId) > 3) {
                availability.setAvailable(false);
                availability.setReason("连续失败次数过多");
            } else {
                availability.setAvailable(true);
                availability.setReason("可用");
            }

        } catch (Exception e) {
            log.error("检查模型可用性失败: modelId={}", modelId, e);
            availability.setAvailable(false);
            availability.setReason("检查失败: " + e.getMessage());
        }

        return availability;
    }

    @Override
    public ProviderHealthStatus getProviderHealthStatus(Long providerId) {
        String cacheKey = PROVIDER_HEALTH_PREFIX + providerId;
        ProviderHealthStatus cached = (ProviderHealthStatus) redisTemplate.opsForValue().get(cacheKey);

        if (cached != null && (System.currentTimeMillis() - cached.getLastCheck()) < 60000) {
            return cached;
        }

        ProviderHealthStatus status = new ProviderHealthStatus();
        status.setProviderId(providerId);
        status.setLastCheck(System.currentTimeMillis());

        try {
            AiProvider provider = providerMapper.selectById(providerId);
            if (provider == null) {
                status.setHealthy(false);
                status.setStatus("服务商不存在");
                return status;
            }

            status.setProviderCode(provider.getProviderCode());

            // 检查API密钥
            String apiKey = configService.getConfig(provider.getProviderCode() + "_api_key");
            if (apiKey == null || apiKey.trim().isEmpty()) {
                status.setHealthy(false);
                status.setStatus("API密钥未配置");
                return status;
            }

            // 获取该服务商下所有模型的统计信息
            List<AiModel> models = modelMapper.selectByProviderId(providerId);
            if (models.isEmpty()) {
                status.setHealthy(false);
                status.setStatus("没有可用模型");
                return status;
            }

            // 计算平均统计信息
            long totalRequests = 0;
            long successfulRequests = 0;
            long totalResponseTime = 0;
            int activeConnections = 0;

            for (AiModel model : models) {
                ModelPerformanceStats stats = getModelPerformanceStats(model.getModelId());
                totalRequests += stats.getTotalRequests();
                successfulRequests += stats.getSuccessfulRequests();
                totalResponseTime += stats.getAvgResponseTime() != null ?
                    stats.getAvgResponseTime().longValue() : 0;

                if (isModelAvailable(model.getModelId())) {
                    activeConnections++;
                }
            }

            status.setAvgResponseTime(totalRequests > 0 ? (double) totalResponseTime / totalRequests : 0.0);
            status.setSuccessRate(totalRequests > 0 ? (double) successfulRequests / totalRequests : 0.0);
            status.setActiveConnections(activeConnections);

            // 判断健康状态
            if (status.getSuccessRate() >= 0.8 && activeConnections > 0) {
                status.setHealthy(true);
                status.setStatus("健康");
            } else if (status.getSuccessRate() >= 0.5) {
                status.setHealthy(false);
                status.setStatus("警告");
            } else {
                status.setHealthy(false);
                status.setStatus("不健康");
            }

            // 缓存结果
            redisTemplate.opsForValue().set(cacheKey, status, 1, TimeUnit.MINUTES);

        } catch (Exception e) {
            log.error("获取服务商健康状态失败: providerId={}", providerId, e);
            status.setHealthy(false);
            status.setStatus("检查失败");
        }

        return status;
    }

    @Override
    public void updateModelStatistics(String modelId, boolean success, Long responseTime, String errorType) {
        try {
            String cacheKey = MODEL_STATS_PREFIX + modelId;
            ModelPerformanceStats stats = (ModelPerformanceStats) redisTemplate.opsForValue().get(cacheKey);

            if (stats == null) {
                stats = new ModelPerformanceStats();
                stats.setModelId(modelId);
                stats.setTotalRequests(0L);
                stats.setSuccessfulRequests(0L);
                stats.setFailedRequests(0L);
                stats.setErrorCounts(new HashMap<>());
            }

            stats.setTotalRequests(stats.getTotalRequests() + 1);
            if (success) {
                stats.setSuccessfulRequests(stats.getSuccessfulRequests() + 1);

                // 更新响应时间统计
                if (responseTime != null && responseTime > 0) {
                    long currentAvg = stats.getAvgResponseTime() != null ?
                        stats.getAvgResponseTime().longValue() : 0;
                    long newAvg = (currentAvg * (stats.getTotalRequests() - 1) + responseTime) / stats.getTotalRequests();
                    stats.setAvgResponseTime((double) newAvg);
                }
            } else {
                stats.setFailedRequests(stats.getFailedRequests() + 1);

                // 更新错误统计
                if (errorType != null) {
                    Map<String, Integer> errorCounts = stats.getErrorCounts();
                    errorCounts.merge(errorType, 1, Integer::sum);
                    stats.setErrorCounts(errorCounts);
                }
            }

            // 计算成功率
            stats.setSuccessRate(stats.getTotalRequests() > 0 ?
                (double) stats.getSuccessfulRequests() / stats.getTotalRequests() : 0.0);

            stats.setLastRequestTime(System.currentTimeMillis());

            // 缓存统计信息
            redisTemplate.opsForValue().set(cacheKey, stats, 30, TimeUnit.MINUTES);

        } catch (Exception e) {
            log.error("更新模型统计失败: modelId={}", modelId, e);
        }
    }

    @Override
    public ModelPerformanceStats getModelPerformanceStats(String modelId) {
        String cacheKey = MODEL_STATS_PREFIX + modelId;
        ModelPerformanceStats cached = (ModelPerformanceStats) redisTemplate.opsForValue().get(cacheKey);

        if (cached != null) {
            return cached;
        }

        ModelPerformanceStats stats = new ModelPerformanceStats();
        stats.setModelId(modelId);
        stats.setTotalRequests(0L);
        stats.setSuccessfulRequests(0L);
        stats.setFailedRequests(0L);
        stats.setSuccessRate(0.0);
        stats.setAvgResponseTime(0.0);
        stats.setErrorCounts(new HashMap<>());

        return stats;
    }

    @Override
    public Double predictModelSuccessRate(String modelId, String requestType) {
        ModelPerformanceStats stats = getModelPerformanceStats(modelId);

        // 基础成功率
        Double baseSuccessRate = stats.getSuccessRate();
        if (baseSuccessRate == null || baseSuccessRate == 0.0) {
            return 0.5; // 默认50%
        }

        // 根据请求类型调整
        double adjustedRate = baseSuccessRate;

        // 考虑时间衰减
        long lastRequest = stats.getLastRequestTime();
        if (lastRequest > 0) {
            long timeSinceLastRequest = System.currentTimeMillis() - lastRequest;
            long oneHour = 60 * 60 * 1000;

            if (timeSinceLastRequest > oneHour) {
                adjustedRate *= 0.9; // 一小时没有请求，成功率降低10%
            }
        }

        return Math.max(0.1, Math.min(1.0, adjustedRate));
    }

    @Override
    public void adjustFallbackPriorities() {
        try {
            log.info("开始调整模型降级优先级");

            List<AiModel> allModels = modelMapper.selectAvailableModels();
            Map<String, Double> modelScores = new HashMap<>();

            // 计算每个模型的质量分数
            for (AiModel model : allModels) {
                double score = calculateModelScore(model);
                modelScores.put(model.getModelId(), score);
            }

            // 按分数排序
            List<Map.Entry<String, Double>> sortedModels = modelScores.entrySet().stream()
                    .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                    .collect(Collectors.toList());

            // 更新降级优先级
            for (int i = 0; i < sortedModels.size(); i++) {
                String modelId = sortedModels.get(i).getKey();
                int priority = i + 1;

                AiModel model = getModelById(modelId);
                if (model != null && priority != model.getFallbackPriority()) {
                    model.setFallbackPriority(priority);
                    modelMapper.updateById(model);
                    log.debug("更新模型降级优先级: modelId={}, priority={}", modelId, priority);
                }
            }

            log.info("模型降级优先级调整完成");

        } catch (Exception e) {
            log.error("调整降级优先级失败", e);
        }
    }

    @Override
    public FallbackConfiguration getRecommendedFallbackConfig(String requestType) {
        FallbackConfiguration config = new FallbackConfiguration();
        config.setRequestType(requestType);
        config.setEnabled(true);
        config.setStrategy("WEIGHTED");

        List<String> availableModels = getAvailableModelsByType(requestType);
        config.setFallbackModels(availableModels);

        Map<String, Object> thresholds = new HashMap<>();
        thresholds.put("maxRetries", maxRetries);
        thresholds.put("timeoutMs", fallbackTimeoutMs);
        thresholds.put("minSuccessRate", 0.7);
        config.setThresholds(thresholds);

        return config;
    }

    @Override
    public boolean setFallbackConfiguration(FallbackConfiguration config) {
        try {
            String configKey = "ai_fallback_config_" + config.getRequestType();
            String configJson = objectMapper.writeValueAsString(config);

            return configService.setConfig(configKey, configJson, "json",
                    "降级配置: " + config.getRequestType());
        } catch (Exception e) {
            log.error("设置降级配置失败", e);
            return false;
        }
    }

    @Override
    public GlobalFallbackStrategy getGlobalFallbackStrategy() {
        GlobalFallbackStrategy strategy = new GlobalFallbackStrategy();
        strategy.setEnabled(fallbackEnabled);
        strategy.setMaxRetries(maxRetries);
        strategy.setTimeoutMs(fallbackTimeoutMs);
        strategy.setStrategy("WEIGHTED");
        strategy.setEnableHealthCheck(true);
        strategy.setHealthCheckInterval(60000);

        Map<String, FallbackConfiguration> configurations = new HashMap<>();
        configurations.put("chat", getRecommendedFallbackConfig("chat"));
        configurations.put("homework", getRecommendedFallbackConfig("homework"));
        strategy.setConfigurations(configurations);

        return strategy;
    }

    @Override
    public void resetModelStatistics(String modelId) {
        String cacheKey = MODEL_STATS_PREFIX + modelId;
        redisTemplate.delete(cacheKey);
        log.info("重置模型统计: modelId={}", modelId);
    }

    @Override
    public List<FallbackEvent> getFallbackHistory(String modelId, Integer limit) {
        try {
            int queryLimit = limit != null && limit > 0 ? limit : 50;
            List<AiFallbackEvent> events =
                    fallbackEventMapper.selectByModelId(modelId, queryLimit);

            return events.stream().map(event -> {
                FallbackEvent fe = new FallbackEvent();
                fe.setEventId(event.getEventId());
                fe.setOriginalModel(event.getOriginalModel());
                fe.setFallbackModel(event.getFallbackModel());
                fe.setReason(event.getReason());
                fe.setTimestamp(event.getTimestamp());
                fe.setUserId(event.getUserId());
                fe.setRequestType(event.getRequestType());
                fe.setAttemptCount(event.getAttemptCount());
                fe.setSuccess(event.isSuccess());
                return fe;
            }).toList();

        } catch (Exception e) {
            log.error("查询降级历史失败: modelId={}", modelId, e);
            return Collections.emptyList();
        }
    }

    // ==================== 私有方法 ====================

    private AiModel getModelById(String modelId) {
        return modelMapper.selectByModelId(modelId);
    }

    private boolean isModelAvailable(String modelId) {
        ModelAvailability availability = checkModelAvailability(modelId);
        return availability.isAvailable();
    }

    private AiModel getAnyAvailableModel(String requestType) {
        List<AiModel> availableModels = getAvailableModelsByType(requestType).stream()
                .map(this::getModelById)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        return availableModels.isEmpty() ? null : availableModels.get(0);
    }

    private List<String> getAvailableModelsByType(String requestType) {
        List<AiModel> allModels = modelMapper.selectAvailableModels();
        return allModels.stream()
                .filter(model -> isModelAvailable(model.getModelId()))
                .sorted(Comparator.comparing(AiModel::getFallbackPriority))
                .map(AiModel::getModelId)
                .collect(Collectors.toList());
    }

    private String attemptModel(String modelId, List<ChatMessage> messages, Object request) {
        try {
            // 这里应该调用实际的AI服务
            List<com.smartcampus.ai.dto.ChatMessage> chatMessages = messages.stream()
                    .map(m -> new com.smartcampus.ai.dto.ChatMessage(m.getRole(), m.getContent()))
                    .collect(Collectors.toList());
            return modelService.chat(chatMessages, modelId);
        } catch (Exception e) {
            log.warn("模型调用失败: modelId={}, error={}", modelId, e.getMessage());
            return null;
        }
    }

    private void recordFallbackEvent(String originalModel, String fallbackModel, String reason, int attemptCount) {
        try {
            String eventId = UUID.randomUUID().toString();
            AiFallbackEvent event = AiFallbackEvent.builder()
                    .eventId(eventId)
                    .originalModel(originalModel)
                    .fallbackModel(fallbackModel)
                    .reason(reason)
                    .errorType(determineErrorType(reason))
                    .requestType("chat")
                    .userId(SecurityUtils.getCurrentUserId())
                    .attemptCount(attemptCount)
                    .success((short) 1)
                    .timestamp(System.currentTimeMillis())
                    .build();

            // 保存到数据库
            fallbackEventMapper.insert(event);
            log.info("降级事件记录成功: originalModel={}, fallbackModel={}, eventId={}",
                    originalModel, fallbackModel, eventId);

        } catch (Exception e) {
            log.error("记录降级事件失败: originalModel={}, fallbackModel={}",
                    originalModel, fallbackModel, e);
        }
    }

    /**
     * 根据原因判断错误类型
     */
    private String determineErrorType(String reason) {
        if (reason == null) {
            return "UNKNOWN";
        }

        String lowerReason = reason.toLowerCase();
        // 艹，这里要同时检查 "timeout" 和 "timed out"，别tm只检查一个！
        if (lowerReason.contains("timeout") || lowerReason.contains("timed out")) {
            return "TIMEOUT";
        } else if (lowerReason.contains("rate") || lowerReason.contains("limit")) {
            return "RATE_LIMIT";
        } else if (lowerReason.contains("auth") || lowerReason.contains("unauthorized")) {
            return "AUTH_ERROR";
        } else if (lowerReason.contains("model")) {
            return "MODEL_ERROR";
        } else {
            return "UNKNOWN";
        }
    }

    private int getConsecutiveFailures(String modelId) {
        String cacheKey = CACHE_PREFIX + "consecutive_failures:" + modelId;
        Integer failures = (Integer) redisTemplate.opsForValue().get(cacheKey);
        return failures != null ? failures : 0;
    }

    private double calculateModelScore(AiModel model) {
        ModelPerformanceStats stats = getModelPerformanceStats(model.getModelId());

        double successRate = stats.getSuccessRate() != null ? stats.getSuccessRate() : 0.5;
        double avgResponseTime = stats.getAvgResponseTime() != null ? stats.getAvgResponseTime() : 1000.0;

        // 响应时间越低分数越高
        double responseTimeScore = Math.max(0, 1000 - avgResponseTime) / 1000;

        // 综合评分：成功率权重70%，响应时间权重30%
        return successRate * 0.7 + responseTimeScore * 0.3;
    }
}