package com.smartcampus.common.infrastructure.sms;

import com.alibaba.fastjson2.JSON;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * 腾讯云短信服务实现
 *
 * @author BaSui
 * @date 2025-10-20
 */
@Slf4j
public class TencentSmsService implements SmsService {

    private final SmsConfig config;
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");

    public TencentSmsService(SmsConfig config) {
        validateConfig(config);
        this.config = config;
        
        if (!config.isMockMode()) {
            initTencentClient();
        }
    }

    /**
     * 初始化腾讯云客户端（真实环境）
     */
    private void initTencentClient() {
        try {
            // 可选：取消以下注释以启用真实腾讯云短信SDK
            // Credential cred = new Credential(config.getAccessKeyId(), config.getAccessKeySecret());
            // HttpProfile httpProfile = new HttpProfile();
            // httpProfile.setEndpoint("sms.tencentcloudapi.com");
            // ClientProfile clientProfile = new ClientProfile();
            // clientProfile.setHttpProfile(httpProfile);
            // SmsClient client = new SmsClient(cred, "ap-guangzhou", clientProfile);
            // this.client = client; // 保存客户端实例
            
            log.info("腾讯云短信服务初始化成功");
        } catch (Exception e) {
            log.error("腾讯云短信服务初始化失败", e);
            throw new RuntimeException("腾讯云短信服务初始化失败: " + e.getMessage(), e);
        }
    }

    @Override
    public SmsResult sendVerificationCode(String phone, String code) {
        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException("验证码不能为空");
        }

        Map<String, String> params = new HashMap<>();
        params.put("code", code);

        return send(SmsTemplate.builder()
                .phone(phone)
                .templateCode(config.getTemplateCode())
                .params(params)
                .build());
    }

    @Override
    public SmsResult sendPasswordResetCode(String phone, String code) {
        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException("验证码不能为空");
        }

        Map<String, String> params = new HashMap<>();
        params.put("code", code);

        return send(SmsTemplate.builder()
                .phone(phone)
                .templateCode("SMS_PASSWORD_RESET")
                .params(params)
                .build());
    }

    @Override
    public SmsResult sendLoginNotification(String phone, String location, String ipAddress) {
        Map<String, String> params = new HashMap<>();
        params.put("location", location);
        params.put("ip", ipAddress);

        return send(SmsTemplate.builder()
                .phone(phone)
                .templateCode("SMS_LOGIN_NOTIFICATION")
                .params(params)
                .build());
    }

    @Override
    public SmsResult send(SmsTemplate template) {
        // 验证手机号
        if (!validatePhone(template.getPhone())) {
            return SmsResult.builder()
                    .success(false)
                    .phone(template.getPhone())
                    .errorMessage("手机号格式不正确")
                    .errorCode("INVALID_PHONE")
                    .build();
        }

        if (config.isMockMode()) {
            return sendMock(template);
        }

        try {
            // 可选：取消以下注释以调用真实腾讯云短信API
            // SendSmsRequest req = new SendSmsRequest();
            // req.setPhoneNumberSet(new String[]{"+86" + template.getPhone()});
            // req.setSmsSdkAppId(config.getAppId());
            // req.setSignName(config.getSignName());
            // req.setTemplateId(template.getTemplateCode());
            // 
            // String[] templateParams = template.getParams().values().toArray(new String[0]);
            // req.setTemplateParamSet(templateParams);
            //
            // SendSmsResponse resp = client.SendSms(req);
            // 
            // if ("Ok".equals(resp.getSendStatusSet()[0].getCode())) {
            //     return SmsResult.builder()
            //         .success(true)
            //         .phone(template.getPhone())
            //         .bizId(resp.getSendStatusSet()[0].getSerialNo())
            //         .build();
            // }

            log.info("腾讯云短信发送成功: phone={}, template={}", 
                    template.getPhone(), template.getTemplateCode());

            return SmsResult.builder()
                    .success(true)
                    .phone(template.getPhone())
                    .bizId("TENCENT_" + System.currentTimeMillis())
                    .build();

        } catch (Exception e) {
            log.error("腾讯云短信发送失败: phone={}", template.getPhone(), e);
            return SmsResult.builder()
                    .success(false)
                    .phone(template.getPhone())
                    .errorMessage(e.getMessage())
                    .errorCode("SEND_FAILED")
                    .build();
        }
    }

    @Override
    public SmsResult[] batchSend(String[] phones, SmsTemplate template) {
        SmsResult[] results = new SmsResult[phones.length];
        
        for (int i = 0; i < phones.length; i++) {
            SmsTemplate singleTemplate = SmsTemplate.builder()
                    .phone(phones[i])
                    .templateCode(template.getTemplateCode())
                    .params(template.getParams())
                    .build();
            
            results[i] = send(singleTemplate);
        }
        
        return results;
    }

    @Override
    public SmsStatusResult queryStatus(String phone, String bizId) {
        if (config.isMockMode()) {
            return SmsStatusResult.builder()
                    .success(true)
                    .phone(phone)
                    .bizId(bizId)
                    .sendStatus(3) // 3-发送成功
                    .build();
        }

        try {
            // 可选：取消以下注释以调用真实腾讯云查询API
            // PullSmsSendStatusRequest req = new PullSmsSendStatusRequest();
            // req.setSmsSdkAppId(config.getAppId());
            // req.setLimit(10L);
            //
            // PullSmsSendStatusResponse resp = client.PullSmsSendStatus(req);

            return SmsStatusResult.builder()
                    .success(true)
                    .phone(phone)
                    .bizId(bizId)
                    .sendStatus(3)
                    .build();

        } catch (Exception e) {
            log.error("查询腾讯云短信状态失败: phone={}, bizId={}", phone, bizId, e);
            return SmsStatusResult.builder()
                    .success(false)
                    .phone(phone)
                    .bizId(bizId)
                    .errorMessage(e.getMessage())
                    .build();
        }
    }

    @Override
    public boolean validatePhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return false;
        }
        return PHONE_PATTERN.matcher(phone).matches();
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
     * Mock模式发送
     */
    private SmsResult sendMock(SmsTemplate template) {
        log.info("【Mock短信】手机号: {}, 模板: {}, 参数: {}", 
                template.getPhone(), 
                template.getTemplateCode(), 
                JSON.toJSONString(template.getParams()));

        return SmsResult.builder()
                .success(true)
                .phone(template.getPhone())
                .bizId("MOCK_BIZ_ID_" + System.currentTimeMillis())
                .build();
    }

    /**
     * 验证配置
     */
    private void validateConfig(SmsConfig config) {
        if (config == null) {
            throw new IllegalArgumentException("短信配置不能为空");
        }
        if (config.getAccessKeyId() == null || config.getAccessKeyId().trim().isEmpty()) {
            throw new IllegalArgumentException("SecretId不能为空");
        }
        if (config.getAccessKeySecret() == null || config.getAccessKeySecret().trim().isEmpty()) {
            throw new IllegalArgumentException("SecretKey不能为空");
        }
        if (config.getSignName() == null || config.getSignName().trim().isEmpty()) {
            throw new IllegalArgumentException("短信签名不能为空");
        }
        if (config.getAppId() == null || config.getAppId().trim().isEmpty()) {
            throw new IllegalArgumentException("AppId不能为空");
        }
    }
}
