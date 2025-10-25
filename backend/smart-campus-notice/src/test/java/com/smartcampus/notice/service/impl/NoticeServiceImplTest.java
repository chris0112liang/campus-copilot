package com.smartcampus.notice.service.impl;
import com.smartcampus.notice.BaseTest;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.common.util.security.SecurityUtils;
import com.smartcampus.notice.dto.NoticeCreateDTO;
import com.smartcampus.notice.dto.NoticePublishDTO;
import com.smartcampus.notice.dto.NoticeQueryDTO;
import com.smartcampus.notice.dto.NoticeUpdateDTO;
import com.smartcampus.notice.entity.Notice;
import com.smartcampus.notice.enums.NoticePublishStatus;
import com.smartcampus.notice.mapper.NoticeMapper;
import com.smartcampus.notice.service.MessageService;
import com.smartcampus.notice.vo.NoticeVO;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.service.RoleService;
import com.smartcampus.system.service.UserRoleService;
import com.smartcampus.system.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * NoticeServiceImpl 单元测试
 * <p>艹，这个通知服务BaSui我测试得很仔细，覆盖了所有核心逻辑！</p>
 *
 * @author BaSui
 * @date 2025-10-10
 */
class NoticeServiceImplTest extends BaseTest {

    @Mock
    private NoticeMapper noticeMapper;

    @Mock
    private NoticeTargetFilterService targetFilterService;

    @Mock
    private RoleService roleService;

    @Mock
    private UserRoleService userRoleService;

    @Mock
    private UserService userService;

    @Mock
    private MessageService messageService;

    @InjectMocks
    private NoticeServiceImpl noticeService;

    private NoticeCreateDTO createDTO;
    private NoticeUpdateDTO updateDTO;
    private NoticePublishDTO publishDTO;
    private Notice notice;
    private User currentUser;

    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        // 准备创建DTO
        createDTO = new NoticeCreateDTO();
        createDTO.setTitle("测试通知");
        createDTO.setContent("这是测试内容");
        createDTO.setNoticeType("SYSTEM");
        createDTO.setTargetType("ALL");
        createDTO.setPublishDept("信息技术部");

        // 准备更新DTO
        updateDTO = new NoticeUpdateDTO();
        updateDTO.setId(1L);
        updateDTO.setTitle("更新后的通知");
        updateDTO.setContent("更新后的内容");

        // 准备发布DTO
        publishDTO = new NoticePublishDTO();
        publishDTO.setId(1L);
        publishDTO.setPublishTime(null); // 立即发布

        // 准备通知实体
        notice = new Notice();
        notice.setId(1L);
        notice.setTitle("测试通知");
        notice.setContent("测试内容");
        notice.setNoticeType("SYSTEM");
        notice.setPublishStatus(NoticePublishStatus.DRAFT.name());
        notice.setStatus("ACTIVE");
        notice.setTotalReceivers(0);
        notice.setReadCount(0);
        notice.setPublisherId(100L);
        notice.setPublisherName("admin");

        // 准备当前用户
        currentUser = new User();
        currentUser.setId(100L);
        currentUser.setUsername("admin");
        currentUser.setRealName("管理员");

        // 艹！手动设置baseMapper，避免MyBatis-Plus报"baseMapper can not be null"
        ReflectionTestUtils.setField(noticeService, "baseMapper", noticeMapper);
    }

    /**
     * 测试创建通知成功
     */
    @Test
    void testCreate_success() {
        try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
            // given
            mockedSecurityUtils.when(SecurityUtils::getCurrentUserId).thenReturn(100L);
            mockedSecurityUtils.when(SecurityUtils::getCurrentUsername).thenReturn("admin");

            doAnswer(invocation -> {
                Notice savedNotice = invocation.getArgument(0);
                savedNotice.setId(1L);
                return 1; // 艹！MyBatis-Plus的insert返回int，不是boolean
            }).when(noticeMapper).insert(any(Notice.class));

            // when
            Long noticeId = noticeService.create(createDTO);

            // then
            assertNotNull(noticeId, "艹，创建通知失败，返回ID为空！");
            assertEquals(1L, noticeId, "通知ID不正确！");
            verify(noticeMapper, times(1)).insert(any(Notice.class));
        }
    }

    /**
     * 测试更新通知成功
     */
    @Test
    void testUpdate_success() {
        // given
        when(noticeMapper.selectById(1L)).thenReturn(notice);
        when(noticeMapper.updateById(any(Notice.class))).thenReturn(1);

        // when
        assertDoesNotThrow(() -> noticeService.update(updateDTO), "更新通知时不应该抛出异常！");

        // then
        verify(noticeMapper, times(1)).selectById(1L);
        verify(noticeMapper, times(1)).updateById(any(Notice.class));
    }

    /**
     * 测试更新不存在的通知
     */
    @Test
    void testUpdate_notFound() {
        // given
        when(noticeMapper.selectById(1L)).thenReturn(null);

        // when & then
        BusinessException exception = assertThrows(BusinessException.class,
                () -> noticeService.update(updateDTO),
                "艹，通知不存在应该抛出BusinessException！");

        assertTrue(exception.getMessage().contains("通知不存在"), "异常消息不正确！");
        verify(noticeMapper, times(1)).selectById(1L);
        verify(noticeMapper, never()).updateById(any(Notice.class));
    }

    /**
     * 测试更新已发布的通知失败
     */
    @Test
    void testUpdate_alreadyPublished() {
        // given
        notice.setPublishStatus(NoticePublishStatus.PUBLISHED.name());
        when(noticeMapper.selectById(1L)).thenReturn(notice);

        // when & then
        BusinessException exception = assertThrows(BusinessException.class,
                () -> noticeService.update(updateDTO),
                "艹，已发布的通知不能修改，必须抛异常！");

        assertTrue(exception.getMessage().contains("仅草稿状态的通知可以修改"), "异常消息不正确！");
        verify(noticeMapper, times(1)).selectById(1L);
        verify(noticeMapper, never()).updateById(any(Notice.class));
    }

    /**
     * 测试立即发布通知成功
     */
    @Test
    void testPublish_immediately_success() {
        // given
        when(noticeMapper.selectById(1L)).thenReturn(notice);
        when(noticeMapper.updateById(any(Notice.class))).thenReturn(1);
        doNothing().when(messageService).pushNoticeToUsers(any(Notice.class));

        // when
        assertDoesNotThrow(() -> noticeService.publish(publishDTO), "发布通知时不应该抛出异常！");

        // then
        verify(noticeMapper, times(1)).selectById(1L);
        verify(noticeMapper, times(1)).updateById(any(Notice.class));
        verify(messageService, times(1)).pushNoticeToUsers(any(Notice.class));
    }

    /**
     * 测试定时发布通知成功
     */
    @Test
    void testPublish_scheduled_success() {
        // given
        publishDTO.setPublishTime(LocalDateTime.now().plusDays(1)); // 定时1天后发布
        when(noticeMapper.selectById(1L)).thenReturn(notice);
        when(noticeMapper.updateById(any(Notice.class))).thenReturn(1);

        // when
        assertDoesNotThrow(() -> noticeService.publish(publishDTO), "定时发布通知时不应该抛出异常！");

        // then
        verify(noticeMapper, times(1)).selectById(1L);
        verify(noticeMapper, times(1)).updateById(any(Notice.class));
        verify(messageService, never()).pushNoticeToUsers(any(Notice.class)); // 定时发布不立即推送
    }

    /**
     * 测试发布不存在的通知
     */
    @Test
    void testPublish_notFound() {
        // given
        when(noticeMapper.selectById(1L)).thenReturn(null);

        // when & then
        BusinessException exception = assertThrows(BusinessException.class,
                () -> noticeService.publish(publishDTO),
                "艹，通知不存在应该抛出异常！");

        assertTrue(exception.getMessage().contains("通知不存在"), "异常消息不正确！");
        verify(noticeMapper, times(1)).selectById(1L);
        verify(noticeMapper, never()).updateById(any(Notice.class));
        verify(messageService, never()).pushNoticeToUsers(any(Notice.class));
    }

    /**
     * 测试重复发布通知失败
     */
    @Test
    void testPublish_alreadyPublished() {
        // given
        notice.setPublishStatus(NoticePublishStatus.PUBLISHED.name());
        when(noticeMapper.selectById(1L)).thenReturn(notice);

        // when & then
        BusinessException exception = assertThrows(BusinessException.class,
                () -> noticeService.publish(publishDTO),
                "艹，通知已发布不能重复发布！");

        assertTrue(exception.getMessage().contains("通知已发布"), "异常消息不正确！");
        verify(noticeMapper, times(1)).selectById(1L);
        verify(noticeMapper, never()).updateById(any(Notice.class));
    }

    /**
     * 测试撤回通知成功
     */
    @Test
    void testRevoke_success() {
        // given
        notice.setPublishStatus(NoticePublishStatus.PUBLISHED.name());
        when(noticeMapper.selectById(1L)).thenReturn(notice);
        when(noticeMapper.updateById(any(Notice.class))).thenReturn(1);

        // when
        assertDoesNotThrow(() -> noticeService.revoke(1L), "撤回通知时不应该抛出异常！");

        // then
        verify(noticeMapper, times(1)).selectById(1L);
        verify(noticeMapper, times(1)).updateById(any(Notice.class));
    }

    /**
     * 测试撤回草稿状态的通知失败
     */
    @Test
    void testRevoke_draftNotAllowed() {
        // given
        notice.setPublishStatus(NoticePublishStatus.DRAFT.name());
        when(noticeMapper.selectById(1L)).thenReturn(notice);

        // when & then
        BusinessException exception = assertThrows(BusinessException.class,
                () -> noticeService.revoke(1L),
                "艹，草稿状态的通知不能撤回！");

        assertTrue(exception.getMessage().contains("仅已发布的通知可以撤回"), "异常消息不正确！");
        verify(noticeMapper, times(1)).selectById(1L);
        verify(noticeMapper, never()).updateById(any(Notice.class));
    }

    /**
     * 测试删除通知成功
     */
    @Test
    void testDeleteById_success() {
        // given
        when(noticeMapper.selectById(1L)).thenReturn(notice);
        when(noticeMapper.updateById(any(Notice.class))).thenReturn(1);

        // when
        assertDoesNotThrow(() -> noticeService.deleteById(1L), "删除通知时不应该抛出异常！");

        // then
        verify(noticeMapper, times(1)).selectById(1L);
        verify(noticeMapper, times(1)).updateById(any(Notice.class));
    }

    /**
     * 测试删除不存在的通知
     */
    @Test
    void testDeleteById_notFound() {
        // given
        when(noticeMapper.selectById(1L)).thenReturn(null);

        // when & then
        BusinessException exception = assertThrows(BusinessException.class,
                () -> noticeService.deleteById(1L),
                "艹，删除不存在的通知应该抛出异常！");

        assertTrue(exception.getMessage().contains("通知不存在"), "异常消息不正确！");
        verify(noticeMapper, times(1)).selectById(1L);
        verify(noticeMapper, never()).updateById(any(Notice.class));
    }

    /**
     * 测试分页查询通知
     */
    @Test
    @SuppressWarnings("unchecked") // MyBatis-Plus Page selectPage 类型擦除
    void testPageQuery_success() {
        // given
        NoticeQueryDTO queryDTO = new NoticeQueryDTO();
        queryDTO.setPageNum(1);
        queryDTO.setPageSize(10);
        queryDTO.setTitle("测试");
        queryDTO.setNoticeType("SYSTEM");
        queryDTO.setPublishStatus(NoticePublishStatus.PUBLISHED.name());

        Page<Notice> mockPage = new Page<>(1, 10);
        mockPage.setRecords(Arrays.asList(notice));
        mockPage.setTotal(1);

        when(noticeMapper.selectPage(any(Page.class), any()))
                .thenReturn(mockPage);

        // when
        PageResult<NoticeVO> result = noticeService.pageQuery(queryDTO);

        // then
        assertNotNull(result, "艹，分页查询结果为空！");
        assertEquals(1, result.getTotal(), "总记录数不正确！");
        assertEquals(1, result.getRecords().size(), "返回记录数不正确！");
        verify(noticeMapper, times(1)).selectPage(any(Page.class), any());
    }

    /**
     * 测试根据ID查询通知VO
     */
    @Test
    void testGetNoticeVoById_success() {
        // given
        when(noticeMapper.selectById(1L)).thenReturn(notice);

        // when
        NoticeVO vo = noticeService.getNoticeVoById(1L);

        // then
        assertNotNull(vo, "艹，查询结果为空！");
        assertEquals(notice.getId(), vo.getId(), "通知ID不匹配！");
        assertEquals(notice.getTitle(), vo.getTitle(), "通知标题不匹配！");
        verify(noticeMapper, times(1)).selectById(1L);
    }

    /**
     * 测试查询不存在的通知VO
     */
    @Test
    void testGetNoticeVoById_notFound() {
        // given
        when(noticeMapper.selectById(1L)).thenReturn(null);

        // when & then
        BusinessException exception = assertThrows(BusinessException.class,
                () -> noticeService.getNoticeVoById(1L),
                "艹，查询不存在的通知应该抛出异常！");

        assertTrue(exception.getMessage().contains("通知不存在"), "异常消息不正确！");
        verify(noticeMapper, times(1)).selectById(1L);
    }

    /**
     * 测试查询已删除的通知VO
     */
    @Test
    void testGetNoticeVoById_deleted() {
        // given
        notice.setStatus("DELETED");
        when(noticeMapper.selectById(1L)).thenReturn(notice);

        // when & then
        BusinessException exception = assertThrows(BusinessException.class,
                () -> noticeService.getNoticeVoById(1L),
                "艹，查询已删除的通知应该抛出异常！");

        assertTrue(exception.getMessage().contains("通知不存在"), "异常消息不正确！");
        verify(noticeMapper, times(1)).selectById(1L);
    }

    /**
     * 测试查询我的通知（全部可见）
     */
    @Test
    @SuppressWarnings("unchecked") // MyBatis-Plus Page selectPage 类型擦除
    void testMyNotices_allVisible() {
        try (MockedStatic<SecurityUtils> mockedSecurityUtils = mockStatic(SecurityUtils.class)) {
            // given
            mockedSecurityUtils.when(SecurityUtils::getCurrentUserId).thenReturn(100L);

            NoticeQueryDTO queryDTO = new NoticeQueryDTO();
            queryDTO.setPageNum(1);
            queryDTO.setPageSize(10);

            Page<Notice> mockPage = new Page<>(1, 10);
            mockPage.setRecords(Arrays.asList(notice));
            mockPage.setTotal(1);

            when(noticeMapper.selectPage(any(Page.class), any()))
                    .thenReturn(mockPage);
            when(noticeMapper.selectById(1L)).thenReturn(notice); // 艹！Mock getById调用，否则过滤会失败
            when(userService.getUserById(100L)).thenReturn(currentUser);
            when(userRoleService.getUserRoleIds(100L)).thenReturn(Collections.emptyList());
            when(targetFilterService.isNoticeVisibleToUser(any(Notice.class), any(User.class), anyList()))
                    .thenReturn(true);

            // when
            PageResult<NoticeVO> result = noticeService.myNotices(queryDTO);

            // then
            assertNotNull(result, "艹，查询我的通知失败！");
            assertEquals(1, result.getRecords().size(), "过滤后的通知数量不正确！");
            verify(noticeMapper, times(1)).selectPage(any(Page.class), any());
        }
    }
}
