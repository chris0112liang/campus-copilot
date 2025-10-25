package com.smartcampus.auth.controller;

import com.smartcampus.auth.dto.CasValidationResponse;
import com.smartcampus.auth.service.AuthService;
import com.smartcampus.auth.service.CasService;
import com.smartcampus.common.core.exception.BusinessException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.HashMap;
import java.util.Map;

/**
 * CAS认证控制器
 * 
 * @author BaSui
 * @date 2025-10-17
 */
@Slf4j
@RestController
@RequestMapping("/api/auth/cas")
@RequiredArgsConstructor
@Tag(name = "CAS认证", description = "CAS单点登录认证接口")
@ConditionalOnProperty(name = "auth.cas.enabled", havingValue = "true")
public class CasAuthController {
    
    private final CasService casService;
    private final AuthService authService;
    
    @GetMapping("/login")
    @Operation(summary = "获取CAS登录URL", description = "返回CAS Server登录页面URL，前端重定向到此URL进行登录")
    public ResponseEntity<String> getCasLoginUrl() {
        String loginUrl = casService.generateLoginUrl();
        log.info("Generated CAS login URL: {}", loginUrl);
        return ResponseEntity.ok(loginUrl);
    }
    
    @GetMapping("/callback")
    @Operation(summary = "CAS回调接口", description = "CAS Server认证成功后回调此接口，验证票据并返回JWT Token")
    public ResponseEntity<?> casCallback(
            @Parameter(description = "Service Ticket", required = true)
            @RequestParam("ticket") String ticket) {
        
        if (!StringUtils.hasText(ticket)) {
            throw new IllegalArgumentException("Ticket parameter is required");
        }
        
        log.info("Received CAS callback with ticket: {}", ticket);
        
        // 验证票据
        CasValidationResponse validationResponse = casService.validateServiceTicket(ticket);
        
        if (!validationResponse.isSuccess()) {
            log.error("CAS ticket validation failed: {}", validationResponse.getErrorMessage());
            throw new BusinessException("CAS authentication failed: " + validationResponse.getErrorMessage());
        }
        
        // 生成JWT Token
        String jwtToken = authService.generateTokenForCasUser(validationResponse.getUsername());
        
        // 返回Token和用户信息
        Map<String, Object> result = new HashMap<>();
        result.put("token", jwtToken);
        result.put("username", validationResponse.getUsername());
        result.put("email", validationResponse.getEmail());
        result.put("displayName", validationResponse.getDisplayName());
        
        log.info("CAS authentication successful for user: {}", validationResponse.getUsername());
        
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/logout")
    @Operation(summary = "获取CAS登出URL", description = "返回CAS Server登出URL")
    public ResponseEntity<String> casLogout() {
        String logoutUrl = casService.generateLogoutUrl();
        log.info("Generated CAS logout URL: {}", logoutUrl);
        return ResponseEntity.ok(logoutUrl);
    }
    
    @GetMapping("/logout-with-callback")
    @Operation(summary = "获取带回调的CAS登出URL", description = "返回CAS Server登出URL，登出后重定向到指定页面")
    public ResponseEntity<String> casLogout(
            @Parameter(description = "登出后回调URL")
            @RequestParam(value = "callbackUrl", required = false) String callbackUrl) {
        
        String logoutUrl = StringUtils.hasText(callbackUrl) 
                ? casService.generateLogoutUrl(callbackUrl)
                : casService.generateLogoutUrl();
        
        log.info("Generated CAS logout URL with callback: {}", logoutUrl);
        return ResponseEntity.ok(logoutUrl);
    }
}
