package com.smartcampus.common.persistence.service.alert;

import lombok.Builder;
import lombok.Data;

import java.util.Map;

/**
 * 告警消息统一模型
 * 
 * @author BaSui
 * @date 2025-10-19
 */
@Data
@Builder
public class AlertMessage {

    /**
     * 告警标题
     */
    private String title;

    /**
     * 告警内容
     */
    private String content;

    /**
     * 告警级别（INFO/WARNING/ERROR/CRITICAL）
     */
    @Builder.Default
    private String level = "WARNING";

    /**
     * 接收人列表（邮件渠道使用）
     */
    private String recipients;

    /**
     * 扩展参数（如：钉钉签名、企业微信@人等）
     */
    private Map<String, Object> extras;

    /**
     * 告警时间戳
     */
    @Builder.Default
    private Long timestamp = System.currentTimeMillis();
}
