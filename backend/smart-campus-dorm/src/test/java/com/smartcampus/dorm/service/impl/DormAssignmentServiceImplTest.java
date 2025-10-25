package com.smartcampus.dorm.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.dorm.dto.AssignmentDTO;
import com.smartcampus.dorm.dto.CheckOutDTO;
import com.smartcampus.dorm.entity.DormAssignment;
import com.smartcampus.dorm.entity.DormBuilding;
import com.smartcampus.dorm.entity.DormRoom;
import com.smartcampus.dorm.mapper.DormAssignmentMapper;
import com.smartcampus.dorm.mapper.DormBuildingMapper;
import com.smartcampus.dorm.mapper.DormRoomMapper;
import com.smartcampus.dorm.vo.DormAssignmentVO;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.mapper.UserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.test.util.ReflectionTestUtils;
import com.smartcampus.common.model.dto.response.PageResult;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 宿舍分配服务测试类
 *
 * 测试覆盖:
 * 1. 分配宿舍（成功、学生已有宿舍、房间满员）
 * 2. 学生退宿（成功、状态校验）
 * 3. 查询分配记录（分页查询、按学生查询）
 * 4. 房间容量自动更新（分配时+1、退宿时-1）
 *
 * @author BaSui
 * @date 2025-10-10
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("宿舍分配服务测试")
class DormAssignmentServiceImplTest {

    @Mock
    private DormAssignmentMapper dormAssignmentMapper;

    @Mock
    private DormRoomMapper dormRoomMapper;

    @Mock
    private DormBuildingMapper dormBuildingMapper;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private DormAssignmentServiceImpl dormAssignmentService;

    private AssignmentDTO testDTO;
    private DormAssignment testEntity;
    private DormRoom testRoom;

    @BeforeEach
    public void setUp() {
        ReflectionTestUtils.setField(dormAssignmentService, "baseMapper", dormAssignmentMapper);
        // 准备测试数据
        testDTO = new AssignmentDTO();
        testDTO.setRoomId(1L);
        testDTO.setStudentId(1001L);
        testDTO.setBedNumber("A1");
        testDTO.setCheckInDate(LocalDate.now());

        testEntity = new DormAssignment();
        testEntity.setId(1L);
        testEntity.setRoomId(1L);
        testEntity.setStudentId(1001L);
        testEntity.setBedNumber("A1");
        testEntity.setCheckInDate(LocalDate.now());
        testEntity.setStatus(1); // 1-已入住

        testRoom = new DormRoom();
        testRoom.setId(1L);
        testRoom.setBuildingId(1L);
        testRoom.setRoomNumber("301");
        testRoom.setCapacity(4);
        testRoom.setOccupied(2); // 已入住2人
    }

    @Test
    @DisplayName("分配宿舍 - 成功")
    void testAssign_Success() {
        // 准备Mock数据 - 学生没有宿舍
        when(dormAssignmentMapper.selectOne(any())).thenReturn(null);
        when(dormRoomMapper.selectById(1L)).thenReturn(testRoom);
        when(dormAssignmentMapper.insert(any(DormAssignment.class))).thenAnswer(invocation -> {
            DormAssignment assignment = invocation.getArgument(0);
            assignment.setId(1L);
            return 1;
        });

        // 执行测试
        Long id = dormAssignmentService.assign(testDTO);

        // 验证结果
        assertNotNull(id);
        assertEquals(1L, id);

        // 验证调用
        verify(dormAssignmentMapper, times(1)).selectOne(any());
        verify(dormRoomMapper, times(1)).selectById(1L);
        verify(dormAssignmentMapper, times(1)).insert(any(DormAssignment.class));
        verify(dormRoomMapper, times(1)).incrementOccupied(1L); // 房间已入住人数+1
    }

    @Test
    @DisplayName("分配宿舍 - 学生已有宿舍")
    void testAssign_StudentAlreadyHasDorm() {
        // 准备Mock数据 - 学生已有宿舍
        when(dormAssignmentMapper.selectOne(any())).thenReturn(testEntity);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            dormAssignmentService.assign(testDTO);
        });

        // 验证异常信息
        assertEquals("学生已有分配的宿舍", exception.getMessage());

        // 验证没有调用insert
        verify(dormAssignmentMapper, never()).insert(any(DormAssignment.class));
    }

    @Test
    @DisplayName("分配宿舍 - 房间满员")
    void testAssign_RoomFull() {
        // 准备Mock数据 - 房间已满
        testRoom.setOccupied(4); // 已住满
        when(dormAssignmentMapper.selectOne(any())).thenReturn(null);
        when(dormRoomMapper.selectById(1L)).thenReturn(testRoom);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            dormAssignmentService.assign(testDTO);
        });

        // 验证异常信息
        assertEquals("宿舍房间已满员", exception.getMessage());

        // 验证没有调用insert
        verify(dormAssignmentMapper, never()).insert(any(DormAssignment.class));
    }

    @Test
    @DisplayName("学生退宿 - 成功")
    void testCheckOut_Success() {
        // 准备Mock数据
        when(dormAssignmentMapper.selectById(1L)).thenReturn(testEntity);
        when(dormAssignmentMapper.updateById(any(DormAssignment.class))).thenReturn(1);

        // 准备退宿DTO
        CheckOutDTO checkOutDTO = new CheckOutDTO();
        checkOutDTO.setAssignmentId(1L);
        checkOutDTO.setCheckOutDate(LocalDate.now());

        // 执行测试
        assertDoesNotThrow(() -> dormAssignmentService.checkOut(checkOutDTO));

        // 验证调用
        ArgumentCaptor<DormAssignment> assignmentCaptor = ArgumentCaptor.forClass(DormAssignment.class);
        verify(dormAssignmentMapper, times(1)).selectById(1L);
        verify(dormAssignmentMapper, times(1)).updateById(assignmentCaptor.capture());
        assertEquals(0, assignmentCaptor.getValue().getStatus()); // 0-已退宿

        verify(dormRoomMapper, times(1)).decrementOccupied(1L); // 房间已入住人数-1
    }

    @Test
    @DisplayName("学生退宿 - 状态校验（未入住）")
    void testCheckOut_NotCheckedIn() {
        // 准备Mock数据 - 已退宿状态
        testEntity.setStatus(0); // 0-已退宿
        when(dormAssignmentMapper.selectById(1L)).thenReturn(testEntity);

        CheckOutDTO checkOutDTO = new CheckOutDTO();
        checkOutDTO.setAssignmentId(1L);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            dormAssignmentService.checkOut(checkOutDTO);
        });

        // 验证异常信息
        assertEquals("该分配记录不是已入住状态", exception.getMessage());

        // 验证没有调用updateById
        verify(dormAssignmentMapper, never()).updateById(any(DormAssignment.class));
    }

    @Test
    @DisplayName("分页查询分配记录 - 成功")
    void testPageQuery_Success() {
        // 准备Mock数据
        Page<DormAssignment> page = new Page<>(1, 10);
        List<DormAssignment> records = Arrays.asList(testEntity);
        page.setRecords(records);
        page.setTotal(1);

        when(dormAssignmentMapper.selectPage(any(), any()))
                .thenReturn(page);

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

        // 执行测试
        PageResult<DormAssignmentVO> voPage = dormAssignmentService.pageQuery(new Page<>(1, 10), 1L, 1001L);

        // 验证结果
        assertNotNull(voPage);
        assertEquals(1, voPage.getTotal());
        assertEquals(1, voPage.getRecords().size());

        DormAssignmentVO vo = voPage.getRecords().get(0);
        assertEquals("1号宿舍楼", vo.getBuildingName());
        assertEquals("301", vo.getRoomNumber());
        assertEquals("张三", vo.getStudentName());

        // 验证调用
        verify(dormAssignmentMapper, times(1)).selectPage(any(), any());
    }

    @Test
    @DisplayName("查询学生当前宿舍 - 成功")
    void testGetStudentCurrentDorm_Success() {
        // 准备Mock数据
        when(dormAssignmentMapper.selectOne(any())).thenReturn(testEntity);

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

        // 执行测试
        DormAssignmentVO vo = dormAssignmentService.getStudentCurrentDorm(1001L);

        // 验证结果
        assertNotNull(vo);
        assertEquals(1001L, vo.getStudentId());
        assertEquals("张三", vo.getStudentName());
        assertEquals("1号宿舍楼", vo.getBuildingName());
        assertEquals("301", vo.getRoomNumber());

        // 验证调用
        verify(dormAssignmentMapper, times(1)).selectOne(any());
    }

    @Test
    @DisplayName("查询学生当前宿舍 - 未分配")
    void testGetStudentCurrentDorm_NotFound() {
        // 准备Mock数据 - 学生未分配宿舍
        when(dormAssignmentMapper.selectOne(any())).thenReturn(null);

        // 执行测试
        DormAssignmentVO vo = dormAssignmentService.getStudentCurrentDorm(1001L);

        // 验证结果
        assertNull(vo);
    }
}
