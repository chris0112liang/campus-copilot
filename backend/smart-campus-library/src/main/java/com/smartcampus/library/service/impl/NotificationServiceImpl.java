package com.smartcampus.library.service.impl;

import com.smartcampus.library.service.NotificationService;
import com.smartcampus.notice.entity.Message;
import com.smartcampus.notice.enums.MessageReadStatus;
import com.smartcampus.notice.service.MessageService;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * 通知服务实现（集成notice模块）
 *
 * @author BaSui
 * @date 2025-01-03
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {
    
    private final MessageService messageService;
    private final UserService userService;
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    @Override
    public boolean send(Map<String, Object> params) {
        log.info("发送通知 - params: {}", params);
        
        try {
            // 1. 从参数中提取必要信息
            Long userId = getLongParam(params, "userId");
            if (userId == null) {
                log.error("userId不能为空");
                return false;
            }
            
            // 2. 获取用户信息
            User user = userService.getUserById(userId);
            if (user == null) {
                log.error("用户不存在 - userId: {}", userId);
                return false;
            }
            
            // 3. 构建消息标题和内容
            String title = buildMessageTitle(params);
            String content = buildMessageContent(params);
            
            // 4. 创建消息记录
            Message message = new Message();
            message.setNoticeId(null); // 非通知类消息，noticeId为null
            message.setReceiverId(userId);
            message.setReceiverName(user.getRealName());
            message.setTitle(title);
            message.setContent(content);
            message.setMessageType("SYSTEM"); // 系统消息
            message.setReadStatus(MessageReadStatus.UNREAD.name());
            message.setPushStatus("SUCCESS");
            message.setPushChannel("SITE"); // 站内信
            message.setPushTime(LocalDateTime.now());
            message.setRecalled(false);
            message.setStatus("ACTIVE");
            message.setCreateTime(LocalDateTime.now());
            message.setUpdateTime(LocalDateTime.now());
            
            // 5. 保存消息
            boolean saved = messageService.save(message);
            
            if (saved) {
                log.info("通知发送成功 - messageId: {}, userId: {}", message.getId(), userId);
            } else {
                log.error("通知发送失败 - userId: {}", userId);
            }
            
            return saved;
            
        } catch (Exception e) {
            log.error("发送通知失败", e);
            return false;
        }
    }
    
    /**
     * 构建消息标题
     */
    private String buildMessageTitle(Map<String, Object> params) {
        if (params.containsKey("title")) {
            return String.valueOf(params.get("title"));
        }
        
        // 根据参数类型自动生成标题
        if (params.containsKey("fineId")) {
            return "图书馆罚款通知";
        }
        
        return "系统通知";
    }
    
    /**
     * 构建消息内容
     */
    private String buildMessageContent(Map<String, Object> params) {
        if (params.containsKey("content")) {
            return String.valueOf(params.get("content"));
        }
        
        // 罚款通知
        if (params.containsKey("fineId")) {
            StringBuilder content = new StringBuilder();
            content.append("您有一笔新的图书馆罚款需要缴纳：\n\n");
            
            if (params.containsKey("reason")) {
                content.append("原因：").append(params.get("reason")).append("\n");
            }
            
            if (params.containsKey("amount")) {
                content.append("金额：¥").append(params.get("amount")).append("\n");
            }
            
            if (params.containsKey("dueDate")) {
                Object dueDate = params.get("dueDate");
                String dueDateStr;
                if (dueDate instanceof java.time.LocalDate) {
                    dueDateStr = ((java.time.LocalDate) dueDate).format(DATE_FORMATTER);
                } else {
                    dueDateStr = String.valueOf(dueDate);
                }
                content.append("缴纳截止日期：").append(dueDateStr).append("\n");
            }
            
            content.append("\n请及时缴纳罚款，逾期将影响您的信用积分。");
            
            return content.toString();
        }
        
        return "您有一条新的系统消息，请查看。";
    }
    
    /**
     * 从Map中获取Long类型参数
     */
    private Long getLongParam(Map<String, Object> params, String key) {
        Object value = params.get(key);
        if (value == null) {
            return null;
        }
        
        if (value instanceof Long) {
            return (Long) value;
        }
        
        if (value instanceof Integer) {
            return ((Integer) value).longValue();
        }
        
        if (value instanceof String) {
            try {
                return Long.parseLong((String) value);
            } catch (NumberFormatException e) {
                log.warn("无法将字符串转换为Long - key: {}, value: {}", key, value);
                return null;
            }
        }
        
        return null;
    }
}
