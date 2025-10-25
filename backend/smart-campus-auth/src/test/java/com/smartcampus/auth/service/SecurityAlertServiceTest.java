package com.smartcampus.auth.service;

import com.smartcampus.auth.dto.DeviceInfo;
import com.smartcampus.auth.dto.LoginAttempt;
import com.smartcampus.auth.service.impl.DeviceFingerprintServiceImpl;
import com.smartcampus.common.infrastructure.sms.SmsResult;
import com.smartcampus.common.infrastructure.sms.SmsService;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.mapper.UserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 安全告警服务测试 - TDD开发
 * <p>
 * 测试sendSecurityAlert方法的短信通知功能
 * </p>
 *
 * @author BaSui
 * @date 2025-10-20
 * @description TDD开发 - 安全告警通知（短信）
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("安全告警服务测试")
@ExtendWith(MockitoExtension.class)
class SecurityAlertServiceTest {

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private SmsService smsService;

    @Mock
    private UserMapper userMapper;

    @Mock
    private ValueOperations<String, Object> valueOperations;

    @InjectMocks
    private DeviceFingerprintServiceImpl deviceFingerprintService;

    private LoginAttempt testAttempt;

    @BeforeEach
    public void setUp() {
        // 准备测试数据
        DeviceInfo deviceInfo = DeviceInfo.builder()
                .deviceType("Mobile")
                .os("iOS")
                .browser("Safari")
                .ip("192.168.1.100")
                .build();

        testAttempt = LoginAttempt.builder()
                .userId(1001L)
                .username("testuser")
                .deviceInfo(deviceInfo)
                .timestamp(LocalDateTime.now())
                .success(false)
                .build();

        // Mock Redis操作
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        
        // 手动注入 smsService（因为它是字段注入，@InjectMocks 无法自动注入）
        ReflectionTestUtils.setField(deviceFingerprintService, "smsService", smsService);
    }

    // ==================== TDD测试：安全告警短信通知 ====================

    @Test
    @DisplayName("TDD-1: 发送安全告警 - 用户有手机号，成功发送短信")
    void testSendSecurityAlert_WithPhone_Success() {
        // Given - 用户有手机号
        User mockUser = new User();
        mockUser.setPhone("13800138000");
        when(userMapper.selectById(1001L)).thenReturn(mockUser);
        
        // Mock短信发送成功
        when(smsService.sendLoginNotification(anyString(), anyString(), anyString()))
                .thenReturn(SmsResult.builder().success(true).build());

        // When - 发送安全告警
        deviceFingerprintService.sendSecurityAlert(testAttempt);

        // Then - 验证短信发送被调用
        verify(smsService, times(1)).sendLoginNotification(
                eq("13800138000"),
                anyString(), // location
                eq("192.168.1.100") // ip
        );
        
        // 验证Redis存储被调用
        verify(valueOperations, times(1)).set(anyString(), eq(testAttempt), eq(7L), any());
    }

    @Test
    @DisplayName("TDD-2: 发送安全告警 - 用户没有手机号，跳过短信发送")
    void testSendSecurityAlert_NoPhone_SkipSms() {
        // Given - 用户没有手机号
        User mockUser = new User();
        mockUser.setPhone(null);
        when(userMapper.selectById(1001L)).thenReturn(mockUser);
        // 不需要 stub smsService，因为它不应该被调用

        // When - 发送安全告警
        deviceFingerprintService.sendSecurityAlert(testAttempt);

        // Then - 不应调用短信服务
        verify(smsService, never()).sendLoginNotification(anyString(), anyString(), anyString());
        
        // 仍然记录到Redis
        verify(valueOperations, times(1)).set(anyString(), eq(testAttempt), eq(7L), any());
    }

    @Test
    @DisplayName("TDD-3: 发送安全告警 - 短信发送失败不影响主流程")
    void testSendSecurityAlert_SmsFailed_ContinueProcess() {
        // Given - 用户有手机号，但短信发送失败
        User mockUser = new User();
        mockUser.setPhone("13800138000");
        when(userMapper.selectById(1001L)).thenReturn(mockUser);
        
        // Mock短信发送失败（会被调用）
        doThrow(new RuntimeException("短信服务暂不可用"))
                .when(smsService).sendLoginNotification(anyString(), anyString(), anyString());

        // When - 发送安全告警（不应抛出异常）
        deviceFingerprintService.sendSecurityAlert(testAttempt);

        // Then - 验证短信服务被调用（尽管失败了）
        verify(smsService, times(1)).sendLoginNotification(anyString(), anyString(), anyString());
        
        // Then - 仍然记录到Redis
        verify(valueOperations, times(1)).set(anyString(), eq(testAttempt), eq(7L), any());
    }

    @Test
    @DisplayName("TDD-4: 发送安全告警 - 用户不存在，跳过短信发送")
    void testSendSecurityAlert_UserNotFound_SkipSms() {
        // Given - 用户不存在
        when(userMapper.selectById(1001L)).thenReturn(null);
        // 不需要 stub smsService，因为它不应该被调用

        // When - 发送安全告警
        deviceFingerprintService.sendSecurityAlert(testAttempt);

        // Then - 不应调用短信服务
        verify(smsService, never()).sendLoginNotification(anyString(), anyString(), anyString());
        
        // 仍然记录到Redis
        verify(valueOperations, times(1)).set(anyString(), eq(testAttempt), eq(7L), any());
    }

    @Test
    @DisplayName("TDD-5: 发送安全告警 - 空设备信息，使用默认值")
    void testSendSecurityAlert_NullDeviceInfo_UseDefaults() {
        // Given - 设备信息为空
        testAttempt = LoginAttempt.builder()
                .userId(1001L)
                .username("testuser")
                .deviceInfo(null)
                .timestamp(LocalDateTime.now())
                .success(false)
                .build();
        
        User mockUser = new User();
        mockUser.setPhone("13800138000");
        when(userMapper.selectById(1001L)).thenReturn(mockUser);
        
        when(smsService.sendLoginNotification(anyString(), anyString(), anyString()))
                .thenReturn(SmsResult.builder().success(true).build());

        // When - 发送安全告警（不应抛出空指针异常）
        deviceFingerprintService.sendSecurityAlert(testAttempt);

        // Then - 短信仍然发送，使用默认值
        verify(smsService, times(1)).sendLoginNotification(
                eq("13800138000"),
                eq("未知"), // 默认位置
                eq("未知")  // 默认IP
        );
    }
}
