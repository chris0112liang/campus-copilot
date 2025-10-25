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

import jakarta.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 阿里云短信服务实现（Notice模块）
 *
 * @author BaSui
 * @date 2025-10-22
 */
@Slf4j
@Service("noticeSmsService")
@ConditionalOnProperty(prefix = "aliyun.sms", name = "enabled", havingValue = "true", matchIfMissing = true)
public class AliyunNoticeSmsServiceImpl implements SmsService {

    @Value("${aliyun.sms.access-key-id:}")
    private String accessKeyId;

    @Value("${aliyun.sms.access-key-secret:}")
    private String accessKeySecret;

    @Value("${aliyun.sms.sign-name:智慧校园}")
    private String signName;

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
        log.info("阿里云短信服务初始化成功（Notice模块）");
    }

    @Override
    public SmsResponse sendSms(SmsRequest request) {
        if (client == null) {
            return SmsResponse.failure("短信服务未配置", "aliyun");
        }

        try {
            // 转换 Map 参数为 JSON 字符串
            String templateParam = convertMapToJson(request.getTemplateParams());
            
            SendSmsRequest smsRequest = new SendSmsRequest()
                    .setPhoneNumbers(request.getPhoneNumber())
                    .setSignName(request.getSignName() != null ? request.getSignName() : signName)
                    .setTemplateCode(request.getTemplateCode())
                    .setTemplateParam(templateParam);

            SendSmsResponse response = client.sendSms(smsRequest);
            
            if ("OK".equals(response.getBody().getCode())) {
                log.info("短信发送成功: phone={}, template={}", 
                        maskPhone(request.getPhoneNumber()), request.getTemplateCode());
                return SmsResponse.success(response.getBody().getBizId(), "aliyun");
            } else {
                log.error("短信发送失败: phone={}, code={}, message={}", 
                        maskPhone(request.getPhoneNumber()), 
                        response.getBody().getCode(), 
                        response.getBody().getMessage());
                return SmsResponse.failure(response.getBody().getMessage(), "aliyun");
            }
        } catch (Exception e) {
            log.error("发送短信异常: phone={}", maskPhone(request.getPhoneNumber()), e);
            return SmsResponse.failure(e.getMessage(), "aliyun");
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
        request.setTemplateCode("SMS_123456"); // 验证码模板
        
        Map<String, String> params = new HashMap<>();
        params.put("code", code);
        request.setTemplateParams(params);
        
        return sendSms(request);
    }

    @Override
    public String getProviderName() {
        return "Aliyun SMS";
    }

    private String maskPhone(String phone) {
        if (phone == null || phone.length() < 11) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(7);
    }
}
