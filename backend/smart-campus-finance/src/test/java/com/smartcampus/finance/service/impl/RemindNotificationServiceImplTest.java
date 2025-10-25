package com.smartcampus.finance.service.impl;

import com.smartcampus.finance.BaseTest;
import com.smartcampus.finance.entity.StudentFee;
import com.smartcampus.notice.entity.Message;
import com.smartcampus.notice.service.MessageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 催缴通知服务测试类
 *
 * 测试覆盖:
 * 1. 发送催缴通知（成功、异常处理）
 * 2. 通知内容构建（包含完整账单信息）
 *
 * @author BaSui
 * @date 2025-10-10
 */
@DisplayName("催缴通知服务测试")
class RemindNotificationServiceImplTest extends BaseTest {

    @Mock
    private MessageService messageService;

    @InjectMocks
    private RemindNotificationServiceImpl remindNotificationService;

    private StudentFee testFee;

    @BeforeEach
    @Override
    public void setUp() {

        // 准备学生账单数据
        testFee = new StudentFee();
        testFee.setId(1L);
        testFee.setBillNo("BILL20241009000001");
        testFee.setStudentId(1001L);
        testFee.setStudentName("张三");
        testFee.setStudentNo("2024001");
        testFee.setMajorName("计算机科学与技术");
        testFee.setGrade(2024);
        testFee.setAcademicYear("2024-2025");
        testFee.setSemester(1);
        testFee.setTotalAmount(new BigDecimal("6800.00"));
        testFee.setPaidAmount(BigDecimal.ZERO);
        testFee.setUnpaidAmount(new BigDecimal("6800.00"));
        testFee.setPaymentStatus(0); // 未缴费
        testFee.setDueDate(LocalDate.of(2024, 9, 15));
        testFee.setRemindCount(1);
    }

    @Test
    @DisplayName("发送催缴通知 - 成功")
    void testSendRemindNotification_Success() {
        // 准备Mock数据 - save方法应返回保存后的Message对象
        when(messageService.save(any(Message.class))).thenAnswer(invocation -> {
            Message message = invocation.getArgument(0);
            message.setId(100L);
            // 模拟MyBatis-Plus自动填充字段
            if (message.getCreateTime() == null) {
                message.setCreateTime(LocalDateTime.now());
            }
            if (message.getUpdateTime() == null) {
                message.setUpdateTime(LocalDateTime.now());
            }

            // 验证消息基本信息
            assertNotNull(message);
            assertEquals(1001L, message.getReceiverId());
            assertEquals("张三", message.getReceiverName());
            assertEquals("学费缴纳催缴通知", message.getTitle());
            assertEquals("FEE_REMIND", message.getMessageType());
            assertEquals("UNREAD", message.getReadStatus());
            assertEquals("SUCCESS", message.getPushStatus());
            assertEquals("SITE_MESSAGE", message.getPushChannel());
            assertEquals("ACTIVE", message.getStatus());
            assertNotNull(message.getPushTime());
            assertNotNull(message.getCreateTime());
            assertNotNull(message.getUpdateTime());

            // 验证通知内容包含关键信息
            String content = message.getContent();
            assertNotNull(content);
            assertTrue(content.contains("张三同学"));
            assertTrue(content.contains("BILL20241009000001"));
            assertTrue(content.contains("2024-2025"));
            assertTrue(content.contains("计算机科学与技术"));
            assertTrue(content.contains("6800.00"));
            assertTrue(content.contains("2024-09-15"));
            assertTrue(content.contains("第 1 次"));

            return message; // 返回保存后的Message对象
        });

        // 执行测试
        assertDoesNotThrow(() -> remindNotificationService.sendRemindNotification(testFee));

        // 验证调用
        verify(messageService, times(1)).save(any(Message.class));
    }

    @Test
    @DisplayName("发送催缴通知 - 异常不影响流程")
    void testSendRemindNotification_ExceptionHandled() {
        // 准备Mock数据 - 消息服务抛出异常
        when(messageService.save(any(Message.class)))
                .thenThrow(new RuntimeException("消息服务异常"));

        // 执行测试 - 不应抛出异常
        assertDoesNotThrow(() -> remindNotificationService.sendRemindNotification(testFee));

        // 验证调用（尽管抛出异常，但方法应该被调用）
        verify(messageService, times(1)).save(any(Message.class));
    }

    @Test
    @DisplayName("发送催缴通知 - 多次催缴")
    void testSendRemindNotification_MultipleReminders() {
        // 修改催缴次数为3
        testFee.setRemindCount(3);

        // 准备Mock数据
        when(messageService.save(any(Message.class))).thenAnswer(invocation -> {
            Message message = invocation.getArgument(0);
            String content = message.getContent();

            // 验证通知内容包含催缴次数
            assertTrue(content.contains("第 3 次"));

            return true;
        });

        // 执行测试
        assertDoesNotThrow(() -> remindNotificationService.sendRemindNotification(testFee));

        // 验证调用
        verify(messageService, times(1)).save(any(Message.class));
    }

    @Test
    @DisplayName("发送催缴通知 - 部分缴费")
    void testSendRemindNotification_PartialPayment() {
        // 修改为部分缴费状态
        testFee.setPaidAmount(new BigDecimal("3400.00"));
        testFee.setUnpaidAmount(new BigDecimal("3400.00"));
        testFee.setPaymentStatus(1);

        // 准备Mock数据
        when(messageService.save(any(Message.class))).thenAnswer(invocation -> {
            Message message = invocation.getArgument(0);
            String content = message.getContent();

            // 验证通知内容包含正确的缴费信息
            assertTrue(content.contains("应缴总额：6800.00元"));
            assertTrue(content.contains("已缴金额：3400.00元"));
            assertTrue(content.contains("欠费金额：3400.00元"));

            return true;
        });

        // 执行测试
        assertDoesNotThrow(() -> remindNotificationService.sendRemindNotification(testFee));

        // 验证调用
        verify(messageService, times(1)).save(any(Message.class));
    }

    @Test
    @DisplayName("发送催缴通知 - 截止日期为空")
    void testSendRemindNotification_NoDueDate() {
        // 修改截止日期为null
        testFee.setDueDate(null);

        // 准备Mock数据
        when(messageService.save(any(Message.class))).thenAnswer(invocation -> {
            Message message = invocation.getArgument(0);
            String content = message.getContent();

            // 验证通知内容包含"未设置"
            assertTrue(content.contains("缴费截止日期：未设置"));

            return true;
        });

        // 执行测试
        assertDoesNotThrow(() -> remindNotificationService.sendRemindNotification(testFee));

        // 验证调用
        verify(messageService, times(1)).save(any(Message.class));
    }
}
