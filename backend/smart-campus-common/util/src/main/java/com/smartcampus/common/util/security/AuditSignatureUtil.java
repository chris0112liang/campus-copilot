package com.smartcampus.common.util.security;

import com.smartcampus.common.model.entity.monitor.AuditLog;
import lombok.extern.slf4j.Slf4j;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

/**
 * 审计日志数字签名工具类
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 使用HMAC-SHA256算法生成数字签名，保证审计日志完整性
 */
@Slf4j
public class AuditSignatureUtil {

    /**
     * HMAC算法名称
     */
    private static final String HMAC_ALGORITHM = "HmacSHA256";

    /**
     * 签名密钥（生产环境应从配置文件或密钥管理服务获取）
     * 注意：此密钥应妥善保管，不应硬编码在代码中
     */
    private static final String SECRET_KEY = "SmartCampus-AuditLog-SecretKey-2025";

    /**
     * 生成审计日志的数字签名
     *
     * @param auditLog 审计日志对象
     * @return HMAC-SHA256签名（64字符十六进制字符串）
     */
    public static String generateSignature(AuditLog auditLog) {
        try {
            // 构建签名数据字符串（按字段顺序拼接）
            String dataToSign = buildSignatureData(auditLog);

            // 使用HMAC-SHA256算法计算签名
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            SecretKeySpec secretKeySpec = new SecretKeySpec(
                    SECRET_KEY.getBytes(StandardCharsets.UTF_8),
                    HMAC_ALGORITHM
            );
            mac.init(secretKeySpec);

            byte[] signatureBytes = mac.doFinal(dataToSign.getBytes(StandardCharsets.UTF_8));

            // 转换为十六进制字符串
            return bytesToHex(signatureBytes);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            log.error("生成审计日志签名失败", e);
            throw new RuntimeException("生成审计日志签名失败", e);
        }
    }

    /**
     * 验证审计日志签名
     *
     * @param auditLog 审计日志对象
     * @return 签名是否有效
     */
    public static boolean verifySignature(AuditLog auditLog) {
        if (auditLog == null || auditLog.getSignature() == null) {
            return false;
        }

        // 重新计算签名
        String calculatedSignature = generateSignature(auditLog);

        // 比较签名是否一致
        return calculatedSignature.equals(auditLog.getSignature());
    }

    /**
     * 构建签名数据字符串
     * 按字段顺序拼接，确保相同数据生成相同签名
     *
     * @param auditLog 审计日志对象
     * @return 签名数据字符串
     */
    private static String buildSignatureData(AuditLog auditLog) {
        StringBuilder sb = new StringBuilder();

        // 注意：不包含id和signature字段，因为：
        // - id是自增主键，保存前没有值
        // - signature是待计算的签名值
        appendField(sb, auditLog.getTraceId());
        appendField(sb, auditLog.getModule());
        appendField(sb, auditLog.getOperationType());
        appendField(sb, auditLog.getEntityType());
        appendField(sb, auditLog.getEntityId());
        appendField(sb, auditLog.getOperationDesc());
        appendField(sb, auditLog.getOperatorId());
        appendField(sb, auditLog.getOperatorName());
        appendField(sb, auditLog.getIpAddress());
        appendField(sb, auditLog.getRequestUri());
        appendField(sb, auditLog.getOldValue());
        appendField(sb, auditLog.getNewValue());
        appendField(sb, auditLog.getExecutionTime());
        appendField(sb, auditLog.getStatus());
        appendField(sb, auditLog.getErrorMessage());
        appendField(sb, auditLog.getCreateTime());

        return sb.toString();
    }

    /**
     * 追加字段到签名数据
     *
     * @param sb    StringBuilder
     * @param value 字段值
     */
    private static void appendField(StringBuilder sb, Object value) {
        if (value != null) {
            sb.append(value.toString()).append("|");
        } else {
            sb.append("NULL|");
        }
    }

    /**
     * 字节数组转十六进制字符串
     *
     * @param bytes 字节数组
     * @return 十六进制字符串
     */
    private static String bytesToHex(byte[] bytes) {
        StringBuilder hexString = new StringBuilder();
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }
}
