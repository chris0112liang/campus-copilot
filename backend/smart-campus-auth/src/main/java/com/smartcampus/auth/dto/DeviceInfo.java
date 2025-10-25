package com.smartcampus.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 设备信息
 *
 * @author BaSui
 * @date 2025-10-16
 * @description 用于设备指纹识别
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeviceInfo implements Serializable {

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 设备ID（客户端生成）
     */
    private String deviceId;

    /**
     * IP地址
     */
    private String ip;

    /**
     * User-Agent
     */
    private String userAgent;

    /**
     * 操作系统
     */
    private String os;

    /**
     * 浏览器
     */
    private String browser;

    /**
     * 设备类型（PC/Mobile/Tablet）
     */
    private String deviceType;

    /**
     * 首次登录时间
     */
    private LocalDateTime firstLoginTime;

    /**
     * 最后登录时间
     */
    private LocalDateTime lastLoginTime;

    /**
     * 登录次数
     */
    private Integer loginCount;

    /**
     * 是否可信设备
     */
    private Boolean trusted;
}
