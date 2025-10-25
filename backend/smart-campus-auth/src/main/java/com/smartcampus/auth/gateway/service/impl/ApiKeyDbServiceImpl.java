package com.smartcampus.auth.gateway.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartcampus.auth.gateway.entity.ApiKeyEntity;
import com.smartcampus.auth.gateway.entity.ApiPermissionEntity;
import com.smartcampus.auth.gateway.mapper.ApiKeyMapper;
import com.smartcampus.auth.gateway.mapper.ApiPermissionMapper;
import com.smartcampus.auth.gateway.service.ApiKeyDbService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ApiKeyDbServiceImpl implements ApiKeyDbService {

    private final ApiKeyMapper apiKeyMapper;
    private final ApiPermissionMapper permissionMapper;
    @Autowired(required = false)
    private com.smartcampus.auth.secret.SecretsProvider secretsProvider;
    @Autowired(required = false)
    private com.smartcampus.auth.config.GatewaySecurityProperties properties;

    @Override
    public boolean validateApiKey(String apiKey, String apiSecret) {
        if (!StringUtils.hasText(apiKey) || !StringUtils.hasText(apiSecret)) return false;
        ApiKeyEntity e = getApiKey(apiKey);
        if (e == null || !"ACTIVE".equalsIgnoreCase(e.getStatus())) return false;
        if (!isWithinValidity(e)) return false;
        String cur = resolveSecret(e.getApiSecretRef(), e.getApiSecret());
        if (apiSecret.equals(cur)) return true;
        String prev = findPreviousSecretWithinGrace(apiKey);
        return prev != null && apiSecret.equals(prev);
    }

    @Override
    public String findSecretByApiKey(String apiKey) {
        ApiKeyEntity e = getApiKey(apiKey);
        if (e == null || !"ACTIVE".equalsIgnoreCase(e.getStatus())) return null;
        if (!isWithinValidity(e)) return null;
        return resolveSecret(e.getApiSecretRef(), e.getApiSecret());
    }

    @Override
    public String findPreviousSecretWithinGrace(String apiKey) {
        ApiKeyEntity e = getApiKey(apiKey);
        if (e == null) return null;
        // 若设置了旧密钥有效截止时间，且未过期才返回
        if (e.getPrevSecretValidTo() != null && LocalDateTime.now().isBefore(e.getPrevSecretValidTo())) {
            String v = resolveSecret(e.getPreviousApiSecretRef(), e.getPreviousApiSecret());
            return StringUtils.hasText(v) ? v : null;
        }
        return null;
    }

    @Override
    public String findAppIdByApiKey(String apiKey) {
        ApiKeyEntity entity = getApiKey(apiKey);
        return entity == null ? null : entity.getAppId();
    }

    @Override
    public Set<String> permissionsByAppId(String appId) {
        if (!StringUtils.hasText(appId)) return Collections.emptySet();
        List<ApiPermissionEntity> list = permissionMapper.selectList(new LambdaQueryWrapper<ApiPermissionEntity>()
                .eq(ApiPermissionEntity::getAppId, appId)
                .eq(ApiPermissionEntity::getDeleted, (short)0));
        if (list != null && !list.isEmpty()) {
            Set<String> set = new HashSet<>();
            for (ApiPermissionEntity p : list) set.add(p.getPermission());
            return set;
        }
        // 回退：读取 gateway_api_key.permissions(JSON 数组)
        ApiKeyEntity entity = apiKeyMapper.selectOne(new LambdaQueryWrapper<ApiKeyEntity>()
                .eq(ApiKeyEntity::getAppId, appId)
                .eq(ApiKeyEntity::getDeleted, (short)0));
        if (entity == null || !StringUtils.hasText(entity.getPermissions())) return Collections.emptySet();
        try {
            List<String> arr = JSON.parseArray(entity.getPermissions(), String.class);
            return new HashSet<>(arr);
        } catch (Exception ignore) {
            return Collections.emptySet();
        }
    }

    @Cacheable(value = "gateway:apiKey", key = "#apiKey")
    public ApiKeyEntity getApiKey(String apiKey) {
        return apiKeyMapper.selectOne(new LambdaQueryWrapper<ApiKeyEntity>()
                .eq(ApiKeyEntity::getApiKey, apiKey)
                .eq(ApiKeyEntity::getDeleted, (short)0));
    }

    @Override
    @CacheEvict(value = "gateway:apiKey", key = "#apiKey")
    public boolean createOrUpdate(String apiKey, String appId, String appName, String apiSecret, String status, String permissionsJson, Integer perMinuteLimit) {
        return createOrUpdate(apiKey, appId, appName, apiSecret, status, permissionsJson, perMinuteLimit, null, null);
    }

    @Override
    @CacheEvict(value = "gateway:apiKey", key = "#apiKey")
    public boolean createOrUpdate(String apiKey, String appId, String appName, String apiSecret, String status, String permissionsJson, Integer perMinuteLimit,
                                  LocalDateTime validFrom, LocalDateTime validTo) {
        ApiKeyEntity exist = apiKeyMapper.selectOne(new LambdaQueryWrapper<ApiKeyEntity>()
                .eq(ApiKeyEntity::getApiKey, apiKey));
        if (exist == null) {
            ApiKeyEntity e = new ApiKeyEntity();
            e.setId(System.nanoTime()); // 简单主键生成；实际由雪花算法填充
            e.setApiKey(apiKey);
            e.setAppId(appId);
            e.setAppName(appName);
            e.setApiSecret(apiSecret);
            e.setStatus(status);
            e.setPermissions(permissionsJson);
            e.setRateLimit(perMinuteLimit);
            e.setValidFrom(validFrom);
            e.setValidTo(validTo);
            e.setDeleted((short)0);
            return apiKeyMapper.insert(e) > 0;
        } else {
            exist.setAppId(appId);
            exist.setAppName(appName);
            if (StringUtils.hasText(apiSecret)) exist.setApiSecret(apiSecret);
            if (StringUtils.hasText(status)) exist.setStatus(status);
            if (permissionsJson != null) exist.setPermissions(permissionsJson);
            if (perMinuteLimit != null) exist.setRateLimit(perMinuteLimit);
            if (validFrom != null) exist.setValidFrom(validFrom);
            if (validTo != null) exist.setValidTo(validTo);
            return apiKeyMapper.updateById(exist) > 0;
        }
    }

    @Override
    @CacheEvict(value = "gateway:apiKey", key = "#apiKey")
    public boolean softDelete(String apiKey) {
        ApiKeyEntity exist = apiKeyMapper.selectOne(new LambdaQueryWrapper<ApiKeyEntity>()
                .eq(ApiKeyEntity::getApiKey, apiKey));
        if (exist == null) return true;
        exist.setDeleted((short)1);
        return apiKeyMapper.updateById(exist) > 0;
    }

    @Override
    @CacheEvict(value = "gateway:apiKey", key = "#apiKey")
    public boolean rotateSecret(String apiKey, String newSecret, String newSecretRef) {
        ApiKeyEntity exist = apiKeyMapper.selectOne(new LambdaQueryWrapper<ApiKeyEntity>()
                .eq(ApiKeyEntity::getApiKey, apiKey)
                .eq(ApiKeyEntity::getDeleted, (short)0));
        if (exist == null) return false;
        // 保存旧密钥至 previous 字段，并设置旧密钥有效期
        exist.setPreviousApiSecretRef(exist.getApiSecretRef());
        exist.setPreviousApiSecret(exist.getApiSecret());
        int grace = properties != null && properties.getRotation() != null ? properties.getRotation().getGraceSeconds() : 300;
        exist.setPrevSecretValidTo(LocalDateTime.now().plusSeconds(grace));

        // 写入新密钥（ref 优先）
        if (StringUtils.hasText(newSecretRef)) {
            exist.setApiSecretRef(newSecretRef);
            exist.setApiSecret(null);
        } else if (StringUtils.hasText(newSecret)) {
            if (secretsProvider != null) {
                try {
                    String ref = "gateway/api-keys/" + apiKey;
                    if (secretsProvider.store(ref, newSecret)) {
                        exist.setApiSecretRef(ref);
                        exist.setApiSecret(null);
                    } else {
                        exist.setApiSecret(newSecret);
                        exist.setApiSecretRef(null);
                    }
                } catch (Throwable ignore) {
                    exist.setApiSecret(newSecret);
                    exist.setApiSecretRef(null);
                }
            } else {
                exist.setApiSecret(newSecret);
                exist.setApiSecretRef(null);
            }
        } else {
            return false;
        }
        return apiKeyMapper.updateById(exist) > 0;
    }

    private boolean isWithinValidity(ApiKeyEntity e) {
        LocalDateTime now = LocalDateTime.now();
        if (e.getValidFrom() != null && now.isBefore(e.getValidFrom())) return false;
        if (e.getValidTo() != null && now.isAfter(e.getValidTo())) return false;
        if (e.getExpiredAt() != null && now.isAfter(e.getExpiredAt())) return false;
        return true;
    }

    private String resolveSecret(String ref, String plain) {
        if (StringUtils.hasText(ref) && secretsProvider != null) {
            try { return secretsProvider.get(ref); } catch (Exception ignore) { }
        }
        return plain;
    }
}
