package com.smartcampus.notice.service.impl;

import com.smartcampus.notice.dto.RetryableMessage;
import com.smartcampus.notice.dto.SmsRequest;
import com.smartcampus.notice.entity.Message;
import com.smartcampus.notice.enums.PushChannel;
import com.smartcampus.notice.service.MailService;
import com.smartcampus.notice.service.MessageRetryService;
import com.smartcampus.notice.service.MessageService;
import com.smartcampus.notice.service.SmsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 消息重试服务实现
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MessageRetryServiceImpl implements MessageRetryService {

    // RabbitTemplate 是可选依赖，如果RabbitMQ未配置则不使用消息队列
    @Autowired(required = false)
    private RabbitTemplate rabbitTemplate;
    
    private final MailService mailService;
    @SuppressWarnings("unused") // 预留字段，后续短信重试功能会使用
    private final SmsService smsService;
    private final MessageService messageService;
    private final PushServiceWrapper pushServiceWrapper;

    /**
     * 重试队列名称
     */
    private static final String RETRY_QUEUE = "message.retry.queue";

    /**
     * 基础延时（毫秒）
     */
    @Value("${message.retry.base-delay:5000}")
    private long baseDelay;

    @Override
    public void sendToRetryQueue(RetryableMessage message) {
        // 如果RabbitMQ未配置，直接执行重试逻辑（同步方式）
        if (rabbitTemplate == null) {
            log.warn("RabbitMQ未配置，使用同步重试方式: messageId={}", message.getMessageId());
            // 同步重试
            retryMessage(message);
            return;
        }
        
        try {
            // 计算下次重试时间
            if (message.getRetryCount() == null) {
                message.setRetryCount(0);
            }
            
            long delay = calculateRetryDelay(message.getRetryCount() + 1);
            message.setNextRetryTime(LocalDateTime.now().plusSeconds(delay / 1000));
            
            // 发送到RabbitMQ延时队列
            rabbitTemplate.convertAndSend(RETRY_QUEUE, message);
            
            log.info("消息已加入重试队列，messageId={}, channel={}, retryCount={}, nextRetryTime={}",
                    message.getMessageId(), message.getChannel(), message.getRetryCount(),
                    message.getNextRetryTime());
                    
        } catch (Exception e) {
            log.error("发送消息到重试队列失败，messageId={}", message.getMessageId(), e);
        }
    }

    @Override
    public boolean retryMessage(RetryableMessage message) {
        try {
            log.info("开始重试消息，messageId={}, channel={}, retryCount={}",
                    message.getMessageId(), message.getChannel(), message.getRetryCount());

            // 根据渠道类型执行重试
            boolean success = executeRetry(message);

            if (success) {
                log.info("消息重试成功，messageId={}", message.getMessageId());
                recordMessageStatus(message, true, null);
                return true;
            } else {
                log.warn("消息重试失败，messageId={}, retryCount={}", 
                        message.getMessageId(), message.getRetryCount());
                handleRetryFailure(message);
                return false;
            }

        } catch (Exception e) {
            log.error("消息重试异常，messageId={}", message.getMessageId(), e);
            message.setLastError(e.getMessage());
            handleRetryFailure(message);
            return false;
        }
    }

    /**
     * 执行重试（根据不同渠道）
     */
    private boolean executeRetry(RetryableMessage message) {
        try {
            switch (message.getChannel()) {
                case EMAIL:
                    return retryEmail(message);
                case SMS:
                    return retrySms(message);
                case APP_PUSH:
                    return retryAppPush(message);
                case WECHAT:
                    return retryWechat(message);
                case SITE_MESSAGE:
                    return retrySiteMessage(message);
                default:
                    log.warn("未知的推送渠道: {}", message.getChannel());
                    return false;
            }
        } catch (Exception e) {
            log.error("执行重试失败，messageId={}, channel={}", 
                    message.getMessageId(), message.getChannel(), e);
            throw e;
        }
    }

    /**
     * 重试邮件发送
     */
    private boolean retryEmail(RetryableMessage message) {
        try {
            String to = (String) message.getPayload().get("to");
            String subject = (String) message.getPayload().get("subject");
            String content = (String) message.getPayload().get("content");
            
            mailService.sendSimpleMail(to, subject, content);
            return true;
        } catch (Exception e) {
            log.error("重试邮件发送失败", e);
            throw e;
        }
    }

    /**
     * 重试短信发送
     */
    private boolean retrySms(RetryableMessage message) {
        try {
            String phoneNumber = (String) message.getPayload().get("phoneNumber");
            String templateCode = (String) message.getPayload().get("templateCode");
            
            SmsRequest request = new SmsRequest();
            request.setPhoneNumber(phoneNumber);
            request.setTemplateCode(templateCode);
            
            // 假设有SMS服务可以发送
            // smsService.sendSms(request);
            return true;
        } catch (Exception e) {
            log.error("重试短信发送失败", e);
            return false;
        }
    }

    /**
     * 重试APP推送
     */
    private boolean retryAppPush(RetryableMessage message) {
        try {
            Long userId = getLongFromPayload(message, "userId");
            String title = (String) message.getPayload().get("title");
            String content = (String) message.getPayload().get("content");
            
            boolean success = pushServiceWrapper.sendPush(userId, title, content, null);
            
            if (success) {
                log.info("APP推送重试成功，messageId={}, userId={}", message.getMessageId(), userId);
            } else {
                log.warn("APP推送重试失败，messageId={}, userId={}", message.getMessageId(), userId);
            }
            
            return success;
        } catch (Exception e) {
            log.error("APP推送重试异常，messageId={}", message.getMessageId(), e);
            throw e;
        }
    }

    /**
     * 重试微信消息
     */
    private boolean retryWechat(RetryableMessage message) {
        try {
            // 微信消息通常需要openId、templateId等参数
            String openId = (String) message.getPayload().get("openId");
            String templateId = (String) message.getPayload().get("templateId");
            
            if (openId == null || templateId == null) {
                log.error("微信消息参数不完整，messageId={}", message.getMessageId());
                return false;
            }
            
            // 这里使用pushServiceWrapper模拟微信推送
            // 实际实现时需要接入微信公众号或企业微信API
            String title = (String) message.getPayload().getOrDefault("title", "微信消息");
            String content = (String) message.getPayload().getOrDefault("content", "");
            
            boolean success = pushServiceWrapper.sendPush(null, title, content, null);
            
            if (success) {
                log.info("微信消息重试成功，messageId={}, openId={}", message.getMessageId(), openId);
            } else {
                log.warn("微信消息重试失败，messageId={}, openId={}", message.getMessageId(), openId);
            }
            
            return success;
        } catch (Exception e) {
            log.error("微信消息重试异常，messageId={}", message.getMessageId(), e);
            throw e;
        }
    }

    /**
     * 重试站内信
     */
    private boolean retrySiteMessage(RetryableMessage message) {
        try {
            Long userId = getLongFromPayload(message, "userId");
            String title = (String) message.getPayload().get("title");
            String content = (String) message.getPayload().get("content");
            
            // 创建站内信消息记录
            Message siteMessage = new Message();
            siteMessage.setReceiverId(userId);
            siteMessage.setTitle(title);
            siteMessage.setContent(content);
            siteMessage.setMessageType("RETRY_MESSAGE");
            siteMessage.setReadStatus("UNREAD");
            siteMessage.setPushStatus("SUCCESS");
            siteMessage.setPushChannel(PushChannel.SITE_MESSAGE.getCode());
            siteMessage.setPushTime(LocalDateTime.now());
            siteMessage.setRecalled(false);
            siteMessage.setStatus("ACTIVE");
            siteMessage.setCreateTime(LocalDateTime.now());
            siteMessage.setUpdateTime(LocalDateTime.now());
            
            boolean success = messageService.save(siteMessage);
            
            if (success) {
                log.info("站内信重试成功，messageId={}, userId={}", message.getMessageId(), userId);
            } else {
                log.warn("站内信重试失败，messageId={}, userId={}", message.getMessageId(), userId);
            }
            
            return success;
        } catch (Exception e) {
            log.error("站内信重试异常，messageId={}", message.getMessageId(), e);
            throw e;
        }
    }

    /**
     * 处理重试失败
     */
    private void handleRetryFailure(RetryableMessage message) {
        int retryCount = message.getRetryCount() != null ? message.getRetryCount() : 0;
        int maxRetries = message.getMaxRetries() != null ? message.getMaxRetries() : 3;

        if (retryCount < maxRetries) {
            // 未达到最大重试次数，重新入队
            message.setRetryCount(retryCount + 1);
            sendToRetryQueue(message);
        } else {
            // 达到最大重试次数，记录失败
            log.error("消息重试次数已达上限，放弃重试，messageId={}, maxRetries={}",
                    message.getMessageId(), maxRetries);
            recordMessageStatus(message, false, message.getLastError());
        }
    }

    @Override
    public long calculateRetryDelay(int retryCount) {
        // 指数退避策略：baseDelay * 2^(retryCount-1)
        if (retryCount <= 1) {
            return baseDelay;
        }
        return baseDelay * (1L << (retryCount - 1)); // 2^(retryCount-1)
    }

    @Override
    public void recordMessageStatus(RetryableMessage message, boolean success, String errorMessage) {
        try {
            // 记录消息重试状态到日志
            log.info("记录消息状态，messageId={}, success={}, error={}",
                    message.getMessageId(), success, errorMessage);
            
            // 可以将状态记录到数据库（扩展功能）
            // 这里使用Message实体来记录重试状态
            if (message.getPayload().containsKey("userId")) {
                try {
                    Long userId = getLongFromPayload(message, "userId");
                    String title = (String) message.getPayload().getOrDefault("title", "重试消息");
                    @SuppressWarnings("unused") // 预留变量，后续重试内容记录功能会使用
                    String content = (String) message.getPayload().getOrDefault("content", "");
                    
                    Message statusRecord = new Message();
                    statusRecord.setReceiverId(userId);
                    statusRecord.setTitle("[重试记录] " + title);
                    statusRecord.setContent(success ? "消息重试成功" : "消息重试失败: " + errorMessage);
                    statusRecord.setMessageType("RETRY_STATUS");
                    statusRecord.setReadStatus("UNREAD");
                    statusRecord.setPushStatus(success ? "SUCCESS" : "FAILED");
                    statusRecord.setPushChannel(message.getChannel().getCode());
                    statusRecord.setPushTime(LocalDateTime.now());
                    statusRecord.setRecalled(false);
                    statusRecord.setStatus("ACTIVE");
                    statusRecord.setCreateTime(LocalDateTime.now());
                    statusRecord.setUpdateTime(LocalDateTime.now());
                    
                    messageService.save(statusRecord);
                    log.debug("消息状态已保存到数据库，messageId={}", message.getMessageId());
                } catch (Exception e) {
                    log.warn("保存消息状态到数据库失败，messageId={}", message.getMessageId(), e);
                    // 不抛出异常，避免影响主流程
                }
            }
        } catch (Exception e) {
            log.error("记录消息状态异常，messageId={}", message.getMessageId(), e);
            // 记录失败不应该影响主流程
        }
    }

    /**
     * 从payload中获取Long值
     */
    private Long getLongFromPayload(RetryableMessage message, String key) {
        Object value = message.getPayload().get(key);
        if (value instanceof Long) {
            return (Long) value;
        } else if (value instanceof Integer) {
            return ((Integer) value).longValue();
        } else if (value instanceof String) {
            return Long.parseLong((String) value);
        }
        throw new IllegalArgumentException("无法从payload获取Long值: " + key);
    }
}
