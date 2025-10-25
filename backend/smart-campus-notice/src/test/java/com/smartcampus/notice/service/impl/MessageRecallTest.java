package com.smartcampus.notice.service.impl;
import com.smartcampus.notice.BaseTest;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.util.security.SecurityUtils;
import com.smartcampus.notice.entity.Message;
import com.smartcampus.notice.entity.Notice;
import com.smartcampus.notice.mapper.MessageMapper;
import com.smartcampus.notice.mapper.NoticeMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 消息撤回功能测试类 (TDD)
 *
 * @author BaSui
 * @date 2025-10-16
 */
@DisplayName("消息撤回功能测试")
class MessageRecallTest extends BaseTest {
    
    @Mock
    private MessageMapper messageMapper;
    
    @Mock
    private NoticeMapper noticeMapper;
    
    @InjectMocks
    private MessageServiceImpl messageService;
    
    private Long testUserId;
    private Long testMessageId;
    
    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        testUserId = 1L;
        testMessageId = 100L;
        ReflectionTestUtils.setField(messageService, "baseMapper", messageMapper);
        ReflectionTestUtils.setField(messageService, "noticeMapper", noticeMapper);
        ReflectionTestUtils.setField(messageService, "recallTimeLimit", 5); // 5分钟撤回时限
    }
    
    @Test
    @DisplayName("撤回消息 - 成功场景")
    void testRecallMessage_Success() {
        // Given
        Message message = createTestMessage();
        message.setCreateTime(LocalDateTime.now().minusMinutes(2)); // 2分钟前发送
        message.setRecalled(false);
        
        Notice notice = new Notice();
        notice.setId(1L);
        notice.setPublisherId(testUserId);
        
        when(messageMapper.selectById(testMessageId)).thenReturn(message);
        when(noticeMapper.selectById(1L)).thenReturn(notice);
        when(messageMapper.updateById(any(Message.class))).thenReturn(1);
        
        try (MockedStatic<SecurityUtils> securityUtilsMock = mockStatic(SecurityUtils.class)) {
            securityUtilsMock.when(SecurityUtils::getCurrentUserId).thenReturn(testUserId);
            
            // When
            messageService.recallMessage(testMessageId, "误发消息");
            
            // Then
            verify(messageMapper).selectById(testMessageId);
            verify(noticeMapper).selectById(1L);
            verify(messageMapper).updateById(argThat((Message msg) -> 
                msg.getRecalled() != null && 
                msg.getRecalled() && 
                msg.getRecallReason().equals("误发消息")
            ));
        }
    }
    
    @Test
    @DisplayName("撤回消息 - 消息不存在")
    void testRecallMessage_MessageNotFound() {
        // Given
        when(messageMapper.selectById(testMessageId)).thenReturn(null);
        
        // When & Then
        assertThatThrownBy(() -> messageService.recallMessage(testMessageId, "测试"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("消息不存在");
    }
    
    @Test
    @DisplayName("撤回消息 - 已经被撤回")
    void testRecallMessage_AlreadyRecalled() {
        // Given
        Message message = createTestMessage();
        message.setRecalled(true);
        message.setRecallTime(LocalDateTime.now().minusMinutes(1));
        
        when(messageMapper.selectById(testMessageId)).thenReturn(message);
        
        // When & Then
        assertThatThrownBy(() -> messageService.recallMessage(testMessageId, "测试"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("消息已被撤回");
    }
    
    @Test
    @DisplayName("撤回消息 - 超过撤回时限")
    void testRecallMessage_TimeExpired() {
        // Given
        Message message = createTestMessage();
        message.setCreateTime(LocalDateTime.now().minusMinutes(10)); // 10分钟前发送，超过5分钟时限
        message.setRecalled(false);
        
        Notice notice = new Notice();
        notice.setId(1L);
        notice.setPublisherId(testUserId);
        
        when(messageMapper.selectById(testMessageId)).thenReturn(message);
        when(noticeMapper.selectById(1L)).thenReturn(notice);
        
        try (MockedStatic<SecurityUtils> securityUtilsMock = mockStatic(SecurityUtils.class)) {
            securityUtilsMock.when(SecurityUtils::getCurrentUserId).thenReturn(testUserId);
            
            // When & Then
            assertThatThrownBy(() -> messageService.recallMessage(testMessageId, "测试"))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("超过撤回时限");
        }
    }
    
    @Test
    @DisplayName("撤回消息 - 不是消息发送者")
    void testRecallMessage_NotSender() {
        // Given
        Message message = createTestMessage();
        message.setCreateTime(LocalDateTime.now().minusMinutes(2));
        message.setRecalled(false);
        
        Notice notice = new Notice();
        notice.setId(1L);
        notice.setPublisherId(testUserId); // 发布者是testUserId
        
        when(messageMapper.selectById(testMessageId)).thenReturn(message);
        when(noticeMapper.selectById(1L)).thenReturn(notice);
        
        Long otherUserId = 999L; // 其他用户ID
        try (MockedStatic<SecurityUtils> securityUtilsMock = mockStatic(SecurityUtils.class)) {
            securityUtilsMock.when(SecurityUtils::getCurrentUserId).thenReturn(otherUserId);
            
            // When & Then
            assertThatThrownBy(() -> messageService.recallMessage(testMessageId, "测试"))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("只能撤回自己发送的消息");
        }
    }
    
    @Test
    @DisplayName("检查是否可以撤回 - 可以撤回")
    void testCanRecall_True() {
        // Given
        Message message = createTestMessage();
        message.setCreateTime(LocalDateTime.now().minusMinutes(2));
        message.setRecalled(false);
        
        Notice notice = new Notice();
        notice.setId(1L);
        notice.setPublisherId(testUserId);
        
        when(messageMapper.selectById(testMessageId)).thenReturn(message);
        when(noticeMapper.selectById(1L)).thenReturn(notice);
        
        try (MockedStatic<SecurityUtils> securityUtilsMock = mockStatic(SecurityUtils.class)) {
            securityUtilsMock.when(SecurityUtils::getCurrentUserId).thenReturn(testUserId);
            
            // When
            boolean canRecall = messageService.canRecall(testMessageId);
            
            // Then
            assertThat(canRecall).isTrue();
        }
    }
    
    @Test
    @DisplayName("检查是否可以撤回 - 已撤回")
    void testCanRecall_AlreadyRecalled() {
        // Given
        Message message = createTestMessage();
        message.setRecalled(true);
        
        when(messageMapper.selectById(testMessageId)).thenReturn(message);
        
        try (MockedStatic<SecurityUtils> securityUtilsMock = mockStatic(SecurityUtils.class)) {
            securityUtilsMock.when(SecurityUtils::getCurrentUserId).thenReturn(testUserId);
            
            // When
            boolean canRecall = messageService.canRecall(testMessageId);
            
            // Then
            assertThat(canRecall).isFalse();
        }
    }
    
    @Test
    @DisplayName("检查是否可以撤回 - 超时")
    void testCanRecall_Expired() {
        // Given
        Message message = createTestMessage();
        message.setCreateTime(LocalDateTime.now().minusMinutes(10));
        message.setRecalled(false);
        
        Notice notice = new Notice();
        notice.setId(1L);
        notice.setPublisherId(testUserId);
        
        when(messageMapper.selectById(testMessageId)).thenReturn(message);
        when(noticeMapper.selectById(1L)).thenReturn(notice);
        
        try (MockedStatic<SecurityUtils> securityUtilsMock = mockStatic(SecurityUtils.class)) {
            securityUtilsMock.when(SecurityUtils::getCurrentUserId).thenReturn(testUserId);
            
            // When
            boolean canRecall = messageService.canRecall(testMessageId);
            
            // Then
            assertThat(canRecall).isFalse();
        }
    }
    
    private Message createTestMessage() {
        Message message = new Message();
        message.setId(testMessageId);
        message.setNoticeId(1L);
        message.setReceiverId(testUserId);
        message.setTitle("测试消息");
        message.setContent("测试内容");
        message.setCreateTime(LocalDateTime.now());
        message.setRecalled(false);
        return message;
    }
}
