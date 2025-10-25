package com.smartcampus.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 登录尝试记录
 *
 * @author BaSui
 * @date 2025-10-16
 * @description 用于异常登录检测
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginAttempt implements Serializable {

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户名
     */
    private String username;

    /**
     * 设备信息
     */
    private DeviceInfo deviceInfo;

    /**
     * 登录是否成功
     */
    private Boolean success;

    /**
     * 登录时间
     */
    private LocalDateTime timestamp;

    /**
     * 失败原因
     */
    private String failureReason;

    /**
     * 是否为异常登录
     */
    private Boolean anomalous;
}
