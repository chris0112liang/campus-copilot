package com.smartcampus.auth.service.impl;

import com.smartcampus.auth.dto.DeviceInfo;
import com.smartcampus.auth.dto.LoginAttempt;
import com.smartcampus.auth.dto.LoginRequest;
import com.smartcampus.auth.interceptor.LoginRateLimiter;
import com.smartcampus.auth.service.AuthService;
import com.smartcampus.auth.service.DeviceFingerprintService;
import com.smartcampus.auth.service.RefreshTokenService;
import com.smartcampus.auth.service.SessionConcurrencyService;
import com.smartcampus.auth.vo.LoginResponse;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.common.util.security.JwtUtil;
import com.smartcampus.common.util.security.PasswordUtil;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.smartcampus.auth.service.TokenBlacklistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * 认证服务实现类
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 实现用户认证业务逻辑，包括登录验证、Token 生成等功能
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserService userService;
    private final TokenBlacklistService tokenBlacklistService;
    private final RefreshTokenService refreshTokenService;
    private final StringRedisTemplate redisTemplate;
    private final LoginRateLimiter loginRateLimiter;
    private final SessionConcurrencyService sessionConcurrencyService;

    @Autowired(required = false)
    private DeviceFingerprintService deviceFingerprintService;

    private static final String CAPTCHA_KEY_PREFIX = "captcha:";
    private static final long ACCESS_TOKEN_TTL = Duration.ofMinutes(15).toMillis();
    private static final long REFRESH_TOKEN_TTL = Duration.ofDays(7).toMillis();

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginResponse login(LoginRequest request) {
        String username = request.getUsername();
        String ip = request.getIp() != null ? request.getIp() : "unknown";

        // 1. 检查IP黑名单
        if (loginRateLimiter.isIpBlacklisted(ip)) {
            log.error("IP[{}]在黑名单中，拒绝登录", ip);
            throw new BusinessException(ErrorCode.FORBIDDEN, "您的IP已被封禁，请联系管理员");
        }

        // 2. 检查是否被限流锁定
        if (loginRateLimiter.isBlocked(username, ip)) {
            long lockTime = loginRateLimiter.getLockRemainingTime(username);
            throw new BusinessException(ErrorCode.ACCOUNT_LOCKED,
                "登录失败次数过多，请" + (lockTime / 60) + "分钟后再试");
        }

        // 3. 验证验证码（失败3次后要求）
        int remainingAttempts = loginRateLimiter.getRemainingAttempts(username);
        if (remainingAttempts <= 2) {
            validateCaptcha(request.getCaptchaUuid(), request.getCaptchaCode());
        }

        try {
            // 4. 查询用户
            User user = userService.getUserByUsername(username);
            if (user == null) {
                log.warn("登录失败：用户不存在 - {}，IP：{}", username, ip);
                loginRateLimiter.recordFailedAttempt(username, ip);
                throw new BusinessException(ErrorCode.USERNAME_OR_PASSWORD_ERROR,
                    "用户名或密码错误，剩余" + (remainingAttempts - 1) + "次尝试");
            }

            // 5. 验证密码
            if (!PasswordUtil.matches(request.getPassword(), user.getPassword())) {
                log.warn("登录失败：密码错误 - {}，IP：{}", username, ip);
                loginRateLimiter.recordFailedAttempt(username, ip);
                throw new BusinessException(ErrorCode.USERNAME_OR_PASSWORD_ERROR,
                    "用户名或密码错误，剩余" + (remainingAttempts - 1) + "次尝试");
            }

            // 6. 检查账号状态
            if (user.getStatus() == 0) {
                log.warn("登录失败：账号已被禁用 - {}，IP：{}", username, ip);
                throw new BusinessException(ErrorCode.ACCOUNT_DISABLED);
            }

            // 7. 登录成功，清除失败记录
            loginRateLimiter.clearFailedAttempts(username, ip);

            // 8. 设备指纹检测和异常登录检测（如果启用）
            if (deviceFingerprintService != null) {
                DeviceInfo deviceInfo = extractDeviceInfo(user.getId(), request);
                LoginAttempt attempt = LoginAttempt.builder()
                        .userId(user.getId())
                        .username(username)
                        .deviceInfo(deviceInfo)
                        .success(true)
                        .timestamp(LocalDateTime.now())
                        .build();
                
                // 检测异常登录
                boolean isAnomalous = deviceFingerprintService.detectAnomalousLogin(attempt);
                if (isAnomalous) {
                    log.warn("检测到异常登录：用户={}，IP={}，设备={}", 
                            username, ip, deviceInfo.getDeviceType());
                    // 异常登录已发送告警，但仍允许登录（可根据安全策略调整）
                }
            }

            // 9. 更新用户登录信息
            updateLoginInfo(user, ip);

            // 10. 生成 Token
            String token = JwtUtil.generateToken(user.getId(), user.getUsername(), ACCESS_TOKEN_TTL);
            RefreshTokenService.RefreshToken refreshToken = refreshTokenService.create(user.getId(), user.getUsername());

            // 11. 注册会话（会话并发控制）
            String kickedToken = sessionConcurrencyService.registerSession(user.getId(), token);
            if (kickedToken != null) {
                // 被踢出的Token加入黑名单
                tokenBlacklistService.add(kickedToken);
                log.info("用户[{}]超过最大并发会话数，踢出旧设备: {}", username, kickedToken);
            }

            // 12. 构建响应
            log.info("用户登录成功：{}，IP：{}", username, ip);
            return LoginResponse.builder()
                    .token(token)
                    .refreshToken(refreshToken.token())
                    .expiresIn(ACCESS_TOKEN_TTL)
                    .refreshExpiresIn(REFRESH_TOKEN_TTL)
                    .userId(user.getId())
                    .username(user.getUsername())
                    .realName(user.getRealName())
                    .build();

        } catch (BusinessException e) {
            // 业务异常直接抛出
            throw e;
        } catch (Exception e) {
            // 其他异常也记录失败次数
            log.error("登录异常：{}，IP：{}", username, ip, e);
            loginRateLimiter.recordFailedAttempt(username, ip);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "登录失败，请稍后重试");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean logout(String token, String refreshToken) {
        // 1. 从Token中解析用户ID
        Long userId = null;
        if (StringUtils.hasText(token)) {
            userId = JwtUtil.getUserId(token);
        }

        // 2. 将 Token 添加到黑名单，防止其在过期前被重用
        if (StringUtils.hasText(token)) {
            tokenBlacklistService.add(token);
            log.info("Token 已加入黑名单: {}", token);
        }

        if (StringUtils.hasText(refreshToken)) {
            refreshTokenService.revoke(refreshToken);
            log.info("Refresh Token 已注销");
        }

        // 3. 撤销会话
        if (userId != null && StringUtils.hasText(token)) {
            sessionConcurrencyService.revokeSession(userId, token);
            log.info("会话已撤销: userId={}, token={}", userId, token);
        }

        // 4. 清除 SecurityContext 中的认证信息
        SecurityContextHolder.clearContext();
        log.info("用户登出成功");
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginResponse refresh(String refreshToken, String ip) {
        Optional<RefreshTokenService.RefreshTokenPayload> payloadOptional = refreshTokenService.parse(refreshToken);
        RefreshTokenService.RefreshTokenPayload payload = payloadOptional.orElseThrow(() ->
                new BusinessException(ErrorCode.TOKEN_INVALID, "Refresh Token 已失效，请重新登录"));

        User user = userService.getUserById(payload.userId());
        if (user == null) {
            log.warn("刷新 Token 失败，用户不存在 userId={}", payload.userId());
            refreshTokenService.revoke(refreshToken);
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }

        if (user.getStatus() != null && user.getStatus() == 0) {
            refreshTokenService.revoke(refreshToken);
            throw new BusinessException(ErrorCode.ACCOUNT_DISABLED);
        }

        // 旋转刷新 Token
        RefreshTokenService.RefreshToken rotated = refreshTokenService.rotate(user.getId(), user.getUsername(), refreshToken);
        String token = JwtUtil.generateToken(user.getId(), user.getUsername(), ACCESS_TOKEN_TTL);

        updateLoginInfo(user, ip != null ? ip : "unknown");

        return LoginResponse.builder()
                .token(token)
                .refreshToken(rotated.token())
                .expiresIn(ACCESS_TOKEN_TTL)
                .refreshExpiresIn(REFRESH_TOKEN_TTL)
                .userId(user.getId())
                .username(user.getUsername())
                .realName(user.getRealName())
                .build();
    }



    /**
     * 验证验证码
     */
    private void validateCaptcha(String captchaUuid, String captchaCode) {
        if (!StringUtils.hasText(captchaUuid) || !StringUtils.hasText(captchaCode)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "请输入验证码");
        }

        String captchaKey = CAPTCHA_KEY_PREFIX + captchaUuid;
        String correctCode = redisTemplate.opsForValue().get(captchaKey);

        if (correctCode == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "验证码已过期");
        }

        if (!correctCode.equalsIgnoreCase(captchaCode)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "验证码错误");
        }

        // 验证通过，删除验证码
        redisTemplate.delete(captchaKey);
    }



    /**
     * 更新用户登录信息
     */
    private void updateLoginInfo(User user, String ip) {
        user.setLastLoginTime(LocalDateTime.now());
        user.setLastLoginIp(ip);
        user.setLoginFailCount(0);
        user.setLockTime(null);
        userService.updateUser(user);
        log.debug("更新登录信息：{}，IP：{}", user.getUsername(), ip);
    }

    /**
     * 提取设备信息
     */
    private DeviceInfo extractDeviceInfo(Long userId, LoginRequest request) {
        String userAgent = request.getUserAgent() != null ? request.getUserAgent() : "";
        String deviceType = "PC"; // 默认PC
        String os = "Unknown";
        String browser = "Unknown";

        // 简单解析User-Agent
        if (userAgent.contains("Mobile") || userAgent.contains("Android") || userAgent.contains("iPhone")) {
            deviceType = "Mobile";
        } else if (userAgent.contains("Tablet") || userAgent.contains("iPad")) {
            deviceType = "Tablet";
        }

        // 解析OS
        if (userAgent.contains("Windows")) {
            os = "Windows";
        } else if (userAgent.contains("Mac OS")) {
            os = "macOS";
        } else if (userAgent.contains("Linux")) {
            os = "Linux";
        } else if (userAgent.contains("Android")) {
            os = "Android";
        } else if (userAgent.contains("iOS") || userAgent.contains("iPhone") || userAgent.contains("iPad")) {
            os = "iOS";
        }

        // 解析浏览器
        if (userAgent.contains("Edge")) {
            browser = "Edge";
        } else if (userAgent.contains("Chrome")) {
            browser = "Chrome";
        } else if (userAgent.contains("Safari")) {
            browser = "Safari";
        } else if (userAgent.contains("Firefox")) {
            browser = "Firefox";
        }

        return DeviceInfo.builder()
                .userId(userId)
                .ip(request.getIp())
                .userAgent(userAgent)
                .deviceId(request.getDeviceId())
                .os(os)
                .browser(browser)
                .deviceType(deviceType)
                .build();
    }

    @Override
    public String generateTokenForCasUser(String username) {
        // 1. 查询用户
        User user = userService.getUserByUsername(username);
        if (user == null) {
            log.error("CAS用户不存在: {}", username);
            throw new BusinessException(ErrorCode.USER_NOT_FOUND, "用户不存在");
        }

        // 2. 检查账号状态
        if (user.getStatus() == 0) {
            log.warn("CAS登录失败：账号已被禁用 - {}", username);
            throw new BusinessException(ErrorCode.ACCOUNT_DISABLED);
        }

        // 3. 生成 Token
        String token = JwtUtil.generateToken(user.getId(), user.getUsername(), ACCESS_TOKEN_TTL);

        // 4. 注册会话（会话并发控制）
        String kickedToken = sessionConcurrencyService.registerSession(user.getId(), token);
        if (kickedToken != null) {
            // 被踢出的Token加入黑名单
            tokenBlacklistService.add(kickedToken);
            log.info("CAS用户[{}]超过最大并发会话数，踢出旧设备: {}", username, kickedToken);
        }

        log.info("CAS用户Token生成成功：{}", username);
        return token;
    }
}
