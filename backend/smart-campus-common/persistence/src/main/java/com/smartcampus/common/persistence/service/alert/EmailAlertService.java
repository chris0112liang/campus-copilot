package com.smartcampus.common.persistence.service.alert;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;
import java.util.List;

/**
 * 邮件告警服务
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 通过邮件发送告警消息
 */
@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnBean(JavaMailSender.class)
public class EmailAlertService implements AlertChannel {

    private final JavaMailSender mailSender;
    private final ObjectMapper objectMapper;

    @Value("${spring.mail.from:}")
    private String from;

    @Value("${alert.email.enabled:false}")
    private Boolean enabled;

    @Override
    public void send(AlertMessage message) {
        send(message.getTitle(), message.getContent(), message.getRecipients());
    }

    @Override
    public String getChannelType() {
        return "email";
    }

    @Override
    public boolean isEnabled() {
        return Boolean.TRUE.equals(enabled) && from != null && !from.isEmpty();
    }

    /**
     * 发送邮件告警
     *
     * @param title      告警标题
     * @param content    告警内容
     * @param recipients 接收人列表（JSON数组）
     */
    public void send(String title, String content, String recipients) {
        if (!enabled || from == null || from.isEmpty()) {
            log.warn("邮件告警未配置或未启用");
            return;
        }

        try {
            // 解析接收人列表
            List<String> toList = objectMapper.readValue(recipients, new TypeReference<List<String>>() {});

            if (toList.isEmpty()) {
                log.warn("邮件接收人列表为空");
                return;
            }

            // 创建邮件消息
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(from);
            helper.setTo(toList.toArray(new String[0]));
            helper.setSubject("[告警] " + title);
            helper.setText(buildHtmlContent(title, content), true);

            // 发送邮件
            mailSender.send(message);

            log.info("邮件告警发送成功: {} -> {}", title, toList);
        } catch (Exception e) {
            log.error("发送邮件告警失败", e);
            throw new RuntimeException("发送邮件告警失败", e);
        }
    }

    /**
     * 构建HTML格式的邮件内容
     */
    private String buildHtmlContent(String title, String content) {
        return String.format("""
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="UTF-8">
                    <style>
                        body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
                        .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                        .header { background-color: #f44336; color: white; padding: 15px; border-radius: 5px 5px 0 0; }
                        .content { background-color: #f9f9f9; padding: 20px; border: 1px solid #ddd; }
                        .footer { text-align: center; color: #999; margin-top: 20px; font-size: 12px; }
                        .alert-level { display: inline-block; padding: 5px 10px; background-color: #ff9800; color: white; border-radius: 3px; }
                    </style>
                </head>
                <body>
                    <div class="container">
                        <div class="header">
                            <h2>⚠️ 系统告警通知</h2>
                        </div>
                        <div class="content">
                            <h3>%s</h3>
                            <p>%s</p>
                            <hr>
                            <p><strong>时间:</strong> %s</p>
                            <p><strong>系统:</strong> 智慧校园管理系统</p>
                        </div>
                        <div class="footer">
                            <p>此邮件由系统自动发送，请勿回复</p>
                        </div>
                    </div>
                </body>
                </html>
                """,
                title,
                content.replace("\n", "<br>"),
                java.time.LocalDateTime.now().format(
                        java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
        );
    }
}
