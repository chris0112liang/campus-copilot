package com.smartcampus.app.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

/**
 * 邮件配置
 * 
 * @author BaSui
 * @date 2025-10-16
 */
@Configuration
public class MailConfig {

    /**
     * 创建一个Mock的JavaMailSender（暂未配置邮件服务器）
     */
    @Bean
    public JavaMailSender javaMailSender() {
        return new JavaMailSenderImpl();
    }
}
