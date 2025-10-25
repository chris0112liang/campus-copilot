package com.smartcampus.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartcampus.ai.entity.AiProvider;
import com.smartcampus.ai.entity.AiModel;
import com.smartcampus.ai.mapper.AiModelMapper;
import com.smartcampus.ai.mapper.AiProviderMapper;
import com.smartcampus.ai.service.AiConfigService;
import com.smartcampus.ai.service.AiFallbackService;
import com.smartcampus.ai.service.AiProviderService;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

import java.util.*;

/**
 * AI服务商服务实现类
 *
 * @author BaSui 
 * @date 2025-10-10
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class AiProviderServiceImpl implements AiProviderService {

    private final AiProviderMapper providerMapper;
    private final AiModelMapper modelMapper;
    private final AiConfigService configService;
    private final AiFallbackService fallbackService;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    // 路径映射规则
    private static final Map<String, String> ENDPOINT_TEMPLATES = Map.of(
        "openai", "/v1/chat/completions",
        "openai-models", "/v1/models",
        "deepseek", "/v1/chat/completions",
        "deepseek-models", "/v1/models",
        "gemini", "/v1beta/models/{model}:generateContent",
        "gemini-models", "/v1beta/models",
        "zai", "/v1/chat/completions",
        "zai-models", "/v1/models"
    );

    @Override
    public List<AiProvider> listProviders() {
        // BaSui说：使用BaseEntity的createTime字段，不是createdTime！
        return providerMapper.selectList(new LambdaQueryWrapper<AiProvider>()
                .orderByAsc(AiProvider::getSortOrder)
                .orderByAsc(AiProvider::getCreateTime));
    }

    @Override
    public List<AiProvider> listAvailableProviders() {
        return providerMapper.selectAvailableProviders();
    }

    @Override
    public AiProvider getProviderById(Long id) {
        return providerMapper.selectById(id);
    }

    @Override
    public AiProvider getProviderByCode(String providerCode) {
        return providerMapper.selectByProviderCode(providerCode);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createProvider(AiProvider provider) {
        // 检查编码是否存在
        if (isProviderCodeExists(provider.getProviderCode(), null)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "服务商编码已存在");
        }

        // 验证配置
        Map<String, Object> validationResult = validateProviderConfig(provider);
        if (!(Boolean) validationResult.get("valid")) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "配置验证失败: " + validationResult.get("message"));
        }

        // 自动补全路径
        if (!StringUtils.hasText(provider.getApiEndpoint())) {
            provider.setApiEndpoint(autoCompleteEndpoint(provider.getProviderCode(), "chat"));
        }
        if (!StringUtils.hasText(provider.getModelsEndpoint())) {
            provider.setModelsEndpoint(autoCompleteEndpoint(provider.getProviderCode(), "models"));
        }

        providerMapper.insert(provider);
        log.info("创建AI服务商成功: providerCode={}, id={}", provider.getProviderCode(), provider.getId());

        return provider.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateProvider(AiProvider provider) {
        // 检查编码是否存在
        if (isProviderCodeExists(provider.getProviderCode(), provider.getId())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "服务商编码已存在");
        }

        // 验证配置
        Map<String, Object> validationResult = validateProviderConfig(provider);
        if (!(Boolean) validationResult.get("valid")) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "配置验证失败: " + validationResult.get("message"));
        }

        // 自动补全路径
        if (!StringUtils.hasText(provider.getApiEndpoint())) {
            provider.setApiEndpoint(autoCompleteEndpoint(provider.getProviderCode(), "chat"));
        }
        if (!StringUtils.hasText(provider.getModelsEndpoint())) {
            provider.setModelsEndpoint(autoCompleteEndpoint(provider.getProviderCode(), "models"));
        }

        int result = providerMapper.updateById(provider);
        if (result > 0) {
            log.info("更新AI服务商成功: providerCode={}, id={}", provider.getProviderCode(), provider.getId());
        }
        return result > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteProvider(Long id) {
        AiProvider provider = getProviderById(id);
        if (provider == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "服务商不存在");
        }

        // 软删除服务商
        int result = providerMapper.deleteById(id);
        if (result > 0) {
            // 同时删除该服务商下的所有模型
            modelMapper.delete(new LambdaQueryWrapper<AiModel>().eq(AiModel::getProviderId, id));
            log.info("删除AI服务商成功: providerCode={}, id={}", provider.getProviderCode(), id);
        }
        return result > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchDeleteProviders(List<Long> ids) {
        int result = 0;
        for (Long id : ids) {
            if (deleteProvider(id)) {
                result++;
            }
        }
        return result > 0;
    }

    @Override
    public boolean updateProviderStatus(Long id, Short status) {
        AiProvider provider = new AiProvider();
        provider.setId(id);
        provider.setStatus(status);
        int result = providerMapper.updateById(provider);

        if (result > 0) {
            log.info("更新AI服务商状态成功: id={}, status={}", id, status);
        }
        return result > 0;
    }

    @Override
    public boolean batchUpdateProviderStatus(List<Long> ids, Short status) {
        int result = providerMapper.batchUpdateStatus(ids, status);
        if (result > 0) {
            log.info("批量更新AI服务商状态成功: count={}, status={}", result, status);
        }
        return result > 0;
    }

    @Override
    public Map<String, Object> validateProviderConfig(AiProvider provider) {
        Map<String, Object> result = new HashMap<>();
        List<String> errors = new ArrayList<>();

        // 验证必填字段
        if (!StringUtils.hasText(provider.getProviderCode())) {
            errors.add("服务商编码不能为空");
        }
        if (!StringUtils.hasText(provider.getProviderName())) {
            errors.add("服务商名称不能为空");
        }
        if (!StringUtils.hasText(provider.getBaseUrl())) {
            errors.add("基础URL不能为空");
        } else if (!isValidUrl(provider.getBaseUrl())) {
            errors.add("基础URL格式不正确");
        }

        // 验证编码格式
        if (StringUtils.hasText(provider.getProviderCode()) &&
            !provider.getProviderCode().matches("^[a-zA-Z0-9_-]+$")) {
            errors.add("服务商编码只能包含字母、数字、下划线和横线");
        }

        result.put("valid", errors.isEmpty());
        result.put("errors", errors);
        result.put("message", errors.isEmpty() ? "配置验证通过" : "配置验证失败");

        return result;
    }

    @Override
    public Map<String, Object> testProviderConnection(Long providerId) {
        Map<String, Object> result = new HashMap<>();

        try {
            AiProvider provider = getProviderById(providerId);
            if (provider == null) {
                result.put("success", false);
                result.put("message", "服务商不存在");
                return result;
            }

            String apiKey = getProviderApiKey(provider.getProviderCode());
            if (!StringUtils.hasText(apiKey)) {
                result.put("success", false);
                result.put("message", "API密钥未配置");
                return result;
            }

            // 测试连接 - 尝试获取模型列表
            String modelsUrl = provider.getFullModelsUrl();
            if (!StringUtils.hasText(modelsUrl)) {
                result.put("success", false);
                result.put("message", "模型列表API端点未配置");
                return result;
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            setAuthHeaders(headers, provider.getAuthType(), apiKey, provider.getHeadersJson());

            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<String> response = restTemplate.exchange(
                modelsUrl, HttpMethod.GET, entity, String.class);

            if (response.getStatusCode() == HttpStatus.OK) {
                result.put("success", true);
                result.put("message", "连接测试成功");
                result.put("response", response.getBody());
            } else {
                result.put("success", false);
                result.put("message", "连接测试失败: " + response.getStatusCode());
            }

        } catch (Exception e) {
            log.error("测试服务商连接失败: providerId={}", providerId, e);
            result.put("success", false);
            result.put("message", "连接测试异常: " + e.getMessage());
        }

        return result;
    }

    @Override
    public List<AiModel> getProviderModels(Long providerId) {
        return modelMapper.selectList(new LambdaQueryWrapper<AiModel>().eq(AiModel::getProviderId, providerId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> syncProviderModels(Long providerId) {
        Map<String, Object> result = new HashMap<>();

        try {
            AiProvider provider = getProviderById(providerId);
            if (provider == null) {
                result.put("success", false);
                result.put("message", "服务商不存在");
                return result;
            }

            String apiKey = getProviderApiKey(provider.getProviderCode());
            if (!StringUtils.hasText(apiKey)) {
                result.put("success", false);
                result.put("message", "API密钥未配置");
                return result;
            }

            // 调用服务商API获取模型列表
            List<Map<String, Object>> remoteModels = fetchRemoteModels(provider, apiKey);

            // 同步到本地数据库
            int syncedCount = syncModelsToDatabase(providerId, remoteModels);

            result.put("success", true);
            result.put("message", "模型同步成功");
            result.put("syncedCount", syncedCount);
            result.put("totalModels", remoteModels.size());

        } catch (Exception e) {
            log.error("同步服务商模型失败: providerId={}", providerId, e);
            result.put("success", false);
            result.put("message", "模型同步失败: " + e.getMessage());
        }

        return result;
    }

    @Override
    public String autoCompleteEndpoint(String providerCode, String endpointType) {
        String key = providerCode + (endpointType != null ? "-" + endpointType : "");
        String template = ENDPOINT_TEMPLATES.get(key);

        if (template == null) {
            // 根据服务商类型返回默认路径
            switch (providerCode.toLowerCase()) {
                case "openai":
                case "deepseek":
                case "zai":
                    return endpointType != null && endpointType.equals("models") ? "/v1/models" : "/v1/chat/completions";
                case "gemini":
                    return endpointType != null && endpointType.equals("models") ? "/v1beta/models" : "/v1beta/models/{model}:generateContent";
                default:
                    // 艹！BaSui修复bug：未知provider返回合理默认值
                    return endpointType != null && endpointType.equals("models") ? "/v1/models" : "/v1/chat/completions";
            }
        }

        return template;
    }

    @Override
    public String getProviderApiKey(String providerCode) {
        return configService.getConfig(providerCode + "_api_key");
    }

    @Override
    public boolean setProviderApiKey(String providerCode, String apiKey) {
        return configService.setConfig(providerCode + "_api_key", apiKey);
    }

    @Override
    public List<AiProvider> getProvidersByCapability(String capability) {
        return providerMapper.selectByCapability(capability);
    }

    @Override
    public List<AiProvider> getFallbackProviders(String excludeProviderCode) {
        List<AiProvider> providers = listAvailableProviders();
        return providers.stream()
                .filter(p -> !p.getProviderCode().equals(excludeProviderCode))
                .sorted(Comparator.comparing(AiProvider::getSortOrder))
                .toList();
    }

    @Override
    public boolean isProviderCodeExists(String providerCode, Long excludeId) {
        return providerMapper.countByProviderCode(providerCode, excludeId) > 0;
    }

    @Override
    public Map<String, Object> getProviderStatistics(Long providerId) {
        Map<String, Object> stats = new HashMap<>();

        List<AiModel> models = getProviderModels(providerId);
        stats.put("totalModels", models.size());
        long activeModels = models.stream().filter(m -> m.getStatus() == 1).count();
        stats.put("activeModels", activeModels);

        long totalRequests = 0;
        double totalSuccessRate = 0;
        double totalResponseTime = 0;
        for (AiModel model : models) {
            var modelStats = fallbackService.getModelPerformanceStats(model.getModelId());
            totalRequests += modelStats.getTotalRequests();
            totalSuccessRate += modelStats.getSuccessRate() != null ? modelStats.getSuccessRate() : 0;
            totalResponseTime += modelStats.getAvgResponseTime() != null ? modelStats.getAvgResponseTime() : 0;
        }
        stats.put("totalRequests", totalRequests);
        stats.put("successRate", models.isEmpty() ? 0 : totalSuccessRate / models.size());
        stats.put("avgResponseTime", models.isEmpty() ? 0 : totalResponseTime / models.size());

        return stats;
    }

    @Override
    public Map<String, Object> exportProviderConfig(Long providerId) {
        Map<String, Object> config = new HashMap<>();

        AiProvider provider = getProviderById(providerId);
        if (provider != null) {
            config.put("providerCode", provider.getProviderCode());
            config.put("providerName", provider.getProviderName());
            config.put("baseUrl", provider.getBaseUrl());
            config.put("apiEndpoint", provider.getApiEndpoint());
            config.put("modelsEndpoint", provider.getModelsEndpoint());
            config.put("authType", provider.getAuthType());
            config.put("capabilities", provider.getCapabilities());
            config.put("status", provider.getStatus());
            // 不导出敏感信息如API密钥
        }

        return config;
    }

    @Override
    public Map<String, Object> importProviderConfig(Map<String, Object> configData) {
        Map<String, Object> result = new HashMap<>();

        try {
            AiProvider provider = new AiProvider();
            provider.setProviderCode((String) configData.get("providerCode"));
            provider.setProviderName((String) configData.get("providerName"));
            provider.setBaseUrl((String) configData.get("baseUrl"));
            provider.setApiEndpoint((String) configData.get("apiEndpoint"));
            provider.setModelsEndpoint((String) configData.get("modelsEndpoint"));
            provider.setAuthType((String) configData.get("authType"));
            provider.setCapabilities((String) configData.get("capabilities"));
            provider.setStatus((Short) configData.getOrDefault("status", (short) 1));

            Long id = createProvider(provider);

            result.put("success", true);
            result.put("message", "配置导入成功");
            result.put("providerId", id);

        } catch (Exception e) {
            log.error("导入服务商配置失败", e);
            result.put("success", false);
            result.put("message", "配置导入失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 验证URL格式
     */
    private boolean isValidUrl(String url) {
        try {
            java.net.URI.create(url).toURL();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 设置认证头部
     */
    private void setAuthHeaders(HttpHeaders headers, String authType, String apiKey, String headersJson) {
        switch (authType) {
            case "bearer":
                headers.setBearerAuth(apiKey);
                break;
            case "api_key":
                headers.set("Authorization", "Bearer " + apiKey);
                break;
            case "custom":
                headers.set("Authorization", apiKey);
                break;
            default:
                headers.setBearerAuth(apiKey);
        }

        // 添加自定义头部
        if (StringUtils.hasText(headersJson)) {
            try {
                Map<String, String> customHeaders = objectMapper.readValue(headersJson, new TypeReference<>() {});
                customHeaders.forEach(headers::set);
            } catch (Exception e) {
                log.warn("解析自定义头部失败: {}", e.getMessage());
            }
        }
    }

    /**
     * 从远程API获取模型列表
     */
    private List<Map<String, Object>> fetchRemoteModels(AiProvider provider, String apiKey) {
        String modelsUrl = provider.getFullModelsUrl();
        if (!StringUtils.hasText(modelsUrl)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "模型列表API端点未配置");
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        setAuthHeaders(headers, provider.getAuthType(), apiKey, provider.getHeadersJson());

        HttpEntity<String> entity = new HttpEntity<>(headers);
        ResponseEntity<String> response = restTemplate.exchange(modelsUrl, HttpMethod.GET, entity, String.class);

        if (response.getStatusCode() == HttpStatus.OK) {
            try {
                Map<String, Object> responseBody = objectMapper.readValue(response.getBody(), new TypeReference<>() {});
                Object data = responseBody.get("data");
                if (data != null) {
                    // 使用 ObjectMapper's convertValue 进行安全的类型转换，以解决 unchecked cast 警告。
                    return objectMapper.convertValue(data, new TypeReference<List<Map<String, Object>>>() {});
                }
                return Collections.emptyList();
            } catch (Exception e) {
                throw new BusinessException(ErrorCode.SYSTEM_ERROR, "解析远程模型列表失败: " + e.getMessage());
            }
        } else {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "获取远程模型列表失败: " + response.getStatusCode());
        }
    }

    /**
     * 同步模型到数据库
     */
    private int syncModelsToDatabase(Long providerId, List<Map<String, Object>> remoteModels) {
        if (remoteModels == null || remoteModels.isEmpty()) {
            return 0;
        }
        int syncedCount = 0;
        for (Map<String, Object> remoteModel : remoteModels) {
            String modelId = (String) remoteModel.get("id");
            if (modelId == null) continue;

            AiModel existingModel = modelMapper.selectByModelId(modelId);
            if (existingModel == null) {
                AiModel newModel = new AiModel();
                newModel.setModelId(modelId);
                newModel.setProviderId(providerId);
                newModel.setModelName(modelId);
                newModel.setStatus((short) 1);
                modelMapper.insert(newModel);
                syncedCount++;
            }
        }
        return syncedCount;
    }

    @Override
    public List<AiModel> getAvailableModels() {
        return modelMapper.selectAvailableModels();
    }

    @Override
    public AiModel getModelByModelId(String modelId) {
        return modelMapper.selectByModelId(modelId);
    }
}