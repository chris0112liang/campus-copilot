package com.smartcampus.ai.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartcampus.ai.entity.AiModel;
import com.smartcampus.ai.entity.AiProvider;
import com.smartcampus.ai.mapper.AiModelMapper;
import com.smartcampus.ai.service.AiModelSyncService;
import com.smartcampus.ai.service.AiProviderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

/**
 * AI模型同步服务实现类
 *
 * @author BaSui 
 * @date 2025-10-10
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class AiModelSyncServiceImpl implements AiModelSyncService {

    private final AiProviderService providerService;
    private final AiModelMapper modelMapper;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    // 模型能力映射规则
    private static final Map<String, List<String>> MODEL_CAPABITIES = new HashMap<>() {{
        put("gpt-4", Arrays.asList("text", "vision", "function_call", "streaming"));
        put("gpt-4-turbo", Arrays.asList("text", "vision", "function_call", "streaming"));
        put("gpt-4o", Arrays.asList("text", "vision", "function_call", "streaming"));
        put("gpt-4o-mini", Arrays.asList("text", "vision", "function_call", "streaming"));
        put("gpt-3.5-turbo", Arrays.asList("text", "function_call", "streaming"));
        put("deepseek-chat", Arrays.asList("text", "function_call", "streaming"));
        put("deepseek-coder", Arrays.asList("text", "function_call", "streaming"));
        put("gemini-pro", Arrays.asList("text", "vision", "function_call", "streaming"));
        put("gemini-pro-vision", Arrays.asList("text", "vision", "streaming"));
        put("z-ai", Arrays.asList("text", "streaming"));
        put("zai-model", Arrays.asList("text", "streaming"));
    }};

    // 模型默认定价信息（每1000 tokens，USD）
    private static final Map<String, Map<String, Map<String, BigDecimal>>> MODEL_PRICING = new HashMap<>() {{
        put("openai", new HashMap<>() {{
            put("gpt-4", Map.of("input", new BigDecimal("0.03"), "output", new BigDecimal("0.06")));
            put("gpt-4-turbo", Map.of("input", new BigDecimal("0.01"), "output", new BigDecimal("0.03")));
            put("gpt-4o", Map.of("input", new BigDecimal("0.005"), "output", new BigDecimal("0.015")));
            put("gpt-4o-mini", Map.of("input", new BigDecimal("0.00015"), "output", new BigDecimal("0.0006")));
            put("gpt-3.5-turbo", Map.of("input", new BigDecimal("0.0015"), "output", new BigDecimal("0.002")));
        }});
        put("deepseek", new HashMap<>() {{
            put("deepseek-chat", Map.of("input", new BigDecimal("0.001"), "output", new BigDecimal("0.002")));
            put("deepseek-coder", Map.of("input", new BigDecimal("0.002"), "output", new BigDecimal("0.002")));
        }});
        put("gemini", new HashMap<>() {{
            put("gemini-pro", Map.of("input", new BigDecimal("0.0005"), "output", new BigDecimal("0.0015")));
            put("gemini-pro-vision", Map.of("input", new BigDecimal("0.00025"), "output", new BigDecimal("0.0005")));
        }});
        put("zai", new HashMap<>() {{
            put("z-ai", Map.of("input", new BigDecimal("0.0008"), "output", new BigDecimal("0.0012")));
        }});
    }};

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> syncAllProviderModels() {
        log.info("开始同步所有服务商的模型列表");
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> providerResults = new ArrayList<>();

        int successCount = 0;
        int failedCount = 0;
        int totalSyncedModels = 0;

        List<AiProvider> providers = providerService.listAvailableProviders();

        for (AiProvider provider : providers) {
            try {
                Map<String, Object> providerResult = syncProviderModels(provider.getId());
                providerResults.add(providerResult);

                if ((Boolean) providerResult.get("success")) {
                    successCount++;
                    totalSyncedModels += (Integer) providerResult.getOrDefault("syncedCount", 0);
                } else {
                    failedCount++;
                }

            } catch (Exception e) {
                log.error("同步服务商模型失败: providerCode={}", provider.getProviderCode(), e);
                failedCount++;
                providerResults.add(Map.of(
                    "providerId", provider.getId(),
                    "providerCode", provider.getProviderCode(),
                    "success", false,
                    "error", e.getMessage()
                ));
            }
        }

        result.put("success", failedCount == 0);
        result.put("totalProviders", providers.size());
        result.put("successCount", successCount);
        result.put("failedCount", failedCount);
        result.put("totalSyncedModels", totalSyncedModels);
        result.put("providerResults", providerResults);
        result.put("syncTime", LocalDateTime.now());

        log.info("同步所有服务商模型完成: 成功={}, 失败={}, 总模型数={}",
                successCount, failedCount, totalSyncedModels);

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> syncProviderModels(Long providerId) {
        Map<String, Object> result = new HashMap<>();

        try {
            AiProvider provider = providerService.getProviderById(providerId);
            if (provider == null) {
                result.put("success", false);
                result.put("error", "服务商不存在");
                return result;
            }

            String apiKey = providerService.getProviderApiKey(provider.getProviderCode());
            if (!StringUtils.hasText(apiKey)) {
                result.put("success", false);
                result.put("error", "API密钥未配置");
                return result;
            }

            String modelsUrl = provider.getFullModelsUrl();
            if (!StringUtils.hasText(modelsUrl)) {
                result.put("success", false);
                result.put("error", "模型列表API端点未配置");
                return result;
            }

            log.info("开始同步服务商模型: providerCode={}, modelsUrl={}",
                    provider.getProviderCode(), modelsUrl);

            // 获取远程模型列表
            List<Map<String, Object>> remoteModels = fetchRemoteModels(
                    provider.getProviderCode(), apiKey, modelsUrl);

            if (remoteModels.isEmpty()) {
                result.put("success", false);
                result.put("error", "未获取到模型列表");
                return result;
            }

            // 同步到数据库
            Map<String, Integer> syncStats = syncModelsToDatabase(providerId, remoteModels);

            result.put("success", true);
            result.put("providerId", providerId);
            result.put("providerCode", provider.getProviderCode());
            result.put("totalModels", remoteModels.size());
            result.put("syncedCount", syncStats.get("synced"));
            result.put("updatedCount", syncStats.get("updated"));
            result.put("createdCount", syncStats.get("created"));
            result.put("syncTime", LocalDateTime.now());

            log.info("同步服务商模型成功: providerCode={}, 总模型={}, 新增={}, 更新={}",
                    provider.getProviderCode(), remoteModels.size(),
                    syncStats.get("created"), syncStats.get("updated"));

        } catch (Exception e) {
            log.error("同步服务商模型失败: providerId={}", providerId, e);
            result.put("success", false);
            result.put("error", e.getMessage());
        }

        return result;
    }

    @Override
    public List<Map<String, Object>> fetchRemoteModels(String providerCode, String apiKey, String modelsUrl) {
        try {
            // 构建请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // 根据服务商类型设置认证头
            switch (providerCode.toLowerCase()) {
                case "openai":
                case "deepseek":
                case "zai":
                    headers.setBearerAuth(apiKey);
                    break;
                case "gemini":
                    // Gemini使用查询参数传递API密钥
                    modelsUrl = modelsUrl + "?key=" + apiKey;
                    break;
                default:
                    headers.setBearerAuth(apiKey);
            }

            HttpEntity<String> entity = new HttpEntity<>(headers);

            log.info("请求模型列表: providerCode={}, url={}", providerCode, modelsUrl);

            ResponseEntity<String> response = restTemplate.exchange(
                    modelsUrl, HttpMethod.GET, entity, String.class);

            if (response.getStatusCode() == HttpStatus.OK) {
                String responseBody = response.getBody();
                log.info("获取模型列表响应成功: providerCode={}, responseLength={}",
                        providerCode, responseBody != null ? responseBody.length() : 0);

                // 根据服务商类型解析响应
                return switch (providerCode.toLowerCase()) {
                    case "openai" -> parseOpenAIModels(responseBody);
                    case "deepseek" -> parseDeepSeekModels(responseBody);
                    case "gemini" -> parseGeminiModels(responseBody);
                    case "zai" -> parseZAIModels(responseBody);
                    default -> List.of();
                };
            } else {
                log.error("获取模型列表失败: providerCode={}, status={}",
                        providerCode, response.getStatusCode());
                return List.of();
            }

        } catch (Exception e) {
            log.error("获取远程模型列表失败: providerCode={}", providerCode, e);
            return List.of();
        }
    }

    @Override
    public List<Map<String, Object>> parseOpenAIModels(String responseBody) {
        try {
            List<Map<String, Object>> models = new ArrayList<>();
            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode dataNode = root.get("data");

            if (dataNode != null && dataNode.isArray()) {
                for (JsonNode modelNode : dataNode) {
                    String modelId = modelNode.get("id").asText();

                    // 艹！BaSui修复bug：过滤逻辑太严格，改为排除非聊天模型
                    if (!modelId.contains("embedding") && !modelId.contains("tts") &&
                        !modelId.contains("whisper") && !modelId.contains("dall-e") &&
                        (modelId.contains("gpt") || modelId.contains("turbo") ||
                         modelId.contains("chat") || modelId.contains("instruct"))) {

                        Map<String, Object> model = new HashMap<>();
                        model.put("id", modelId);
                        model.put("object", modelNode.get("object").asText());
                        model.put("created", modelNode.get("created").asLong());
                        model.put("owned_by", modelNode.get("owned_by").asText());

                        models.add(model);
                    }
                }
            }

            log.info("解析OpenAI模型列表成功: 模型数量={}", models.size());
            return models;

        } catch (Exception e) {
            log.error("解析OpenAI模型列表失败", e);
            return List.of();
        }
    }

    @Override
    public List<Map<String, Object>> parseDeepSeekModels(String responseBody) {
        try {
            // DeepSeek API格式与OpenAI兼容
            return parseOpenAIModels(responseBody);
        } catch (Exception e) {
            log.error("解析DeepSeek模型列表失败", e);
            return List.of();
        }
    }

    @Override
    public List<Map<String, Object>> parseGeminiModels(String responseBody) {
        try {
            List<Map<String, Object>> models = new ArrayList<>();
            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode modelsNode = root.get("models");

            if (modelsNode != null && modelsNode.isArray()) {
                for (JsonNode modelNode : modelsNode) {
                    String modelId = modelNode.get("name").asText();

                    Map<String, Object> model = new HashMap<>();
                    model.put("id", modelId);
                    model.put("displayName", modelNode.get("displayName").asText());
                    model.put("description", modelNode.get("description").asText());
                    model.put("inputTokenLimit", modelNode.get("inputTokenLimit").asInt());
                    model.put("outputTokenLimit", modelNode.get("outputTokenLimit").asInt());
                    model.put("supportedGenerationMethods",
                            objectMapper.convertValue(modelNode.get("supportedGenerationMethods"), List.class));

                    models.add(model);
                }
            }

            log.info("解析Gemini模型列表成功: 模型数量={}", models.size());
            return models;

        } catch (Exception e) {
            log.error("解析Gemini模型列表失败", e);
            return List.of();
        }
    }

    @Override
    public List<Map<String, Object>> parseZAIModels(String responseBody) {
        try {
            // z.ai API格式与OpenAI兼容
            return parseOpenAIModels(responseBody);
        } catch (Exception e) {
            log.error("解析z.ai模型列表失败", e);
            return List.of();
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Integer> syncModelsToDatabase(Long providerId, List<Map<String, Object>> remoteModels) {
        Map<String, Integer> stats = new HashMap<>();
        int createdCount = 0;
        int updatedCount = 0;
        int syncedCount = 0;

        // 获取服务商信息
        AiProvider provider = providerService.getProviderById(providerId);
        if (provider == null) {
            return stats;
        }

        // 获取现有模型列表
        List<AiModel> existingModels = modelMapper.selectByProviderId(providerId);
        Map<String, AiModel> existingModelMap = new HashMap<>();
        for (AiModel model : existingModels) {
            existingModelMap.put(model.getModelId(), model);
        }

        // 同步远程模型
        for (Map<String, Object> remoteModel : remoteModels) {
            String modelId = (String) remoteModel.get("id");

            try {
                AiModel existingModel = existingModelMap.get(modelId);

                if (existingModel == null) {
                    // 创建新模型
                    AiModel newModel = createModelFromRemoteData(provider, remoteModel);
                    modelMapper.insert(newModel);
                    createdCount++;
                    log.debug("创建新模型: {}", modelId);

                } else if (needsModelUpdate(existingModel, remoteModel)) {
                    // 更新现有模型
                    updateModelFromRemoteData(existingModel, remoteModel);
                    modelMapper.updateById(existingModel);
                    updatedCount++;
                    log.debug("更新模型: {}", modelId);
                }

                syncedCount++;

            } catch (Exception e) {
                log.error("同步模型失败: modelId={}", modelId, e);
            }
        }

        stats.put("synced", syncedCount);
        stats.put("created", createdCount);
        stats.put("updated", updatedCount);

        log.info("模型同步完成: provider={}, 总数={}, 新增={}, 更新={}",
                provider.getProviderCode(), syncedCount, createdCount, updatedCount);

        return stats;
    }

    @Override
    public List<String> detectModelCapabilities(String modelName) {
        // 根据模型名称检测能力
        for (Map.Entry<String, List<String>> entry : MODEL_CAPABITIES.entrySet()) {
            if (modelName.toLowerCase().contains(entry.getKey())) {
                return entry.getValue();
            }
        }

        // 默认能力
        return Arrays.asList("text");
    }

    @Override
    public Map<String, Object> getModelDefaultPricing(String modelName, String providerCode) {
        // 根据服务商和模型名称获取默认定价
        Map<String, Map<String, BigDecimal>> providerPricing = MODEL_PRICING.get(providerCode);
        if (providerPricing != null) {
            for (Map.Entry<String, Map<String, BigDecimal>> entry : providerPricing.entrySet()) {
                if (modelName.toLowerCase().contains(entry.getKey())) {
                    Map<String, Object> pricing = new HashMap<>();
                    pricing.put("inputPrice", entry.getValue().get("input"));
                    pricing.put("outputPrice", entry.getValue().get("output"));
                    return pricing;
                }
            }
        }

        // 默认定价
        Map<String, Object> defaultPricing = new HashMap<>();
        defaultPricing.put("inputPrice", new BigDecimal("0.001"));
        defaultPricing.put("outputPrice", new BigDecimal("0.002"));
        return defaultPricing;
    }

    @Override
    public String generateModelDescription(String modelName, String providerCode) {
        // 根据模型名称生成描述
        if (modelName.contains("gpt-4")) {
            return "OpenAI GPT-4系列模型，强大的多模态AI模型";
        } else if (modelName.contains("gpt-3.5")) {
            return "OpenAI GPT-3.5 Turbo，快速高效的对话模型";
        } else if (modelName.contains("deepseek")) {
            return "DeepSeek AI模型，专注于对话和编程能力";
        } else if (modelName.contains("gemini")) {
            return "Google Gemini Pro模型，多模态AI能力";
        } else if (modelName.contains("z-ai")) {
            return "z.ai模型，通用对话能力";
        } else {
            return "AI模型";
        }
    }

    @Override
    public boolean needsModelUpdate(AiModel existingModel, Map<String, Object> remoteModelData) {
        // 检查是否需要更新模型信息
        if (existingModel == null || remoteModelData == null) {
            return false;
        }
        
        // 1. 比较上下文长度限制
        Object remoteContextLimitObj = remoteModelData.get("context_limit");
        if (remoteContextLimitObj != null) {
            Integer remoteContextLimit = remoteContextLimitObj instanceof Integer ? 
                    (Integer) remoteContextLimitObj : 
                    Integer.parseInt(remoteContextLimitObj.toString());
            if (!remoteContextLimit.equals(existingModel.getContextLimit())) {
                log.info("模型上下文长度变化，需要更新：{} -> {}", existingModel.getContextLimit(), remoteContextLimit);
                return true;
            }
        }
        
        // 2. 比较最大Token数
        Object remoteMaxTokensObj = remoteModelData.get("max_tokens");
        if (remoteMaxTokensObj != null) {
            Integer remoteMaxTokens = remoteMaxTokensObj instanceof Integer ? 
                    (Integer) remoteMaxTokensObj : 
                    Integer.parseInt(remoteMaxTokensObj.toString());
            if (!remoteMaxTokens.equals(existingModel.getMaxTokens())) {
                log.info("模型最大Token数变化，需要更新：{} -> {}", existingModel.getMaxTokens(), remoteMaxTokens);
                return true;
            }
        }
        
        // 3. 比较价格信息（如果远程提供了价格）
        Object remoteInputPriceObj = remoteModelData.get("input_price");
        if (remoteInputPriceObj != null) {
            java.math.BigDecimal remoteInputPrice = new java.math.BigDecimal(remoteInputPriceObj.toString());
            if (existingModel.getInputPrice() != null && 
                    remoteInputPrice.compareTo(existingModel.getInputPrice()) != 0) {
                log.info("模型输入价格变化，需要更新：{} -> {}", existingModel.getInputPrice(), remoteInputPrice);
                return true;
            }
        }
        
        Object remoteOutputPriceObj = remoteModelData.get("output_price");
        if (remoteOutputPriceObj != null) {
            java.math.BigDecimal remoteOutputPrice = new java.math.BigDecimal(remoteOutputPriceObj.toString());
            if (existingModel.getOutputPrice() != null && 
                    remoteOutputPrice.compareTo(existingModel.getOutputPrice()) != 0) {
                log.info("模型输出价格变化，需要更新：{} -> {}", existingModel.getOutputPrice(), remoteOutputPrice);
                return true;
            }
        }
        
        // 4. 比较能力描述（如果远程提供了能力信息）
        Object remoteCapabilitiesObj = remoteModelData.get("capabilities");
        if (remoteCapabilitiesObj != null) {
            String remoteCapabilities = remoteCapabilitiesObj.toString();
            String existingCapabilities = existingModel.getCapabilities();
            if (!remoteCapabilities.equals(existingCapabilities)) {
                log.info("模型能力描述变化，需要更新");
                return true;
            }
        }
        
        // 5. 检查强制更新标志
        Boolean forceUpdate = (Boolean) remoteModelData.get("force_update");
        if (Boolean.TRUE.equals(forceUpdate)) {
            log.info("远程模型设置了强制更新标志");
            return true;
        }
        
        log.debug("模型信息无变化，不需要更新");
        return false;
    }

    @Override
    public List<Map<String, Object>> getSyncHistory(Long providerId, Integer limit) {
        return List.of();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> cleanupInvalidModels(Long providerId) {
        Map<String, Object> result = new HashMap<>();

        try {
            // 获取远程模型列表
            AiProvider provider = providerService.getProviderById(providerId);
            if (provider == null) {
                result.put("success", false);
                result.put("error", "服务商不存在");
                return result;
            }

            String apiKey = providerService.getProviderApiKey(provider.getProviderCode());
            if (!StringUtils.hasText(apiKey)) {
                result.put("success", false);
                result.put("error", "API密钥未配置");
                return result;
            }

            List<Map<String, Object>> remoteModels = fetchRemoteModels(
                    provider.getProviderCode(), apiKey, provider.getFullModelsUrl());

            Set<String> remoteModelIds = new HashSet<>();
            for (Map<String, Object> model : remoteModels) {
                remoteModelIds.add((String) model.get("id"));
            }

            // 查找本地存在但远程不存在的模型
            List<AiModel> localModels = modelMapper.selectByProviderId(providerId);
            List<AiModel> invalidModels = new ArrayList<>();

            for (AiModel localModel : localModels) {
                if (!remoteModelIds.contains(localModel.getModelId())) {
                    invalidModels.add(localModel);
                }
            }

            // 软删除无效模型（BaSui说：deleted是Integer类型，0-未删除，1-已删除）
            int deletedCount = 0;
            for (AiModel model : invalidModels) {
                model.setDeleted(1);  // 软删除：设置为1
                modelMapper.updateById(model);
                deletedCount++;
            }

            result.put("success", true);
            result.put("providerId", providerId);
            result.put("providerCode", provider.getProviderCode());
            result.put("totalLocalModels", localModels.size());
            result.put("remoteModels", remoteModels.size());
            result.put("invalidModels", invalidModels.size());
            result.put("deletedCount", deletedCount);
            result.put("cleanupTime", LocalDateTime.now());

            log.info("清理无效模型完成: provider={}, 删除数量={}",
                    provider.getProviderCode(), deletedCount);

        } catch (Exception e) {
            log.error("清理无效模型失败: providerId={}", providerId, e);
            result.put("success", false);
            result.put("error", e.getMessage());
        }

        return result;
    }

    /**
     * 根据远程数据创建模型
     */
    private AiModel createModelFromRemoteData(AiProvider provider, Map<String, Object> remoteModel) {
        String modelId = (String) remoteModel.get("id");

        AiModel model = new AiModel();
        model.setProviderId(provider.getId());
        model.setModelId(modelId);
        model.setModelName(modelId); // 可以进一步处理显示名称

        // 设置能力
        List<String> capabilities = detectModelCapabilities(modelId);
        try {
            model.setCapabilities(objectMapper.writeValueAsString(capabilities));
        } catch (Exception e) {
            log.error("Failed to write capabilities as string", e);
        }

        // 设置支持的功能
        model.setSupportsStreaming(capabilities.contains("streaming") ? (short) 1 : (short) 0);
        model.setSupportsVision(capabilities.contains("vision") ? (short) 1 : (short) 0);
        model.setSupportsFunctionCall(capabilities.contains("function_call") ? (short) 1 : (short) 0);

        // 设置定价
        Map<String, Object> pricing = getModelDefaultPricing(modelId, provider.getProviderCode());
        model.setInputPrice((BigDecimal) pricing.get("inputPrice"));
        model.setOutputPrice((BigDecimal) pricing.get("outputPrice"));

        // 设置其他属性
        model.setDescription(generateModelDescription(modelId, provider.getProviderCode()));
        model.setContextLimit(4096); // 默认值，可以根据实际情况调整
        model.setMaxTokens(4096);
        try {
            model.setUseCases(objectMapper.writeValueAsString(Arrays.asList("chat", "completion")));
        } catch (Exception e) {
            log.error("Failed to write use cases as string", e);
        }
        model.setFallbackPriority(999);
        model.setStatus((short) 1);
        model.setIsDefault((short) 0);

        return model;
    }

    /**
     * 根据远程数据更新模型
     */
    private void updateModelFromRemoteData(AiModel existingModel, Map<String, Object> remoteModel) {
        // 这里可以根据需要更新模型信息
        // 通常情况下，模型的基本信息不需要频繁更新
        existingModel.setUpdateTime(LocalDateTime.now());
    }
}