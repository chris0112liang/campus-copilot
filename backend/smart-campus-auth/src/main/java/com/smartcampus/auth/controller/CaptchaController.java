package com.smartcampus.auth.controller;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.common.util.web.CaptchaUtil;
import com.smartcampus.common.util.web.IpUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 验证码控制器
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供图形验证码生成接口
 */
@Tag(name = "验证码管理", description = "图形验证码生成接口")
@RestController
@RequestMapping("/api/auth/captcha")
@RequiredArgsConstructor
@Slf4j
public class CaptchaController {

    private final StringRedisTemplate redisTemplate;
    private static final String CAPTCHA_KEY_PREFIX = "captcha:";
    private static final String CAPTCHA_RATE_LIMIT_KEY_PREFIX = "captcha:rate:";
    private static final int CAPTCHA_TTL_MINUTES = 5;
    private static final int MAX_CAPTCHA_PER_MINUTE = 5; // 每分钟最多5次
    private static final int RATE_LIMIT_TTL_SECONDS = 60; // 限制时间1分钟

    /**
     * 获取验证码
     */
    @GetMapping
    @Operation(summary = "获取图形验证码", description = "生成图形验证码，返回图片，UUID通过响应头返回")
    public void getCaptcha(HttpServletResponse response, HttpServletRequest request) throws IOException {
        // 1. 获取客户端IP作为频率限制标识
        String clientIp = IpUtils.getClientIp(request);
        String rateLimitKey = CAPTCHA_RATE_LIMIT_KEY_PREFIX + clientIp;

        // 2. 检查频率限制
        checkRateLimit(rateLimitKey);

        // 3. 生成验证码文本（4位数字）
        String code = CaptchaUtil.generateCode(4);

        // 4. 生成UUID
        String uuid = UUID.randomUUID().toString().replace("-", "");

        // 5. 存储到Redis（5分钟有效期）
        String captchaKey = CAPTCHA_KEY_PREFIX + uuid;
        redisTemplate.opsForValue().set(captchaKey, code, CAPTCHA_TTL_MINUTES, TimeUnit.MINUTES);

        log.debug("生成验证码：IP={}, UUID={}, Code={}", clientIp, uuid, code);

        // 6. 生成图片
        BufferedImage image = CaptchaUtil.generateImage(code);

        // 7. 设置响应头
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);
        response.setHeader("Captcha-UUID", uuid);
        response.setContentType("image/png");

        // 8. 输出图片
        ImageIO.write(image, "png", response.getOutputStream());
        response.getOutputStream().flush();
    }

    /**
     * 检查验证码获取频率限制
     */
    private void checkRateLimit(String rateLimitKey) {
        // 获取当前计数
        String countStr = redisTemplate.opsForValue().get(rateLimitKey);
        int currentCount = countStr == null ? 0 : Integer.parseInt(countStr);

        // 检查是否超过限制
        if (currentCount >= MAX_CAPTCHA_PER_MINUTE) {
            log.warn("验证码获取频率超限：key={}, count={}", rateLimitKey, currentCount);
            throw new BusinessException(ErrorCode.RATE_LIMIT_EXCEEDED,
                    "验证码获取过于频繁，请稍后再试");
        }

        // 增加计数
        Long newCount = redisTemplate.opsForValue().increment(rateLimitKey);

        // 如果是第一次请求，设置过期时间
        if (newCount != null && newCount == 1) {
            redisTemplate.expire(rateLimitKey, RATE_LIMIT_TTL_SECONDS, TimeUnit.SECONDS);
        }

        log.debug("验证码获取计数：key={}, count={}", rateLimitKey, newCount);
    }
}
