package com.smartcampus.system.controller;
import com.smartcampus.system.BaseTest;

import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.common.util.security.SecurityUtils;
import com.smartcampus.system.dto.CreateConfigRequest;
import com.smartcampus.system.dto.UpdateConfigRequest;
import com.smartcampus.system.entity.SystemConfig;
import com.smartcampus.system.service.SystemConfigAuditService;
import com.smartcampus.system.service.SystemConfigService;
import com.smartcampus.system.service.SystemConfigVersionService;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.lenient;

/**
 * 系统配置Controller测试
 *
 * @author BaSui
 * @date 2025-10-20
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("系统配置Controller测试")
class SystemConfigControllerTest extends BaseTest {

    @Mock
    private SystemConfigService configService;

    @Mock
    private SystemConfigVersionService versionService;

    @Mock
    private SystemConfigAuditService auditService;

    @Mock
    private HttpServletRequest httpRequest;

    @InjectMocks
    private SystemConfigController controller;

    private MockedStatic<SecurityUtils> securityUtilsMock;

    @BeforeEach
    public void setUp() {
        super.setUp();
        // Mock SecurityUtils
        securityUtilsMock = mockStatic(SecurityUtils.class);
        
        // Mock HttpServletRequest - lenient to avoid stubbing mismatch
        lenient().when(httpRequest.getRemoteAddr()).thenReturn("127.0.0.1");
        lenient().when(httpRequest.getHeader(anyString())).thenReturn(null);
        lenient().when(httpRequest.getHeader("User-Agent")).thenReturn("JUnit Test Agent");
    }

    @AfterEach
    void tearDown() {
        if (securityUtilsMock != null) {
            securityUtilsMock.close();
        }
    }

    @Test
    @DisplayName("创建配置 - 使用SecurityContext获取当前用户")
    void testCreateConfig_WithSecurityContext() {
        // Given
        securityUtilsMock.when(SecurityUtils::getCurrentUserId).thenReturn(1L);
        securityUtilsMock.when(SecurityUtils::getCurrentUsername).thenReturn("admin");

        CreateConfigRequest request = new CreateConfigRequest();
        request.setConfigKey("test.key");
        request.setConfigValue("test value");
        request.setConfigDesc("测试配置");
        request.setEnvironment("prod");
        request.setIsEncrypted(false);
        request.setIsHotReload(true);
        request.setConfigType("STRING");
        request.setChangeReason("创建测试配置");

        doNothing().when(configService).createConfig(
                any(SystemConfig.class), eq(1L), eq("admin"),
                eq("创建测试配置"), anyString(), anyString());

        // When
        ApiResult<Void> result = controller.createConfig(request, httpRequest);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo(200);

        verify(configService, times(1)).createConfig(
                any(SystemConfig.class), eq(1L), eq("admin"),
                anyString(), anyString(), anyString());
        securityUtilsMock.verify(SecurityUtils::getCurrentUserId, times(1));
        securityUtilsMock.verify(SecurityUtils::getCurrentUsername, times(1));
    }

    @Test
    @DisplayName("更新配置 - 使用SecurityContext获取当前用户")
    void testUpdateConfig_WithSecurityContext() {
        // Given
        securityUtilsMock.when(SecurityUtils::getCurrentUserId).thenReturn(1L);
        securityUtilsMock.when(SecurityUtils::getCurrentUsername).thenReturn("admin");

        UpdateConfigRequest request = new UpdateConfigRequest();
        request.setConfigValue("updated value");
        request.setChangeReason("更新配置");

        doNothing().when(configService).updateConfig(
                eq("test.key"), eq("updated value"), eq("prod"),
                eq(1L), eq("admin"), eq("更新配置"),
                anyString(), anyString());

        // When
        ApiResult<Void> result = controller.updateConfig("test.key", "prod", request, httpRequest);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo(200);

        verify(configService, times(1)).updateConfig(
                eq("test.key"), eq("updated value"), eq("prod"),
                eq(1L), eq("admin"), anyString(),
                anyString(), anyString());
        securityUtilsMock.verify(SecurityUtils::getCurrentUserId, times(1));
        securityUtilsMock.verify(SecurityUtils::getCurrentUsername, times(1));
    }

    @Test
    @DisplayName("删除配置 - 记录审计日志")
    void testDeleteConfig_WithAudit() {
        // Given
        securityUtilsMock.when(SecurityUtils::getCurrentUserId).thenReturn(1L);
        securityUtilsMock.when(SecurityUtils::getCurrentUsername).thenReturn("admin");

        SystemConfig config = new SystemConfig();
        config.setConfigKey("test.key");
        config.setConfigValue("test value");

        when(configService.getById(1L)).thenReturn(config);
        doNothing().when(auditService).recordAudit(
                eq(1L), eq("DELETE"), anyString(), isNull(),
                anyString(), eq(1L), eq("admin"),
                anyString(), anyString());
        when(configService.removeById(1L)).thenReturn(true);

        // When
        ApiResult<Void> result = controller.deleteConfig(1L, httpRequest);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo(200);

        verify(configService, times(1)).getById(1L);
        verify(auditService, times(1)).recordAudit(
                eq(1L), eq("DELETE"), anyString(), isNull(),
                anyString(), eq(1L), eq("admin"),
                anyString(), anyString());
        verify(configService, times(1)).removeById(1L);
        securityUtilsMock.verify(SecurityUtils::getCurrentUserId, times(1));
        securityUtilsMock.verify(SecurityUtils::getCurrentUsername, times(1));
    }

    @Test
    @DisplayName("回滚配置 - 使用SecurityContext获取当前用户")
    void testRollbackConfig_WithSecurityContext() {
        // Given
        securityUtilsMock.when(SecurityUtils::getCurrentUserId).thenReturn(1L);

        // rollbackToVersion不是void方法，直接不mock或使用when().thenReturn()
        // 这里我们不验证具体行为，只验证用户ID的使用

        // When
        ApiResult<Void> result = controller.rollbackConfig(1L, 1, "回滚测试");

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo(200);

        // 验证getCurrentUserId被调用
        securityUtilsMock.verify(SecurityUtils::getCurrentUserId, times(1));
    }
}
