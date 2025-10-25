package com.smartcampus.common.util.web;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Random;

/**
 * 验证码工具类
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 生成图形验证码
 */
public class CaptchaUtil {

    private static final String CHARS = "0123456789";
    private static final int WIDTH = 120;
    private static final int HEIGHT = 40;
    private static final int FONT_SIZE = 30;
    private static final Random RANDOM = new Random();

    /**
     * 生成随机验证码文本
     *
     * @param length 验证码长度
     * @return 验证码文本
     */
    public static String generateCode(int length) {
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < length; i++) {
            code.append(CHARS.charAt(RANDOM.nextInt(CHARS.length())));
        }
        return code.toString();
    }

    /**
     * 生成验证码图片
     *
     * @param code 验证码文本
     * @return 图片BufferedImage对象
     */
    public static BufferedImage generateImage(String code) {
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();

        // 设置抗锯齿
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 背景色
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, WIDTH, HEIGHT);

        // 边框
        g.setColor(Color.GRAY);
        g.drawRect(0, 0, WIDTH - 1, HEIGHT - 1);

        // 绘制干扰线
        for (int i = 0; i < 5; i++) {
            int x1 = RANDOM.nextInt(WIDTH);
            int y1 = RANDOM.nextInt(HEIGHT);
            int x2 = RANDOM.nextInt(WIDTH);
            int y2 = RANDOM.nextInt(HEIGHT);
            g.setColor(getRandomColor(150, 200));
            g.drawLine(x1, y1, x2, y2);
        }

        // 绘制验证码字符
        Font font = new Font("Arial", Font.BOLD, FONT_SIZE);
        g.setFont(font);
        FontMetrics fontMetrics = g.getFontMetrics();

        int charWidth = WIDTH / code.length();
        for (int i = 0; i < code.length(); i++) {
            // 随机颜色
            g.setColor(getRandomColor(20, 130));

            // 随机旋转
            double angle = (RANDOM.nextDouble() - 0.5) * 0.4;
            
            // 字符位置
            int x = i * charWidth + (charWidth - fontMetrics.charWidth(code.charAt(i))) / 2;
            int y = (HEIGHT + fontMetrics.getAscent() - fontMetrics.getDescent()) / 2;

            // 应用旋转并绘制
            g.rotate(angle, x + charWidth / 2.0, HEIGHT / 2.0);
            g.drawString(String.valueOf(code.charAt(i)), x, y);
            g.rotate(-angle, x + charWidth / 2.0, HEIGHT / 2.0);
        }

        // 绘制干扰点
        for (int i = 0; i < 30; i++) {
            int x = RANDOM.nextInt(WIDTH);
            int y = RANDOM.nextInt(HEIGHT);
            g.setColor(getRandomColor(100, 180));
            g.fillRect(x, y, 2, 2);
        }

        g.dispose();
        return image;
    }

    /**
     * 将图片转换为字节数组
     *
     * @param image 图片对象
     * @return 字节数组
     * @throws IOException IO异常
     */
    public static byte[] imageToBytes(BufferedImage image) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(image, "png", baos);
        return baos.toByteArray();
    }

    /**
     * 生成随机颜色
     *
     * @param min 最小RGB值
     * @param max 最大RGB值
     * @return Color对象
     */
    private static Color getRandomColor(int min, int max) {
        if (min > 255) min = 255;
        if (max > 255) max = 255;
        if (min < 0) min = 0;
        if (max < 0) max = 0;
        if (min > max) {
            int temp = min;
            min = max;
            max = temp;
        }

        int r = RANDOM.nextInt(max - min + 1) + min;
        int g = RANDOM.nextInt(max - min + 1) + min;
        int b = RANDOM.nextInt(max - min + 1) + min;
        return new Color(r, g, b);
    }
}
