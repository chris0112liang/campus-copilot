package com.smartcampus.notice.service.impl;
import com.smartcampus.notice.BaseTest;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartcampus.notice.dto.MessageSubscriptionDTO;
import com.smartcampus.notice.entity.MessageSubscription;
import com.smartcampus.notice.enums.NoticeType;
import com.smartcampus.notice.mapper.MessageSubscriptionMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 消息订阅服务测试类 (TDD)
 *
 * @author BaSui
 * @date 2025-10-16
 */
@DisplayName("消息订阅服务测试")
class MessageSubscriptionServiceImplTest extends BaseTest {
    
    @Mock
    private MessageSubscriptionMapper subscriptionMapper;
    
    @InjectMocks
    private MessageSubscriptionServiceImpl subscriptionService;
    
    private Long testUserId;
    
    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        testUserId = 999L;
        // 注入mapper到service（因为使用了@RequiredArgsConstructor）
        ReflectionTestUtils.setField(subscriptionService, "subscriptionMapper", subscriptionMapper);
        // 设置baseMapper（因为继承了ServiceImpl）
        ReflectionTestUtils.setField(subscriptionService, "baseMapper", subscriptionMapper);
    }
    
    @Test
    @DisplayName("初始化用户默认订阅配置")
    @SuppressWarnings("unchecked") // MyBatis-Plus LambdaQueryWrapper 类型擦除
    void testInitDefaultSubscription() {
        // Given
        when(subscriptionMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(subscriptionMapper.insert(any(MessageSubscription.class))).thenReturn(1);
        
        // When
        subscriptionService.initDefaultSubscription(testUserId);
        
        // Then
        verify(subscriptionMapper).selectCount(any(LambdaQueryWrapper.class));
        // 验证插入操作被调用（NoticeType有8种类型）
        verify(subscriptionMapper, atLeastOnce()).insert(any(MessageSubscription.class));
    }
    
    @Test
    @DisplayName("更新用户订阅配置 - 存在旧配置")
    @SuppressWarnings("unchecked") // MyBatis-Plus LambdaQueryWrapper 类型擦除
    void testUpdateSubscription() {
        // Given
        MessageSubscription existing = new MessageSubscription();
        existing.setId(1L);
        existing.setUserId(testUserId);
        existing.setNoticeType(NoticeType.EXAM);
        existing.setEmailEnabled(true);
        existing.setSmsEnabled(false);
        
        when(subscriptionMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(existing);
        when(subscriptionMapper.updateById(any(MessageSubscription.class))).thenReturn(1);
        
        MessageSubscriptionDTO dto = new MessageSubscriptionDTO();
        dto.setUserId(testUserId);
        dto.setNoticeType(NoticeType.EXAM);
        dto.setEmailEnabled(false);
        dto.setSmsEnabled(true);
        
        // When
        subscriptionService.updateSubscription(dto);
        
        // Then
        verify(subscriptionMapper).selectOne(any(LambdaQueryWrapper.class));
        verify(subscriptionMapper).updateById(any(MessageSubscription.class));
    }
    
    @Test
    @DisplayName("查询用户所有订阅配置")
    @SuppressWarnings("unchecked") // MyBatis-Plus LambdaQueryWrapper 类型擦除
    void testGetUserSubscriptions() {
        // Given
        List<MessageSubscription> mockList = new ArrayList<>();
        MessageSubscription sub1 = new MessageSubscription();
        sub1.setUserId(testUserId);
        sub1.setNoticeType(NoticeType.SYSTEM);
        mockList.add(sub1);
        
        when(subscriptionMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(mockList);
        
        // When
        List<MessageSubscription> subscriptions = subscriptionService.getUserSubscriptions(testUserId);
        
        // Then
        assertThat(subscriptions).isNotEmpty();
        verify(subscriptionMapper).selectList(any(LambdaQueryWrapper.class));
    }
    
    @Test
    @DisplayName("查询用户特定类型的订阅配置")
    @SuppressWarnings("unchecked") // MyBatis-Plus LambdaQueryWrapper 类型擦除
    void testGetUserSubscription() {
        // Given
        MessageSubscription mock = new MessageSubscription();
        mock.setUserId(testUserId);
        mock.setNoticeType(NoticeType.COURSE);
        
        when(subscriptionMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(mock);
        
        // When
        MessageSubscription subscription = subscriptionService.getUserSubscription(testUserId, NoticeType.COURSE);
        
        // Then
        assertThat(subscription).isNotNull();
        assertThat(subscription.getNoticeType()).isEqualTo(NoticeType.COURSE);
    }
    
    @Test
    @DisplayName("检查是否允许发送 - 邮件渠道开启")
    @SuppressWarnings("unchecked") // MyBatis-Plus LambdaQueryWrapper 类型擦除
    void testIsAllowedToSend_EmailEnabled() {
        // Given
        MessageSubscription mock = new MessageSubscription();
        mock.setUserId(testUserId);
        mock.setNoticeType(NoticeType.SYSTEM);
        mock.setEmailEnabled(true);
        mock.setDoNotDisturb(false);
        
        when(subscriptionMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(mock);
        
        // When
        boolean allowed = subscriptionService.isAllowedToSend(testUserId, NoticeType.SYSTEM, "email");
        
        // Then
        assertThat(allowed).isTrue();
    }
    
    @Test
    @DisplayName("检查是否允许发送 - 短信渠道关闭")
    @SuppressWarnings("unchecked") // MyBatis-Plus LambdaQueryWrapper 类型擦除
    void testIsAllowedToSend_SmsDisabled() {
        // Given
        MessageSubscription mock = new MessageSubscription();
        mock.setUserId(testUserId);
        mock.setNoticeType(NoticeType.DORM);
        mock.setSmsEnabled(false);
        mock.setDoNotDisturb(false);
        
        when(subscriptionMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(mock);
        
        // When
        boolean allowed = subscriptionService.isAllowedToSend(testUserId, NoticeType.DORM, "sms");
        
        // Then
        assertThat(allowed).isFalse();
    }
    
    @Test
    @DisplayName("检查是否允许发送 - 全局免打扰开启")
    @SuppressWarnings("unchecked") // MyBatis-Plus LambdaQueryWrapper 类型擦除
    void testIsAllowedToSend_GlobalDoNotDisturb() {
        // Given
        MessageSubscription mock = new MessageSubscription();
        mock.setUserId(testUserId);
        mock.setNoticeType(NoticeType.SYSTEM);
        mock.setDoNotDisturb(true); // 全局免打扰
        mock.setEmailEnabled(true);
        
        when(subscriptionMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(mock);
        
        // When
        boolean allowed = subscriptionService.isAllowedToSend(testUserId, NoticeType.SYSTEM, "email");
        
        // Then
        assertThat(allowed).isFalse(); // 全局免打扰，所有渠道都不允许
    }
}
