package com.smartcampus.auth.service.impl;

import com.smartcampus.auth.service.PasswordPolicyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 密码策略服务实现
 *
 * @author BaSui
 * @date 2025-10-16
 * @description 实现密码强度验证、有效期管理、历史记录管理
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class PasswordPolicyServiceImpl implements PasswordPolicyService {

    private final StringRedisTemplate redisTemplate;

    // Redis Key前缀
    private static final String PWD_HISTORY_PREFIX = "pwd:history:";
    private static final String PWD_LAST_CHANGE_PREFIX = "pwd:last_change:";
    private static final String PWD_INITIAL_PREFIX = "pwd:initial:";

    // 密码策略配置
    @Value("${auth.password.min-length:8}")
    private int minLength;

    @Value("${auth.password.max-length:32}")
    private int maxLength;

    @Value("${auth.password.require-uppercase:true}")
    private boolean requireUppercase;

    @Value("${auth.password.require-lowercase:true}")
    private boolean requireLowercase;

    @Value("${auth.password.require-digit:true}")
    private boolean requireDigit;

    @Value("${auth.password.require-special:true}")
    private boolean requireSpecial;

    @Value("${auth.password.expiry-days:90}")
    private int expiryDays;

    @Value("${auth.password.history-count:5}")
    private int historyCount;

    // 常用弱密码列表
    private static final List<String> WEAK_PASSWORDS = Arrays.asList(
        "password", "123456", "12345678", "qwerty", "abc123",
        "monkey", "1234567", "letmein", "trustno1", "dragon",
        "baseball", "iloveyou", "master", "sunshine", "ashley",
        "bailey", "shadow", "superman", "qazwsx", "michael",
        "football", "admin", "admin123", "root", "toor"
    );

    // 正则表达式
    private static final Pattern UPPERCASE_PATTERN = Pattern.compile("[A-Z]");
    private static final Pattern LOWERCASE_PATTERN = Pattern.compile("[a-z]");
    private static final Pattern DIGIT_PATTERN = Pattern.compile("\\d");
    private static final Pattern SPECIAL_PATTERN = Pattern.compile("[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?]");

    @Override
    public ValidationResult validatePassword(String password) {
        List<String> errors = new ArrayList<>();

        if (password == null || password.isEmpty()) {
            errors.add("密码不能为空");
            return ValidationResult.failure(errors);
        }

        // 1. 检查长度
        if (password.length() < minLength) {
            errors.add("密码长度必须至少" + minLength + "个字符");
        }

        if (password.length() > maxLength) {
            errors.add("密码长度不能超过" + maxLength + "个字符");
        }

        // 2. 检查大写字母
        if (requireUppercase && !UPPERCASE_PATTERN.matcher(password).find()) {
            errors.add("密码必须包含至少一个大写字母");
        }

        // 3. 检查小写字母
        if (requireLowercase && !LOWERCASE_PATTERN.matcher(password).find()) {
            errors.add("密码必须包含至少一个小写字母");
        }

        // 4. 检查数字
        if (requireDigit && !DIGIT_PATTERN.matcher(password).find()) {
            errors.add("密码必须包含至少一个数字");
        }

        // 5. 检查特殊字符
        if (requireSpecial && !SPECIAL_PATTERN.matcher(password).find()) {
            errors.add("密码必须包含至少一个特殊字符");
        }

        // 6. 检查连续字符
        if (hasConsecutiveChars(password)) {
            errors.add("密码不能包含3个或以上连续的字符");
        }

        // 7. 检查常用弱密码
        if (isWeakPassword(password)) {
            errors.add("密码过于简单，请使用更复杂的密码");
        }

        return errors.isEmpty() ? ValidationResult.success() : ValidationResult.failure(errors);
    }

    @Override
    public PasswordStrength evaluatePasswordStrength(String password) {
        if (password == null || password.isEmpty()) {
            return PasswordStrength.WEAK;
        }

        int score = 0;

        // 长度评分
        if (password.length() >= 8) score++;
        if (password.length() >= 12) score++;
        if (password.length() >= 16) score++;

        // 字符类型评分
        if (UPPERCASE_PATTERN.matcher(password).find()) score++;
        if (LOWERCASE_PATTERN.matcher(password).find()) score++;
        if (DIGIT_PATTERN.matcher(password).find()) score++;
        if (SPECIAL_PATTERN.matcher(password).find()) score++;

        // 多样性评分
        long distinctChars = password.chars().distinct().count();
        if (distinctChars >= password.length() * 0.7) score++;

        // 根据总分判断强度
        if (score <= 3) return PasswordStrength.WEAK;
        if (score <= 5) return PasswordStrength.MEDIUM;
        if (score <= 7) return PasswordStrength.STRONG;
        return PasswordStrength.VERY_STRONG;
    }

    @Override
    public void savePasswordHistory(Long userId, String passwordHash) {
        String key = PWD_HISTORY_PREFIX + userId + ":" + System.currentTimeMillis();
        // 保存365天（历史记录保留时间）
        redisTemplate.opsForValue().set(key, passwordHash, Duration.ofDays(365));
        log.debug("保存密码历史记录: userId={}", userId);
    }

    @Override
    public boolean isPasswordInHistory(Long userId, String passwordHash) {
        String pattern = PWD_HISTORY_PREFIX + userId + ":*";
        var keys = redisTemplate.keys(pattern);
        
        if (keys == null || keys.isEmpty()) {
            return false;
        }

        // 只检查最近N个历史记录
        int checkCount = Math.min(keys.size(), historyCount);
        List<String> keyList = new ArrayList<>(keys);
        keyList.sort((a, b) -> b.compareTo(a)); // 按时间戳降序排序

        for (int i = 0; i < checkCount; i++) {
            String historicalHash = redisTemplate.opsForValue().get(keyList.get(i));
            if (passwordHash.equals(historicalHash)) {
                log.debug("密码在历史记录中: userId={}", userId);
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean isPasswordExpired(Long userId) {
        String key = PWD_LAST_CHANGE_PREFIX + userId;
        String lastChangeTime = redisTemplate.opsForValue().get(key);

        if (lastChangeTime == null) {
            // 从未修改过密码，视为已过期
            return true;
        }

        try {
            long lastChange = Long.parseLong(lastChangeTime);
            long now = System.currentTimeMillis();
            long daysPassed = (now - lastChange) / (24 * 60 * 60 * 1000L);

            return daysPassed >= expiryDays;
        } catch (NumberFormatException e) {
            log.error("解析密码修改时间失败: userId={}", userId, e);
            return true;
        }
    }

    @Override
    public int getPasswordRemainingDays(Long userId) {
        String key = PWD_LAST_CHANGE_PREFIX + userId;
        String lastChangeTime = redisTemplate.opsForValue().get(key);

        if (lastChangeTime == null) {
            return 0; // 从未修改过
        }

        try {
            long lastChange = Long.parseLong(lastChangeTime);
            long now = System.currentTimeMillis();
            long daysPassed = (now - lastChange) / (24 * 60 * 60 * 1000L);

            return (int) (expiryDays - daysPassed);
        } catch (NumberFormatException e) {
            log.error("解析密码修改时间失败: userId={}", userId, e);
            return 0;
        }
    }

    @Override
    public void updatePasswordChangeTime(Long userId) {
        String key = PWD_LAST_CHANGE_PREFIX + userId;
        String currentTime = String.valueOf(System.currentTimeMillis());
        // 永久保存（或根据需求设置较长的过期时间）
        redisTemplate.opsForValue().set(key, currentTime, Duration.ofDays(365));
        log.debug("更新密码修改时间: userId={}", userId);
    }

    @Override
    public void markAsInitialPassword(Long userId) {
        String key = PWD_INITIAL_PREFIX + userId;
        redisTemplate.opsForValue().set(key, "true", Duration.ofDays(365));
        log.debug("标记为初始密码: userId={}", userId);
    }

    @Override
    public boolean isInitialPassword(Long userId) {
        String key = PWD_INITIAL_PREFIX + userId;
        String value = redisTemplate.opsForValue().get(key);
        return "true".equals(value);
    }

    @Override
    public void clearInitialPasswordFlag(Long userId) {
        String key = PWD_INITIAL_PREFIX + userId;
        redisTemplate.delete(key);
        log.debug("清除初始密码标记: userId={}", userId);
    }

    /**
     * 检查是否包含连续字符（3个或以上）
     */
    private boolean hasConsecutiveChars(String password) {
        for (int i = 0; i < password.length() - 2; i++) {
            char c1 = password.charAt(i);
            char c2 = password.charAt(i + 1);
            char c3 = password.charAt(i + 2);

            // 检查递增序列 (如: abc, 123)
            if (c2 == c1 + 1 && c3 == c2 + 1) {
                return true;
            }

            // 检查递减序列 (如: cba, 321)
            if (c2 == c1 - 1 && c3 == c2 - 1) {
                return true;
            }
        }
        return false;
    }

    /**
     * 检查是否为常用弱密码
     */
    private boolean isWeakPassword(String password) {
        String lowerPassword = password.toLowerCase();
        return WEAK_PASSWORDS.stream()
            .anyMatch(weakPwd -> lowerPassword.contains(weakPwd));
    }
}
