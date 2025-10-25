package com.smartcampus.notice.service.impl;
import com.smartcampus.notice.BaseTest;

import com.smartcampus.notice.dto.SmsRequest;
import com.smartcampus.notice.dto.SmsResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 腾讯云短信服务测试类 (TDD)
 *
 * @author BaSui
 * @date 2025-10-16
 */
@DisplayName("腾讯云短信服务测试")
class TencentSmsServiceTest extends BaseTest {
    
    private TencentSmsService smsService;
    
    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        // 使用测试配置初始化
        smsService = new TencentSmsService("test-secret-id", "test-secret-key", "test-sdk-app-id");
    }
    
    @Test
    @DisplayName("发送单条短信 - 成功场景")
    void testSendSms_Success() {
        // Given
        SmsRequest request = new SmsRequest();
        request.setPhoneNumber("13800138000");
        request.setTemplateCode("123456");
        request.setSignName("智慧校园");
        
        Map<String, String> params = new HashMap<>();
        params.put("1", "123456"); // 腾讯云使用数字作为key
        request.setTemplateParams(params);
        
        // When
        SmsResponse response = smsService.sendSms(request);
        
        // Then
        assertThat(response).isNotNull();
        assertThat(response.getProvider()).isEqualTo("tencent");
    }
    
    @Test
    @DisplayName("发送验证码短信")
    void testSendVerificationCode() {
        // Given
        String phoneNumber = "13800138000";
        String code = "666666";
        
        // When
        SmsResponse response = smsService.sendVerificationCode(phoneNumber, code);
        
        // Then
        assertThat(response).isNotNull();
        assertThat(response.getProvider()).isEqualTo("tencent");
    }
    
    @Test
    @DisplayName("获取服务提供商名称")
    void testGetProviderName() {
        // When
        String providerName = smsService.getProviderName();
        
        // Then
        assertThat(providerName).isEqualTo("tencent");
    }
}
