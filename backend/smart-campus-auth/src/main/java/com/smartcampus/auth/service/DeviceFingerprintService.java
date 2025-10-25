package com.smartcampus.auth.service;

import com.smartcampus.auth.dto.DeviceInfo;
import com.smartcampus.auth.dto.LoginAttempt;

import java.util.List;

/**
 * 设备指纹服务
 *
 * @author BaSui
 * @date 2025-10-16
 * @description 设备指纹识别和异常登录检测
 */
public interface DeviceFingerprintService {

    /**
     * 生成设备指纹
     *
     * @param deviceInfo 设备信息
     * @return 设备指纹（SHA-256哈希）
     */
    String generateFingerprint(DeviceInfo deviceInfo);

    /**
     * 记录设备信息
     *
     * @param userId 用户ID
     * @param fingerprint 设备指纹
     * @param deviceInfo 设备信息
     */
    void recordDevice(Long userId, String fingerprint, DeviceInfo deviceInfo);

    /**
     * 检查设备是否已知
     *
     * @param userId 用户ID
     * @param fingerprint 设备指纹
     * @return 是否为已知设备
     */
    boolean isKnownDevice(Long userId, String fingerprint);

    /**
     * 检测异常登录
     *
     * @param attempt 登录尝试记录
     * @return 是否为异常登录
     */
    boolean detectAnomalousLogin(LoginAttempt attempt);

    /**
     * 发送安全告警
     *
     * @param attempt 登录尝试记录
     */
    void sendSecurityAlert(LoginAttempt attempt);

    /**
     * 获取用户所有已知设备
     *
     * @param userId 用户ID
     * @return 已知设备列表
     */
    List<DeviceInfo> getKnownDevices(Long userId);

    /**
     * 移除设备信任
     *
     * @param userId 用户ID
     * @param fingerprint 设备指纹
     */
    void removeDeviceTrust(Long userId, String fingerprint);

    /**
     * 记录登录失败
     *
     * @param userId 用户ID
     * @param ip IP地址
     * @throws com.smartcampus.common.core.exception.BusinessException 失败次数超限时抛出
     */
    void recordLoginFailure(Long userId, String ip);

    /**
     * 清除登录失败记录
     *
     * @param userId 用户ID
     * @param ip IP地址
     */
    void clearLoginFailures(Long userId, String ip);
}
