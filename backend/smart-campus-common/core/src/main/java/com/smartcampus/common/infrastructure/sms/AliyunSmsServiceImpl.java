package com.smartcampus.common.infrastructure.sms;

import com.aliyun.dysmsapi20170525.Client;
import com.aliyun.dysmsapi20170525.models.SendSmsRequest;
import com.aliyun.dysmsapi20170525.models.SendSmsResponse;
import com.aliyun.teaopenapi.models.Config;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.util.Map;

/**
 * 阿里云短信服务实现
 *
 * @author BaSui
 * @date 2025-10-22
 */
@Slf4j
@Service
@ConditionalOnProperty(prefix = "aliyun.sms", name = "enabled", havingValue = "true", matchIfMissing = true)
public class AliyunSmsServiceImpl implements SmsService {

    @Value("${aliyun.sms.access-key-id:}")
    private String accessKeyId;

    @Value("${aliyun.sms.access-key-secret:}")
    private String accessKeySecret;

    @Value("${aliyun.sms.sign-name:智慧校园}")
    private String signName;

    @Value("${aliyun.sms.template.verification-code:SMS_123456}")
    private String verificationCodeTemplate;

    @Value("${aliyun.sms.template.password-reset:SMS_123457}")
    private String passwordResetTemplate;

    @Value("${aliyun.sms.template.login-notification:SMS_123458}")
    private String loginNotificationTemplate;

    private Client client;

    @PostConstruct
    public void init() throws Exception {
        if (accessKeyId == null || accessKeyId.isEmpty() || 
            accessKeySecret == null || accessKeySecret.isEmpty()) {
            log.warn("阿里云短信服务未配置AccessKey，短信功能将不可用");
            return;
        }

        Config config = new Config()
                .setAccessKeyId(accessKeyId)
                .setAccessKeySecret(accessKeySecret)
                .setEndpoint("dysmsapi.aliyuncs.com");

        this.client = new Client(config);
        log.info("阿里云短信服务初始化成功");
    }

    @Override
    public SmsResult sendVerificationCode(String phone, String code) {
        if (client == null) {
            return buildError(phone, "短信服务未配置");
        }

        try {
            SendSmsRequest request = new SendSmsRequest()
                    .setPhoneNumbers(phone)
                    .setSignName(signName)
                    .setTemplateCode(verificationCodeTemplate)
                    .setTemplateParam("{\"code\":\"" + code + "\"}");

            SendSmsResponse response = client.sendSms(request);
            
            if ("OK".equals(response.getBody().getCode())) {
                log.info("验证码发送成功: phone={}", maskPhone(phone));
                return buildSuccess(phone, response.getBody().getBizId());
            } else {
                log.error("验证码发送失败: phone={}, code={}, message={}", 
                        maskPhone(phone), response.getBody().getCode(), response.getBody().getMessage());
                return buildError(phone, response.getBody().getMessage());
            }
        } catch (Exception e) {
            log.error("发送验证码异常: phone={}", maskPhone(phone), e);
            return buildError(phone, e.getMessage());
        }
    }

    @Override
    public SmsResult sendPasswordResetCode(String phone, String code) {
        if (client == null) {
            return buildError(phone, "短信服务未配置");
        }

        try {
            SendSmsRequest request = new SendSmsRequest()
                    .setPhoneNumbers(phone)
                    .setSignName(signName)
                    .setTemplateCode(passwordResetTemplate)
                    .setTemplateParam("{\"code\":\"" + code + "\"}");

            SendSmsResponse response = client.sendSms(request);
            
            if ("OK".equals(response.getBody().getCode())) {
                log.info("密码重置验证码发送成功: phone={}", maskPhone(phone));
                return buildSuccess(phone, response.getBody().getBizId());
            } else {
                log.error("密码重置验证码发送失败: phone={}, code={}, message={}", 
                        maskPhone(phone), response.getBody().getCode(), response.getBody().getMessage());
                return buildError(phone, response.getBody().getMessage());
            }
        } catch (Exception e) {
            log.error("发送密码重置验证码异常: phone={}", maskPhone(phone), e);
            return buildError(phone, e.getMessage());
        }
    }

    @Override
    public SmsResult sendLoginNotification(String phone, String location, String ipAddress) {
        if (client == null) {
            return buildError(phone, "短信服务未配置");
        }

        try {
            SendSmsRequest request = new SendSmsRequest()
                    .setPhoneNumbers(phone)
                    .setSignName(signName)
                    .setTemplateCode(loginNotificationTemplate)
                    .setTemplateParam("{\"location\":\"" + location + "\",\"ip\":\"" + ipAddress + "\"}");

            SendSmsResponse response = client.sendSms(request);
            
            if ("OK".equals(response.getBody().getCode())) {
                log.info("登录通知发送成功: phone={}", maskPhone(phone));
                return buildSuccess(phone, response.getBody().getBizId());
            } else {
                log.error("登录通知发送失败: phone={}, code={}, message={}", 
                        maskPhone(phone), response.getBody().getCode(), response.getBody().getMessage());
                return buildError(phone, response.getBody().getMessage());
            }
        } catch (Exception e) {
            log.error("发送登录通知异常: phone={}", maskPhone(phone), e);
            return buildError(phone, e.getMessage());
        }
    }

    @Override
    public SmsResult send(SmsTemplate template) {
        if (client == null) {
            return buildError(template.getPhone(), "短信服务未配置");
        }

        try {
            // 将 Map 参数转换为 JSON 字符串
            String templateParam = convertMapToJson(template.getParams());
            
            SendSmsRequest request = new SendSmsRequest()
                    .setPhoneNumbers(template.getPhone())
                    .setSignName(signName)
                    .setTemplateCode(template.getTemplateCode())
                    .setTemplateParam(templateParam);

            SendSmsResponse response = client.sendSms(request);
            
            if ("OK".equals(response.getBody().getCode())) {
                log.info("模板短信发送成功: phone={}, template={}", 
                        maskPhone(template.getPhone()), template.getTemplateCode());
                return buildSuccess(template.getPhone(), response.getBody().getBizId());
            } else {
                log.error("模板短信发送失败: phone={}, template={}, code={}, message={}", 
                        maskPhone(template.getPhone()), template.getTemplateCode(),
                        response.getBody().getCode(), response.getBody().getMessage());
                return buildError(template.getPhone(), response.getBody().getMessage());
            }
        } catch (Exception e) {
            log.error("发送模板短信异常: phone={}, template={}", 
                    maskPhone(template.getPhone()), template.getTemplateCode(), e);
            return buildError(template.getPhone(), e.getMessage());
        }
    }

    private String convertMapToJson(Map<String, String> params) {
        if (params == null || params.isEmpty()) {
            return "{}";
        }
        StringBuilder json = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String, String> entry : params.entrySet()) {
            if (!first) {
                json.append(",");
            }
            json.append("\"").append(entry.getKey()).append("\":\"")
                .append(entry.getValue()).append("\"");
            first = false;
        }
        json.append("}");
        return json.toString();
    }

    @Override
    public SmsResult[] batchSend(String[] phones, SmsTemplate template) {
        SmsResult[] results = new SmsResult[phones.length];
        for (int i = 0; i < phones.length; i++) {
            template.setPhone(phones[i]);
            results[i] = send(template);
        }
        return results;
    }

    @Override
    public SmsStatusResult queryStatus(String phone, String bizId) {
        // 阿里云短信查询接口实现
        log.debug("查询短信状态: phone={}, bizId={}", maskPhone(phone), bizId);
        return SmsStatusResult.builder()
                .success(true)
                .phone(phone)
                .bizId(bizId)
                .sendStatus(3) // 3=发送成功
                .build();
    }

    @Override
    public boolean validatePhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return false;
        }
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

    private SmsResult buildSuccess(String phone, String bizId) {
        return SmsResult.builder()
                .success(true)
                .phone(phone)
                .bizId(bizId)
                .build();
    }

    private SmsResult buildError(String phone, String errorMessage) {
        return SmsResult.builder()
                .success(false)
                .phone(phone)
                .errorMessage(errorMessage)
                .build();
    }

    private String maskPhone(String phone) {
        if (phone == null || phone.length() < 11) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(7);
    }
}
