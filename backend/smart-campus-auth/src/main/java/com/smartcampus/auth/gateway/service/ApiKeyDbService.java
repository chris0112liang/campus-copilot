package com.smartcampus.auth.gateway.service;

import java.util.Set;

public interface ApiKeyDbService {
    boolean validateApiKey(String apiKey, String apiSecret);
    String findSecretByApiKey(String apiKey);
    String findAppIdByApiKey(String apiKey);
    Set<String> permissionsByAppId(String appId);
    /** 在宽限期内返回旧密钥（若存在且仍有效），否则返回null */
    String findPreviousSecretWithinGrace(String apiKey);

    // Admin operations
    boolean createOrUpdate(String apiKey, String appId, String appName, String apiSecret, String status, String permissionsJson, Integer perMinuteLimit);
    /** 重载：支持设置有效期 */
    boolean createOrUpdate(String apiKey, String appId, String appName, String apiSecret, String status, String permissionsJson, Integer perMinuteLimit,
                           java.time.LocalDateTime validFrom, java.time.LocalDateTime validTo);
    boolean softDelete(String apiKey);

    /** 轮换密钥：生成新密钥或设置外部引用（不返回明文） */
    boolean rotateSecret(String apiKey, String newSecret, String newSecretRef);
}
