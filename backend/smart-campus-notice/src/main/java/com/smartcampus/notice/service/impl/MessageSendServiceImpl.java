package com.smartcampus.notice.service.impl;

import com.smartcampus.common.persistence.service.MessageSendService;
import com.smartcampus.notice.entity.Message;
import com.smartcampus.notice.enums.MessageReadStatus;
import com.smartcampus.notice.enums.NoticeType;
import com.smartcampus.notice.mapper.MessageMapper;
import com.smartcampus.notice.service.MessageSubscriptionService;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 消息发送服务实现类
 * <p>实现common模块的MessageSendService接口，供其他业务模块调用</p>
 *
 * @author BaSui
 * @date 2025-10-10
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MessageSendServiceImpl implements MessageSendService {

    private final MessageMapper messageMapper;
    private final UserMapper userMapper;
    private final MessageSubscriptionService subscriptionService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long sendMessage(Long userId, String title, String content, String messageType) {
        try {
            // 查询用户信息
            User user = userMapper.selectById(userId);
            if (user == null) {
                log.warn("发送消息失败：用户不存在，用户ID: {}", userId);
                return null;
            }

            // 🔥 订阅过滤：检查用户是否允许接收站内消息
            NoticeType noticeType = parseNoticeType(messageType);
            if (noticeType != null && !subscriptionService.isAllowedToSend(userId, noticeType, "site")) {
                log.info("用户已关闭此类型站内消息订阅，跳过发送，userId={}, noticeType={}", userId, noticeType);
                return null;
            }

            // 创建消息记录
            Message message = new Message();
            message.setNoticeId(null); // 业务消息不关联Notice
            message.setReceiverId(userId);
            message.setReceiverName(user.getRealName());
            message.setTitle(title);
            message.setContent(content);
            message.setMessageType(messageType);
            message.setReadStatus(MessageReadStatus.UNREAD.name());
            message.setPushStatus("SUCCESS");
            message.setPushChannel("站内信");
            message.setPushTime(LocalDateTime.now());
            message.setStatus("ACTIVE");
            message.setCreateTime(LocalDateTime.now());
            message.setUpdateTime(LocalDateTime.now());

            // 保存消息
            messageMapper.insert(message);

            log.info("消息发送成功，用户ID: {}, 标题: {}, 消息ID: {}", userId, title, message.getId());
            return message.getId();

        } catch (Exception e) {
            log.error("发送消息失败，用户ID: {}, 标题: {}, 错误: {}", userId, title, e.getMessage(), e);
            return null;
        }
    }

    /**
     * 解析消息类型为NoticeType枚举
     */
    private NoticeType parseNoticeType(String messageType) {
        if (messageType == null) {
            return NoticeType.SYSTEM; // 默认为系统通知
        }
        
        try {
            // 支持直接匹配枚举
            return NoticeType.valueOf(messageType.toUpperCase());
        } catch (IllegalArgumentException e) {
            // 处理预警类型消息 (WARNING_L1_T1 -> SYSTEM)
            if (messageType.startsWith("WARNING")) {
                return NoticeType.SYSTEM;
            }
            // 默认返回SYSTEM
            return NoticeType.SYSTEM;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchSendMessage(Long[] userIds, String title, String content, String messageType) {
        if (userIds == null || userIds.length == 0) {
            log.warn("批量发送消息失败：用户ID列表为空");
            return 0;
        }

        int successCount = 0;
        for (Long userId : userIds) {
            Long messageId = sendMessage(userId, title, content, messageType);
            if (messageId != null) {
                successCount++;
            }
        }

        log.info("批量发送消息完成，目标用户数: {}, 成功发送: {}", userIds.length, successCount);
        return successCount;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long sendWarningMessage(Long userId, String title, String content, Integer warningLevel, Integer warningType) {
        // 构建带预警信息的消息类型
        String messageType = String.format("WARNING_L%d_T%d", warningLevel, warningType);

        log.info("发送预警消息，用户ID: {}, 预警等级: {}, 预警类型: {}", userId, warningLevel, warningType);

        return sendMessage(userId, title, content, messageType);
    }
}
