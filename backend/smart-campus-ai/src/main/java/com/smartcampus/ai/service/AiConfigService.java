package com.smartcampus.ai.service;

import com.smartcampus.ai.entity.AiConfig;

import java.util.List;
import java.util.Map;

/**
 * AI配置服务接口
 *
 * @author BaSui 
 * @date 2025-10-10
 */
public interface AiConfigService {

    /**
     * 获取所有配置列表
     * @return 配置列表
     */
    List<AiConfig> listConfigs();

    /**
     * 根据分组获取配置列表
     * @param configGroup 配置分组
     * @return 配置列表
     */
    List<AiConfig> listConfigsByGroup(String configGroup);

    /**
     * 根据环境获取配置列表
     * @param environment 环境标识
     * @return 配置列表
     */
    List<AiConfig> listConfigsByEnvironment(String environment);

    /**
     * 根据ID获取配置
     * @param id 配置ID
     * @return 配置信息
     */
    AiConfig getConfigById(Long id);

    /**
     * 根据配置键获取配置
     * @param configKey 配置键
     * @return 配置值
     */
    String getConfig(String configKey);

    /**
     * 根据配置键获取配置（带默认值）
     * @param configKey 配置键
     * @param defaultValue 默认值
     * @return 配置值
     */
    String getConfig(String configKey, String defaultValue);

    /**
     * 根据配置键获取类型化的配置值
     * @param configKey 配置键
     * @param type 值类型
     * @param <T> 泛型类型
     * @return 配置值
     */
    <T> T getConfig(String configKey, Class<T> type);

    /**
     * 根据配置键获取类型化的配置值（带默认值）
     * @param configKey 配置键
     * @param type 值类型
     * @param defaultValue 默认值
     * @param <T> 泛型类型
     * @return 配置值
     */
    <T> T getConfig(String configKey, Class<T> type, T defaultValue);

    /**
     * 创建配置
     * @param config 配置信息
     * @return 创建的配置ID
     */
    Long createConfig(AiConfig config);

    /**
     * 更新配置
     * @param config 配置信息
     * @return 是否成功
     */
    boolean updateConfig(AiConfig config);

    /**
     * 设置配置值
     * @param configKey 配置键
     * @param configValue 配置值
     * @return 是否成功
     */
    boolean setConfig(String configKey, String configValue);

    /**
     * 设置配置值（带类型和描述）
     * @param configKey 配置键
     * @param configValue 配置值
     * @param configType 配置类型
     * @param description 描述
     * @return 是否成功
     */
    boolean setConfig(String configKey, String configValue, String configType, String description);

    /**
     * 批量设置配置
     * @param configs 配置键值对
     * @return 是否成功
     */
    boolean batchSetConfigs(Map<String, String> configs);

    /**
     * 删除配置
     * @param id 配置ID
     * @return 是否成功
     */
    boolean deleteConfig(Long id);

    /**
     * 删除配置（根据配置键）
     * @param configKey 配置键
     * @return 是否成功
     */
    boolean deleteConfigByKey(String configKey);

    /**
     * 批量删除配置
     * @param ids 配置ID列表
     * @return 是否成功
     */
    boolean batchDeleteConfigs(List<Long> ids);

    /**
     * 更新配置状态
     * @param id 配置ID
     * @param status 状态
     * @return 是否成功
     */
    boolean updateConfigStatus(Long id, Short status);

    /**
     * 批量更新配置状态
     * @param ids 配置ID列表
     * @param status 状态
     * @return 是否成功
     */
    boolean batchUpdateConfigStatus(List<Long> ids, Short status);

    /**
     * 加密配置值
     * @param configKey 配置键
     * @return 是否成功
     */
    boolean encryptConfig(String configKey);

    /**
     * 解密配置值
     * @param configKey 配置键
     * @return 解密后的值
     */
    String decryptConfig(String configKey);

    /**
     * 验证配置值
     * @param configKey 配置键
     * @param configValue 配置值
     * @return 验证结果
     */
    Map<String, Object> validateConfigValue(String configKey, String configValue);

    /**
     * 获取敏感配置列表
     * @return 敏感配置列表
     */
    List<AiConfig> getSensitiveConfigs();

    /**
     * 获取加密配置列表
     * @return 加密配置列表
     */
    List<AiConfig> getEncryptedConfigs();

    /**
     * 获取只读配置列表
     * @return 只读配置列表
     */
    List<AiConfig> getReadonlyConfigs();

    /**
     * 获取需要重启的配置列表
     * @return 需要重启的配置列表
     */
    List<AiConfig> getRestartRequiredConfigs();

    /**
     * 检查配置键是否存在
     * @param configKey 配置键
     * @param excludeId 排除的ID
     * @return 是否存在
     */
    boolean isConfigKeyExists(String configKey, Long excludeId);

    /**
     * 获取所有配置分组
     * @return 配置分组列表
     */
    List<String> getConfigGroups();

    /**
     * 清空配置分组
     * @param configGroup 配置分组
     * @return 是否成功
     */
    boolean clearConfigGroup(String configGroup);

    /**
     * 根据关键词搜索配置
     * @param keyword 关键词
     * @return 配置列表
     */
    List<AiConfig> searchConfigs(String keyword);

    /**
     * 获取最近修改的配置列表
     * @param limit 限制数量
     * @return 配置列表
     */
    List<AiConfig> getRecentlyUpdatedConfigs(Integer limit);

    /**
     * 重置配置到默认值
     * @param configKey 配置键
     * @return 是否成功
     */
    boolean resetConfigToDefault(String configKey);

    /**
     * 批量重置配置到默认值
     * @param configKeys 配置键列表
     * @return 是否成功
     */
    boolean batchResetConfigsToDefault(List<String> configKeys);

    /**
     * 导出配置（不包含敏感信息）
     * @param configGroup 配置分组（可选）
     * @return 配置数据
     */
    Map<String, Object> exportConfigs(String configGroup);

    /**
     * 导入配置
     * @param configData 配置数据
     * @param overwrite 是否覆盖已存在的配置
     * @return 导入结果
     */
    Map<String, Object> importConfigs(Map<String, Object> configData, boolean overwrite);

    /**
     * 记录配置变更审计
     * @param configKey 配置键
     * @param oldValue 旧值
     * @param newValue 新值
     * @param changeReason 变更原因
     * @param userId 操作用户ID
     * @param ipAddress 操作IP地址
     * @return 是否成功
     */
    boolean auditConfigChange(String configKey, String oldValue, String newValue,
                              String changeReason, Long userId, String ipAddress);

    /**
     * 获取配置变更历史
     * @param configKey 配置键
     * @param limit 限制数量
     * @return 变更历史
     */
    List<Map<String, Object>> getConfigChangeHistory(String configKey, Integer limit);
}