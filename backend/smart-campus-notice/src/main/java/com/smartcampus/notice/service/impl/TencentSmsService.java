package com.smartcampus.notice.service.impl;

import com.smartcampus.notice.dto.SmsRequest;
import com.smartcampus.notice.dto.SmsResponse;
import com.smartcampus.notice.service.SmsService;
import com.tencentcloudapi.common.Credential;
import com.tencentcloudapi.common.exception.TencentCloudSDKException;
import com.tencentcloudapi.common.profile.ClientProfile;
import com.tencentcloudapi.common.profile.HttpProfile;
import com.tencentcloudapi.sms.v20210111.SmsClient;
import com.tencentcloudapi.sms.v20210111.models.SendSmsRequest;
import com.tencentcloudapi.sms.v20210111.models.SendSmsResponse;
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
 * 腾讯云短信服务实现
 *
 * @author BaSui
 * @date 2025-10-16
 */
@Slf4j
@Service("tencentSmsService")
@ConditionalOnProperty(prefix = "sms.tencent", name = "enabled", havingValue = "true", matchIfMissing = false)
public class TencentSmsService implements SmsService {
    
    private final SmsClient client;
    private final String sdkAppId;
    
    @Value("${sms.tencent.sign-name:智慧校园}")
    private String defaultSignName;
    
    @Value("${sms.tencent.verification-template:}")
    private String verificationTemplate;
    
    /**
     * 构造函数（支持Spring注入和测试用）
     */
    public TencentSmsService(String secretId, String secretKey, String sdkAppId) {
        try {
            Credential cred = new Credential(secretId, secretKey);
            HttpProfile httpProfile = new HttpProfile();
            httpProfile.setEndpoint("sms.tencentcloudapi.com");
            
            ClientProfile clientProfile = new ClientProfile();
            clientProfile.setHttpProfile(httpProfile);
            
            this.client = new SmsClient(cred, "ap-guangzhou", clientProfile);
            this.sdkAppId = sdkAppId;
            this.defaultSignName = "智慧校园";
            this.verificationTemplate = "";
            log.info("腾讯云短信服务初始化成功, sdkAppId={}", sdkAppId);
        } catch (Exception e) {
            log.error("腾讯云短信服务初始化失败", e);
            throw new RuntimeException("腾讯云短信服务初始化失败", e);
        }
    }
    
    @Override
    public SmsResponse sendSms(SmsRequest request) {
        log.info("发送腾讯云短信, phoneNumber={}, templateCode={}", request.getPhoneNumber(), request.getTemplateCode());
        
        // 参数校验
        if (!StringUtils.hasText(request.getPhoneNumber())) {
            return SmsResponse.failure("手机号不能为空", getProviderName());
        }
        if (!StringUtils.hasText(request.getTemplateCode())) {
            return SmsResponse.failure("模板代码不能为空", getProviderName());
        }
        
        try {
            SendSmsRequest req = new SendSmsRequest();
            req.setSmsSdkAppId(sdkAppId);
            req.setSignName(StringUtils.hasText(request.getSignName()) ? request.getSignName() : defaultSignName);
            req.setTemplateId(request.getTemplateCode());
            
            // 设置手机号（需要加+86前缀）
            String[] phoneNumbers = {"+86" + request.getPhoneNumber()};
            req.setPhoneNumberSet(phoneNumbers);
            
            // 设置模板参数（腾讯云使用数组形式）
            if (request.getTemplateParams() != null && !request.getTemplateParams().isEmpty()) {
                String[] templateParams = convertToArray(request.getTemplateParams());
                req.setTemplateParamSet(templateParams);
            }
            
            SendSmsResponse resp = client.SendSms(req);
            
            if (resp.getSendStatusSet() != null && resp.getSendStatusSet().length > 0) {
                if ("Ok".equals(resp.getSendStatusSet()[0].getCode())) {
                    log.info("腾讯云短信发送成功, serialNo={}", resp.getSendStatusSet()[0].getSerialNo());
                    return SmsResponse.success(resp.getSendStatusSet()[0].getSerialNo(), getProviderName());
                } else {
                    log.error("腾讯云短信发送失败, code={}, message={}", 
                            resp.getSendStatusSet()[0].getCode(), resp.getSendStatusSet()[0].getMessage());
                    return SmsResponse.failure(resp.getSendStatusSet()[0].getMessage(), getProviderName());
                }
            }
            
            return SmsResponse.failure("未知错误", getProviderName());
        } catch (TencentCloudSDKException e) {
            log.error("腾讯云短信发送异常", e);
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
        params.put("1", code); // 腾讯云使用数字作为key
        request.setTemplateParams(params);
        
        return sendSms(request);
    }
    
    @Override
    public String getProviderName() {
        return "tencent";
    }
    
    /**
     * 将Map转换为数组（按key排序）
     */
    private String[] convertToArray(Map<String, String> params) {
        return params.values().toArray(new String[0]);
    }
}
