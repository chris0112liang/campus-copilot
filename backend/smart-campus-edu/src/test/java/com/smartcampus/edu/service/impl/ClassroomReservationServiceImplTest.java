package com.smartcampus.edu.service.impl;
import com.smartcampus.edu.BaseTest;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.edu.entity.Classroom;
import com.smartcampus.edu.entity.ClassroomReservation;
import com.smartcampus.edu.mapper.ClassroomMapper;
import com.smartcampus.edu.mapper.ClassroomReservationMapper;
import com.smartcampus.edu.vo.ClassroomReservationVO;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@DisplayName("教室预约服务测试 - BaSui的暴躁测试")
class ClassroomReservationServiceImplTest extends BaseTest {

    @Mock
    private ClassroomReservationMapper reservationMapper;

    @Mock
    private ClassroomMapper classroomMapper;

    @Mock
    private UserService userService;

    @InjectMocks
    private ClassroomReservationServiceImpl reservationService;

    private Classroom mockClassroom;
    private ClassroomReservation mockReservation;
    private User mockUser;

    @BeforeEach
    public void setUp() {
        super.setUp();
        // 艹,准备基础测试数据
        mockClassroom = new Classroom();
        mockClassroom.setId(1L);
        mockClassroom.setName("A101");
        mockClassroom.setBuilding("A栋");
        mockClassroom.setCapacity(50);
        mockClassroom.setStatus(1); // 可用

        mockReservation = new ClassroomReservation();
        mockReservation.setId(1L);
        mockReservation.setClassroomId(1L);
        mockReservation.setReservationDate(LocalDate.now().plusDays(1));
        mockReservation.setPeriodStart(1);
        mockReservation.setPeriodEnd(2);
        mockReservation.setApplyBy(1L);
        mockReservation.setStatus(0); // 待审批

        mockUser = new User();
        mockUser.setId(1L);
        mockUser.setRealName("张三");
    }

    @Test
    @DisplayName("创建预约 - 成功")
    void testCreateReservation_Success() {
        when(classroomMapper.selectById(1L)).thenReturn(mockClassroom);
        when(reservationMapper.selectList(any())).thenReturn(new ArrayList<>());
        when(reservationMapper.insert(any(ClassroomReservation.class))).thenAnswer(invocation -> {
            ClassroomReservation reservation = invocation.getArgument(0);
            reservation.setId(1L);
            return 1;
        });

        Long reservationId = reservationService.createReservation(mockReservation, 1L);

        assertNotNull(reservationId, "艹,预约ID不能为null!");
        assertEquals(1L, reservationId, "艹,预约ID应该是1!");

        verify(classroomMapper, times(1)).selectById(1L);
        verify(reservationMapper, times(1)).insert(any(ClassroomReservation.class));
    }

    @Test
    @DisplayName("创建预约 - 教室不存在")
    void testCreateReservation_ClassroomNotFound() {
        when(classroomMapper.selectById(999L)).thenReturn(null);
        mockReservation.setClassroomId(999L);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            reservationService.createReservation(mockReservation, 1L);
        });

        assertTrue(exception.getMessage().contains("教室不存在"), "艹,异常信息不对!");
        verify(classroomMapper, times(1)).selectById(999L);
        verify(reservationMapper, never()).insert(any(ClassroomReservation.class));
    }

    @Test
    @DisplayName("创建预约 - 时间冲突")
    void testCreateReservation_TimeConflict() {
        when(classroomMapper.selectById(1L)).thenReturn(mockClassroom);

        ClassroomReservation existingReservation = new ClassroomReservation();
        existingReservation.setId(2L);
        existingReservation.setClassroomId(1L);
        existingReservation.setReservationDate(LocalDate.now().plusDays(1));
        existingReservation.setPeriodStart(1);
        existingReservation.setPeriodEnd(3);
        existingReservation.setStatus(1); // 已通过

        when(reservationMapper.selectList(any())).thenReturn(List.of(existingReservation));

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            reservationService.createReservation(mockReservation, 1L);
        });

        assertTrue(exception.getMessage().contains("时段已被预约"), "艹,异常信息不对!");
        verify(reservationMapper, never()).insert(any(ClassroomReservation.class));
    }

    @Test
    @DisplayName("创建预约 - 容量超限")
    void testCreateReservation_CapacityExceeded() {
        when(classroomMapper.selectById(1L)).thenReturn(mockClassroom);
        when(reservationMapper.selectList(any())).thenReturn(new ArrayList<>());
        mockReservation.setParticipantCount(100);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            reservationService.createReservation(mockReservation, 1L);
        });

        assertTrue(exception.getMessage().contains("超过教室容量"), "艹,异常信息不对!");
        verify(reservationMapper, never()).insert(any(ClassroomReservation.class));
    }

    @Test
    @DisplayName("取消预约 - 成功")
    void testCancelReservation_Success() {
        when(reservationMapper.selectById(1L)).thenReturn(mockReservation);
        when(reservationMapper.updateById(any(ClassroomReservation.class))).thenReturn(1);

        reservationService.cancelReservation(1L, 1L);

        verify(reservationMapper, times(1)).selectById(1L);
        verify(reservationMapper, times(1)).updateById(any(ClassroomReservation.class));
    }

    @Test
    @DisplayName("取消预约 - 权限不足")
    void testCancelReservation_PermissionDenied() {
        when(reservationMapper.selectById(1L)).thenReturn(mockReservation);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            reservationService.cancelReservation(1L, 2L);
        });

        assertTrue(exception.getMessage().contains("只有申请人可以取消"), "艹,异常信息不对!");
        verify(reservationMapper, never()).updateById(any(ClassroomReservation.class));
    }

    @Test
    @DisplayName("审批预约 - 成功")
    void testApproveReservation_Success() {
        when(reservationMapper.selectById(1L)).thenReturn(mockReservation);
        when(reservationMapper.selectList(any())).thenReturn(new ArrayList<>());
        when(reservationMapper.updateById(any(ClassroomReservation.class))).thenReturn(1);

        reservationService.approveReservation(1L, true, 2L, "同意");

        verify(reservationMapper, times(1)).selectById(1L);
        verify(reservationMapper, times(1)).updateById(any(ClassroomReservation.class));
    }

    @Test
    @DisplayName("审批预约 - 已审批")
    void testApproveReservation_AlreadyApproved() {
        mockReservation.setStatus(1);
        when(reservationMapper.selectById(1L)).thenReturn(mockReservation);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            reservationService.approveReservation(1L, true, 2L, "同意");
        });

        assertTrue(exception.getMessage().contains("已审批"), "艹,异常信息不对!");
        verify(reservationMapper, never()).updateById(any(ClassroomReservation.class));
    }

    @Test
    @DisplayName("完成预约 - 成功")
    void testCompleteReservation_Success() {
        mockReservation.setStatus(1);
        when(reservationMapper.selectById(1L)).thenReturn(mockReservation);
        when(reservationMapper.updateById(any(ClassroomReservation.class))).thenReturn(1);

        reservationService.completeReservation(1L, "使用正常");

        verify(reservationMapper, times(1)).selectById(1L);
        verify(reservationMapper, times(1)).updateById(any(ClassroomReservation.class));
    }

    @Test
    @DisplayName("冲突检测 - 有冲突")
    void testCheckReservationConflict_HasConflict() {
        ClassroomReservation existingReservation = new ClassroomReservation();
        existingReservation.setPeriodStart(1);
        existingReservation.setPeriodEnd(3);

        when(reservationMapper.selectList(any())).thenReturn(List.of(existingReservation));

        boolean hasConflict = reservationService.checkReservationConflict(
            1L, LocalDate.now().plusDays(1), 2, 4, null
        );

        assertTrue(hasConflict, "艹,应该检测到冲突!");
    }

    @Test
    @DisplayName("冲突检测 - 无冲突")
    void testCheckReservationConflict_NoConflict() {
        when(reservationMapper.selectList(any())).thenReturn(new ArrayList<>());

        boolean hasConflict = reservationService.checkReservationConflict(
            1L, LocalDate.now().plusDays(1), 5, 6, null
        );

        assertFalse(hasConflict, "艹,不应该有冲突!");
    }

    @Test
    @DisplayName("查询预约详情 - 成功")
    void testGetReservationById_Success() {
        when(reservationMapper.selectById(1L)).thenReturn(mockReservation);
        when(classroomMapper.selectById(1L)).thenReturn(mockClassroom);
        when(userService.getUserById(1L)).thenReturn(mockUser);

        ClassroomReservationVO vo = reservationService.getReservationById(1L);

        assertNotNull(vo, "艹,VO不能为null!");
        assertEquals("A101", vo.getClassroomName(), "艹,教室名称不对!");
        assertEquals("张三", vo.getApplyByName(), "艹,申请人姓名不对!");
    }

    @Test
    @DisplayName("查询预约详情 - 预约不存在")
    void testGetReservationById_NotFound() {
        when(reservationMapper.selectById(999L)).thenReturn(null);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            reservationService.getReservationById(999L);
        });

        assertTrue(exception.getMessage().contains("预约记录不存在"), "艹,异常信息不对!");
    }
}
