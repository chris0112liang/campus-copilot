package com.smartcampus.auth.service;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

/**
 * 密码策略服务
 *
 * @author BaSui
 * @date 2025-10-16
 * @description 管理密码策略，包括密码强度、有效期、历史记录
 */
public interface PasswordPolicyService {

    /**
     * 验证密码是否符合策略要求
     *
     * @param password 明文密码
     * @return 验证结果
     */
    ValidationResult validatePassword(String password);

    /**
     * 评估密码强度
     *
     * @param password 明文密码
     * @return 密码强度等级
     */
    PasswordStrength evaluatePasswordStrength(String password);

    /**
     * 保存密码历史记录
     *
     * @param userId 用户ID
     * @param passwordHash 密码哈希值
     */
    void savePasswordHistory(Long userId, String passwordHash);

    /**
     * 检查密码是否在历史记录中
     *
     * @param userId 用户ID
     * @param passwordHash 密码哈希值
     * @return 是否在历史记录中
     */
    boolean isPasswordInHistory(Long userId, String passwordHash);

    /**
     * 检查密码是否已过期
     *
     * @param userId 用户ID
     * @return 是否过期
     */
    boolean isPasswordExpired(Long userId);

    /**
     * 获取密码剩余有效天数
     *
     * @param userId 用户ID
     * @return 剩余天数，负数表示已过期
     */
    int getPasswordRemainingDays(Long userId);

    /**
     * 更新密码修改时间
     *
     * @param userId 用户ID
     */
    void updatePasswordChangeTime(Long userId);

    /**
     * 标记为初始密码（首次登录强制修改）
     *
     * @param userId 用户ID
     */
    void markAsInitialPassword(Long userId);

    /**
     * 检查是否为初始密码
     *
     * @param userId 用户ID
     * @return 是否为初始密码
     */
    boolean isInitialPassword(Long userId);

    /**
     * 清除初始密码标记
     *
     * @param userId 用户ID
     */
    void clearInitialPasswordFlag(Long userId);

    /**
     * 密码验证结果
     */
    @Getter
    @AllArgsConstructor
    class ValidationResult {
        private final boolean valid;
        private final List<String> errors;

        public static ValidationResult success() {
            return new ValidationResult(true, new ArrayList<>());
        }

        public static ValidationResult failure(List<String> errors) {
            return new ValidationResult(false, errors);
        }
    }

    /**
     * 密码强度等级
     */
    enum PasswordStrength {
        WEAK(1, "弱"),
        MEDIUM(2, "中等"),
        STRONG(3, "强"),
        VERY_STRONG(4, "非常强");

        @Getter
        private final int level;
        @Getter
        private final String description;

        PasswordStrength(int level, String description) {
            this.level = level;
            this.description = description;
        }
    }
}
