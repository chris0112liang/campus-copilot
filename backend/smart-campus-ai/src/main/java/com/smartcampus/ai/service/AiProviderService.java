package com.smartcampus.ai.service;

import com.smartcampus.ai.entity.AiProvider;
import com.smartcampus.ai.entity.AiModel;

import java.util.List;
import java.util.Map;

/**
 * AI服务商服务接口
 *
 * @author BaSui 
 * @date 2025-10-10
 */
public interface AiProviderService {

    /**
     * 获取所有服务商列表
     * @return 服务商列表
     */
    List<AiProvider> listProviders();

    /**
     * 获取所有可用的服务商列表
     * @return 可用服务商列表
     */
    List<AiProvider> listAvailableProviders();

    /**
     * 根据ID获取服务商
     * @param id 服务商ID
     * @return 服务商信息
     */
    AiProvider getProviderById(Long id);

    /**
     * 根据编码获取服务商
     * @param providerCode 服务商编码
     * @return 服务商信息
     */
    AiProvider getProviderByCode(String providerCode);

    /**
     * 创建服务商
     * @param provider 服务商信息
     * @return 创建的服务商ID
     */
    Long createProvider(AiProvider provider);

    /**
     * 更新服务商
     * @param provider 服务商信息
     * @return 是否成功
     */
    boolean updateProvider(AiProvider provider);

    /**
     * 删除服务商
     * @param id 服务商ID
     * @return 是否成功
     */
    boolean deleteProvider(Long id);

    /**
     * 批量删除服务商
     * @param ids 服务商ID列表
     * @return 是否成功
     */
    boolean batchDeleteProviders(List<Long> ids);

    /**
     * 更新服务商状态
     * @param id 服务商ID
     * @param status 状态
     * @return 是否成功
     */
    boolean updateProviderStatus(Long id, Short status);

    /**
     * 批量更新服务商状态
     * @param ids 服务商ID列表
     * @param status 状态
     * @return 是否成功
     */
    boolean batchUpdateProviderStatus(List<Long> ids, Short status);

    /**
     * 验证服务商配置
     * @param provider 服务商信息
     * @return 验证结果
     */
    Map<String, Object> validateProviderConfig(AiProvider provider);

    /**
     * 测试服务商连接
     * @param providerId 服务商ID
     * @return 测试结果
     */
    Map<String, Object> testProviderConnection(Long providerId);

    /**
     * 获取服务商的模型列表
     * @param providerId 服务商ID
     * @return 模型列表
     */
    List<AiModel> getProviderModels(Long providerId);

    /**
     * 同步服务商模型列表
     * 从服务商API获取最新的模型列表并更新到数据库
     * @param providerId 服务商ID
     * @return 同步结果
     */
    Map<String, Object> syncProviderModels(Long providerId);

    /**
     * 路径自动补全
     * 根据服务商编码自动补全API端点路径
     * @param providerCode 服务商编码
     * @param endpointType 端点类型（chat/models）
     * @return 补全的路径
     */
    String autoCompleteEndpoint(String providerCode, String endpointType);

    /**
     * 获取服务商的API密钥
     * @param providerCode 服务商编码
     * @return API密钥
     */
    String getProviderApiKey(String providerCode);

    /**
     * 设置服务商的API密钥
     * @param providerCode 服务商编码
     * @param apiKey API密钥
     * @return 是否成功
     */
    boolean setProviderApiKey(String providerCode, String apiKey);

    /**
     * 根据能力获取服务商列表
     * @param capability 能力
     * @return 服务商列表
     */
    List<AiProvider> getProvidersByCapability(String capability);

    /**
     * 获取降级服务商列表
     * 按照优先级排序，用于主服务商失败时的降级策略
     * @param excludeProviderCode 排除的服务商编码
     * @return 降级服务商列表
     */
    List<AiProvider> getFallbackProviders(String excludeProviderCode);

    /**
     * 检查服务商编码是否存在
     * @param providerCode 服务商编码
     * @param excludeId 排除的ID
     * @return 是否存在
     */
    boolean isProviderCodeExists(String providerCode, Long excludeId);

    /**
     * 获取服务商统计信息
     * @param providerId 服务商ID
     * @return 统计信息
     */
    Map<String, Object> getProviderStatistics(Long providerId);

    /**
     * 导出服务商配置
     * @param providerId 服务商ID
     * @return 配置信息（不包含敏感信息）
     */
    Map<String, Object> exportProviderConfig(Long providerId);

    /**
     * 导入服务商配置
     * @param configData 配置数据
     * @return 导入结果
     */
    Map<String, Object> importProviderConfig(Map<String, Object> configData);

    /**
     * 获取所有可用的模型列表
     * @return 可用模型列表
     */
    List<AiModel> getAvailableModels();

    /**
     * 根据模型ID获取模型
     * @param modelId 模型ID
     * @return 模型信息
     */
    AiModel getModelByModelId(String modelId);
}