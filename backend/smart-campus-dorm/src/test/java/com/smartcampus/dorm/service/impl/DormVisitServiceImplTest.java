package com.smartcampus.dorm.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.dorm.dto.ApproveVisitDTO;
import com.smartcampus.dorm.dto.VisitDTO;
import com.smartcampus.dorm.entity.DormVisit;
import com.smartcampus.dorm.mapper.DormVisitMapper;
import com.smartcampus.dorm.vo.DormVisitVO;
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
 * 宿舍来访登记服务测试类
 *
 * @author BaSui
 * @date 2025-10-10
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("宿舍来访登记服务测试")
class DormVisitServiceImplTest {

    @Mock
    private DormVisitMapper dormVisitMapper;

    @InjectMocks
    private DormVisitServiceImpl dormVisitService;

    private DormVisit testEntity;

    @BeforeEach
    public void setUp() {
        ReflectionTestUtils.setField(dormVisitService, "baseMapper", dormVisitMapper);
        // 艹，这个SB的MyBatis-Plus需要手动设置baseMapper
        org.springframework.test.util.ReflectionTestUtils.setField(dormVisitService, "baseMapper", dormVisitMapper);

        testEntity = new DormVisit();
        testEntity.setId(1L);
        testEntity.setVisitorName("张三");
        testEntity.setTargetStudentId(1001L);
        testEntity.setVisitStatus(1); // 1-进行中
    }

    @Test
    @DisplayName("添加来访记录 - 成功")
    void testAdd_Success() {
        VisitDTO dto = new VisitDTO();
        dto.setVisitorName("张三");
        dto.setTargetStudentId(1001L);
        dto.setBuildingId(1L);
        dto.setRoomId(1L);

        when(dormVisitMapper.insert(any(DormVisit.class))).thenAnswer(invocation -> {
            DormVisit visit = invocation.getArgument(0);
            visit.setId(1L);
            return 1;
        });

        Long id = dormVisitService.add(dto);

        assertNotNull(id);
        assertEquals(1L, id);
        verify(dormVisitMapper, times(1)).insert(any(DormVisit.class));
    }

    @Test
    @DisplayName("审批来访 - 批准")
    void testApprove_Success() {
        ApproveVisitDTO dto = new ApproveVisitDTO();
        dto.setVisitId(1L);
        dto.setAction("approve");
        dto.setApprovedBy("管理员");

        when(dormVisitMapper.selectById(1L)).thenReturn(testEntity);
        when(dormVisitMapper.updateById(any(DormVisit.class))).thenReturn(1);

        assertDoesNotThrow(() -> dormVisitService.approve(dto));

        verify(dormVisitMapper, times(1)).updateById(any(DormVisit.class));
    }

    @Test
    @DisplayName("审批来访 - 拒绝")
    void testApprove_Reject() {
        ApproveVisitDTO dto = new ApproveVisitDTO();
        dto.setVisitId(1L);
        dto.setAction("reject");
        dto.setApprovedBy("管理员");

        when(dormVisitMapper.selectById(1L)).thenReturn(testEntity);
        when(dormVisitMapper.updateById(any(DormVisit.class))).thenReturn(1);

        assertDoesNotThrow(() -> dormVisitService.approve(dto));

        ArgumentCaptor<DormVisit> captor = ArgumentCaptor.forClass(DormVisit.class);
        verify(dormVisitMapper, times(1)).updateById(captor.capture());
        DormVisit captured = captor.getValue();
        assertEquals(3, captured.getVisitStatus()); // 3-已取消
    }

    @Test
    @DisplayName("结束来访 - 成功")
    void testApprove_End() {
        ApproveVisitDTO dto = new ApproveVisitDTO();
        dto.setVisitId(1L);
        dto.setAction("end");

        when(dormVisitMapper.selectById(1L)).thenReturn(testEntity);
        when(dormVisitMapper.updateById(any(DormVisit.class))).thenReturn(1);

        assertDoesNotThrow(() -> dormVisitService.approve(dto));

        ArgumentCaptor<DormVisit> captor = ArgumentCaptor.forClass(DormVisit.class);
        verify(dormVisitMapper, times(1)).updateById(captor.capture());
        DormVisit captured = captor.getValue();
        assertEquals(2, captured.getVisitStatus()); // 2-已结束
    }

    @Test
    @DisplayName("分页查询来访记录 - 成功")
    void testPage_Success() {
        when(dormVisitMapper.selectPage(any(), any())).thenReturn(new Page<>());

        Page<DormVisitVO> result = dormVisitService.page(1L, 10L, 1001L, null, null);

        assertNotNull(result);
        verify(dormVisitMapper, times(1)).selectPage(any(), any());
    }
}
