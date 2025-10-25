package com.smartcampus.notice.service.impl;
import com.smartcampus.notice.BaseTest;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.notice.dto.MailHistoryQueryDTO;
import com.smartcampus.notice.dto.MailHistorySaveDTO;
import com.smartcampus.notice.entity.MailHistory;
import com.smartcampus.notice.enums.MailStatus;
import com.smartcampus.notice.mapper.MailHistoryMapper;
import com.smartcampus.notice.service.MailService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * MailHistoryServiceImpl 单元测试
 * <p>艹，邮件历史服务的测试BaSui我写得很全面，包括保存、查询、重发、批量发送！</p>
 *
 * @author BaSui
 * @date 2025-10-12
 */
class MailHistoryServiceImplTest extends BaseTest {

    @Mock
    private MailHistoryMapper mailHistoryMapper;

    @Mock
    private MailService mailService;

    @InjectMocks
    private MailHistoryServiceImpl mailHistoryService;

    private MailHistorySaveDTO testSaveDTO;
    private MailHistory testMailHistory;
    private MailHistoryQueryDTO testQueryDTO;

    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        // 艹，注入baseMapper到ServiceImpl（继承自ServiceImpl需要这么干）
        ReflectionTestUtils.setField(mailHistoryService, "baseMapper", mailHistoryMapper);

        // 初始化测试数据
        testSaveDTO = new MailHistorySaveDTO();
        testSaveDTO.setSender("test@example.com");
        testSaveDTO.setRecipients(Arrays.asList("user1@example.com", "user2@example.com"));
        testSaveDTO.setCc(Arrays.asList("cc@example.com"));
        testSaveDTO.setBcc(Arrays.asList("bcc@example.com"));
        testSaveDTO.setSubject("测试邮件");
        testSaveDTO.setContent("这是测试内容");
        testSaveDTO.setStatus(MailStatus.PENDING.name());

        testMailHistory = new MailHistory();
        testMailHistory.setId(1L);
        testMailHistory.setSender("test@example.com");
        testMailHistory.setRecipients("user1@example.com,user2@example.com");
        testMailHistory.setCc("cc@example.com");
        testMailHistory.setBcc("bcc@example.com");
        testMailHistory.setSubject("测试邮件");
        testMailHistory.setContent("这是测试内容");
        testMailHistory.setStatus(MailStatus.PENDING.name());

        testQueryDTO = new MailHistoryQueryDTO();
        testQueryDTO.setPageNum(1);
        testQueryDTO.setPageSize(10);
    }

    /**
     * 测试保存邮件历史记录成功
     */
    @Test
    void testSaveMailHistory_success() {
        // given
        when(mailHistoryMapper.insert(any(MailHistory.class))).thenAnswer(invocation -> {
            MailHistory history = invocation.getArgument(0);
            history.setId(1L); // 模拟插入后生成的ID
            return 1;
        });

        // when
        Long historyId = mailHistoryService.saveMailHistory(testSaveDTO);

        // then
        assertNotNull(historyId, "艹，保存邮件历史记录返回的ID不能为空！");
        assertEquals(1L, historyId, "返回的ID不正确！");
        verify(mailHistoryMapper, times(1)).insert(any(MailHistory.class));
    }

    /**
     * 测试保存邮件历史记录（无cc和bcc）
     */
    @Test
    void testSaveMailHistory_withoutCcBcc() {
        // given
        testSaveDTO.setCc(null);
        testSaveDTO.setBcc(null);
        when(mailHistoryMapper.insert(any(MailHistory.class))).thenAnswer(invocation -> {
            MailHistory history = invocation.getArgument(0);
            history.setId(2L);
            assertNull(history.getCc(), "cc应该为null！");
            assertNull(history.getBcc(), "bcc应该为null！");
            return 1;
        });

        // when
        Long historyId = mailHistoryService.saveMailHistory(testSaveDTO);

        // then
        assertNotNull(historyId, "保存成功应该返回ID！");
        verify(mailHistoryMapper, times(1)).insert(any(MailHistory.class));
    }

    /**
     * 测试分页查询邮件历史记录（无筛选条件）
     */
    @Test
    @SuppressWarnings("unchecked") // MyBatis-Plus Page selectPage 类型擦除
    void testPageHistory_noFilter() {
        // given
        Page<MailHistory> mockPage = new Page<>(1, 10);
        List<MailHistory> records = Arrays.asList(testMailHistory);
        mockPage.setRecords(records);
        mockPage.setTotal(1);

        when(mailHistoryMapper.selectPage(any(Page.class), any()))
                .thenReturn(mockPage);

        // when
        PageResult<MailHistory> result = mailHistoryService.pageHistory(testQueryDTO);

        // then
        assertNotNull(result, "查询结果不能为空！");
        assertEquals(1, result.getTotal(), "总数不正确！");
        assertEquals(1, result.getRecords().size(), "记录数量不正确！");
        verify(mailHistoryMapper, times(1)).selectPage(any(Page.class), any());
    }

    /**
     * 测试分页查询邮件历史记录（带筛选条件）
     */
    @Test
    @SuppressWarnings("unchecked") // MyBatis-Plus Page selectPage 类型擦除
    void testPageHistory_withFilter() {
        // given
        testQueryDTO.setSender("test@example.com");
        testQueryDTO.setRecipients("user1");
        testQueryDTO.setSubject("测试");
        testQueryDTO.setStatus(MailStatus.SENT.name());
        testQueryDTO.setStartDate("2025-10-01");
        testQueryDTO.setEndDate("2025-10-12");

        Page<MailHistory> mockPage = new Page<>(1, 10);
        mockPage.setRecords(new ArrayList<>());
        mockPage.setTotal(0);

        when(mailHistoryMapper.selectPage(any(Page.class), any()))
                .thenReturn(mockPage);

        // when
        PageResult<MailHistory> result = mailHistoryService.pageHistory(testQueryDTO);

        // then
        assertNotNull(result, "查询结果不能为空！");
        assertEquals(0, result.getTotal(), "应该没有符合条件的记录！");
        verify(mailHistoryMapper, times(1)).selectPage(any(Page.class), any());
    }

    /**
     * 测试重发邮件成功
     */
    @Test
    void testResendMail_success() {
        // given
        Long historyId = 1L;
        testMailHistory.setStatus(MailStatus.FAILED.name());

        when(mailHistoryMapper.selectById(historyId)).thenReturn(testMailHistory);
        when(mailHistoryMapper.updateMailStatus(eq(historyId), eq(MailStatus.SENDING.name()))).thenReturn(1);
        when(mailHistoryMapper.updateMailSent(eq(historyId), eq(MailStatus.SENT.name()), any(LocalDateTime.class))).thenReturn(1);
        doNothing().when(mailService).sendHtmlMail(anyList(), anyString(), anyString());

        // when
        boolean result = mailHistoryService.resendMail(historyId);

        // then
        assertTrue(result, "重发邮件应该成功！");
        verify(mailHistoryMapper, times(1)).selectById(historyId);
        verify(mailHistoryMapper, times(1)).updateMailStatus(eq(historyId), eq(MailStatus.SENDING.name()));
        verify(mailService, times(1)).sendHtmlMail(anyList(), anyString(), anyString());
        verify(mailHistoryMapper, times(1)).updateMailSent(eq(historyId), eq(MailStatus.SENT.name()), any(LocalDateTime.class));
    }

    /**
     * 测试重发邮件失败（记录不存在）
     */
    @Test
    void testResendMail_notFound() {
        // given
        Long historyId = 999L;
        when(mailHistoryMapper.selectById(historyId)).thenReturn(null);

        // when & then
        BusinessException exception = assertThrows(BusinessException.class,
                () -> mailHistoryService.resendMail(historyId),
                "艹，邮件历史记录不存在应该抛出异常！");

        assertEquals(ErrorCode.NOT_FOUND.getCode(), exception.getCode(), "错误码不正确！");
        assertTrue(exception.getMessage().contains("邮件历史记录不存在"), "异常消息不正确！");
        verify(mailHistoryMapper, times(1)).selectById(historyId);
        verify(mailService, never()).sendHtmlMail(anyList(), anyString(), anyString());
    }

    /**
     * 测试重发邮件失败（发送失败）
     */
    @Test
    void testResendMail_sendFailure() {
        // given
        Long historyId = 1L;
        testMailHistory.setStatus(MailStatus.FAILED.name());

        when(mailHistoryMapper.selectById(historyId)).thenReturn(testMailHistory);
        when(mailHistoryMapper.updateMailStatus(eq(historyId), eq(MailStatus.SENDING.name()))).thenReturn(1);
        when(mailHistoryMapper.updateMailFailed(eq(historyId), eq(MailStatus.FAILED.name()), anyString())).thenReturn(1);
        doThrow(new RuntimeException("艹，邮件服务器连接失败！"))
                .when(mailService).sendHtmlMail(anyList(), anyString(), anyString());

        // when
        boolean result = mailHistoryService.resendMail(historyId);

        // then
        assertFalse(result, "发送失败应该返回false！");
        verify(mailHistoryMapper, times(1)).selectById(historyId);
        verify(mailHistoryMapper, times(1)).updateMailStatus(eq(historyId), eq(MailStatus.SENDING.name()));
        verify(mailService, times(1)).sendHtmlMail(anyList(), anyString(), anyString());
        verify(mailHistoryMapper, times(1)).updateMailFailed(eq(historyId), eq(MailStatus.FAILED.name()), anyString());
    }

    /**
     * 测试根据ID查询邮件历史成功
     */
    @Test
    void testGetHistoryById_success() {
        // given
        Long historyId = 1L;
        when(mailHistoryMapper.selectById(historyId)).thenReturn(testMailHistory);

        // when
        MailHistory result = mailHistoryService.getHistoryById(historyId);

        // then
        assertNotNull(result, "查询结果不能为空！");
        assertEquals(testMailHistory.getId(), result.getId(), "ID不正确！");
        assertEquals(testMailHistory.getSubject(), result.getSubject(), "主题不正确！");
        verify(mailHistoryMapper, times(1)).selectById(historyId);
    }

    /**
     * 测试根据ID查询邮件历史失败（记录不存在）
     */
    @Test
    void testGetHistoryById_notFound() {
        // given
        Long historyId = 999L;
        when(mailHistoryMapper.selectById(historyId)).thenReturn(null);

        // when & then
        BusinessException exception = assertThrows(BusinessException.class,
                () -> mailHistoryService.getHistoryById(historyId),
                "艹，查询不存在的记录应该抛出异常！");

        assertEquals(ErrorCode.NOT_FOUND.getCode(), exception.getCode(), "错误码不正确！");
        verify(mailHistoryMapper, times(1)).selectById(historyId);
    }

    /**
     * 测试批量发送邮件并保存历史（全部成功）
     */
    @Test
    void testBatchSendAndSave_allSuccess() {
        // given
        List<MailHistorySaveDTO> dtoList = Arrays.asList(
                createMailDTO("user1@example.com", "主题1"),
                createMailDTO("user2@example.com", "主题2"),
                createMailDTO("user3@example.com", "主题3")
        );

        when(mailHistoryMapper.insert(any(MailHistory.class))).thenAnswer(invocation -> {
            MailHistory history = invocation.getArgument(0);
            history.setId(System.currentTimeMillis());
            return 1;
        });
        when(mailHistoryMapper.updateMailSent(anyLong(), eq(MailStatus.SENT.name()), any(LocalDateTime.class))).thenReturn(1);
        doNothing().when(mailService).sendHtmlMail(anyList(), anyString(), anyString());

        // when
        int successCount = mailHistoryService.batchSendAndSave(dtoList);

        // then
        assertEquals(3, successCount, "应该全部发送成功！");
        verify(mailHistoryMapper, times(3)).insert(any(MailHistory.class));
        verify(mailService, times(3)).sendHtmlMail(anyList(), anyString(), anyString());
        verify(mailHistoryMapper, times(3)).updateMailSent(anyLong(), eq(MailStatus.SENT.name()), any(LocalDateTime.class));
    }

    /**
     * 测试批量发送邮件并保存历史（部分失败）
     */
    @Test
    void testBatchSendAndSave_partialFailure() {
        // given
        List<MailHistorySaveDTO> dtoList = Arrays.asList(
                createMailDTO("user1@example.com", "主题1"),
                createMailDTO("user2@example.com", "主题2"),
                createMailDTO("user3@example.com", "主题3")
        );

        when(mailHistoryMapper.insert(any(MailHistory.class))).thenAnswer(invocation -> {
            MailHistory history = invocation.getArgument(0);
            history.setId(System.currentTimeMillis());
            return 1;
        });
        when(mailHistoryMapper.updateMailSent(anyLong(), eq(MailStatus.SENT.name()), any(LocalDateTime.class))).thenReturn(1);

        // 模拟第2封邮件发送失败
        doNothing()
                .doThrow(new RuntimeException("艹，第2封邮件发送失败！"))
                .doNothing()
                .when(mailService).sendHtmlMail(anyList(), anyString(), anyString());

        // when
        int successCount = mailHistoryService.batchSendAndSave(dtoList);

        // then
        assertEquals(2, successCount, "应该有2封邮件发送成功！");
        verify(mailHistoryMapper, times(3)).insert(any(MailHistory.class));
        verify(mailService, times(3)).sendHtmlMail(anyList(), anyString(), anyString());
        verify(mailHistoryMapper, times(2)).updateMailSent(anyLong(), eq(MailStatus.SENT.name()), any(LocalDateTime.class));
    }

    /**
     * 测试批量发送邮件（列表为空）
     */
    @Test
    void testBatchSendAndSave_emptyList() {
        // given
        List<MailHistorySaveDTO> emptyList = new ArrayList<>();

        // when & then
        BusinessException exception = assertThrows(BusinessException.class,
                () -> mailHistoryService.batchSendAndSave(emptyList),
                "艹，空列表应该抛出异常！");

        assertEquals(ErrorCode.PARAM_ERROR.getCode(), exception.getCode(), "错误码不正确！");
        assertTrue(exception.getMessage().contains("邮件列表不能为空"), "异常消息不正确！");
        verify(mailHistoryMapper, never()).insert(any(MailHistory.class));
        verify(mailService, never()).sendHtmlMail(anyList(), anyString(), anyString());
    }

    /**
     * 测试批量发送邮件（列表为null）
     */
    @Test
    void testBatchSendAndSave_nullList() {
        // when & then
        BusinessException exception = assertThrows(BusinessException.class,
                () -> mailHistoryService.batchSendAndSave(null),
                "艹，null列表应该抛出异常！");

        assertEquals(ErrorCode.PARAM_ERROR.getCode(), exception.getCode(), "错误码不正确！");
        verify(mailHistoryMapper, never()).insert(any(MailHistory.class));
    }

    /**
     * 辅助方法：创建MailHistorySaveDTO
     */
    private MailHistorySaveDTO createMailDTO(String recipient, String subject) {
        MailHistorySaveDTO dto = new MailHistorySaveDTO();
        dto.setSender("test@example.com");
        dto.setRecipients(Arrays.asList(recipient));
        dto.setSubject(subject);
        dto.setContent("<h1>测试内容</h1>");
        dto.setStatus(MailStatus.SENDING.name());
        return dto;
    }
}
