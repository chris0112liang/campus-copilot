package com.smartcampus.club.util;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 二维码工具类
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 二维码生成工具，用于活动签到
 */
public class QRCodeUtil {

    private static final int DEFAULT_WIDTH = 300;
    private static final int DEFAULT_HEIGHT = 300;

    /**
     * 生成活动签到二维码（唯一标识）
     *
     * @param activityId 活动ID
     * @return 二维码唯一标识（用于签到验证）
     */
    public static String generateCheckInCode(Long activityId) {
        // 生成唯一签到码：活动ID + UUID
        return "CHECKIN_" + activityId + "_" + UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * 生成二维码图片（Base64编码）
     *
     * @param content 二维码内容
     * @param width   宽度
     * @param height  高度
     * @return Base64编码的图片字符串
     * @throws WriterException 二维码生成异常
     * @throws IOException     IO异常
     */
    public static String generateQRCodeBase64(String content, int width, int height) 
            throws WriterException, IOException {
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        
        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
        hints.put(EncodeHintType.MARGIN, 1);

        BitMatrix bitMatrix = qrCodeWriter.encode(content, BarcodeFormat.QR_CODE, width, height, hints);

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(bitMatrix, "PNG", outputStream);

        byte[] imageBytes = outputStream.toByteArray();
        return "data:image/png;base64," + Base64.getEncoder().encodeToString(imageBytes);
    }

    /**
     * 生成二维码图片（使用默认尺寸）
     *
     * @param content 二维码内容
     * @return Base64编码的图片字符串
     * @throws WriterException 二维码生成异常
     * @throws IOException     IO异常
     */
    public static String generateQRCodeBase64(String content) throws WriterException, IOException {
        return generateQRCodeBase64(content, DEFAULT_WIDTH, DEFAULT_HEIGHT);
    }

    /**
     * 验证签到码格式是否正确
     *
     * @param qrCode 签到码
     * @return 是否有效
     */
    public static boolean isValidCheckInCode(String qrCode) {
        return qrCode != null && qrCode.startsWith("CHECKIN_") && qrCode.length() >= 10;
    }

    /**
     * 从签到码中提取活动ID
     *
     * @param qrCode 签到码
     * @return 活动ID
     */
    public static Long extractActivityId(String qrCode) {
        if (!isValidCheckInCode(qrCode)) {
            throw new IllegalArgumentException("无效的签到码格式");
        }
        
        String[] parts = qrCode.split("_");
        if (parts.length >= 2) {
            try {
                return Long.parseLong(parts[1]);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("签到码格式错误，无法解析活动ID");
            }
        }
        
        throw new IllegalArgumentException("签到码格式错误");
    }
}
