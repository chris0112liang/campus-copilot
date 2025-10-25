package com.smartcampus.notice.service.impl;
import com.smartcampus.notice.BaseTest;

import com.aliyun.dysmsapi20170525.Client;
import com.aliyun.dysmsapi20170525.models.SendSmsRequest;
import com.aliyun.dysmsapi20170525.models.SendSmsResponse;
import com.aliyun.dysmsapi20170525.models.SendSmsResponseBody;
import com.smartcampus.notice.dto.SmsRequest;
import com.smartcampus.notice.dto.SmsResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.lenient;

/**
 * 阿里云短信服务测试类 (TDD)
 * 
 * 注意：此测试类需要阿里云短信配置才能运行，暂时禁用
 *
 * @author BaSui
 * @date 2025-10-16
 */
@DisplayName("阿里云短信服务测试")
class AliyunSmsServiceTest extends BaseTest {
    
    private AliyunSmsService smsService;
    
    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        // 使用Mock的阿里云SDK客户端，避免真实调用API/SDK差异
        Client client = mock(Client.class);
        SendSmsResponse mockResp = new SendSmsResponse();
        SendSmsResponseBody body = new SendSmsResponseBody();
        body.setCode("OK");
        body.setBizId("biz-test-123");
        body.setMessage("OK");
        mockResp.setBody(body);
        try { lenient().when(client.sendSms(any(SendSmsRequest.class))).thenReturn(mockResp); } catch (Exception e) { throw new RuntimeException(e); }
        smsService = new AliyunSmsService(client);
    }
    
    @Test
    @DisplayName("发送单条短信 - 成功场景")
    void testSendSms_Success() {
        // Given
        SmsRequest request = new SmsRequest();
        request.setPhoneNumber("13800138000");
        request.setTemplateCode("SMS_123456");
        request.setSignName("智慧校园");
        
        Map<String, String> params = new HashMap<>();
        params.put("code", "123456");
        request.setTemplateParams(params);
        
        // When
        SmsResponse response = smsService.sendSms(request);
        
        // Then
        assertThat(response).isNotNull();
        assertThat(response.getProvider()).isEqualTo("aliyun");
    }
    
    @Test
    @DisplayName("发送验证码短信")
    void testSendVerificationCode() {
        // Given
        String phoneNumber = "13800138000";
        String code = "888888";
        
        // When
        SmsResponse response = smsService.sendVerificationCode(phoneNumber, code);
        
        // Then
        assertThat(response).isNotNull();
        assertThat(response.getProvider()).isEqualTo("aliyun");
    }
    
    @Test
    @DisplayName("获取服务提供商名称")
    void testGetProviderName() {
        // When
        String providerName = smsService.getProviderName();
        
        // Then
        assertThat(providerName).isEqualTo("aliyun");
    }
    
    @Test
    @DisplayName("发送短信 - 手机号为空")
    void testSendSms_EmptyPhoneNumber() {
        // Given
        SmsRequest request = new SmsRequest();
        request.setPhoneNumber("");
        request.setTemplateCode("SMS_123456");
        request.setSignName("智慧校园");
        
        // When
        SmsResponse response = smsService.sendSms(request);
        
        // Then
        assertThat(response).isNotNull();
        assertThat(response.isSuccess()).isFalse();
        assertThat(response.getErrorMessage()).contains("手机号不能为空");
    }
    
    @Test
    @DisplayName("发送短信 - 模板代码为空")
    void testSendSms_EmptyTemplateCode() {
        // Given
        SmsRequest request = new SmsRequest();
        request.setPhoneNumber("13800138000");
        request.setTemplateCode("");
        request.setSignName("智慧校园");
        
        // When
        SmsResponse response = smsService.sendSms(request);
        
        // Then
        assertThat(response).isNotNull();
        assertThat(response.isSuccess()).isFalse();
        assertThat(response.getErrorMessage()).contains("模板代码不能为空");
    }
}
