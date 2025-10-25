package com.smartcampus.common.infrastructure.sms;

import lombok.Builder;
import lombok.Data;
import lombok.Singular;

import java.util.Map;

/**
 * 短信模板
 *
 * @author BaSui
 * @date 2025-10-20
 */
@Data
@Builder
public class SmsTemplate {
    /**
     * 手机号
     */
    private String phone;

    /**
     * 模板代码
     */
    private String templateCode;

    /**
     * 模板参数
     */
    @Singular
    private Map<String, String> params;
}
