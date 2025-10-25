package com.smartcampus.attendance.service.impl;
import com.smartcampus.attendance.BaseTest;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.attendance.dto.AttendanceQueryDTO;
import com.smartcampus.attendance.dto.CheckInDTO;
import com.smartcampus.attendance.entity.Attendance;
import com.smartcampus.attendance.entity.SignCode;
import com.smartcampus.attendance.mapper.AttendanceMapper;
import com.smartcampus.attendance.service.SignCodeService;
import com.smartcampus.attendance.vo.AttendanceVO;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.common.util.security.SecurityUtils;
import com.smartcampus.edu.entity.Course;
import com.smartcampus.edu.service.CourseService;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.service.RoleService;
import com.smartcampus.system.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 考勤服务单元测试类
 *
 * 艹，这个测试类覆盖所有核心业务逻辑：签到、迟到判定、手动录入、分页查询
 * 目标覆盖率: 80%+
 *
 * @author BaSui
 * @date 2025-10-11
 */
@DisplayName("考勤服务单元测试")
class AttendanceServiceImplTest extends BaseTest {

    @Mock
    private AttendanceMapper attendanceMapper;

    @Mock
    private SignCodeService signCodeService;

    @Mock
    private UserService userService;

    @Mock
    private RoleService roleService;

    @Mock
    private CourseService courseService;

    @InjectMocks
    private AttendanceServiceImpl attendanceService;

    private CheckInDTO checkInDTO;
    private SignCode validSignCode;
    private User testStudent;

    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        // 设置BaseMapper，否则MyBatis-Plus方法会报空指针
        ReflectionTestUtils.setField(attendanceService, "baseMapper", attendanceMapper);

        // 准备签到DTO
        checkInDTO = new CheckInDTO();
        checkInDTO.setCourseId(101L);
        checkInDTO.setSignCode("123456");
        checkInDTO.setLocation("教学楼A201");

        // 准备有效签到码
        LocalDateTime now = LocalDateTime.now();
        validSignCode = new SignCode();
        validSignCode.setId(1L);
        validSignCode.setCourseId(101L);
        validSignCode.setCourseName("Java程序设计");
        validSignCode.setTeacherId(2001L);
        validSignCode.setTeacherName("李老师");
        validSignCode.setSignCode("123456");
        validSignCode.setValidStartTime(now.minusMinutes(2));
        validSignCode.setValidEndTime(now.plusMinutes(3));
        validSignCode.setIsActive(true);
        validSignCode.setCheckedStudents(0);

        // 准备测试学生
        testStudent = new User();
        testStudent.setId(1001L);
        testStudent.setUsername("20231001");
        testStudent.setRealName("张三");
    }

    @Test
    @DisplayName("签到成功 - 正常签到流程")
    void testCheckIn_Success() {
        try (MockedStatic<SecurityUtils> securityUtilsMock = mockStatic(SecurityUtils.class)) {
            securityUtilsMock.when(SecurityUtils::getCurrentUserId).thenReturn(1001L);

            when(userService.getUserById(1001L)).thenReturn(testStudent);
            when(signCodeService.validateSignCode(101L, "123456")).thenReturn(validSignCode);
            when(attendanceMapper.selectCount(any())).thenReturn(0L);
            when(attendanceMapper.insert(any(Attendance.class))).thenReturn(1);

            // 执行签到
            assertDoesNotThrow(() -> attendanceService.checkIn(checkInDTO));

            // 验证插入的考勤记录
            ArgumentCaptor<Attendance> captor = ArgumentCaptor.forClass(Attendance.class);
            verify(attendanceMapper, times(1)).insert(captor.capture());
            Attendance savedAttendance = captor.getValue();

            assertThat(savedAttendance.getCourseId()).isEqualTo(101L);
            assertThat(savedAttendance.getStudentId()).isEqualTo(1001L);
            assertThat(savedAttendance.getStudentName()).isEqualTo("张三");
            assertThat(savedAttendance.getAttendanceStatus()).isEqualTo("PRESENT");
            assertThat(savedAttendance.getCheckInMethod()).isEqualTo("SIGN_CODE");
            assertThat(savedAttendance.getCheckInLocation()).isEqualTo("教学楼A201");
            assertThat(savedAttendance.getLateMinutes()).isEqualTo(0);

            // 验证签到码统计更新
            verify(signCodeService, times(1)).updateById(validSignCode);
            assertThat(validSignCode.getCheckedStudents()).isEqualTo(1);
        }
    }

    @Test
    @DisplayName("签到成功 - 迟到判定（超过5分钟）")
    void testCheckIn_Late() {
        // 准备迟到场景 - 签到码生成时间超过5分钟
        validSignCode.setValidStartTime(LocalDateTime.now().minusMinutes(10));

        try (MockedStatic<SecurityUtils> securityUtilsMock = mockStatic(SecurityUtils.class)) {
            securityUtilsMock.when(SecurityUtils::getCurrentUserId).thenReturn(1001L);

            when(userService.getUserById(1001L)).thenReturn(testStudent);
            when(signCodeService.validateSignCode(101L, "123456")).thenReturn(validSignCode);
            when(attendanceMapper.selectCount(any())).thenReturn(0L);
            when(attendanceMapper.insert(any(Attendance.class))).thenReturn(1);

            // 执行签到
            assertDoesNotThrow(() -> attendanceService.checkIn(checkInDTO));

            // 验证迟到标记
            ArgumentCaptor<Attendance> captor = ArgumentCaptor.forClass(Attendance.class);
            verify(attendanceMapper, times(1)).insert(captor.capture());
            Attendance savedAttendance = captor.getValue();

            assertThat(savedAttendance.getAttendanceStatus()).isEqualTo("LATE");
            assertThat(savedAttendance.getLateMinutes()).isGreaterThan(5);
        }
    }

    @Test
    @DisplayName("签到失败 - 用户不存在")
    void testCheckIn_UserNotFound() {
        try (MockedStatic<SecurityUtils> securityUtilsMock = mockStatic(SecurityUtils.class)) {
            securityUtilsMock.when(SecurityUtils::getCurrentUserId).thenReturn(1001L);

            when(userService.getUserById(1001L)).thenReturn(null);

            // 执行并验证异常（艹！BusinessException的字段是code不是errorCode）
            assertThatThrownBy(() -> attendanceService.checkIn(checkInDTO))
                    .isInstanceOf(BusinessException.class)
                    .hasFieldOrPropertyWithValue("code", ErrorCode.USER_NOT_FOUND.getCode());

            // 验证没有插入记录
            verify(attendanceMapper, never()).insert(any(Attendance.class));
        }
    }

    @Test
    @DisplayName("签到失败 - 签到码无效")
    void testCheckIn_InvalidSignCode() {
        try (MockedStatic<SecurityUtils> securityUtilsMock = mockStatic(SecurityUtils.class)) {
            securityUtilsMock.when(SecurityUtils::getCurrentUserId).thenReturn(1001L);

            when(userService.getUserById(1001L)).thenReturn(testStudent);
            when(signCodeService.validateSignCode(101L, "123456")).thenReturn(null);

            // 执行并验证异常
            BusinessException exception = assertThrows(BusinessException.class,
                    () -> attendanceService.checkIn(checkInDTO));
            assertTrue(exception.getMessage().contains("签到码无效")
                    || exception.getMessage().contains("已过期"));

            // 验证没有插入记录
            verify(attendanceMapper, never()).insert(any(Attendance.class));
        }
    }

    @Test
    @DisplayName("签到失败 - 重复签到")
    void testCheckIn_DuplicateCheckIn() {
        try (MockedStatic<SecurityUtils> securityUtilsMock = mockStatic(SecurityUtils.class)) {
            securityUtilsMock.when(SecurityUtils::getCurrentUserId).thenReturn(1001L);

            when(userService.getUserById(1001L)).thenReturn(testStudent);
            when(signCodeService.validateSignCode(101L, "123456")).thenReturn(validSignCode);
            when(attendanceMapper.selectCount(any())).thenReturn(1L); // 已签到

            // 执行并验证异常
            BusinessException exception = assertThrows(BusinessException.class,
                    () -> attendanceService.checkIn(checkInDTO));
            assertTrue(exception.getMessage().contains("已经签到"));

            // 验证没有重复插入
            verify(attendanceMapper, never()).insert(any(Attendance.class));
        }
    }

    @Test
    @DisplayName("手动录入考勤 - 新建记录（教师权限）")
    void testManualRecord_NewRecord() {
        try (MockedStatic<SecurityUtils> securityUtilsMock = mockStatic(SecurityUtils.class)) {
            securityUtilsMock.when(SecurityUtils::getCurrentUserId).thenReturn(2001L);

            User teacher = new User();
            teacher.setId(2001L);
            teacher.setRealName("李老师");

            Course course = new Course();
            course.setId(101L);
            course.setTeacherId(2001L);

            when(userService.getUserById(2001L)).thenReturn(teacher);
            when(roleService.getRoleKeysByUserId(2001L)).thenReturn(Arrays.asList("TEACHER"));
            when(courseService.getById(101L)).thenReturn(course);
            when(userService.getUserById(1001L)).thenReturn(testStudent);
            when(attendanceMapper.selectOne(any(), eq(true))).thenReturn(null);
            when(attendanceMapper.insert(any(Attendance.class))).thenReturn(1);

            // 执行手动录入
            assertDoesNotThrow(() -> attendanceService.manualRecord(101L, 1001L, LocalDate.now(), "ABSENT", "旷课"));

            // 验证插入的记录
            ArgumentCaptor<Attendance> captor = ArgumentCaptor.forClass(Attendance.class);
            verify(attendanceMapper, times(1)).insert(captor.capture());
            Attendance savedAttendance = captor.getValue();

            assertThat(savedAttendance.getCourseId()).isEqualTo(101L);
            assertThat(savedAttendance.getStudentId()).isEqualTo(1001L);
            assertThat(savedAttendance.getAttendanceStatus()).isEqualTo("ABSENT");
            assertThat(savedAttendance.getCheckInMethod()).isEqualTo("MANUAL");
            assertThat(savedAttendance.getRemark()).isEqualTo("旷课");
            verify(attendanceMapper, never()).updateById(any(Attendance.class));
            
            // 验证权限检查
            verify(roleService, times(1)).getRoleKeysByUserId(2001L);
            verify(courseService, times(1)).getById(101L);
        }
    }

    @Test
    @DisplayName("手动录入考勤 - 更新已有记录（管理员权限）")
    void testManualRecord_UpdateExisting() {
        try (MockedStatic<SecurityUtils> securityUtilsMock = mockStatic(SecurityUtils.class)) {
            securityUtilsMock.when(SecurityUtils::getCurrentUserId).thenReturn(2001L);

            User admin = new User();
            admin.setId(2001L);
            admin.setRealName("管理员");

            Attendance existingAttendance = new Attendance();
            existingAttendance.setId(1L);
            existingAttendance.setCourseId(101L);
            existingAttendance.setStudentId(1001L);
            existingAttendance.setAttendanceStatus("PRESENT");

            when(userService.getUserById(2001L)).thenReturn(admin);
            when(roleService.getRoleKeysByUserId(2001L)).thenReturn(Arrays.asList("ADMIN"));
            when(userService.getUserById(1001L)).thenReturn(testStudent);
            when(attendanceMapper.selectOne(any(), eq(true))).thenReturn(existingAttendance);
            when(attendanceMapper.updateById(any(Attendance.class))).thenReturn(1);

            // 执行手动录入（更新为请假）
            assertDoesNotThrow(() -> attendanceService.manualRecord(101L, 1001L, LocalDate.now(), "LEAVE", "请假"));

            // 验证更新了记录
            verify(attendanceMapper, times(1)).updateById(existingAttendance);
            verify(attendanceMapper, never()).insert(any(Attendance.class));
            assertEquals("LEAVE", existingAttendance.getAttendanceStatus());
            assertEquals("请假", existingAttendance.getRemark());
            
            // 验证管理员不需要课程权限检查
            verify(roleService, times(1)).getRoleKeysByUserId(2001L);
            verify(courseService, never()).getById(any());
        }
    }

    @Test
    @DisplayName("手动录入考勤 - 学生不存在")
    void testManualRecord_StudentNotFound() {
        try (MockedStatic<SecurityUtils> securityUtilsMock = mockStatic(SecurityUtils.class)) {
            securityUtilsMock.when(SecurityUtils::getCurrentUserId).thenReturn(2001L);

            User teacher = new User();
            teacher.setId(2001L);
            teacher.setRealName("李老师");

            when(userService.getUserById(2001L)).thenReturn(teacher);
            when(roleService.getRoleKeysByUserId(2001L)).thenReturn(Arrays.asList("ADMIN"));
            when(userService.getUserById(1001L)).thenReturn(null);

            // 执行并验证异常
            assertThrows(BusinessException.class,
                    () -> attendanceService.manualRecord(101L, 1001L, LocalDate.now(), "ABSENT", "旷课"));

            verify(attendanceMapper, never()).insert(any(Attendance.class));
            verify(attendanceMapper, never()).updateById(any(Attendance.class));
        }
    }

    @Test
    @DisplayName("分页查询考勤 - 成功")
    void testPageQuery_Success() {
        AttendanceQueryDTO queryDTO = new AttendanceQueryDTO();
        queryDTO.setPageNum(1);
        queryDTO.setPageSize(10);
        queryDTO.setCourseId(101L);

        Attendance attendance = new Attendance();
        attendance.setId(1L);
        attendance.setCourseId(101L);
        attendance.setStudentId(1001L);

        Page<Attendance> mockPage = new Page<>(1, 10);
        mockPage.setRecords(Collections.singletonList(attendance));
        mockPage.setTotal(1L);

        when(attendanceMapper.selectPage(any(Page.class), any())).thenReturn(mockPage);

        // 执行查询
        PageResult<AttendanceVO> result = attendanceService.pageQuery(queryDTO);

        // 验证结果
        assertThat(result).isNotNull();
        assertThat(result.getTotal()).isEqualTo(1L);
        assertThat(result.getRecords()).hasSize(1);
        assertThat(result.getRecords().get(0).getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("查询我的考勤 - 成功")
    void testMyAttendance_Success() {
        try (MockedStatic<SecurityUtils> securityUtilsMock = mockStatic(SecurityUtils.class)) {
            securityUtilsMock.when(SecurityUtils::getCurrentUserId).thenReturn(1001L);

            AttendanceQueryDTO queryDTO = new AttendanceQueryDTO();
            queryDTO.setPageNum(1);
            queryDTO.setPageSize(10);

            Attendance attendance = new Attendance();
            attendance.setId(1L);
            attendance.setStudentId(1001L);

            Page<Attendance> mockPage = new Page<>(1, 10);
            mockPage.setRecords(Collections.singletonList(attendance));
            mockPage.setTotal(1L);

            when(attendanceMapper.selectPage(any(Page.class), any())).thenReturn(mockPage);

            // 执行查询
            PageResult<AttendanceVO> result = attendanceService.myAttendance(queryDTO);

            // 验证结果
            assertThat(result).isNotNull();
            assertThat(result.getTotal()).isEqualTo(1L);
            assertThat(queryDTO.getStudentId()).isEqualTo(1001L); // 验证强制设置了当前用户ID
        }
    }
}
