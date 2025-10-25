package com.smartcampus.notice.factory;

import com.smartcampus.notice.entity.MailConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.stereotype.Component;

import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;

/**
 * JavaMailSender工厂类
 * <p>根据邮箱配置动态创建和缓存JavaMailSender实例</p>
 *
 * @author BaSui
 * @date 2025-10-16
 */
@Slf4j
@Component
public class MailSenderFactory {

    /**
     * 缓存已创建的JavaMailSender实例
     * Key: 配置ID, Value: JavaMailSender实例
     */
    private final ConcurrentHashMap<Long, JavaMailSender> senderCache = new ConcurrentHashMap<>();

    /**
     * 根据邮箱配置获取JavaMailSender实例（优先从缓存获取）
     *
     * @param config 邮箱配置
     * @return JavaMailSender实例
     */
    public JavaMailSender getMailSender(MailConfig config) {
        if (config == null) {
            throw new IllegalArgumentException("邮箱配置不能为空");
        }

        // 从缓存获取
        return senderCache.computeIfAbsent(config.getId(), id -> {
            log.info("创建新的JavaMailSender实例，配置ID: {}, 名称: {}", config.getId(), config.getName());
            return createMailSender(config);
        });
    }

    /**
     * 根据邮箱配置创建JavaMailSender实例
     *
     * @param config 邮箱配置
     * @return JavaMailSender实例
     */
    public JavaMailSender createMailSender(MailConfig config) {
        if (config == null) {
            throw new IllegalArgumentException("邮箱配置不能为空");
        }

        // 验证必填字段
        validateConfig(config);

        // 创建JavaMailSenderImpl实例
        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
        mailSender.setHost(config.getHost());
        mailSender.setPort(config.getPort());
        mailSender.setUsername(config.getUsername());
        mailSender.setPassword(config.getPassword());

        // 设置默认编码
        String encoding = config.getEncoding();
        mailSender.setDefaultEncoding(encoding != null ? encoding : "UTF-8");

        // 设置协议
        String protocol = config.getProtocol();
        mailSender.setProtocol(protocol != null ? protocol : "smtp");

        // 设置JavaMail属性
        Properties props = new Properties();

        // 认证配置
        Boolean authEnabled = config.getAuthEnabled();
        props.put("mail.smtp.auth", authEnabled != null ? authEnabled.toString() : "true");

        // SSL/TLS配置
        Boolean sslEnabled = config.getSslEnabled();
        if (sslEnabled != null && sslEnabled) {
            props.put("mail.smtp.ssl.enable", "true");
            props.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
            props.put("mail.smtp.socketFactory.port", config.getPort().toString());
        } else {
            // 使用STARTTLS
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.starttls.required", "true");
        }

        // 超时配置
        Integer connectionTimeout = config.getConnectionTimeout();
        Integer readTimeout = config.getReadTimeout();
        props.put("mail.smtp.connectiontimeout", connectionTimeout != null ? connectionTimeout.toString() : "5000");
        props.put("mail.smtp.timeout", readTimeout != null ? readTimeout.toString() : "3000");
        props.put("mail.smtp.writetimeout", readTimeout != null ? readTimeout.toString() : "5000");

        mailSender.setJavaMailProperties(props);

        log.info("JavaMailSender创建成功，配置ID: {}, Host: {}, Port: {}", 
            config.getId(), config.getHost(), config.getPort());

        return mailSender;
    }

    /**
     * 清除指定配置的缓存
     *
     * @param configId 配置ID
     */
    public void evictCache(Long configId) {
        if (configId != null) {
            senderCache.remove(configId);
            log.info("清除JavaMailSender缓存，配置ID: {}", configId);
        }
    }

    /**
     * 清除所有缓存
     */
    public void evictAllCache() {
        senderCache.clear();
        log.info("清除所有JavaMailSender缓存");
    }

    /**
     * 验证邮箱配置必填字段
     *
     * @param config 邮箱配置
     */
    private void validateConfig(MailConfig config) {
        if (config.getHost() == null || config.getHost().trim().isEmpty()) {
            throw new IllegalArgumentException("SMTP服务器地址不能为空");
        }
        if (config.getPort() == null) {
            throw new IllegalArgumentException("SMTP端口不能为空");
        }
        if (config.getUsername() == null || config.getUsername().trim().isEmpty()) {
            throw new IllegalArgumentException("发件人邮箱账号不能为空");
        }
        if (config.getPassword() == null || config.getPassword().trim().isEmpty()) {
            throw new IllegalArgumentException("邮箱密码不能为空");
        }
    }
}
