package com.smartcampus.ai.service;

import com.smartcampus.ai.entity.AiModel;

import java.util.List;
import java.util.Map;

/**
 * AI模型同步服务接口
 *
 * @author BaSui 
 * @date 2025-10-10
 */
public interface AiModelSyncService {

    /**
     * 同步所有服务商的模型列表
     * @return 同步结果
     */
    Map<String, Object> syncAllProviderModels();

    /**
     * 同步指定服务商的模型列表
     * @param providerId 服务商ID
     * @return 同步结果
     */
    Map<String, Object> syncProviderModels(Long providerId);

    /**
     * 从远程API获取模型列表
     * @param providerCode 服务商编码
     * @param apiKey API密钥
     * @param modelsUrl 模型列表API地址
     * @return 模型列表
     */
    List<Map<String, Object>> fetchRemoteModels(String providerCode, String apiKey, String modelsUrl);

    /**
     * 解析OpenAI模型列表响应
     * @param responseBody 响应体
     * @return 解析后的模型列表
     */
    List<Map<String, Object>> parseOpenAIModels(String responseBody);

    /**
     * 解析DeepSeek模型列表响应
     * @param responseBody 响应体
     * @return 解析后的模型列表
     */
    List<Map<String, Object>> parseDeepSeekModels(String responseBody);

    /**
     * 解析Gemini模型列表响应
     * @param responseBody 响应体
     * @return 解析后的模型列表
     */
    List<Map<String, Object>> parseGeminiModels(String responseBody);

    /**
     * 解析z.ai模型列表响应
     * @param responseBody 响应体
     * @return 解析后的模型列表
     */
    List<Map<String, Object>> parseZAIModels(String responseBody);

    /**
     * 同步模型到数据库
     * @param providerId 服务商ID
     * @param remoteModels 远程模型列表
     * @return 同步统计信息
     */
    Map<String, Integer> syncModelsToDatabase(Long providerId, List<Map<String, Object>> remoteModels);

    /**
     * 检测模型是否支持特定能力
     * @param modelName 模型名称
     * @return 能力列表
     */
    List<String> detectModelCapabilities(String modelName);

    /**
     * 获取模型默认定价信息
     * @param modelName 模型名称
     * @param providerCode 服务商编码
     * @return 定价信息
     */
    Map<String, Object> getModelDefaultPricing(String modelName, String providerCode);

    /**
     * 生成模型描述
     * @param modelName 模型名称
     * @param providerCode 服务商编码
     * @return 模型描述
     */
    String generateModelDescription(String modelName, String providerCode);

    /**
     * 检查模型是否需要更新
     * @param existingModel 现有模型
     * @param remoteModelData 远程模型数据
     * @return 是否需要更新
     */
    boolean needsModelUpdate(AiModel existingModel, Map<String, Object> remoteModelData);

    /**
     * 获取同步历史记录
     * @param providerId 服务商ID
     * @param limit 限制数量
     * @return 同步历史
     */
    List<Map<String, Object>> getSyncHistory(Long providerId, Integer limit);

    /**
     * 清理无效模型
     * @param providerId 服务商ID
     * @return 清理结果
     */
    Map<String, Object> cleanupInvalidModels(Long providerId);
}