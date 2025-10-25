package com.smartcampus.auth.service.impl;

import com.smartcampus.auth.service.PasswordPolicyService;
import com.smartcampus.auth.service.PasswordResetService;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.common.infrastructure.sms.SmsService;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 密码重置服务实现
 *
 * @author BaSui
 * @date 2025-10-16
 * @description 实现忘记密码/找回密码功能
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PasswordResetServiceImpl implements PasswordResetService {

    private final UserService userService;
    private final PasswordPolicyService passwordPolicyService;
    private final PasswordEncoder passwordEncoder;
    private final RedisTemplate<String, Object> redisTemplate;
    private final JavaMailSender mailSender;
    
    // SmsService 是可选依赖，如果没有配置则跳过短信通知
    @Autowired(required = false)
    private SmsService smsService;

    private static final String RESET_CODE_PREFIX = "password_reset:";
    private static final String RESET_TOKEN_PREFIX = "password_reset_token:";
    private static final String RESET_SENT_PREFIX = "password_reset_sent:";
    private static final int CODE_EXPIRATION_MINUTES = 15;
    private static final int TOKEN_EXPIRATION_MINUTES = 30;
    private static final int SEND_INTERVAL_SECONDS = 60;

    @Override
    public boolean sendResetCode(String username, String channel) {
        // 检查发送频率限制
        checkSendRateLimit(username);

        // 检查用户是否存在
        User user = userService.getUserByUsername(username);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND, "用户不存在");
        }

        // 生成6位数字验证码
        String code = generateNumericCode(6);

        // 保存验证码到Redis
        redisTemplate.opsForValue().set(
                RESET_CODE_PREFIX + username,
                code,
                CODE_EXPIRATION_MINUTES,
                TimeUnit.MINUTES
        );

        // 设置发送频率限制标记
        redisTemplate.opsForValue().set(
                RESET_SENT_PREFIX + username,
                "1",
                SEND_INTERVAL_SECONDS,
                TimeUnit.SECONDS
        );

        // 发送验证码
        if ("email".equalsIgnoreCase(channel)) {
            sendCodeByEmail(user.getEmail(), code);
        } else if ("sms".equalsIgnoreCase(channel)) {
            sendCodeBySms(user.getPhone(), code);
        } else {
            throw new BusinessException(ErrorCode.INVALID_PARAM, "不支持的发送渠道");
        }

        log.info("密码重置验证码已发送: username={}, channel={}", username, channel);
        return true;
    }

    @Override
    public boolean verifyResetCode(String username, String code) {
        String savedCode = (String) redisTemplate.opsForValue().get(RESET_CODE_PREFIX + username);
        return code != null && code.equals(savedCode);
    }

    @Override
    public boolean resetPassword(String username, String code, String newPassword) {
        // 验证验证码
        if (!verifyResetCode(username, code)) {
            throw new BusinessException(ErrorCode.INVALID_PARAM, "验证码错误或已过期");
        }

        // 验证新密码强度
        PasswordPolicyService.ValidationResult validationResult =
                passwordPolicyService.validatePassword(newPassword);
        if (!validationResult.isValid()) {
            throw new BusinessException(ErrorCode.INVALID_PARAM,
                    "密码不符合要求：" + String.join(", ", validationResult.getErrors()));
        }

        // 获取用户
        User user = userService.getUserByUsername(username);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND, "用户不存在");
        }

        // 检查密码历史
        String newPasswordHash = passwordEncoder.encode(newPassword);
        if (passwordPolicyService.isPasswordInHistory(user.getId(), newPasswordHash)) {
            throw new BusinessException(ErrorCode.INVALID_PARAM, "新密码不能与最近使用过的密码相同");
        }

        // 更新密码
        user.setPassword(newPasswordHash);
        userService.updateUser(user);

        // 更新密码策略相关信息
        passwordPolicyService.savePasswordHistory(user.getId(), newPasswordHash);
        passwordPolicyService.updatePasswordChangeTime(user.getId());
        passwordPolicyService.clearInitialPasswordFlag(user.getId());

        // 删除验证码
        redisTemplate.delete(RESET_CODE_PREFIX + username);

        log.info("密码重置成功: username={}", username);
        return true;
    }

    @Override
    public String generateResetLink(String username) {
        // 检查用户是否存在
        User user = userService.getUserByUsername(username);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND, "用户不存在");
        }

        // 生成唯一Token
        String token = UUID.randomUUID().toString().replace("-", "");

        // 保存Token到Redis
        redisTemplate.opsForValue().set(
                RESET_TOKEN_PREFIX + token,
                username,
                TOKEN_EXPIRATION_MINUTES,
                TimeUnit.MINUTES
        );

        // 生成重置链接（从配置读取前端URL）
        String frontendUrl = System.getenv("FRONTEND_URL");
        if (frontendUrl == null || frontendUrl.isEmpty()) {
            frontendUrl = "http://localhost:5173"; // 开发环境默认值
        }
        String resetLink = frontendUrl + "/reset-password?token=" + token;

        // 发送邮件
        sendResetLinkByEmail(user.getEmail(), resetLink);

        log.info("密码重置链接已生成: username={}", username);
        return resetLink;
    }

    @Override
    public String verifyResetToken(String token) {
        return (String) redisTemplate.opsForValue().get(RESET_TOKEN_PREFIX + token);
    }

    /**
     * 检查发送频率限制
     */
    private void checkSendRateLimit(String username) {
        if (Boolean.TRUE.equals(redisTemplate.hasKey(RESET_SENT_PREFIX + username))) {
            throw new BusinessException(ErrorCode.RATE_LIMIT_EXCEEDED,
                    "发送过于频繁，请" + SEND_INTERVAL_SECONDS + "秒后再试");
        }
    }

    /**
     * 生成数字验证码
     */
    private String generateNumericCode(int length) {
        SecureRandom random = new SecureRandom();
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < length; i++) {
            code.append(random.nextInt(10));
        }
        return code.toString();
    }

    /**
     * 通过邮件发送验证码
     */
    private void sendCodeByEmail(String email, String code) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(email);
            message.setSubject("智慧校园 - 密码重置验证码");
            message.setText(String.format(
                    "您的密码重置验证码是：%s\n\n验证码有效期为%d分钟，请勿泄露给他人。\n\n如非本人操作，请忽略此邮件。",
                    code, CODE_EXPIRATION_MINUTES
            ));
            mailSender.send(message);
            log.info("验证码邮件已发送: email={}", email);
        } catch (Exception e) {
            log.error("发送验证码邮件失败: email={}", email, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "发送邮件失败");
        }
    }

    /**
     * 通过短信发送验证码（已集成SmsService）
     */
    private void sendCodeBySms(String phone, String code) {
        // 如果没有配置 SmsService，则无法发送短信
        if (smsService == null) {
            log.error("SmsService未配置，无法发送短信验证码");
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "短信服务未配置，请使用邮箱验证码");
        }
        
        try {
            // 使用common模块的SmsService发送验证码
            smsService.sendPasswordResetCode(phone, code);
            log.info("密码重置验证码发送成功: phone={}", phone);
        } catch (Exception e) {
            log.error("发送密码重置验证码失败: phone={}, error={}", phone, e.getMessage());
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "发送验证码失败，请稍后重试");
        }
    }

    /**
     * 通过邮件发送重置链接
     */
    private void sendResetLinkByEmail(String email, String resetLink) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(email);
            message.setSubject("智慧校园 - 密码重置链接");
            message.setText(String.format(
                    "您好，\n\n请点击以下链接重置您的密码：\n\n%s\n\n链接有效期为%d分钟。\n\n如非本人操作，请忽略此邮件。",
                    resetLink, TOKEN_EXPIRATION_MINUTES
            ));
            mailSender.send(message);
            log.info("重置链接邮件已发送: email={}", email);
        } catch (Exception e) {
            log.error("发送重置链接邮件失败: email={}", email, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "发送邮件失败");
        }
    }
}
