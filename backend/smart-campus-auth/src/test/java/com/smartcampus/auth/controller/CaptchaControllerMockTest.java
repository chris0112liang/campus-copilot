package com.smartcampus.auth.controller;

import com.smartcampus.common.core.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.concurrent.TimeUnit;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * CaptchaController 纯Mock单元测试（无Spring Context）
 *
 * @author BaSui
 * @date 2025-10-16
 * @description TDD重构 - 使用纯Mock测试，无需加载Spring Context
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("验证码控制器Mock测试")
@ExtendWith(MockitoExtension.class)
class CaptchaControllerMockTest {

    private MockMvc mockMvc;

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @InjectMocks
    private CaptchaController captchaController;

    @BeforeEach
    public void setUp() {
        // 手动创建MockMvc（无需Spring Context）
        mockMvc = MockMvcBuilders.standaloneSetup(captchaController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        // Mock Redis操作
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
    }

    // ==================== 验证码生成成功场景 ====================

    @Test
    @DisplayName("验证码生成成功 - 正常场景")
    void getCaptcha_Success() throws Exception {
        // Arrange - 第一次请求，未超频
        when(valueOperations.get(startsWith("captcha:rate:"))).thenReturn(null);
        when(valueOperations.increment(startsWith("captcha:rate:"))).thenReturn(1L);
        // 注意：不需要Mock setIfAbsent，因为代码里没用
        // 注意：不需要Mock expire，让lenient()处理

        // Act & Assert
        mockMvc.perform(get("/api/auth/captcha")
                .header("X-Forwarded-For", "192.168.1.1"))
                .andExpect(status().isOk())
                .andExpect(header().exists("Captcha-UUID"))
                .andExpect(header().string("Content-Type", "image/png"))
                .andExpect(header().string("Cache-Control", "no-store, no-cache, must-revalidate"));

        // 验证Redis存储验证码
        verify(valueOperations, times(1)).set(
                startsWith("captcha:"),
                anyString(),
                eq(5L),
                eq(TimeUnit.MINUTES)
        );
    }

    @Test
    @DisplayName("验证码生成成功 - IP地址解析（X-Forwarded-For）")
    void getCaptcha_ParseIpFromXForwardedFor() throws Exception {
        // Arrange
        when(valueOperations.get(anyString())).thenReturn(null);
        when(valueOperations.increment(anyString())).thenReturn(1L);

        // Act & Assert
        mockMvc.perform(get("/api/auth/captcha")
                .header("X-Forwarded-For", "10.0.0.1, 192.168.1.1"))
                .andExpect(status().isOk());

        // 验证IP被正确解析（取第一个IP）
        verify(valueOperations, atLeastOnce()).get(contains("10.0.0.1"));
    }

    @Test
    @DisplayName("验证码生成成功 - IP地址解析（X-Real-IP）")
    void getCaptcha_ParseIpFromXRealIp() throws Exception {
        // Arrange
        when(valueOperations.get(anyString())).thenReturn(null);
        when(valueOperations.increment(anyString())).thenReturn(1L);

        // Act & Assert
        mockMvc.perform(get("/api/auth/captcha")
                .header("X-Real-IP", "172.16.0.1"))
                .andExpect(status().isOk());

        // 验证IP被正确解析
        verify(valueOperations, atLeastOnce()).get(contains("172.16.0.1"));
    }

    @Test
    @DisplayName("验证码生成成功 - 使用RemoteAddr")
    void getCaptcha_ParseIpFromRemoteAddr() throws Exception {
        // Arrange
        when(valueOperations.get(anyString())).thenReturn(null);
        when(valueOperations.increment(anyString())).thenReturn(1L);

        // Act & Assert
        mockMvc.perform(get("/api/auth/captcha"))
                .andExpect(status().isOk());

        // 验证使用了默认IP
        verify(valueOperations, atLeastOnce()).get(anyString());
    }

    // ==================== 验证码频率限制场景 ====================

    @Test
    @DisplayName("验证码生成失败 - 频率限制（60秒内第6次请求）")
    void getCaptcha_RateLimitExceeded() throws Exception {
        // Arrange - 模拟已经请求5次（达到限制）
        // 当currentCount >= 5时，直接抛出异常，不会调用increment
        when(valueOperations.get(startsWith("captcha:rate:"))).thenReturn("5");

        // Act & Assert
        mockMvc.perform(get("/api/auth/captcha")
                .header("X-Real-IP", "192.168.1.100"))
                .andExpect(status().isTooManyRequests()) // 429
                .andExpect(jsonPath("$.code").value(2006)); // ErrorCode.RATE_LIMIT_EXCEEDED = 2006

        // 验证没有存储验证码
        verify(valueOperations, never()).set(
                startsWith("captcha:"),
                anyString(),
                anyLong(),
                any(TimeUnit.class)
        );
        
        // 验证increment没有被调用（因为已经超限，直接抛异常）
        verify(valueOperations, never()).increment(anyString());
    }

    @Test
    @DisplayName("验证码生成成功 - 恰好第5次请求（未超频）")
    void getCaptcha_FifthRequestSuccess() throws Exception {
        // Arrange - 第5次请求
        when(valueOperations.get(startsWith("captcha:rate:"))).thenReturn("4");
        when(valueOperations.increment(startsWith("captcha:rate:"))).thenReturn(5L);

        // Act & Assert
        mockMvc.perform(get("/api/auth/captcha")
                .header("X-Real-IP", "192.168.1.100"))
                .andExpect(status().isOk());

        // 验证存储了验证码
        verify(valueOperations, times(1)).set(
                startsWith("captcha:"),
                anyString(),
                eq(5L),
                eq(TimeUnit.MINUTES)
        );
    }

    // ==================== 验证码内容测试 ====================

    @Test
    @DisplayName("验证码生成 - UUID唯一性验证")
    void getCaptcha_UniqueUUID() throws Exception {
        // Arrange
        when(valueOperations.get(anyString())).thenReturn(null);
        when(valueOperations.increment(anyString())).thenReturn(1L, 2L); // 两次请求

        // Act & Assert - 第一次请求
        String uuid1 = mockMvc.perform(get("/api/auth/captcha"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getHeader("Captcha-UUID");

        // Act & Assert - 第二次请求
        String uuid2 = mockMvc.perform(get("/api/auth/captcha"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getHeader("Captcha-UUID");

        // 验证UUID不同
        assert uuid1 != null && uuid2 != null && !uuid1.equals(uuid2) : "UUID应该不同";
    }

    @Test
    @DisplayName("验证码生成 - 图片内容非空")
    void getCaptcha_ImageNotEmpty() throws Exception {
        // Arrange
        when(valueOperations.get(anyString())).thenReturn(null);
        when(valueOperations.increment(anyString())).thenReturn(1L);

        // Act & Assert
        byte[] imageBytes = mockMvc.perform(get("/api/auth/captcha"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsByteArray();

        // 验证图片内容非空
        assert imageBytes != null && imageBytes.length > 0 : "图片内容不应为空";
    }
}
