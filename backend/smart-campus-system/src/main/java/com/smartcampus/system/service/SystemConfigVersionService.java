package com.smartcampus.system.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.system.entity.SystemConfig;
import com.smartcampus.system.entity.SystemConfigVersion;
import com.smartcampus.system.mapper.SystemConfigMapper;
import com.smartcampus.system.mapper.SystemConfigVersionMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 配置版本服务
 * 
 * <p>管理配置的版本历史，支持回滚：
 * <ul>
 *   <li>创建配置版本快照</li>
 *   <li>查询版本历史</li>
 *   <li>回滚到指定版本</li>
 * </ul>
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SystemConfigVersionService extends ServiceImpl<SystemConfigVersionMapper, SystemConfigVersion> {

    private final SystemConfigVersionMapper versionMapper;
    private final SystemConfigMapper configMapper;
    private final SystemConfigAuditService auditService;
    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * 创建版本快照
     *
     * @param config       配置对象
     * @param changeReason 变更原因
     * @param operatorId   操作人ID
     * @return 版本对象
     */
    public SystemConfigVersion createVersion(SystemConfig config, 
                                              String changeReason, 
                                              Long operatorId) {
        SystemConfigVersion version = new SystemConfigVersion();
        version.setConfigId(config.getConfigId());
        version.setVersionNumber(config.getVersion());
        version.setConfigValue(config.getConfigValue());
        version.setChangeReason(changeReason);
        version.setCreatedBy(operatorId);

        versionMapper.insert(version);

        log.info("配置版本已创建: configId={}, version={}", 
                config.getConfigId(), config.getVersion());

        return version;
    }

    /**
     * 查询版本历史（按版本号降序）
     *
     * @param configId 配置ID
     * @return 版本列表
     */
    public List<SystemConfigVersion> getVersionHistory(Long configId) {
        return versionMapper.selectByConfigId(configId);
    }

    /**
     * 回滚到指定版本
     *
     * @param configId      配置ID
     * @param versionNumber 目标版本号
     * @param operatorId    操作人ID
     * @param reason        回滚原因
     * @return 回滚后的配置
     */
    @Transactional(rollbackFor = Exception.class)
    public SystemConfig rollbackToVersion(Long configId, 
                                          int versionNumber, 
                                          Long operatorId,
                                          String reason) {
        // 1. 查询目标版本
        SystemConfigVersion targetVersion = versionMapper
            .selectByConfigIdAndVersion(configId, versionNumber);
        
        if (targetVersion == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, 
                "版本不存在: " + versionNumber);
        }

        for (int attempt = 0; attempt < 5; attempt++) {
            // 2. 查询当前配置
            SystemConfig currentConfig = configMapper.selectById(configId);
            if (currentConfig == null) {
                throw new BusinessException(ErrorCode.NOT_FOUND, 
                    "配置不存在: " + configId);
            }

            String oldValue = currentConfig.getConfigValue();

            // 3. 乐观锁更新为目标版本值
            int rows = configMapper.updateValueWithOptimisticLock(
                configId, targetVersion.getConfigValue(), operatorId, currentConfig.getVersion());

            if (rows == 0) {
                log.debug("配置回滚检测到并发冲突，准备重试: configId={} version={} attempt={}", 
                    configId, currentConfig.getVersion(), attempt + 1);
                continue;
            }

            // 4. 重新查询最新配置
            SystemConfig updatedConfig = configMapper.selectById(configId);

            // 5. 刷新缓存（确保读取到最新值）
            String cacheKey = "config:" + updatedConfig.getEnvironment() + ":" + updatedConfig.getConfigKey();
            redisTemplate.delete(cacheKey);
            log.info("配置缓存已刷新: {}", cacheKey);

            // 6. 创建新版本（回滚也是一个版本）
            createVersion(updatedConfig, 
                "回滚到版本" + versionNumber + ": " + reason, 
                operatorId);

            // 7. 记录审计日志
            auditService.recordAudit(configId, "ROLLBACK", 
                oldValue, updatedConfig.getConfigValue(), 
                reason, operatorId, null, null, null);

            log.info("配置已回滚: configId={}, from version {} to {}", 
                    configId, updatedConfig.getVersion() - 1, versionNumber);

            return updatedConfig;
        }

        throw new BusinessException(ErrorCode.BUSINESS_ERROR, 
            "配置回滚失败，重试次数耗尽: " + configId);
    }
}
