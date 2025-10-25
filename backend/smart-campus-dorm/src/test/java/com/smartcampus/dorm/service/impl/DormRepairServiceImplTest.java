package com.smartcampus.dorm.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.dorm.dto.HandleRepairDTO;
import com.smartcampus.dorm.dto.RepairDTO;
import com.smartcampus.dorm.entity.DormBuilding;
import com.smartcampus.dorm.entity.DormRepair;
import com.smartcampus.dorm.entity.DormRoom;
import com.smartcampus.dorm.mapper.DormBuildingMapper;
import com.smartcampus.dorm.mapper.DormRepairMapper;
import com.smartcampus.dorm.mapper.DormRoomMapper;
import com.smartcampus.dorm.vo.DormRepairVO;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.mapper.UserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.test.util.ReflectionTestUtils;
import org.mockito.ArgumentCaptor;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 宿舍报修服务测试类
 *
 * @author BaSui
 * @date 2025-10-10
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("宿舍报修服务测试")
class DormRepairServiceImplTest {

    @Mock
    private DormRepairMapper dormRepairMapper;
    @Mock
    private DormRoomMapper dormRoomMapper;
    @Mock
    private DormBuildingMapper dormBuildingMapper;
    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private DormRepairServiceImpl dormRepairService;

    private RepairDTO testDTO;
    private DormRepair testEntity;

    @BeforeEach
    public void setUp() {
        ReflectionTestUtils.setField(dormRepairService, "baseMapper", dormRepairMapper);
        // 艹，这个SB的MyBatis-Plus需要手动设置baseMapper
        org.springframework.test.util.ReflectionTestUtils.setField(dormRepairService, "baseMapper", dormRepairMapper);

        testDTO = new RepairDTO();
        testDTO.setRoomId(1L);
        testDTO.setTitle("空调故障");
        testDTO.setDescription("空调制冷效果差");
        testDTO.setRepairType("空调");
        testDTO.setPriority(2);

        testEntity = new DormRepair();
        testEntity.setId(1L);
        testEntity.setRoomId(1L);
        testEntity.setStudentId(1001L);
        testEntity.setTitle("空调故障");
        testEntity.setDescription("空调制冷效果差");
        testEntity.setRepairType("空调");
        testEntity.setPriority(2);
        testEntity.setStatus(0); // 0-待处理
    }

    @Test
    @DisplayName("提交报修 - 成功")
    void testSubmit_Success() {
        when(dormRepairMapper.insert(any(DormRepair.class))).thenAnswer(invocation -> {
            DormRepair repair = invocation.getArgument(0);
            repair.setId(1L);
            return 1;
        });

        Long id = dormRepairService.submit(testDTO);

        assertNotNull(id);
        assertEquals(1L, id);
        verify(dormRepairMapper, times(1)).insert(any(DormRepair.class));
    }

    @Test
    @DisplayName("开始处理报修 - 成功")
    void testHandle_Start_Success() {
        testEntity.setStatus(0); // 0-待处理
        when(dormRepairMapper.selectById(1L)).thenReturn(testEntity);
        when(dormRepairMapper.updateById(any(DormRepair.class))).thenReturn(1);

        HandleRepairDTO handleDTO = new HandleRepairDTO();
        handleDTO.setRepairId(1L);
        handleDTO.setAction("start");
        handleDTO.setHandlerId(2001L);

        assertDoesNotThrow(() -> dormRepairService.handle(handleDTO));

        ArgumentCaptor<DormRepair> captor = ArgumentCaptor.forClass(DormRepair.class);
        verify(dormRepairMapper, times(1)).updateById(captor.capture());
        DormRepair capturedRepair = captor.getValue();
        assertEquals(1L, capturedRepair.getId());
        assertEquals(1, capturedRepair.getStatus());
    }

    @Test
    @DisplayName("完成处理报修 - 成功")
    void testHandle_Complete_Success() {
        testEntity.setStatus(1); // 1-处理中
        when(dormRepairMapper.selectById(1L)).thenReturn(testEntity);
        when(dormRepairMapper.updateById(any(DormRepair.class))).thenReturn(1);

        HandleRepairDTO handleDTO = new HandleRepairDTO();
        handleDTO.setRepairId(1L);
        handleDTO.setAction("complete");
        handleDTO.setFeedback("已修复");
        handleDTO.setRating(5);

        assertDoesNotThrow(() -> dormRepairService.handle(handleDTO));

        ArgumentCaptor<DormRepair> captor = ArgumentCaptor.forClass(DormRepair.class);
        verify(dormRepairMapper, times(1)).updateById(captor.capture());
        DormRepair capturedRepair = captor.getValue();
        assertEquals(1L, capturedRepair.getId());
        assertEquals(2, capturedRepair.getStatus());
    }

    @Test
    @DisplayName("分页查询报修记录 - 成功")
    void testPage_Success() {
        Page<DormRepair> mockPage = new Page<>(1, 10);
        mockPage.setRecords(Arrays.asList(testEntity));
        mockPage.setTotal(1);

        when(dormRepairMapper.selectPage(any(), any()))
                .thenReturn(mockPage);

        DormRoom room = new DormRoom();
        room.setId(1L);
        room.setBuildingId(1L);
        room.setRoomNumber("301");
        when(dormRoomMapper.selectById(1L)).thenReturn(room);

        DormBuilding building = new DormBuilding();
        building.setId(1L);
        building.setBuildingName("1号宿舍楼");
        when(dormBuildingMapper.selectById(1L)).thenReturn(building);

        User student = new User();
        student.setId(1001L);
        student.setRealName("张三");
        when(userMapper.selectById(1001L)).thenReturn(student);

        com.smartcampus.common.model.dto.response.PageResult<DormRepairVO> voPage = dormRepairService.pageQuery(new Page<>(1, 10), 0, 1001L);

        assertNotNull(voPage);
        assertEquals(1, voPage.getTotal());
        verify(dormRepairMapper, times(1)).selectPage(any(), any());
    }
}
