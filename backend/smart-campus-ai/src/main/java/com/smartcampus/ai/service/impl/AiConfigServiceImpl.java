package com.smartcampus.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartcampus.ai.entity.AiConfig;
import com.smartcampus.ai.entity.AiConfigChangeHistory;
import com.smartcampus.ai.mapper.AiConfigChangeHistoryMapper;
import com.smartcampus.ai.mapper.AiConfigMapper;
import com.smartcampus.ai.service.AiConfigService;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.common.util.security.AesEncryptor;
import com.smartcampus.common.util.security.SecurityUtils;
import com.smartcampus.common.util.web.IpUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Pattern;

/**
 * AI配置服务实现类
 *
 * @author BaSui 
 * @date 2025-10-10
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class AiConfigServiceImpl implements AiConfigService {

    private final AiConfigMapper configMapper;
    private final AiConfigChangeHistoryMapper changeHistoryMapper;
    private final AesEncryptor aesEncryptor;

    @Value("${spring.profiles.active:dev}")
    private String activeProfile;

    @Override
    public List<AiConfig> listConfigs() {
        return configMapper.selectList(new LambdaQueryWrapper<AiConfig>()
                .orderByAsc(AiConfig::getConfigGroup)
                .orderByAsc(AiConfig::getConfigKey));
    }

    @Override
    public List<AiConfig> listConfigsByGroup(String configGroup) {
        return configMapper.selectByConfigGroup(configGroup);
    }

    @Override
    public List<AiConfig> listConfigsByEnvironment(String environment) {
        return configMapper.selectByEnvironment(environment != null ? environment : activeProfile);
    }

    @Override
    public AiConfig getConfigById(Long id) {
        return configMapper.selectById(id);
    }

    @Override
    public String getConfig(String configKey) {
        AiConfig config = configMapper.selectByConfigKey(configKey);
        if (config != null && config.isActive()) {
            return decryptIfNeeded(config);
        }
        return null;
    }

    @Override
    public String getConfig(String configKey, String defaultValue) {
        String value = getConfig(configKey);
        return value != null ? value : defaultValue;
    }

    @Override
    public <T> T getConfig(String configKey, Class<T> type) {
        String value = getConfig(configKey);
        if (value == null) {
            return null;
        }

        try {
            if (type == String.class) {
                return type.cast(value);
            } else if (type == Integer.class || type == int.class) {
                Integer v = Integer.valueOf(value);
                if (type == Integer.class) return type.cast(v);
                @SuppressWarnings("unchecked") T r = (T) v; return r;
            } else if (type == Long.class || type == long.class) {
                Long v = Long.valueOf(value);
                if (type == Long.class) return type.cast(v);
                @SuppressWarnings("unchecked") T r = (T) v; return r;
            } else if (type == Double.class || type == double.class) {
                Double v = Double.valueOf(value);
                if (type == Double.class) return type.cast(v);
                @SuppressWarnings("unchecked") T r = (T) v; return r;
            } else if (type == Boolean.class || type == boolean.class) {
                Boolean v = Boolean.valueOf(value);
                if (type == Boolean.class) return type.cast(v);
                @SuppressWarnings("unchecked") T r = (T) v; return r;
            } else if (type == BigDecimal.class) {
                return type.cast(new BigDecimal(value));
            }
        } catch (Exception e) {
            log.warn("配置值类型转换失败: configKey={}, value={}, targetType={}", configKey, value, type.getSimpleName(), e);
        }

        return null;
    }

    @Override
    public <T> T getConfig(String configKey, Class<T> type, T defaultValue) {
        T value = getConfig(configKey, type);
        return value != null ? value : defaultValue;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createConfig(AiConfig config) {
        if (isConfigKeyExists(config.getConfigKey(), null)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "配置键已存在");
        }
        if (config.isSensitiveByKey()) {
            config.setIsSensitive((short) 1);
        }
        if (config.isSensitiveConfig() && StringUtils.hasText(config.getConfigValue())) {
            config.setConfigValue(encrypt(config.getConfigValue()));
            config.setIsEncrypted((short) 1);
        }
        if (!StringUtils.hasText(config.getEnvironment())) {
            config.setEnvironment(activeProfile);
        }
        // 如果ID为空，使用雪花算法生成ID（兼容测试环境）
        if (config.getId() == null) {
            config.setId(com.baomidou.mybatisplus.core.toolkit.IdWorker.getId());
        }
        configMapper.insert(config);
        log.info("创建AI配置成功: configKey={}, id={}", config.getConfigKey(), config.getId());
        return config.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateConfig(AiConfig config) {
        if (isConfigKeyExists(config.getConfigKey(), config.getId())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "配置键已存在");
        }
        AiConfig oldConfig = getConfigById(config.getId());
        
        // 艹！BaSui新增：只读配置保护 - 不能修改只读配置
        if (oldConfig != null && oldConfig.isReadonlyConfig()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "只读配置不能修改");
        }
        
        String oldValue = oldConfig != null ? decryptIfNeeded(oldConfig) : null;
        if (config.isSensitiveConfig() && StringUtils.hasText(config.getConfigValue())) {
            if (!config.isEncryptedConfig()) {
                config.setConfigValue(encrypt(config.getConfigValue()));
                config.setIsEncrypted((short) 1);
            }
        }
        if (oldConfig != null) {
            config.setVersion(oldConfig.getVersion() + 1);
        }
        int result = configMapper.updateById(config);
        if (result > 0) {
            log.info("更新AI配置成功: configKey={}, id={}", config.getConfigKey(), config.getId());
            String newValue = decryptIfNeeded(config);
            auditConfigChange(config.getConfigKey(), oldValue, newValue,
                    config.getChangeReason(), SecurityUtils.getCurrentUserId(), null);
        }
        return result > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean setConfig(String configKey, String configValue) {
        return setConfig(configKey, configValue, "string", null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean setConfig(String configKey, String configValue, String configType, String description) {
        AiConfig existingConfig = configMapper.selectByConfigKey(configKey);
        if (existingConfig != null) {
            existingConfig.setConfigValue(configValue);
            if (StringUtils.hasText(configType)) {
                existingConfig.setConfigType(configType);
            }
            if (StringUtils.hasText(description)) {
                existingConfig.setDescription(description);
            }
            return updateConfig(existingConfig);
        } else {
            AiConfig newConfig = new AiConfig();
            newConfig.setConfigKey(configKey);
            newConfig.setConfigValue(configValue);
            newConfig.setConfigType(configType != null ? configType : "string");
            newConfig.setDescription(description);
            newConfig.setEnvironment(activeProfile);
            newConfig.setStatus((short) 1);
            newConfig.setVersion(1);
            Long id = createConfig(newConfig);
            return id != null;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchSetConfigs(Map<String, String> configs) {
        boolean allSuccess = true;
        for (Map.Entry<String, String> entry : configs.entrySet()) {
            if (!setConfig(entry.getKey(), entry.getValue())) {
                allSuccess = false;
                log.warn("批量设置配置失败: configKey={}", entry.getKey());
            }
        }
        return allSuccess;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteConfig(Long id) {
        AiConfig config = getConfigById(id);
        if (config == null) {
            return false;
        }
        if (config.isReadonlyConfig()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "只读配置不能删除");
        }
        int result = configMapper.deleteById(id);
        if (result > 0) {
            log.info("删除AI配置成功: configKey={}, id={}", config.getConfigKey(), id);
        }
        return result > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteConfigByKey(String configKey) {
        AiConfig config = configMapper.selectByConfigKey(configKey);
        if (config == null) {
            return false;
        }
        return deleteConfig(config.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchDeleteConfigs(List<Long> ids) {
        int result = 0;
        for (Long id : ids) {
            if (deleteConfig(id)) {
                result++;
            }
        }
        return result > 0;
    }

    @Override
    public boolean updateConfigStatus(Long id, Short status) {
        AiConfig config = new AiConfig();
        config.setId(id);
        config.setStatus(status);
        int result = configMapper.updateById(config);
        if (result > 0) {
            log.info("更新AI配置状态成功: id={}, status={}", id, status);
        }
        return result > 0;
    }

    @Override
    public boolean batchUpdateConfigStatus(List<Long> ids, Short status) {
        int result = configMapper.batchUpdateStatus(ids, status);
        if (result > 0) {
            log.info("批量更新AI配置状态成功: count={}, status={}", result, status);
        }
        return result > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean encryptConfig(String configKey) {
        AiConfig config = configMapper.selectByConfigKey(configKey);
        if (config == null) {
            return false;
        }
        if (config.isEncryptedConfig()) {
            return true;
        }
        String value = decryptIfNeeded(config);
        config.setConfigValue(encrypt(value));
        config.setIsEncrypted((short) 1);
        return updateConfig(config);
    }

    @Override
    public String decryptConfig(String configKey) {
        AiConfig config = configMapper.selectByConfigKey(configKey);
        return config != null ? decryptIfNeeded(config) : null;
    }

    @Override
    public Map<String, Object> validateConfigValue(String configKey, String configValue) {
        Map<String, Object> result = new HashMap<>();
        List<String> errors = new ArrayList<>();
        AiConfig config = configMapper.selectByConfigKey(configKey);
        if (config == null) {
            errors.add("配置不存在");
            result.put("valid", false);
            result.put("errors", errors);
            return result;
        }
        try {
            switch (config.getConfigType()) {
                case "number":
                    Double.parseDouble(configValue);
                    break;
                case "boolean":
                    if (!"true".equalsIgnoreCase(configValue) && !"false".equalsIgnoreCase(configValue)) {
                        errors.add("布尔值只能是 true 或 false");
                    }
                    break;
                case "integer":
                    Integer.parseInt(configValue);
                    break;
                case "json":
                    if (!configValue.trim().startsWith("{") && !configValue.trim().startsWith("[")) {
                        errors.add("JSON格式不正确");
                    }
                    break;
            }
        } catch (Exception e) {
            errors.add("配置值类型不匹配: " + e.getMessage());
        }
        if (StringUtils.hasText(config.getValidationRules())) {
            List<String> ruleErrors = validateWithCustomRules(configValue, config.getValidationRules());
            errors.addAll(ruleErrors);
        }
        result.put("valid", errors.isEmpty());
        result.put("errors", errors);
        result.put("message", errors.isEmpty() ? "验证通过" : "验证失败");
        return result;
    }

    @Override
    public List<AiConfig> getSensitiveConfigs() {
        return configMapper.selectSensitiveConfigs();
    }

    @Override
    public List<AiConfig> getEncryptedConfigs() {
        return configMapper.selectEncryptedConfigs();
    }

    @Override
    public List<AiConfig> getReadonlyConfigs() {
        return configMapper.selectReadonlyConfigs();
    }

    @Override
    public List<AiConfig> getRestartRequiredConfigs() {
        return configMapper.selectRestartRequiredConfigs();
    }

    @Override
    public boolean isConfigKeyExists(String configKey, Long excludeId) {
        Integer count = configMapper.countByConfigKey(configKey, excludeId);
        return count != null && count > 0;
    }

    @Override
    public List<String> getConfigGroups() {
        return configMapper.selectConfigGroups();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean clearConfigGroup(String configGroup) {
        int result = configMapper.clearConfigGroup(configGroup);
        if (result > 0) {
            log.info("清空配置分组成功: configGroup={}, count={}", configGroup, result);
        }
        return result > 0;
    }

    @Override
    public List<AiConfig> searchConfigs(String keyword) {
        return configMapper.selectByKeyword(keyword);
    }

    @Override
    public List<AiConfig> getRecentlyUpdatedConfigs(Integer limit) {
        return configMapper.selectRecentlyUpdated(limit != null ? limit : 20);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean resetConfigToDefault(String configKey) {
        AiConfig config = configMapper.selectByConfigKey(configKey);
        if (config == null || !StringUtils.hasText(config.getDefaultValue())) {
            return false;
        }
        return setConfig(configKey, config.getDefaultValue());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchResetConfigsToDefault(List<String> configKeys) {
        boolean allSuccess = true;
        for (String configKey : configKeys) {
            if (!resetConfigToDefault(configKey)) {
                allSuccess = false;
                log.warn("重置配置到默认值失败: configKey={}", configKey);
            }
        }
        return allSuccess;
    }

    @Override
    public Map<String, Object> exportConfigs(String configGroup) {
        Map<String, Object> exportData = new HashMap<>();
        List<AiConfig> configs;
        if (StringUtils.hasText(configGroup)) {
            configs = listConfigsByGroup(configGroup);
        } else {
            configs = listConfigs();
        }
        Map<String, Object> configMap = new HashMap<>();
        for (AiConfig config : configs) {
            if (config.isSensitiveConfig()) {
                continue;
            }
            Map<String, Object> configItem = new HashMap<>();
            configItem.put("value", decryptIfNeeded(config));
            configItem.put("type", config.getConfigType());
            configItem.put("description", config.getDescription());
            configItem.put("group", config.getConfigGroup());
            configMap.put(config.getConfigKey(), configItem);
        }
        exportData.put("configs", configMap);
        exportData.put("exportTime", LocalDateTime.now());
        exportData.put("environment", activeProfile);
        exportData.put("totalConfigs", configMap.size());
        return exportData;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> importConfigs(Map<String, Object> configData, boolean overwrite) {
        Map<String, Object> result = new HashMap<>();
        int successCount = 0;
        int errorCount = 0;
        List<String> errors = new ArrayList<>();
        @SuppressWarnings("unchecked")
        Map<String, Object> configs = (Map<String, Object>) configData.get("configs");
        if (configs == null) {
            result.put("success", false);
            result.put("message", "配置数据格式错误");
            return result;
        }
        for (Map.Entry<String, Object> entry : configs.entrySet()) {
            try {
                @SuppressWarnings("unchecked")
                Map<String, Object> configItem = (Map<String, Object>) entry.getValue();
                String configKey = entry.getKey();
                String value = (String) configItem.get("value");
                String type = (String) configItem.getOrDefault("type", "string");
                String description = (String) configItem.get("description");
                String group = (String) configItem.get("group");
                boolean exists = isConfigKeyExists(configKey, null);
                if (exists && !overwrite) {
                    errors.add("配置已存在且未覆盖: " + configKey);
                    errorCount++;
                    continue;
                }
                AiConfig config = new AiConfig();
                config.setConfigKey(configKey);
                config.setConfigValue(value);
                config.setConfigType(type);
                config.setDescription(description);
                config.setConfigGroup(group);
                config.setEnvironment(activeProfile);
                config.setStatus((short) 1);
                if (exists) {
                    config.setId(getConfigByConfigKey(configKey).getId());
                    updateConfig(config);
                } else {
                    createConfig(config);
                }
                successCount++;
            } catch (Exception e) {
                log.error("导入配置失败: configKey={}", entry.getKey(), e);
                errors.add("导入失败: " + entry.getKey() + " - " + e.getMessage());
                errorCount++;
            }
        }
        result.put("success", errorCount == 0);
        result.put("message", String.format("导入完成: 成功 %d 个, 失败 %d 个", successCount, errorCount));
        result.put("successCount", successCount);
        result.put("errorCount", errorCount);
        result.put("errors", errors);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean auditConfigChange(String configKey, String oldValue, String newValue,
                                     String changeReason, Long userId, String ipAddress) {
        try {
            AiConfig config = configMapper.selectByConfigKey(configKey);
            if (config == null) {
                log.warn("配置不存在，无法记录审计日志: configKey={}", configKey);
                return false;
            }
            if (ipAddress == null) {
                ipAddress = IpUtils.getClientIp();
            }
            String userAgent = getUserAgent();
            String changeType = "UPDATE";
            if (oldValue == null) {
                changeType = "CREATE";
            } else if (newValue == null) {
                changeType = "DELETE";
            }
            String maskedOldValue = config.isSensitiveConfig() ? maskSensitiveData(oldValue) : oldValue;
            String maskedNewValue = config.isSensitiveConfig() ? maskSensitiveData(newValue) : newValue;
            AiConfigChangeHistory history = AiConfigChangeHistory.builder()
                    .configId(config.getId())
                    .configKey(configKey)
                    .oldValue(maskedOldValue)
                    .newValue(maskedNewValue)
                    .changeReason(changeReason)
                    .changeType(changeType)
                    .userId(userId != null ? userId : SecurityUtils.getCurrentUserId())
                    .username(SecurityUtils.getCurrentUsername())
                    .ipAddress(ipAddress)
                    .userAgent(userAgent)
                    .configVersion(config.getVersion())
                    .changeTime(LocalDateTime.now())
                    .isSensitive(config.getIsSensitive())
                    .build();
            changeHistoryMapper.insert(history);
            log.info("配置变更审计记录成功: configKey={}, changeType={}, userId={}",
                    configKey, changeType, userId);
            return true;
        } catch (Exception e) {
            log.error("配置变更审计记录失败: configKey={}", configKey, e);
            return false;
        }
    }

    @Override
    public List<Map<String, Object>> getConfigChangeHistory(String configKey, Integer limit) {
        try {
            int queryLimit = limit != null && limit > 0 ? limit : 50;
            List<AiConfigChangeHistory> histories =
                    changeHistoryMapper.selectByConfigKey(configKey, queryLimit);
            return histories.stream().map(history -> {
                Map<String, Object> map = new HashMap<>();
                map.put("id", history.getId());
                map.put("configKey", history.getConfigKey());
                map.put("oldValue", history.getOldValue());
                map.put("newValue", history.getNewValue());
                map.put("changeReason", history.getChangeReason());
                map.put("changeType", history.getChangeType());
                map.put("userId", history.getUserId());
                map.put("username", history.getUsername());
                map.put("ipAddress", history.getIpAddress());
                map.put("changeTime", history.getChangeTime());
                map.put("configVersion", history.getConfigVersion());
                return map;
            }).toList();
        } catch (Exception e) {
            log.error("查询配置变更历史失败: configKey={}", configKey, e);
            return Collections.emptyList();
        }
    }

    private String decryptIfNeeded(AiConfig config) {
        if (config == null || !StringUtils.hasText(config.getConfigValue())) {
            return null;
        }
        if (config.isEncryptedConfig()) {
            try {
                return decrypt(config.getConfigValue());
            } catch (Exception e) {
                log.error("解密配置失败: configKey={}", config.getConfigKey(), e);
                return config.getConfigValue();
            }
        }
        return config.getConfigValue();
    }

    private String encrypt(String plainText) {
        try {
            return aesEncryptor.encrypt(plainText);
        } catch (Exception e) {
            log.error("艹，AES加密失败！plainText={}", maskSensitiveData(plainText), e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "配置加密失败");
        }
    }

    private String maskSensitiveData(String data) {
        if (data == null || data.length() <= 6) {
            return "***";
        }
        return data.substring(0, 3) + "***" + data.substring(data.length() - 3);
    }

    private String decrypt(String encryptedText) {
        try {
            return aesEncryptor.decrypt(encryptedText);
        } catch (Exception e) {
            log.error("艹，AES解密失败！这密文有问题吧！", e);
            return encryptedText;
        }
    }

    private AiConfig getConfigByConfigKey(String configKey) {
        return configMapper.selectByConfigKey(configKey);
    }

    private List<String> validateWithCustomRules(String value, String rules) {
        List<String> errors = new ArrayList<>();
        try {
            if (rules.contains("\"min\"")) {
                String minStr = extractJsonValue(rules, "min");
                if (minStr != null) {
                    try {
                        double minValue = Double.parseDouble(minStr);
                        if (Double.parseDouble(value) < minValue) {
                            errors.add("值不能小于" + minValue);
                        }
                    } catch (NumberFormatException e) {
                        errors.add("min规则的值或配置值不是有效的数字");
                    }
                }
            }
            if (rules.contains("\"max\"")) {
                String maxStr = extractJsonValue(rules, "max");
                if (maxStr != null) {
                    try {
                        double maxValue = Double.parseDouble(maxStr);
                        if (Double.parseDouble(value) > maxValue) {
                            errors.add("值不能大于" + maxValue);
                        }
                    } catch (NumberFormatException e) {
                        errors.add("max规则的值或配置值不是有效的数字");
                    }
                }
            }
            if (rules.contains("\"pattern\"")) {
                String pattern = extractJsonValue(rules, "pattern");
                if (pattern != null) {
                    pattern = pattern.replace("\\\\", "\\");
                    if (!Pattern.matches(pattern, value)) {
                        errors.add("值不符合正则表达式: " + pattern);
                    }
                }
            }
            if (rules.contains("\"enum\"")) {
                String enumStr = extractJsonValue(rules, "enum");
                if (enumStr != null) {
                    String[] enumValues = enumStr.replace("[", "")
                            .replace("]", "")
                            .replace("\"", "")
                            .split(",");
                    boolean found = false;
                    for (String enumValue : enumValues) {
                        if (enumValue.trim().equals(value)) {
                            found = true;
                            break;
                        }
                    }
                    if (!found) {
                        errors.add("值必须是以下之一: " + enumStr);
                    }
                }
            }
        } catch (Exception e) {
            log.error("自定义验证规则执行失败: rules={}", rules, e);
            errors.add("验证规则格式错误: " + e.getMessage());
        }
        return errors;
    }

    private String extractJsonValue(String json, String key) {
        try {
            // 艹！BaSui修复bug：特殊处理数组类型的值
            String pattern;
            String checkPattern = "\"" + key + "\"\\s*:\\s*(\\[)";
            if (json.matches(".*" + checkPattern + ".*")) {
                // 值是数组，提取完整数组
                pattern = "\"" + key + "\"\\s*:\\s*(\\[[^\\]]+\\])";
            } else {
                // 值不是数组
                pattern = "\"" + key + "\"\\s*:\\s*([^,}]+)";
            }

            java.util.regex.Pattern p = java.util.regex.Pattern.compile(pattern);
            java.util.regex.Matcher m = p.matcher(json);
            if (m.find()) {
                String value = m.group(1).trim();
                if (value.startsWith("\"") && value.endsWith("\"")) {
                    value = value.substring(1, value.length() - 1);
                }
                return value;
            }
        } catch (Exception e) {
            log.warn("提取JSON值失败: key={}", key, e);
        }
        return null;
    }

    private String getUserAgent() {
        try {
            ServletRequestAttributes attributes =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                return request.getHeader("User-Agent");
            }
        } catch (Exception e) {
            log.warn("获取User-Agent失败", e);
        }
        return "unknown";
    }
}