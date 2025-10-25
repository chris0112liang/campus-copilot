package com.smartcampus.notice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Map;

/**
 * 短信发送请求DTO
 *
 * @author BaSui
 * @date 2025-10-16
 */
@Data
@Schema(description = "短信发送请求")
public class SmsRequest {
    
    @Schema(description = "手机号")
    private String phoneNumber;
    
    @Schema(description = "短信模板代码")
    private String templateCode;
    
    @Schema(description = "模板参数(key-value格式)")
    private Map<String, String> templateParams;
    
    @Schema(description = "短信签名")
    private String signName;
}
