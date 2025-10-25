package com.smartcampus.auth.service.impl;

import com.smartcampus.auth.service.MfaService;
import com.warrenstrange.googleauth.GoogleAuthenticator;
import com.warrenstrange.googleauth.GoogleAuthenticatorKey;
import com.warrenstrange.googleauth.GoogleAuthenticatorQRGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * MFA多因素认证服务实现
 *
 * @author BaSui
 * @date 2025-10-16
 * @description 基于Google Authenticator实现TOTP多因素认证
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class MfaServiceImpl implements MfaService {

    private final StringRedisTemplate redisTemplate;
    private final GoogleAuthenticator googleAuthenticator = new GoogleAuthenticator();

    // Redis Key前缀
    private static final String MFA_SECRET_PREFIX = "mfa:secret:";
    private static final String MFA_BACKUP_PREFIX = "mfa:backup:";

    @Override
    public String generateTotpSecret() {
        GoogleAuthenticatorKey key = googleAuthenticator.createCredentials();
        return key.getKey();
    }

    @Override
    public String generateTotpQrCodeUrl(String username, String secret, String issuer) {
        return GoogleAuthenticatorQRGenerator.getOtpAuthTotpURL(issuer, username, 
            new GoogleAuthenticatorKey.Builder(secret).build());
    }

    @Override
    public String generateCurrentTotp(String secret) {
        int code = googleAuthenticator.getTotpPassword(secret);
        return String.format("%06d", code);
    }

    @Override
    public boolean verifyTotp(String secret, String code) {
        try {
            int codeInt = Integer.parseInt(code);
            return googleAuthenticator.authorize(secret, codeInt);
        } catch (NumberFormatException e) {
            log.warn("无效的TOTP验证码格式: {}", code);
            return false;
        }
    }

    @Override
    public void enableMfa(Long userId, String secret) {
        String key = MFA_SECRET_PREFIX + userId;
        // 永久保存（或设置较长的过期时间）
        redisTemplate.opsForValue().set(key, secret, Duration.ofDays(3650));
        log.info("用户{}启用MFA", userId);
    }

    @Override
    public void disableMfa(Long userId) {
        String secretKey = MFA_SECRET_PREFIX + userId;
        String backupPattern = MFA_BACKUP_PREFIX + userId + ":*";
        
        redisTemplate.delete(secretKey);
        
        // 删除所有备用码
        Set<String> backupKeys = redisTemplate.keys(backupPattern);
        if (backupKeys != null && !backupKeys.isEmpty()) {
            redisTemplate.delete(backupKeys);
        }
        
        log.info("用户{}禁用MFA", userId);
    }

    @Override
    public boolean isMfaEnabled(Long userId) {
        String key = MFA_SECRET_PREFIX + userId;
        String secret = redisTemplate.opsForValue().get(key);
        return secret != null && !secret.isEmpty();
    }

    @Override
    public String getMfaSecret(Long userId) {
        String key = MFA_SECRET_PREFIX + userId;
        return redisTemplate.opsForValue().get(key);
    }

    @Override
    public List<String> generateBackupCodes(Long userId, int count) {
        List<String> backupCodes = new ArrayList<>();
        SecureRandom random = new SecureRandom();
        
        // 先删除旧的备用码
        String backupPattern = MFA_BACKUP_PREFIX + userId + ":*";
        Set<String> oldKeys = redisTemplate.keys(backupPattern);
        if (oldKeys != null && !oldKeys.isEmpty()) {
            redisTemplate.delete(oldKeys);
        }
        
        // 生成新的备用码
        for (int i = 0; i < count; i++) {
            // 生成8位数字备用码
            int code = 10000000 + random.nextInt(90000000);
            String backupCode = String.valueOf(code);
            backupCodes.add(backupCode);
            
            // 保存到Redis
            String key = MFA_BACKUP_PREFIX + userId + ":" + backupCode;
            redisTemplate.opsForValue().set(key, "unused", Duration.ofDays(365));
        }
        
        log.info("为用户{}生成{}个备用码", userId, count);
        return backupCodes;
    }

    @Override
    public boolean verifyBackupCode(Long userId, String code) {
        String key = MFA_BACKUP_PREFIX + userId + ":" + code;
        String status = redisTemplate.opsForValue().get(key);
        
        if (status == null) {
            log.debug("备用码不存在: userId={}, code={}", userId, code);
            return false;
        }
        
        if ("used".equals(status)) {
            log.debug("备用码已使用: userId={}, code={}", userId, code);
            return false;
        }
        
        // 标记为已使用
        redisTemplate.opsForValue().set(key, "used", Duration.ofDays(365));
        log.info("用户{}使用备用码", userId);
        return true;
    }

    @Override
    public int getRemainingBackupCodesCount(Long userId) {
        String backupPattern = MFA_BACKUP_PREFIX + userId + ":*";
        Set<String> keys = redisTemplate.keys(backupPattern);
        
        if (keys == null || keys.isEmpty()) {
            return 0;
        }
        
        int count = 0;
        for (String key : keys) {
            String status = redisTemplate.opsForValue().get(key);
            if ("unused".equals(status)) {
                count++;
            }
        }
        
        return count;
    }
}
