package com.smartcampus.auth.service.impl;

import com.smartcampus.auth.service.PasswordManagementService;
import com.smartcampus.auth.service.PasswordPolicyService;
import com.smartcampus.auth.service.PasswordResetService;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.common.util.security.PasswordUtil;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.List;

/**
 * 密码管理服务实现
 *
 * @author BaSui
 * @date 2025-10-16
 * @description 统一管理所有密码操作，确保密码策略一致性
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PasswordManagementServiceImpl implements PasswordManagementService {

    private final UserService userService;
    private final PasswordPolicyService passwordPolicyService;
    private final PasswordResetService passwordResetService;

    /**
     * 随机密码字符集
     */
    private static final String UPPERCASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String LOWERCASE = "abcdefghijklmnopqrstuvwxyz";
    private static final String DIGITS = "0123456789";
    private static final String SPECIAL = "!@#$%^&*";
    private static final SecureRandom RANDOM = new SecureRandom();

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean changePassword(Long userId, String oldPassword, String newPassword) {
        log.info("用户修改密码：userId={}", userId);

        // 1. 查询用户
        User user = userService.getUserById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND, "用户不存在");
        }

        // 2. 验证原密码
        if (!PasswordUtil.matches(oldPassword, user.getPassword())) {
            log.warn("用户修改密码失败：原密码错误 userId={}", userId);
            throw new BusinessException(ErrorCode.OLD_PASSWORD_ERROR, "原密码错误");
        }

        // 3. 验证新密码强度
        PasswordPolicyService.ValidationResult validationResult = passwordPolicyService.validatePassword(newPassword);
        if (!validationResult.isValid()) {
            String errors = String.join("；", validationResult.getErrors());
            throw new BusinessException(ErrorCode.PASSWORD_POLICY_VIOLATION, "密码不符合要求：" + errors);
        }

        // 4. 检查密码历史（防止重复使用旧密码）
        String newPasswordHash = PasswordUtil.encode(newPassword);
        if (passwordPolicyService.isPasswordInHistory(userId, newPasswordHash)) {
            throw new BusinessException(ErrorCode.PASSWORD_IN_HISTORY, "不能使用最近使用过的密码");
        }

        // 5. 更新密码
        user.setPassword(newPasswordHash);
        boolean success = userService.updateUser(user);

        if (success) {
            // 6. 保存密码历史
            passwordPolicyService.savePasswordHistory(userId, newPasswordHash);
            
            // 7. 更新密码修改时间（用于过期检查）
            passwordPolicyService.updatePasswordChangeTime(userId);
            
            // 8. 清除初始密码标记
            passwordPolicyService.clearInitialPasswordFlag(userId);

            log.info("用户修改密码成功：userId={}", userId);
        }

        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean resetPasswordByAdmin(Long adminId, Long targetUserId, String newPassword) {
        log.info("管理员重置密码：adminId={}, targetUserId={}", adminId, targetUserId);

        // 1. 查询目标用户
        User targetUser = userService.getUserById(targetUserId);
        if (targetUser == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND, "目标用户不存在");
        }

        // 2. 如果没有指定新密码，生成随机密码
        if (newPassword == null || newPassword.isEmpty()) {
            newPassword = generateRandomPassword();
            log.info("管理员重置密码：生成随机密码 targetUserId={}", targetUserId);
        }

        // 3. 验证新密码强度
        PasswordPolicyService.ValidationResult validationResult = passwordPolicyService.validatePassword(newPassword);
        if (!validationResult.isValid()) {
            String errors = String.join("；", validationResult.getErrors());
            throw new BusinessException(ErrorCode.PASSWORD_POLICY_VIOLATION, "密码不符合要求：" + errors);
        }

        // 4. 更新密码
        String newPasswordHash = PasswordUtil.encode(newPassword);
        targetUser.setPassword(newPasswordHash);
        boolean success = userService.updateUser(targetUser);

        if (success) {
            // 5. 保存密码历史
            passwordPolicyService.savePasswordHistory(targetUserId, newPasswordHash);
            
            // 6. 更新密码修改时间
            passwordPolicyService.updatePasswordChangeTime(targetUserId);
            
            // 7. 标记为初始密码（首次登录强制修改）
            passwordPolicyService.markAsInitialPassword(targetUserId);

            log.info("管理员重置密码成功：adminId={}, targetUserId={}", adminId, targetUserId);
        }

        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean resetPasswordByCode(String username, String code, String newPassword) {
        log.info("通过验证码重置密码：username={}", username);

        // 直接调用 PasswordResetService 的实现
        // 该方法内部已包含：验证码验证、密码策略验证、密码历史检查
        return passwordResetService.resetPassword(username, code, newPassword);
    }

    @Override
    public String generateRandomPassword() {
        // 生成12位随机密码：至少包含大写、小写、数字、特殊字符
        StringBuilder password = new StringBuilder();

        // 确保至少包含一个大写字母
        password.append(UPPERCASE.charAt(RANDOM.nextInt(UPPERCASE.length())));

        // 确保至少包含一个小写字母
        password.append(LOWERCASE.charAt(RANDOM.nextInt(LOWERCASE.length())));

        // 确保至少包含一个数字
        password.append(DIGITS.charAt(RANDOM.nextInt(DIGITS.length())));

        // 确保至少包含一个特殊字符
        password.append(SPECIAL.charAt(RANDOM.nextInt(SPECIAL.length())));

        // 剩余8位从所有字符中随机选择
        String allChars = UPPERCASE + LOWERCASE + DIGITS + SPECIAL;
        for (int i = 0; i < 8; i++) {
            password.append(allChars.charAt(RANDOM.nextInt(allChars.length())));
        }

        // 打乱顺序
        char[] chars = password.toString().toCharArray();
        for (int i = chars.length - 1; i > 0; i--) {
            int j = RANDOM.nextInt(i + 1);
            char temp = chars[i];
            chars[i] = chars[j];
            chars[j] = temp;
        }

        String randomPassword = new String(chars);
        log.debug("生成随机密码：长度={}", randomPassword.length());
        return randomPassword;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchResetPassword(Long adminId, List<Long> userIds, String newPassword) {
        log.info("管理员批量重置密码：adminId={}, userCount={}", adminId, userIds.size());

        int successCount = 0;
        for (Long userId : userIds) {
            try {
                // 为每个用户生成独立的随机密码（如果newPassword为null）
                String passwordForUser = (newPassword == null || newPassword.isEmpty()) 
                        ? generateRandomPassword() 
                        : newPassword;

                boolean success = resetPasswordByAdmin(adminId, userId, passwordForUser);
                if (success) {
                    successCount++;
                }
            } catch (Exception e) {
                log.error("批量重置密码失败：adminId={}, userId={}, error={}", 
                        adminId, userId, e.getMessage());
                // 继续处理下一个用户，不中断批量操作
            }
        }

        log.info("管理员批量重置密码完成：adminId={}, 成功数={}/{}", adminId, successCount, userIds.size());
        return successCount;
    }
}
