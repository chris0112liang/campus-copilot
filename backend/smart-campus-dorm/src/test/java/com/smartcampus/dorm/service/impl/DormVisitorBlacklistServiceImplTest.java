package com.smartcampus.dorm.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.dorm.dto.BlacklistDTO;
import com.smartcampus.dorm.entity.DormVisitorBlacklist;
import com.smartcampus.dorm.mapper.DormVisitorBlacklistMapper;
import com.smartcampus.dorm.vo.DormVisitorBlacklistVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.test.util.ReflectionTestUtils;
import org.mockito.ArgumentCaptor;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 宿舍访客黑名单服务测试类
 *
 * @author BaSui
 * @date 2025-10-10
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("宿舍访客黑名单服务测试")
class DormVisitorBlacklistServiceImplTest {

    @Mock
    private DormVisitorBlacklistMapper dormVisitorBlacklistMapper;

    @InjectMocks
    private DormVisitorBlacklistServiceImpl dormVisitorBlacklistService;

    private DormVisitorBlacklist testEntity;

    @BeforeEach
    public void setUp() {
        ReflectionTestUtils.setField(dormVisitorBlacklistService, "baseMapper", dormVisitorBlacklistMapper);
        // 艹，这个SB的MyBatis-Plus需要手动设置baseMapper
        org.springframework.test.util.ReflectionTestUtils.setField(dormVisitorBlacklistService, "baseMapper", dormVisitorBlacklistMapper);

        testEntity = new DormVisitorBlacklist();
        testEntity.setId(1L);
        testEntity.setVisitorName("张三");
        testEntity.setIdCard("310101199001011234");
        testEntity.setBlacklistReason("多次违规访问");
        testEntity.setBlacklistStatus(1); // 1-启用
    }

    @Test
    @DisplayName("添加黑名单 - 成功")
    void testAdd_Success() {
        BlacklistDTO dto = new BlacklistDTO();
        dto.setVisitorName("张三");
        dto.setIdCard("310101199001011234");
        dto.setBlacklistReason("多次违规访问");

        when(dormVisitorBlacklistMapper.selectCount(any())).thenReturn(0L);
        when(dormVisitorBlacklistMapper.insert(any(DormVisitorBlacklist.class))).thenAnswer(invocation -> {
            DormVisitorBlacklist blacklist = invocation.getArgument(0);
            blacklist.setId(1L);
            return 1;
        });

        Long id = dormVisitorBlacklistService.add(dto);

        assertNotNull(id);
        assertEquals(1L, id);
        verify(dormVisitorBlacklistMapper, times(1)).insert(any(DormVisitorBlacklist.class));
    }

    @Test
    @DisplayName("添加黑名单 - 身份证号重复")
    void testAdd_DuplicateIdCard() {
        BlacklistDTO dto = new BlacklistDTO();
        dto.setIdCard("310101199001011234");

        when(dormVisitorBlacklistMapper.selectCount(any())).thenReturn(1L);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            dormVisitorBlacklistService.add(dto);
        });

        assertTrue(exception.getMessage().contains("该访客已在黑名单中"));
        verify(dormVisitorBlacklistMapper, never()).insert(any(DormVisitorBlacklist.class));
    }

    @Test
    @DisplayName("检查是否在黑名单 - 存在")
    void testIsInBlacklist_True() {
        when(dormVisitorBlacklistMapper.selectCount(any())).thenReturn(1L);

        boolean result = dormVisitorBlacklistService.isInBlacklist("310101199001011234", null);

        assertTrue(result);
        verify(dormVisitorBlacklistMapper, times(1)).selectCount(any());
    }

    @Test
    @DisplayName("检查是否在黑名单 - 不存在")
    void testIsInBlacklist_False() {
        when(dormVisitorBlacklistMapper.selectCount(any())).thenReturn(0L);

        boolean result = dormVisitorBlacklistService.isInBlacklist("310101199001011234", null);

        assertFalse(result);
        verify(dormVisitorBlacklistMapper, times(1)).selectCount(any());
    }

    @Test
    @DisplayName("移除黑名单 - 成功")
    void testDelete_Success() {
        when(dormVisitorBlacklistMapper.selectById(1L)).thenReturn(testEntity);
        when(dormVisitorBlacklistMapper.deleteById(1L)).thenReturn(1);

        assertDoesNotThrow(() -> dormVisitorBlacklistService.delete(1L));

        verify(dormVisitorBlacklistMapper, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("启用黑名单 - 成功")
    void testEnable_Success() {
        when(dormVisitorBlacklistMapper.selectById(1L)).thenReturn(testEntity);
        when(dormVisitorBlacklistMapper.updateById(any(DormVisitorBlacklist.class))).thenReturn(1);

        assertDoesNotThrow(() -> dormVisitorBlacklistService.enable(1L));

        ArgumentCaptor<DormVisitorBlacklist> captor = ArgumentCaptor.forClass(DormVisitorBlacklist.class);
        verify(dormVisitorBlacklistMapper, times(1)).updateById(captor.capture());
        DormVisitorBlacklist captured = captor.getValue();
        assertEquals(1, captured.getBlacklistStatus()); // 1-启用
    }

    @Test
    @DisplayName("禁用黑名单 - 成功")
    void testDisable_Success() {
        when(dormVisitorBlacklistMapper.selectById(1L)).thenReturn(testEntity);
        when(dormVisitorBlacklistMapper.updateById(any(DormVisitorBlacklist.class))).thenReturn(1);

        assertDoesNotThrow(() -> dormVisitorBlacklistService.disable(1L));

        ArgumentCaptor<DormVisitorBlacklist> captor = ArgumentCaptor.forClass(DormVisitorBlacklist.class);
        verify(dormVisitorBlacklistMapper, times(1)).updateById(captor.capture());
        DormVisitorBlacklist captured = captor.getValue();
        assertEquals(2, captured.getBlacklistStatus()); // 2-禁用
    }

    @Test
    @DisplayName("分页查询黑名单 - 成功")
    void testPage_Success() {
        when(dormVisitorBlacklistMapper.selectPage(any(), any())).thenReturn(new Page<>());

        Page<DormVisitorBlacklistVO> result = dormVisitorBlacklistService.page(1L, 10L, "张三", null, null);

        assertNotNull(result);
        verify(dormVisitorBlacklistMapper, times(1)).selectPage(any(), any());
    }
}
