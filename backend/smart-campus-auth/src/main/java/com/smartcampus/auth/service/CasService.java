package com.smartcampus.auth.service;

import com.smartcampus.auth.dto.CasValidationResponse;

/**
 * CAS认证服务接口
 * 
 * @author BaSui
 * @date 2025-10-17
 */
public interface CasService {
    
    /**
     * 生成CAS登录URL
     * 
     * @return CAS登录URL
     */
    String generateLoginUrl();
    
    /**
     * 验证Service Ticket
     * 
     * @param ticket Service Ticket
     * @return 验证响应
     */
    CasValidationResponse validateServiceTicket(String ticket);
    
    /**
     * 生成CAS登出URL
     * 
     * @return CAS登出URL
     */
    String generateLogoutUrl();
    
    /**
     * 生成带回调的CAS登出URL
     * 
     * @param callbackUrl 回调URL
     * @return CAS登出URL
     */
    String generateLogoutUrl(String callbackUrl);
}
