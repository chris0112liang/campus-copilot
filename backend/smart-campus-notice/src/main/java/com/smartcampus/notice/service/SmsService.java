package com.smartcampus.notice.service;

import com.smartcampus.notice.dto.SmsRequest;
import com.smartcampus.notice.dto.SmsResponse;

import java.util.List;

/**
 * 短信服务抽象接口
 *
 * @author BaSui
 * @date 2025-10-16
 */
public interface SmsService {
    
    /**
     * 发送单条短信
     */
    SmsResponse sendSms(SmsRequest request);
    
    /**
     * 批量发送短信
     */
    List<SmsResponse> sendBatchSms(List<SmsRequest> requests);
    
    /**
     * 发送验证码短信
     */
    SmsResponse sendVerificationCode(String phoneNumber, String code);
    
    /**
     * 获取服务提供商名称
     */
    String getProviderName();
}
