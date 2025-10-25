package com.smartcampus.dorm.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.dorm.dto.ApproveTransferDTO;
import com.smartcampus.dorm.dto.TransferRequestDTO;
import com.smartcampus.dorm.entity.DormAssignment;
import com.smartcampus.dorm.entity.DormRoom;
import com.smartcampus.dorm.entity.DormTransferRequest;
import com.smartcampus.dorm.mapper.DormAssignmentMapper;
import com.smartcampus.dorm.mapper.DormBuildingMapper;
import com.smartcampus.dorm.mapper.DormRoomMapper;
import com.smartcampus.dorm.mapper.DormTransferRequestMapper;
import com.smartcampus.dorm.vo.DormTransferRequestVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.beans.BeanUtils;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.*;

/**
 * 宿舍调换申请服务测试类
 *
 * @author BaSui
 * @date 2025-10-10
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("宿舍调换申请服务测试")
class DormTransferRequestServiceImplTest {

    @Mock
    private DormTransferRequestMapper dormTransferRequestMapper;
    @Mock
    private DormRoomMapper roomMapper;
    @Mock
    private DormBuildingMapper buildingMapper;
    @Mock
    private DormAssignmentMapper assignmentMapper;

    @InjectMocks
    private DormTransferRequestServiceImpl dormTransferRequestService;

    private DormTransferRequest testEntity;
    private TransferRequestDTO testDto;

    @BeforeEach
    public void setUp() {
        ReflectionTestUtils.setField(dormTransferRequestService, "baseMapper", dormTransferRequestMapper);
        // 艹，这个SB的MyBatis-Plus需要手动设置baseMapper
        org.springframework.test.util.ReflectionTestUtils.setField(dormTransferRequestService, "baseMapper", dormTransferRequestMapper);

        testEntity = new DormTransferRequest();
        testEntity.setId(1L);
        testEntity.setStudentId(1001L);
        testEntity.setFromRoomId(1L);
        testEntity.setToRoomId(2L);
        testEntity.setTransferReason("室友关系不和");
        testEntity.setRequestStatus(0); // 0-待审批

        testDto = new TransferRequestDTO();
        BeanUtils.copyProperties(testEntity, testDto);
    }

    @Test
    @DisplayName("创建调换申请 - 成功")
    void testSubmit_Success() {
        when(assignmentMapper.selectOne(any())).thenReturn(new DormAssignment());
        DormRoom toRoom = new DormRoom();
        toRoom.setOccupied(1);
        toRoom.setCapacity(4);
        when(roomMapper.selectById(2L)).thenReturn(toRoom);
        when(dormTransferRequestMapper.selectOne(any())).thenReturn(null);
        when(dormTransferRequestMapper.insert(any(DormTransferRequest.class))).thenAnswer(invocation -> {
            DormTransferRequest request = invocation.getArgument(0);
            request.setId(1L);
            return 1;
        });

        Long id = dormTransferRequestService.submit(testDto);

        assertNotNull(id);
        assertEquals(1L, id);
        verify(dormTransferRequestMapper, times(1)).insert(any(DormTransferRequest.class));
    }

    @Test
    @DisplayName("审批调换申请 - 批准")
    void testApprove_Success() {
        testEntity.setRequestStatus(0); // 0-待审批
        when(dormTransferRequestMapper.selectById(1L)).thenReturn(testEntity);
        when(dormTransferRequestMapper.updateById(any(DormTransferRequest.class))).thenReturn(1);
        when(assignmentMapper.selectOne(any())).thenReturn(new DormAssignment());

        ApproveTransferDTO approveDto = new ApproveTransferDTO();
        approveDto.setRequestId(1L);
        approveDto.setAction("approve");
        approveDto.setApproveComment("同意调换");

        assertDoesNotThrow(() -> dormTransferRequestService.approve(approveDto));

        ArgumentCaptor<DormTransferRequest> captor = ArgumentCaptor.forClass(DormTransferRequest.class);
        verify(dormTransferRequestMapper, times(1)).updateById(captor.capture());
        DormTransferRequest captured = captor.getValue();
        assertEquals(1L, captured.getId());
        assertEquals(1, captured.getRequestStatus()); // 1-已批准
    }

    @Test
    @DisplayName("审批调换申请 - 拒绝")
    void testApprove_Reject() {
        testEntity.setRequestStatus(0); // 0-待审批
        when(dormTransferRequestMapper.selectById(1L)).thenReturn(testEntity);
        when(dormTransferRequestMapper.updateById(any(DormTransferRequest.class))).thenReturn(1);

        ApproveTransferDTO approveDto = new ApproveTransferDTO();
        approveDto.setRequestId(1L);
        approveDto.setAction("reject");
        approveDto.setApproveComment("目标房间已满");

        assertDoesNotThrow(() -> dormTransferRequestService.approve(approveDto));

        ArgumentCaptor<DormTransferRequest> captor = ArgumentCaptor.forClass(DormTransferRequest.class);
        verify(dormTransferRequestMapper, times(1)).updateById(captor.capture());
        DormTransferRequest captured = captor.getValue();
        assertEquals(1L, captured.getId());
        assertEquals(2, captured.getRequestStatus()); // 2-已拒绝
    }

    @Test
    @DisplayName("分页查询调换申请 - 成功")
    void testPage_Success() {
        // 使用doAnswer模拟selectPage修改page参数的行为
        doAnswer(invocation -> {
            Page<DormTransferRequest> page = invocation.getArgument(0);
            page.setRecords(Collections.singletonList(testEntity));
            page.setTotal(1);
            return page;
        }).when(dormTransferRequestMapper).selectPage(any(), any());

        Page<DormTransferRequestVO> result = dormTransferRequestService.page(1L, 10L, 1001L, null);

        assertNotNull(result);
        assertEquals(1, result.getTotal());
        assertEquals(1, result.getRecords().size());

        verify(dormTransferRequestMapper, times(1)).selectPage(any(), any());
    }
}
