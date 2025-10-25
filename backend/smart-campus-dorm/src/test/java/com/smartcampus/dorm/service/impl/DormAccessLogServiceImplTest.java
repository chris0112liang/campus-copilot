package com.smartcampus.dorm.service.impl;

import com.smartcampus.dorm.dto.AccessLogDTO;
import com.smartcampus.dorm.entity.DormAccessLog;
import com.smartcampus.dorm.mapper.DormAccessLogMapper;
import com.smartcampus.dorm.vo.DormAccessLogVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.test.util.ReflectionTestUtils;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 宿舍门禁日志服务测试类
 *
 * @author BaSui
 * @date 2025-10-10
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("宿舍门禁日志服务测试")
class DormAccessLogServiceImplTest {

    @Mock
    private DormAccessLogMapper dormAccessLogMapper;

    @InjectMocks
    private DormAccessLogServiceImpl dormAccessLogService;

    @BeforeEach
    public void setUp() {
        ReflectionTestUtils.setField(dormAccessLogService, "baseMapper", dormAccessLogMapper);
    }

    @Test
    @DisplayName("添加门禁记录 - 成功")
    void testAdd_Success() {
        AccessLogDTO dto = new AccessLogDTO();
        dto.setUserId(1001L);
        dto.setAccessType(1); // 1-进入
        dto.setBuildingId(1L);
        dto.setRoomId(1L);

        when(dormAccessLogMapper.insert(any(DormAccessLog.class))).thenAnswer(invocation -> {
            DormAccessLog log = invocation.getArgument(0);
            log.setId(1L);
            return 1;
        });

        Long id = dormAccessLogService.add(dto);

        assertNotNull(id);
        assertEquals(1L, id);
        verify(dormAccessLogMapper, times(1)).insert(any(DormAccessLog.class));
    }

    @Test
    @DisplayName("分页查询门禁记录 - 成功")
    void testPage_Success() {
        when(dormAccessLogMapper.selectPage(any(), any())).thenReturn(new Page<>());

        Page<DormAccessLogVO> result = dormAccessLogService.page(1L, 10L, 1001L, 1L, 1, 1, null, null);

        assertNotNull(result);
        verify(dormAccessLogMapper, times(1)).selectPage(any(), any());
    }

    @Test
    @DisplayName("查询今日门禁记录 - 成功")
    void testGetTodayAccessLogs_Success() {
        dormAccessLogService.getTodayAccessLogs(1001L);

        verify(dormAccessLogMapper, times(1)).selectList(any());
    }
}
