package com.smartcampus.system.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.system.entity.SystemConfig;
import com.smartcampus.system.mapper.SystemConfigMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;

/**
 * 系统配置服务
 * 
 * <p>动态配置中心核心服务，提供：
 * <ul>
 *   <li>热更新配置（Redis缓存 + 缓存刷新）</li>
 *   <li>多环境隔离（dev/test/prod）</li>
 *   <li>敏感配置加密（自动加密解密）</li>
 *   <li>配置版本管理（自动创建版本快照）</li>
 *   <li>完整审计追踪（记录所有变更）</li>
 * </ul>
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SystemConfigService extends ServiceImpl<SystemConfigMapper, SystemConfig> {

    private final SystemConfigMapper configMapper;
    private final SystemConfigVersionService versionService;
    private final SystemConfigAuditService auditService;
    private final ConfigEncryptionService encryptionService;
    private final RedisTemplate<String, String> redisTemplate;

    private static final String CACHE_PREFIX = "config:";
    private static final Duration CACHE_TTL = Duration.ofHours(1);

    /**
     * 获取配置值（自动解密、缓存）
     *
     * @param configKey   配置键
     * @param environment 环境
     * @return 配置值
     */
    public String getConfigValue(String configKey, String environment) {
        // 1. 尝试从缓存获取
        String cacheKey = buildCacheKey(configKey, environment);
        String cachedValue = redisTemplate.opsForValue().get(cacheKey);
        if (cachedValue != null) {
            log.debug("配置命中缓存: {}", cacheKey);
            return cachedValue;
        }

        // 2. 从数据库查询
        SystemConfig config = getByKeyAndEnv(configKey, environment);
        if (config == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, 
                "配置不存在: " + configKey + " [" + environment + "]");
        }

        // 3. 解密（如果需要）
        String value = config.getIsEncrypted() 
            ? encryptionService.decrypt(config.getConfigValue())
            : config.getConfigValue();

        // 4. 写入缓存
        if (config.getIsHotReload()) {
            redisTemplate.opsForValue().set(cacheKey, value, CACHE_TTL);
            log.debug("配置已缓存: {}", cacheKey);
        }

        return value;
    }

    /**
     * 创建配置（自动创建版本和审计）
     *
     * @param config       配置对象
     * @param operatorId   操作人ID
     * @param operatorName 操作人姓名
     * @param changeReason 变更原因
     * @param ipAddress    操作IP
     * @param userAgent    浏览器信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void createConfig(SystemConfig config, Long operatorId, 
                            String operatorName, String changeReason,
                            String ipAddress, String userAgent) {
        // 1. 检查是否已存在
        SystemConfig existing = getByKeyAndEnv(config.getConfigKey(), config.getEnvironment());
        if (existing != null) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, 
                "配置已存在: " + config.getConfigKey());
        }

        // 2. 加密（如果需要）
        if (config.getIsEncrypted()) {
            String encrypted = encryptionService.encrypt(config.getConfigValue());
            config.setConfigValue(encrypted);
        }

        // 3. 保存配置
        config.setVersion(1);
        config.setCreatedBy(operatorId);
        configMapper.insert(config);

        // 4. 创建版本快照
        versionService.createVersion(config, changeReason, operatorId);

        // 5. 记录审计
        auditService.recordAudit(config.getConfigId(), "CREATE",
            null, config.getConfigValue(), changeReason, operatorId,
            operatorName, ipAddress, userAgent);

        log.info("配置已创建: {} [{}]", config.getConfigKey(), config.getEnvironment());
    }

    /**
     * 更新配置（自动创建版本和审计）
     *
     * @param configKey    配置键
     * @param newValue     新值
     * @param environment  环境
     * @param operatorId   操作人ID
     * @param operatorName 操作人姓名
     * @param changeReason 变更原因
     * @param ipAddress    操作IP
     * @param userAgent    浏览器信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateConfig(String configKey, String newValue, 
                            String environment, Long operatorId,
                            String operatorName, String changeReason,
                            String ipAddress, String userAgent) {
        for (int attempt = 0; attempt < 5; attempt++) {
            // 1. 查询最新配置
            SystemConfig config = getByKeyAndEnv(configKey, environment);
            if (config == null) {
                throw new BusinessException(ErrorCode.NOT_FOUND, 
                    "配置不存在: " + configKey);
            }

            String oldValue = config.getConfigValue();

            // 2. 加密新值（如果需要）
            String persistedValue = config.getIsEncrypted()
                ? encryptionService.encrypt(newValue)
                : newValue;

            // 3. 尝试使用乐观锁更新配置
            int rows = configMapper.updateValueWithOptimisticLock(
                config.getConfigId(), persistedValue, operatorId, config.getVersion());

            if (rows == 0) {
                // 版本冲突，重试
                log.debug("配置更新检测到并发冲突，准备重试: {} [{}] attempt={}",
                    configKey, environment, attempt + 1);
                continue;
            }

            // 4. 查询最新配置状态
            SystemConfig updatedConfig = configMapper.selectById(config.getConfigId());

            // 5. 创建版本快照
            versionService.createVersion(updatedConfig, changeReason, operatorId);

            // 6. 记录审计
            auditService.recordAudit(updatedConfig.getConfigId(), "UPDATE",
                oldValue, persistedValue, changeReason, operatorId,
                operatorName, ipAddress, userAgent);

            // 7. 刷新缓存（实现热更新）
            refreshCache(configKey, environment);

            log.info("配置已更新: {} [{}] v{}", configKey, environment, updatedConfig.getVersion());
            return;
        }

        throw new BusinessException(ErrorCode.BUSINESS_ERROR,
            "配置更新失败，重试次数耗尽: " + configKey);
    }

    /**
     * 刷新缓存
     *
     * @param configKey   配置键
     * @param environment 环境
     */
    public void refreshCache(String configKey, String environment) {
        String cacheKey = buildCacheKey(configKey, environment);
        redisTemplate.delete(cacheKey);
        log.info("配置缓存已刷新: {}", cacheKey);
    }

    /**
     * 根据配置键和环境查询配置
     *
     * @param configKey   配置键
     * @param environment 环境
     * @return 配置对象
     */
    public SystemConfig getByKeyAndEnv(String configKey, String environment) {
        return configMapper.selectByKeyAndEnv(configKey, environment);
    }

    /**
     * 构建缓存键
     */
    private String buildCacheKey(String configKey, String environment) {
        return CACHE_PREFIX + environment + ":" + configKey;
    }
}
