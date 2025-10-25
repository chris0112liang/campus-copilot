package com.smartcampus.common.infrastructure.sms;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 短信发送结果
 *
 * @author BaSui
 * @date 2025-10-20
 */
@Data
@Builder
public class SmsResult {
    /**
     * 是否成功
     */
    private boolean success;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 业务ID（用于查询发送状态）
     */
    private String bizId;

    /**
     * 错误信息
     */
    private String errorMessage;

    /**
     * 错误代码
     */
    private String errorCode;

    /**
     * 发送时间
     */
    @Builder.Default
    private LocalDateTime sendTime = LocalDateTime.now();
}
