package com.smartcampus.auth.service;

import com.smartcampus.auth.dto.DeviceInfo;
import com.smartcampus.auth.dto.LoginAttempt;
import com.smartcampus.auth.service.impl.DeviceFingerprintServiceImpl;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.infrastructure.sms.SmsService;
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

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 设备指纹服务测试
 *
 * @author BaSui
 * @date 2025-10-16
 * @description 测试设备指纹识别和异常登录检测功能
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("设备指纹服务测试")
@ExtendWith(MockitoExtension.class)
class DeviceFingerprintServiceTest {

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private ValueOperations<String, Object> valueOperations;

    // Ensure service constructor dependencies are satisfied in unit tests
    @Mock
    private UserMapper userMapper;

    @Mock
    private SmsService smsService;

    @InjectMocks
    private DeviceFingerprintServiceImpl deviceFingerprintService;

    private DeviceInfo normalDevice;
    private DeviceInfo newDevice;

    @BeforeEach
    public void setUp() {
        normalDevice = DeviceInfo.builder()
                .userId(1L)
                .ip("192.168.1.100")
                .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                .deviceId("device-123")
                .os("Windows 10")
                .browser("Chrome 120")
                .build();

        newDevice = DeviceInfo.builder()
                .userId(1L)
                .ip("103.45.67.89")
                .userAgent("Mozilla/5.0 (iPhone; CPU iPhone OS 16_0 like Mac OS X)")
                .deviceId("device-456")
                .os("iOS 16")
                .browser("Safari")
                .build();

        lenient().when(redisTemplate.opsForValue()).thenReturn(valueOperations);
    }

    @Test
    @DisplayName("1. 生成设备指纹 - 基于User-Agent和IP")
    void testGenerateDeviceFingerprint() {
        // When
        String fingerprint = deviceFingerprintService.generateFingerprint(normalDevice);

        // Then
        assertNotNull(fingerprint);
        assertEquals(64, fingerprint.length()); // SHA-256生成64位十六进制字符串
    }

    @Test
    @DisplayName("2. 相同设备生成相同指纹")
    void testSameFingerprintForSameDevice() {
        // When
        String fingerprint1 = deviceFingerprintService.generateFingerprint(normalDevice);
        String fingerprint2 = deviceFingerprintService.generateFingerprint(normalDevice);

        // Then
        assertEquals(fingerprint1, fingerprint2);
    }

    @Test
    @DisplayName("3. 不同设备生成不同指纹")
    void testDifferentFingerprintForDifferentDevice() {
        // When
        String fingerprint1 = deviceFingerprintService.generateFingerprint(normalDevice);
        String fingerprint2 = deviceFingerprintService.generateFingerprint(newDevice);

        // Then
        assertNotEquals(fingerprint1, fingerprint2);
    }

    @Test
    @DisplayName("4. 记录设备首次登录")
    void testRecordDeviceFirstLogin() {
        // Given
        String fingerprint = "test-fingerprint-123";
        
        // When
        deviceFingerprintService.recordDevice(1L, fingerprint, normalDevice);

        // Then
        verify(valueOperations, times(1)).set(
                eq("device:1:" + fingerprint),
                any(DeviceInfo.class),
                eq(90L),
                eq(TimeUnit.DAYS)
        );
    }

    @Test
    @DisplayName("5. 检查设备是否已知 - 已知设备")
    void testIsKnownDevice_Known() {
        // Given
        String fingerprint = "test-fingerprint-123";
        when(redisTemplate.hasKey("device:1:" + fingerprint)).thenReturn(true);

        // When
        boolean isKnown = deviceFingerprintService.isKnownDevice(1L, fingerprint);

        // Then
        assertTrue(isKnown);
    }

    @Test
    @DisplayName("6. 检查设备是否已知 - 未知设备")
    void testIsKnownDevice_Unknown() {
        // Given
        String fingerprint = "unknown-fingerprint";
        when(redisTemplate.hasKey("device:1:" + fingerprint)).thenReturn(false);

        // When
        boolean isKnown = deviceFingerprintService.isKnownDevice(1L, fingerprint);

        // Then
        assertFalse(isKnown);
    }

    @Test
    @DisplayName("7. 检测异常登录 - 新设备登录")
    void testDetectAnomalousLogin_NewDevice() {
        // Given
        LoginAttempt attempt = LoginAttempt.builder()
                .userId(1L)
                .deviceInfo(newDevice)
                .success(true)
                .timestamp(LocalDateTime.now())
                .build();

        when(valueOperations.get(anyString())).thenReturn(null); // 未知设备

        // When
        boolean isAnomalous = deviceFingerprintService.detectAnomalousLogin(attempt);

        // Then
        assertTrue(isAnomalous, "新设备登录应被标记为异常");
    }

    @Test
    @DisplayName("8. 检测异常登录 - 异常IP地址")
    void testDetectAnomalousLogin_AnomalousIP() {
        // Given
        DeviceInfo deviceWithAnomalousIP = DeviceInfo.builder()
                .userId(1L)
                .ip("103.45.67.89") // 国外IP
                .userAgent(normalDevice.getUserAgent())
                .deviceId(normalDevice.getDeviceId())
                .os(normalDevice.getOs())
                .browser(normalDevice.getBrowser())
                .build();

        LoginAttempt attempt = LoginAttempt.builder()
                .userId(1L)
                .deviceInfo(deviceWithAnomalousIP)
                .success(true)
                .timestamp(LocalDateTime.now())
                .build();

        // 保存历史IP
        List<String> historicalIPs = Arrays.asList("192.168.1.100", "192.168.1.101");
        when(valueOperations.get("user:1:historical_ips")).thenReturn(historicalIPs);

        // When
        boolean isAnomalous = deviceFingerprintService.detectAnomalousLogin(attempt);

        // Then
        assertTrue(isAnomalous, "来自异常IP的登录应被标记为异常");
    }

    @Test
    @DisplayName("9. 检测异常登录 - 短时间内多地登录")
    void testDetectAnomalousLogin_MultipleLocations() {
        // Given
        // 第一次登录：北京
        LoginAttempt attempt1 = LoginAttempt.builder()
                .userId(1L)
                .deviceInfo(normalDevice)
                .success(true)
                .timestamp(LocalDateTime.now().minusMinutes(10))
                .build();

        // 第二次登录：上海（10分钟后）
        DeviceInfo shanghaiDevice = DeviceInfo.builder()
                .userId(1L)
                .ip("180.168.1.1") // 上海IP
                .userAgent(normalDevice.getUserAgent())
                .deviceId("device-shanghai")
                .os(normalDevice.getOs())
                .browser(normalDevice.getBrowser())
                .build();

        LoginAttempt attempt2 = LoginAttempt.builder()
                .userId(1L)
                .deviceInfo(shanghaiDevice)
                .success(true)
                .timestamp(LocalDateTime.now())
                .build();

        // Mock所有可能的Redis调用
        lenient().when(valueOperations.get(anyString())).thenReturn(null);
        when(valueOperations.get("user:1:recent_login")).thenReturn(attempt1);
        lenient().when(redisTemplate.hasKey(anyString())).thenReturn(false);

        // When
        boolean isAnomalous = deviceFingerprintService.detectAnomalousLogin(attempt2);

        // Then
        assertTrue(isAnomalous, "短时间内多地登录应被标记为异常");
    }

    @Test
    @DisplayName("10. 检测异常登录 - 正常登录")
    void testDetectAnomalousLogin_Normal() {
        // Given
        LoginAttempt attempt = LoginAttempt.builder()
                .userId(1L)
                .deviceInfo(normalDevice)
                .success(true)
                .timestamp(LocalDateTime.now())
                .build();

        String fingerprint = deviceFingerprintService.generateFingerprint(normalDevice);
        
        // Mock所有可能的Redis调用
        lenient().when(valueOperations.get(anyString())).thenReturn(null);
        when(redisTemplate.hasKey("device:1:" + fingerprint)).thenReturn(true);
        List<String> historicalIPs = Arrays.asList("192.168.1.100", "192.168.1.101");
        when(valueOperations.get("user:1:historical_ips")).thenReturn(historicalIPs);

        // When
        boolean isAnomalous = deviceFingerprintService.detectAnomalousLogin(attempt);

        // Then
        assertFalse(isAnomalous, "已知设备的正常登录不应被标记为异常");
    }

    @Test
    @DisplayName("11. 发送安全告警通知")
    void testSendSecurityAlert() {
        // Given
        LoginAttempt attempt = LoginAttempt.builder()
                .userId(1L)
                .deviceInfo(newDevice)
                .success(true)
                .timestamp(LocalDateTime.now())
                .build();

        // When
        deviceFingerprintService.sendSecurityAlert(attempt);

        // Then
        // 验证告警记录已保存
        verify(valueOperations, times(1)).set(
                anyString(),
                any(),
                anyLong(),
                any(TimeUnit.class)
        );
    }

    @Test
    @DisplayName("12. 获取用户所有已知设备")
    void testGetKnownDevices() {
        // Given
        Long userId = 1L;
        when(redisTemplate.keys("device:" + userId + ":*")).thenReturn(
                java.util.Set.of(
                        "device:1:fingerprint1",
                        "device:1:fingerprint2"
                )
        );
        when(valueOperations.get("device:1:fingerprint1")).thenReturn(normalDevice);
        when(valueOperations.get("device:1:fingerprint2")).thenReturn(newDevice);

        // When
        List<DeviceInfo> result = deviceFingerprintService.getKnownDevices(userId);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains(normalDevice), "结果应包含normalDevice");
        assertTrue(result.contains(newDevice), "结果应包含newDevice");
    }

    @Test
    @DisplayName("13. 移除设备信任")
    void testRemoveDeviceTrust() {
        // Given
        Long userId = 1L;
        String fingerprint = "test-fingerprint-123";

        // When
        deviceFingerprintService.removeDeviceTrust(userId, fingerprint);

        // Then
        verify(redisTemplate, times(1)).delete("device:" + userId + ":" + fingerprint);
    }

    @Test
    @DisplayName("14. 登录失败次数限制 - 5次失败后锁定")
    void testLoginFailureLimit() {
        // Given
        Long userId = 1L;
        String ip = "192.168.1.100";
        
        // 模拟已经失败4次
        when(valueOperations.get("login_failure:" + userId + ":" + ip)).thenReturn(4);

        // When & Then
        assertThrows(BusinessException.class, () -> {
            deviceFingerprintService.recordLoginFailure(userId, ip);
        });
    }

    @Test
    @DisplayName("15. 清除登录失败记录")
    void testClearLoginFailures() {
        // Given
        Long userId = 1L;
        String ip = "192.168.1.100";

        // When
        deviceFingerprintService.clearLoginFailures(userId, ip);

        // Then
        verify(redisTemplate, times(1)).delete("login_failure:" + userId + ":" + ip);
    }
}
