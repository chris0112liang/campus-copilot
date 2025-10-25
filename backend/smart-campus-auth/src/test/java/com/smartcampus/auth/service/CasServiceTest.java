package com.smartcampus.auth.service;

import com.smartcampus.auth.dto.CasValidationResponse;
import com.smartcampus.auth.service.impl.CasServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * CAS服务测试
 * TDD红阶段 - 测试驱动CAS协议实现
 * 
 * @author BaSui
 * @date 2025-10-17
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CAS服务单元测试")
@ExtendWith(MockitoExtension.class)
class CasServiceTest {

    @Mock
    private RestTemplate restTemplate;

    private CasService casService;

    // CAS Server配置
    private static final String CAS_SERVER_URL = "https://cas.example.edu";
    private static final String SERVICE_URL = "http://localhost:8100/api/auth/cas/callback";

    @BeforeEach
    public void setUp() {
        casService = new CasServiceImpl(CAS_SERVER_URL, SERVICE_URL, restTemplate);
    }

    @Test
    @DisplayName("生成CAS登录URL")
    void testGenerateLoginUrl() {
        // When
        String loginUrl = casService.generateLoginUrl();

        // Then
        assertNotNull(loginUrl);
        assertTrue(loginUrl.startsWith(CAS_SERVER_URL + "/login"));
        assertTrue(loginUrl.contains("service=" + SERVICE_URL));
    }

    @Test
    @DisplayName("验证有效的Service Ticket")
    void testValidateServiceTicket_Success() {
        // Given
        String ticket = "ST-1234567890-abcdefghij";
        String xmlResponse = """
            <cas:serviceResponse xmlns:cas='http://www.yale.edu/tp/cas'>
                <cas:authenticationSuccess>
                    <cas:user>admin</cas:user>
                    <cas:attributes>
                        <cas:email>admin@example.edu</cas:email>
                        <cas:displayName>Admin User</cas:displayName>
                    </cas:attributes>
                </cas:authenticationSuccess>
            </cas:serviceResponse>
            """;

        when(restTemplate.getForObject(anyString(), eq(String.class)))
            .thenReturn(xmlResponse);

        // When
        CasValidationResponse response = casService.validateServiceTicket(ticket);

        // Then
        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals("admin", response.getUsername());
        assertEquals("admin@example.edu", response.getEmail());
        assertEquals("Admin User", response.getDisplayName());
    }

    @Test
    @DisplayName("验证无效的Service Ticket")
    void testValidateServiceTicket_Failure() {
        // Given
        String ticket = "ST-INVALID";
        String xmlResponse = """
            <cas:serviceResponse xmlns:cas='http://www.yale.edu/tp/cas'>
                <cas:authenticationFailure code='INVALID_TICKET'>
                    Ticket 'ST-INVALID' not recognized
                </cas:authenticationFailure>
            </cas:serviceResponse>
            """;

        when(restTemplate.getForObject(anyString(), eq(String.class)))
            .thenReturn(xmlResponse);

        // When
        CasValidationResponse response = casService.validateServiceTicket(ticket);

        // Then
        assertNotNull(response);
        assertFalse(response.isSuccess());
        assertTrue(response.getErrorMessage().contains("INVALID_TICKET"));
    }

    @Test
    @DisplayName("验证票据时抛出异常")
    void testValidateServiceTicket_Exception() {
        // Given
        String ticket = "ST-1234567890-abcdefghij";

        when(restTemplate.getForObject(anyString(), eq(String.class)))
            .thenThrow(new RuntimeException("Network error"));

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            casService.validateServiceTicket(ticket);
        });
    }

    @Test
    @DisplayName("生成CAS登出URL")
    void testGenerateLogoutUrl() {
        // When
        String logoutUrl = casService.generateLogoutUrl();

        // Then
        assertNotNull(logoutUrl);
        assertTrue(logoutUrl.startsWith(CAS_SERVER_URL + "/logout"));
    }

    @Test
    @DisplayName("生成带回调的CAS登出URL")
    void testGenerateLogoutUrlWithCallback() {
        // Given
        String callbackUrl = "http://localhost:5173/login";

        // When
        String logoutUrl = casService.generateLogoutUrl(callbackUrl);

        // Then
        assertNotNull(logoutUrl);
        assertTrue(logoutUrl.contains("service=" + callbackUrl));
    }

    @Test
    @DisplayName("验证空票据")
    void testValidateServiceTicket_EmptyTicket() {
        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            casService.validateServiceTicket("");
        });
    }

    @Test
    @DisplayName("验证null票据")
    void testValidateServiceTicket_NullTicket() {
        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            casService.validateServiceTicket(null);
        });
    }
}
