package com.smartcampus.enrollment.service.impl;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.enrollment.service.CheckinProcessService;
import com.smartcampus.enrollment.service.QrCodeSignService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.concurrent.TimeUnit;

/**
 * 二维码签到服务实现类
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QrCodeSignServiceImpl implements QrCodeSignService {

    private final CheckinProcessService checkinProcessService;
    private final StringRedisTemplate stringRedisTemplate;

    private static final String QR_CODE_PREFIX = "ENROLLMENT:QRCODE:";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    
    /**
     * AES加密密钥（实际应从配置文件读取）
     * 必须是16位（AES-128）、24位（AES-192）或32位（AES-256）
     */
    private static final String AES_SECRET_KEY = "SmartCampusQR16"; // 16字节密钥

    @Override
    public String generateSignQrCode(String deptCode, Long operatorId, Integer validMinutes) {
        log.info("生成签到二维码，deptCode：{}，operatorId：{}，有效期：{}分钟", deptCode, operatorId, validMinutes);

        try {
            // 1. 生成唯一标识（包含时间戳和随机盐值，防止重放攻击）
            String timestamp = LocalDateTime.now().format(FORMATTER);
            String salt = String.valueOf(System.nanoTime()); // 纳秒时间戳作为盐值
            String plainText = String.format("%s_%s_%d_%s", deptCode, timestamp, operatorId, salt);

            // 2. AES加密
            String encrypted = aesEncrypt(plainText);

            // 3. 存入Redis，设置过期时间
            String redisKey = QR_CODE_PREFIX + encrypted;
            String value = String.format("%s:%d", deptCode, operatorId);
            stringRedisTemplate.opsForValue().set(redisKey, value, validMinutes, TimeUnit.MINUTES);

            log.info("二维码生成成功（AES加密），有效期：{}分钟", validMinutes);
            return encrypted;
        } catch (Exception e) {
            log.error("生成二维码失败", e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "生成二维码失败");
        }
    }

    @Override
    public void signByQrCode(String qrCode, Long studentId) {
        log.info("扫码签到，qrCode：{}，studentId：{}", qrCode, studentId);

        // 1. 验证二维码
        if (!validateQrCode(qrCode)) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "二维码无效或已过期");
        }

        // 2. 解析二维码
        String redisKey = QR_CODE_PREFIX + qrCode;
        String value = stringRedisTemplate.opsForValue().get(redisKey);
        
        if (value == null) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "二维码已过期");
        }

        // 3. 解析部门代码和操作员ID
        String[] parts = value.split(":");
        String deptCode = parts[0];
        Long operatorId = Long.parseLong(parts[1]);

        // 4. 调用签到服务
        checkinProcessService.signByDepartment(studentId, deptCode, operatorId, "扫码签到");

        log.info("扫码签到成功");
    }

    @Override
    public boolean validateQrCode(String qrCode) {
        String redisKey = QR_CODE_PREFIX + qrCode;
        return Boolean.TRUE.equals(stringRedisTemplate.hasKey(redisKey));
    }

    @Override
    public String parseDeptCode(String qrCode) {
        String redisKey = QR_CODE_PREFIX + qrCode;
        String value = stringRedisTemplate.opsForValue().get(redisKey);
        
        if (value == null) {
            return null;
        }

        String[] parts = value.split(":");
        return parts[0];
    }

    /**
     * AES加密
     * 
     * @param plainText 明文
     * @return Base64编码的密文
     */
    private String aesEncrypt(String plainText) throws Exception {
        // 1. 创建密钥
        SecretKeySpec secretKey = new SecretKeySpec(
                AES_SECRET_KEY.getBytes(StandardCharsets.UTF_8), "AES");
        
        // 2. 创建加密器
        Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, secretKey);
        
        // 3. 加密
        byte[] encrypted = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
        
        // 4. Base64编码（URL安全，避免特殊字符）
        return Base64.getUrlEncoder().withoutPadding().encodeToString(encrypted);
    }
}
