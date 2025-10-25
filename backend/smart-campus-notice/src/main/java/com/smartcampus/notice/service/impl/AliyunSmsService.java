package com.smartcampus.notice.service.impl;

import com.aliyun.dysmsapi20170525.Client;
import com.aliyun.dysmsapi20170525.models.SendSmsRequest;
import com.aliyun.dysmsapi20170525.models.SendSmsResponse;
import com.aliyun.teaopenapi.models.Config;
import com.smartcampus.notice.dto.SmsRequest;
import com.smartcampus.notice.dto.SmsResponse;
import com.smartcampus.notice.service.SmsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 阿里云短信服务实现
 *
 * @author BaSui
 * @date 2025-10-16
 */
@Slf4j
@Service("aliyunSmsService")
@ConditionalOnProperty(prefix = "sms.aliyun", name = "enabled", havingValue = "true", matchIfMissing = false)
public class AliyunSmsService implements SmsService {
    
    private final Client client;
    
    @Value("${sms.aliyun.sign-name:智慧校园}")
    private String defaultSignName;
    
    @Value("${sms.aliyun.verification-template:SMS_VERIFICATION}")
    private String verificationTemplate;
    
    /**
     * 构造函数（支持Spring注入和测试用）
     */
    public AliyunSmsService(String accessKeyId, String accessKeySecret, String endpoint) {
        try {
            Config config = new Config()
                    .setAccessKeyId(accessKeyId)
                    .setAccessKeySecret(accessKeySecret)
                    .setEndpoint(endpoint);
            this.client = new Client(config);
            this.defaultSignName = "智慧校园";
            this.verificationTemplate = "SMS_VERIFICATION";
            log.info("阿里云短信服务初始化成功, endpoint={}", endpoint);
        } catch (Exception e) {
            log.error("阿里云短信服务初始化失败", e);
            throw new RuntimeException("阿里云短信服务初始化失败", e);
        }
    }

    /**
     * 测试辅助构造函数：直接注入Client，避免真实SDK调用
     */
    public AliyunSmsService(Client client) {
        this.client = client;
        this.defaultSignName = "智慧校园";
        this.verificationTemplate = "SMS_VERIFICATION";
    }
    
    @Override
    public SmsResponse sendSms(SmsRequest request) {
        log.info("发送阿里云短信, phoneNumber={}, templateCode={}", request.getPhoneNumber(), request.getTemplateCode());
        
        // 参数校验
        if (!StringUtils.hasText(request.getPhoneNumber())) {
            return SmsResponse.failure("手机号不能为空", getProviderName());
        }
        if (!StringUtils.hasText(request.getTemplateCode())) {
            return SmsResponse.failure("模板代码不能为空", getProviderName());
        }
        
        try {
            SendSmsRequest sendSmsRequest = new SendSmsRequest()
                    .setPhoneNumbers(request.getPhoneNumber())
                    .setSignName(StringUtils.hasText(request.getSignName()) ? request.getSignName() : defaultSignName)
                    .setTemplateCode(request.getTemplateCode());
            
            // 设置模板参数
            if (request.getTemplateParams() != null && !request.getTemplateParams().isEmpty()) {
                sendSmsRequest.setTemplateParam(convertToJsonString(request.getTemplateParams()));
            }
            
            SendSmsResponse response = client.sendSms(sendSmsRequest);
            
            if ("OK".equals(response.getBody().getCode())) {
                log.info("阿里云短信发送成功, messageId={}", response.getBody().getBizId());
                return SmsResponse.success(response.getBody().getBizId(), getProviderName());
            } else {
                log.error("阿里云短信发送失败, code={}, message={}", 
                        response.getBody().getCode(), response.getBody().getMessage());
                return SmsResponse.failure(response.getBody().getMessage(), getProviderName());
            }
        } catch (Exception e) {
            log.error("阿里云短信发送异常", e);
            return SmsResponse.failure(e.getMessage(), getProviderName());
        }
    }
    
    @Override
    public List<SmsResponse> sendBatchSms(List<SmsRequest> requests) {
        List<SmsResponse> responses = new ArrayList<>();
        for (SmsRequest request : requests) {
            responses.add(sendSms(request));
        }
        return responses;
    }
    
    @Override
    public SmsResponse sendVerificationCode(String phoneNumber, String code) {
        SmsRequest request = new SmsRequest();
        request.setPhoneNumber(phoneNumber);
        request.setTemplateCode(verificationTemplate);
        request.setSignName(defaultSignName);
        
        Map<String, String> params = new HashMap<>();
        params.put("code", code);
        request.setTemplateParams(params);
        
        return sendSms(request);
    }
    
    @Override
    public String getProviderName() {
        return "aliyun";
    }
    
    /**
     * 将Map转换为JSON字符串
     */
    private String convertToJsonString(Map<String, String> params) {
        StringBuilder sb = new StringBuilder("{");
        params.forEach((key, value) -> {
            if (sb.length() > 1) {
                sb.append(",");
            }
            sb.append("\"").append(key).append("\":\"").append(value).append("\"");
        });
        sb.append("}");
        return sb.toString();
    }
}
