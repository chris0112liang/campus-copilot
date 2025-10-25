package com.smartcampus.auth.service.impl;

import com.smartcampus.auth.dto.DeviceInfo;
import com.smartcampus.auth.dto.LoginAttempt;
import com.smartcampus.auth.service.DeviceFingerprintService;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.common.infrastructure.sms.SmsService;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 设备指纹服务实现
 *
 * @author BaSui
 * @date 2025-10-16
 * @description 实现设备指纹识别和异常登录检测
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DeviceFingerprintServiceImpl implements DeviceFingerprintService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final UserMapper userMapper;
    
    // SmsService 是可选依赖，如果没有配置则跳过短信通知
    @Autowired(required = false)
    private SmsService smsService;

    private static final String DEVICE_PREFIX = "device:";
    private static final String LOGIN_FAILURE_PREFIX = "login_failure:";
    private static final String RECENT_LOGIN_PREFIX = "user:";
    private static final String HISTORICAL_IP_PREFIX = "user:";
    private static final String ALERT_PREFIX = "security_alert:";

    private static final int MAX_LOGIN_FAILURES = 5;
    private static final int LOGIN_FAILURE_LOCK_MINUTES = 30;
    private static final int DEVICE_TRUST_DAYS = 90;
    private static final int RECENT_LOGIN_HOURS = 1;
    private static final int MULTI_LOCATION_THRESHOLD_MINUTES = 30; // 30分钟内从不同地点登录视为异常

    @Override
    public String generateFingerprint(DeviceInfo deviceInfo) {
        try {
            // 组合多个设备特征生成指纹
            String rawString = String.join("|",
                    deviceInfo.getUserAgent() != null ? deviceInfo.getUserAgent() : "",
                    deviceInfo.getOs() != null ? deviceInfo.getOs() : "",
                    deviceInfo.getBrowser() != null ? deviceInfo.getBrowser() : "",
                    deviceInfo.getDeviceId() != null ? deviceInfo.getDeviceId() : ""
            );

            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawString.getBytes(StandardCharsets.UTF_8));

            // 转换为十六进制字符串
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            log.error("生成设备指纹失败", e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "生成设备指纹失败");
        }
    }

    @Override
    public void recordDevice(Long userId, String fingerprint, DeviceInfo deviceInfo) {
        String key = DEVICE_PREFIX + userId + ":" + fingerprint;
        
        // 更新设备信息
        DeviceInfo existingDevice = (DeviceInfo) redisTemplate.opsForValue().get(key);
        if (existingDevice == null) {
            deviceInfo.setFirstLoginTime(LocalDateTime.now());
            deviceInfo.setLoginCount(1);
            deviceInfo.setTrusted(false);
        } else {
            deviceInfo.setFirstLoginTime(existingDevice.getFirstLoginTime());
            deviceInfo.setLoginCount(existingDevice.getLoginCount() + 1);
            deviceInfo.setTrusted(existingDevice.getTrusted());
        }
        deviceInfo.setLastLoginTime(LocalDateTime.now());

        // 保存设备信息（90天有效期）
        redisTemplate.opsForValue().set(
                key,
                deviceInfo,
                DEVICE_TRUST_DAYS,
                TimeUnit.DAYS
        );

        log.info("记录设备: userId={}, fingerprint={}", userId, fingerprint);
    }

    @Override
    public boolean isKnownDevice(Long userId, String fingerprint) {
        String key = DEVICE_PREFIX + userId + ":" + fingerprint;
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    @Override
    public boolean detectAnomalousLogin(LoginAttempt attempt) {
        Long userId = attempt.getUserId();
        DeviceInfo deviceInfo = attempt.getDeviceInfo();
        String fingerprint = generateFingerprint(deviceInfo);

        boolean isAnomalous = false;
        List<String> reasons = new ArrayList<>();

        // 1. 检查是否为新设备
        if (!isKnownDevice(userId, fingerprint)) {
            isAnomalous = true;
            reasons.add("新设备登录");
        }

        // 2. 检查IP地址是否异常
        if (isAnomalousIP(userId, deviceInfo.getIp())) {
            isAnomalous = true;
            reasons.add("来自异常IP地址");
        }

        // 3. 检查是否短时间内多地登录
        if (isMultiLocationLogin(userId, deviceInfo.getIp())) {
            isAnomalous = true;
            reasons.add("短时间内多地登录");
        }

        // 4. 检查是否在非常规时间登录
        if (isUnusualTime()) {
            isAnomalous = true;
            reasons.add("非常规时间登录");
        }

        if (isAnomalous) {
            log.warn("检测到异常登录: userId={}, reasons={}", userId, reasons);
            attempt.setAnomalous(true);
            
            // 记录最近登录
            recordRecentLogin(attempt);
            
            // 发送告警
            sendSecurityAlert(attempt);
        } else {
            // 记录正常登录
            recordDevice(userId, fingerprint, deviceInfo);
            recordRecentLogin(attempt);
            updateHistoricalIPs(userId, deviceInfo.getIp());
        }

        return isAnomalous;
    }

    @Override
    public void sendSecurityAlert(LoginAttempt attempt) {
        String key = ALERT_PREFIX + attempt.getUserId() + ":" + System.currentTimeMillis();
        
        // 保存告警记录
        redisTemplate.opsForValue().set(
                key,
                attempt,
                7,
                TimeUnit.DAYS
        );

        // 发送短信通知用户（已实现）
        sendSmsNotification(attempt);
        
        log.info("发送安全告警: userId={}, ip={}, device={}",
                attempt.getUserId(),
                getDeviceIp(attempt),
                getDeviceType(attempt));
    }

    @Override
    public List<DeviceInfo> getKnownDevices(Long userId) {
        String pattern = DEVICE_PREFIX + userId + ":*";
        Set<String> keys = redisTemplate.keys(pattern);
        
        if (keys == null || keys.isEmpty()) {
            return new ArrayList<>();
        }

        return keys.stream()
                .map(key -> (DeviceInfo) redisTemplate.opsForValue().get(key))
                .filter(device -> device != null)
                .collect(Collectors.toList());
    }

    @Override
    public void removeDeviceTrust(Long userId, String fingerprint) {
        String key = DEVICE_PREFIX + userId + ":" + fingerprint;
        redisTemplate.delete(key);
        log.info("移除设备信任: userId={}, fingerprint={}", userId, fingerprint);
    }

    @Override
    public void recordLoginFailure(Long userId, String ip) {
        String key = LOGIN_FAILURE_PREFIX + userId + ":" + ip;
        Integer failures = (Integer) redisTemplate.opsForValue().get(key);
        
        if (failures == null) {
            failures = 0;
        }
        
        failures++;
        
        if (failures >= MAX_LOGIN_FAILURES) {
            log.warn("登录失败次数超限: userId={}, ip={}, failures={}", userId, ip, failures);
            throw new BusinessException(ErrorCode.ACCOUNT_LOCKED,
                    "登录失败次数过多，账号已被锁定" + LOGIN_FAILURE_LOCK_MINUTES + "分钟");
        }
        
        // 记录失败次数
        redisTemplate.opsForValue().set(
                key,
                failures,
                LOGIN_FAILURE_LOCK_MINUTES,
                TimeUnit.MINUTES
        );
        
        log.info("记录登录失败: userId={}, ip={}, failures={}", userId, ip, failures);
    }

    @Override
    public void clearLoginFailures(Long userId, String ip) {
        String key = LOGIN_FAILURE_PREFIX + userId + ":" + ip;
        redisTemplate.delete(key);
        log.info("清除登录失败记录: userId={}, ip={}", userId, ip);
    }

    /**
     * 检查IP是否异常
     */
    private boolean isAnomalousIP(Long userId, String ip) {
        String key = HISTORICAL_IP_PREFIX + userId + ":historical_ips";
        List<String> historicalIPs = null;
        Object cached = redisTemplate.opsForValue().get(key);
        if (cached instanceof List<?>) {
            historicalIPs = ((List<?>) cached).stream().map(String::valueOf).collect(Collectors.toList());
        }
        
        if (historicalIPs == null || historicalIPs.isEmpty()) {
            return false; // 首次登录，不判断为异常
        }

        // 检查IP是否在历史记录中
        if (!historicalIPs.contains(ip)) {
            // 检查IP地址段是否相似（前两段相同）
            String[] parts = ip.split("\\.");
            if (parts.length >= 2) {
                String prefix = parts[0] + "." + parts[1];
                boolean similarIPFound = historicalIPs.stream()
                        .anyMatch(historicalIP -> historicalIP.startsWith(prefix));
                return !similarIPFound; // 没有相似IP段视为异常
            }
            return true;
        }
        
        return false;
    }

    /**
     * 检查是否短时间内多地登录
     */
    private boolean isMultiLocationLogin(Long userId, String ip) {
        String key = RECENT_LOGIN_PREFIX + userId + ":recent_login";
        LoginAttempt recentLogin = (LoginAttempt) redisTemplate.opsForValue().get(key);
        
        if (recentLogin == null) {
            return false;
        }

        // 检查时间间隔
        Duration duration = Duration.between(recentLogin.getTimestamp(), LocalDateTime.now());
        long minutes = duration.toMinutes();
        
        if (minutes < MULTI_LOCATION_THRESHOLD_MINUTES) {
            // 检查IP是否相同
            String lastIP = recentLogin.getDeviceInfo().getIp();
            if (!ip.equals(lastIP)) {
                // 检查IP地址段是否相同
                String[] parts1 = ip.split("\\.");
                String[] parts2 = lastIP.split("\\.");
                if (parts1.length >= 2 && parts2.length >= 2) {
                    String prefix1 = parts1[0] + "." + parts1[1];
                    String prefix2 = parts2[0] + "." + parts2[1];
                    return !prefix1.equals(prefix2); // 不同网段视为多地登录
                }
                return true;
            }
        }
        
        return false;
    }

    /**
     * 检查是否在非常规时间登录
     */
    private boolean isUnusualTime() {
        int hour = LocalDateTime.now().getHour();
        // 凌晨2点到6点视为非常规时间
        return hour >= 2 && hour < 6;
    }

    /**
     * 记录最近登录
     */
    private void recordRecentLogin(LoginAttempt attempt) {
        String key = RECENT_LOGIN_PREFIX + attempt.getUserId() + ":recent_login";
        redisTemplate.opsForValue().set(
                key,
                attempt,
                RECENT_LOGIN_HOURS,
                TimeUnit.HOURS
        );
    }

    /**
     * 更新历史IP列表
     */
    private void updateHistoricalIPs(Long userId, String ip) {
        String key = HISTORICAL_IP_PREFIX + userId + ":historical_ips";
        List<String> historicalIPs = null;
        Object cached = redisTemplate.opsForValue().get(key);
        if (cached instanceof List<?>) {
            historicalIPs = ((List<?>) cached).stream().map(String::valueOf).collect(Collectors.toList());
        }
        
        if (historicalIPs == null) {
            historicalIPs = new ArrayList<>();
        }
        
        if (!historicalIPs.contains(ip)) {
            historicalIPs.add(ip);
            
            // 最多保留最近10个IP
            if (historicalIPs.size() > 10) {
                historicalIPs.remove(0);
            }
            
            redisTemplate.opsForValue().set(
                    key,
                    historicalIPs,
                    90,
                    TimeUnit.DAYS
            );
        }
    }

    /**
     * 发送短信通知用户（TDD实现）
     * <p>
     * 在检测到异常登录时，向用户手机发送安全告警短信。
     * 如果用户没有手机号或短信发送失败，不影响主流程。
     * </p>
     *
     * @param attempt 登录尝试记录
     */
    private void sendSmsNotification(LoginAttempt attempt) {
        // 如果没有配置 SmsService，跳过短信通知
        if (smsService == null) {
            log.debug("SmsService未配置，跳过短信通知: userId={}", attempt.getUserId());
            return;
        }
        
        try {
            // 查询用户手机号（通过反射以避免编译期接口方法解析差异）
            User user = null;
            try {
                if (userMapper != null) {
                    Object u = userMapper.getClass()
                            .getMethod("selectById", java.io.Serializable.class)
                            .invoke(userMapper, attempt.getUserId());
                    if (u instanceof User) {
                        user = (User) u;
                    }
                }
            } catch (ReflectiveOperationException ignore) {
                log.warn("UserMapper.selectById unavailable, skip sms lookup: {}", ignore.getMessage());
            }
            if (user == null || user.getPhone() == null || user.getPhone().trim().isEmpty()) {
                log.debug("用户没有手机号，跳过短信通知: userId={}", attempt.getUserId());
                return;
            }

            // 提取设备信息
            String location = "未知";
            String ip = getDeviceIp(attempt);

            // 发送短信通知（使用common模块的SmsService）
            smsService.sendLoginNotification(user.getPhone(), location, ip);
            
            log.info("安全告警短信发送成功: userId={}, phone={}, ip={}", 
                    attempt.getUserId(), user.getPhone(), ip);
                    
        } catch (Exception e) {
            // 短信发送失败不影响主流程，仅记录日志
            log.error("发送安全告警短信失败: userId={}, error={}", 
                    attempt.getUserId(), e.getMessage());
        }
    }

    /**
     * 安全获取设备IP（避免空指针）
     *
     * @param attempt 登录尝试记录
     * @return IP地址或"未知"
     */
    private String getDeviceIp(LoginAttempt attempt) {
        if (attempt.getDeviceInfo() == null) {
            return "未知";
        }
        String ip = attempt.getDeviceInfo().getIp();
        return ip != null ? ip : "未知";
    }

    /**
     * 安全获取设备类型（避免空指针）
     *
     * @param attempt 登录尝试记录
     * @return 设备类型或"未知"
     */
    private String getDeviceType(LoginAttempt attempt) {
        if (attempt.getDeviceInfo() == null) {
            return "未知";
        }
        String deviceType = attempt.getDeviceInfo().getDeviceType();
        return deviceType != null ? deviceType : "未知";
    }
}
