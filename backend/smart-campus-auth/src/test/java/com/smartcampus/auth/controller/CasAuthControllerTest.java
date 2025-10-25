package com.smartcampus.auth.controller;

import com.smartcampus.auth.dto.CasValidationResponse;
import com.smartcampus.auth.service.AuthService;
import com.smartcampus.auth.service.CasService;
import com.smartcampus.common.core.exception.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * CAS认证控制器测试
 * TDD红阶段 - 测试CAS登录/登出流程
 * 
 * @author BaSui
 * @date 2025-10-17
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CAS认证控制器单元测试")
@ExtendWith(MockitoExtension.class)
class CasAuthControllerTest {

    @Mock
    private CasService casService;

    @Mock
    private AuthService authService;

    private CasAuthController casAuthController;

    @BeforeEach
    public void setUp() {
        casAuthController = new CasAuthController(casService, authService);
    }

    @Test
    @DisplayName("获取CAS登录URL")
    void testGetCasLoginUrl() {
        // Given
        String expectedUrl = "https://cas.example.edu/login?service=http://localhost:8100/api/auth/cas/callback";
        when(casService.generateLoginUrl()).thenReturn(expectedUrl);

        // When
        ResponseEntity<String> response = casAuthController.getCasLoginUrl();

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedUrl, response.getBody());
        verify(casService, times(1)).generateLoginUrl();
    }

    @Test
    @DisplayName("CAS回调成功 - 验证票据并登录")
    void testCasCallback_Success() {
        // Given
        String ticket = "ST-1234567890-abcdefghij";
        CasValidationResponse validationResponse = new CasValidationResponse();
        validationResponse.setSuccess(true);
        validationResponse.setUsername("admin");

        String jwtToken = "mock-jwt-token-for-testing";

        when(casService.validateServiceTicket(ticket)).thenReturn(validationResponse);
        when(authService.generateTokenForCasUser("admin")).thenReturn(jwtToken);

        // When
        ResponseEntity<?> response = casAuthController.casCallback(ticket);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        verify(casService, times(1)).validateServiceTicket(ticket);
        verify(authService, times(1)).generateTokenForCasUser("admin");
    }

    @Test
    @DisplayName("CAS回调失败 - 票据无效")
    void testCasCallback_InvalidTicket() {
        // Given
        String ticket = "ST-INVALID";
        CasValidationResponse validationResponse = new CasValidationResponse();
        validationResponse.setSuccess(false);
        validationResponse.setErrorMessage("INVALID_TICKET");

        when(casService.validateServiceTicket(ticket)).thenReturn(validationResponse);

        // When & Then
        assertThrows(BusinessException.class, () -> {
            casAuthController.casCallback(ticket);
        });

        verify(casService, times(1)).validateServiceTicket(ticket);
        verify(authService, never()).generateTokenForCasUser(anyString());
    }

    @Test
    @DisplayName("CAS回调失败 - 缺少票据参数")
    void testCasCallback_MissingTicket() {
        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            casAuthController.casCallback(null);
        });

        verify(casService, never()).validateServiceTicket(anyString());
    }

    @Test
    @DisplayName("CAS登出 - 生成登出URL")
    void testCasLogout() {
        // Given
        String expectedUrl = "https://cas.example.edu/logout";
        when(casService.generateLogoutUrl()).thenReturn(expectedUrl);

        // When
        ResponseEntity<String> response = casAuthController.casLogout();

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedUrl, response.getBody());
        verify(casService, times(1)).generateLogoutUrl();
    }

    @Test
    @DisplayName("CAS登出带回调URL")
    void testCasLogoutWithCallback() {
        // Given
        String callbackUrl = "http://localhost:5173/login";
        String expectedUrl = "https://cas.example.edu/logout?service=" + callbackUrl;
        when(casService.generateLogoutUrl(callbackUrl)).thenReturn(expectedUrl);

        // When
        ResponseEntity<String> response = casAuthController.casLogout(callbackUrl);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedUrl, response.getBody());
        verify(casService, times(1)).generateLogoutUrl(callbackUrl);
    }
}
