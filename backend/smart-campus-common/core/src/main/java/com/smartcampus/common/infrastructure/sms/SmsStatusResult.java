package com.smartcampus.common.infrastructure.sms;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 短信状态查询结果
 *
 * @author BaSui
 * @date 2025-10-20
 */
@Data
@Builder
public class SmsStatusResult {
    /**
     * 是否成功
     */
    private boolean success;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 业务ID
     */
    private String bizId;

    /**
     * 发送状态（1-等待回执，2-发送失败，3-发送成功）
     */
    private Integer sendStatus;

    /**
     * 发送时间
     */
    private LocalDateTime sendTime;

    /**
     * 接收时间
     */
    private LocalDateTime receiveTime;

    /**
     * 错误信息
     */
    private String errorMessage;
}
