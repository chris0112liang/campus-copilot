package com.smartcampus.notice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 短信发送响应DTO
 *
 * @author BaSui
 * @date 2025-10-16
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SmsResponse {
    
    /**
     * 是否成功
     */
    private boolean success;
    
    /**
     * 消息ID（供应商返回）
     */
    private String messageId;
    
    /**
     * 错误消息
     */
    private String errorMessage;
    
    /**
     * 供应商名称（aliyun/tencent）
     */
    private String provider;
    
    public static SmsResponse success(String messageId, String provider) {
        return new SmsResponse(true, messageId, null, provider);
    }
    
    public static SmsResponse failure(String errorMessage, String provider) {
        return new SmsResponse(false, null, errorMessage, provider);
    }
}
