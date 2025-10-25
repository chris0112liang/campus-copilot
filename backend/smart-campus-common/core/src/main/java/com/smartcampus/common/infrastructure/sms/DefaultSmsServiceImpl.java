package com.smartcampus.common.infrastructure.sms;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Service;

/**
 * 默认短信服务实现（Mock）
 * <p>
 * 当没有配置真实短信服务时使用此默认实现，
 * 仅打印日志，不实际发送短信。
 * </p>
 *
 * @author BaSui
 * @date 2025-10-22
 */
@Slf4j
@Service
@ConditionalOnMissingBean(SmsService.class)
public class DefaultSmsServiceImpl implements SmsService {

    @Override
    public SmsResult sendVerificationCode(String phone, String code) {
        log.info("【Mock短信】发送验证码: phone={}, code={}", maskPhone(phone), code);
        return SmsResult.builder()
                .success(true)
                .phone(phone)
                .bizId("mock-" + System.currentTimeMillis())
                .build();
    }

    @Override
    public SmsResult sendPasswordResetCode(String phone, String code) {
        log.info("【Mock短信】发送密码重置验证码: phone={}, code={}", maskPhone(phone), code);
        return SmsResult.builder()
                .success(true)
                .phone(phone)
                .bizId("mock-" + System.currentTimeMillis())
                .build();
    }

    @Override
    public SmsResult sendLoginNotification(String phone, String location, String ipAddress) {
        log.info("【Mock短信】发送登录通知: phone={}, location={}, ip={}", 
                maskPhone(phone), location, ipAddress);
        return SmsResult.builder()
                .success(true)
                .phone(phone)
                .bizId("mock-" + System.currentTimeMillis())
                .build();
    }

    @Override
    public SmsResult send(SmsTemplate template) {
        log.info("【Mock短信】发送模板短信: phone={}, template={}", 
                maskPhone(template.getPhone()), template.getTemplateCode());
        return SmsResult.builder()
                .success(true)
                .phone(template.getPhone())
                .bizId("mock-" + System.currentTimeMillis())
                .build();
    }

    @Override
    public SmsResult[] batchSend(String[] phones, SmsTemplate template) {
        log.info("【Mock短信】批量发送短信: phoneCount={}, template={}", 
                phones.length, template.getTemplateCode());
        
        SmsResult[] results = new SmsResult[phones.length];
        for (int i = 0; i < phones.length; i++) {
            results[i] = SmsResult.builder()
                    .success(true)
                    .phone(phones[i])
                    .bizId("mock-" + System.currentTimeMillis() + "-" + i)
                    .build();
        }
        return results;
    }

    @Override
    public SmsStatusResult queryStatus(String phone, String bizId) {
        log.info("【Mock短信】查询发送状态: phone={}, bizId={}", maskPhone(phone), bizId);
        return SmsStatusResult.builder()
                .success(true)
                .phone(phone)
                .bizId(bizId)
                .sendStatus(3) // 3-发送成功
                .build();
    }

    @Override
    public boolean validatePhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return false;
        }
        // 简单的手机号格式验证（11位数字）
        return phone.matches("^1[3-9]\\d{9}$");
    }

    @Override
    public SmsType[] getSupportedTypes() {
        return new SmsType[]{
                SmsType.VERIFICATION_CODE,
                SmsType.PASSWORD_RESET,
                SmsType.LOGIN_NOTIFICATION,
                SmsType.SYSTEM_NOTIFICATION
        };
    }

    /**
     * 手机号脱敏（中间4位用*代替）
     */
    private String maskPhone(String phone) {
        if (phone == null || phone.length() < 11) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(7);
    }
}
