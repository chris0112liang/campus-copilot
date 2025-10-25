package com.smartcampus.attendance.service.impl;

import com.smartcampus.attendance.BaseTest;
import com.smartcampus.attendance.dto.GenerateSignCodeDTO;
import com.smartcampus.attendance.entity.SignCode;
import com.smartcampus.attendance.mapper.SignCodeMapper;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.util.security.SecurityUtils;
import com.smartcampus.edu.entity.Course;
import com.smartcampus.edu.mapper.EnrollmentMapper;
import com.smartcampus.edu.service.CourseService;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * 签到码服务单元测试
 * 
 * TDD测试：验证选课人数统计功能
 * 
 * @author BaSui
 * @date 2025-10-23
 */
@DisplayName("签到码服务单元测试")
class SignCodeServiceImplTest extends BaseTest {

    @Mock
    private SignCodeMapper signCodeMapper;

    @Mock
    private CourseService courseService;

    @Mock
    private UserService userService;

    @Mock
    private EnrollmentMapper enrollmentMapper;

    @InjectMocks
    private SignCodeServiceImpl signCodeService;

    private GenerateSignCodeDTO generateDTO;
    private Course testCourse;
    private User testTeacher;

    @BeforeEach
    public void setUp() {
        super.setUp();
        ReflectionTestUtils.setField(signCodeService, "baseMapper", signCodeMapper);

        // 准备生成签到码DTO
        generateDTO = new GenerateSignCodeDTO();
        generateDTO.setCourseId(101L);
        generateDTO.setValidMinutes(5);

        // 准备测试课程
        testCourse = new Course();
        testCourse.setId(101L);
        testCourse.setCourseName("Java程序设计");
        testCourse.setTeacherId(2001L);

        // 准备测试教师
        testTeacher = new User();
        testTeacher.setId(2001L);
        testTeacher.setUsername("teacher001");
        testTeacher.setRealName("李老师");
    }

    @Test
    @DisplayName("生成签到码 - 成功（包含选课人数统计）")
    void testGenerateSignCode_WithEnrollmentCount() {
        try (MockedStatic<SecurityUtils> securityUtilsMock = mockStatic(SecurityUtils.class)) {
            securityUtilsMock.when(SecurityUtils::getCurrentUserId).thenReturn(2001L);

            when(userService.getUserById(2001L)).thenReturn(testTeacher);
            when(courseService.getById(101L)).thenReturn(testCourse);
            when(enrollmentMapper.countByCourseId(101L)).thenReturn(45); // 45个学生选课
            when(signCodeMapper.insert(any(SignCode.class))).thenReturn(1);

            // 执行生成签到码
            String signCode = signCodeService.generateSignCode(generateDTO);

            // 验证签到码格式（6位数字）
            assertThat(signCode).matches("\\d{6}");

            // 验证插入的签到码记录
            ArgumentCaptor<SignCode> captor = ArgumentCaptor.forClass(SignCode.class);
            verify(signCodeMapper, times(1)).insert(captor.capture());
            SignCode savedSignCode = captor.getValue();

            assertThat(savedSignCode.getCourseId()).isEqualTo(101L);
            assertThat(savedSignCode.getCourseName()).isEqualTo("Java程序设计");
            assertThat(savedSignCode.getTeacherId()).isEqualTo(2001L);
            assertThat(savedSignCode.getTeacherName()).isEqualTo("李老师");
            assertThat(savedSignCode.getSignCode()).isEqualTo(signCode);
            assertThat(savedSignCode.getIsActive()).isTrue();
            assertThat(savedSignCode.getTotalStudents()).isEqualTo(45); // 应到人数45人
            assertThat(savedSignCode.getCheckedStudents()).isEqualTo(0);

            // 验证有效期
            assertThat(savedSignCode.getValidEndTime())
                    .isAfter(savedSignCode.getValidStartTime())
                    .isBefore(LocalDateTime.now().plusMinutes(6));

            // 验证确实调用了选课统计
            verify(enrollmentMapper, times(1)).countByCourseId(101L);
        }
    }

    @Test
    @DisplayName("生成签到码 - 无选课学生")
    void testGenerateSignCode_NoEnrollments() {
        try (MockedStatic<SecurityUtils> securityUtilsMock = mockStatic(SecurityUtils.class)) {
            securityUtilsMock.when(SecurityUtils::getCurrentUserId).thenReturn(2001L);

            when(userService.getUserById(2001L)).thenReturn(testTeacher);
            when(courseService.getById(101L)).thenReturn(testCourse);
            when(enrollmentMapper.countByCourseId(101L)).thenReturn(0); // 无人选课
            when(signCodeMapper.insert(any(SignCode.class))).thenReturn(1);

            // 执行生成签到码
            signCodeService.generateSignCode(generateDTO);

            // 验证应到人数为0
            ArgumentCaptor<SignCode> captor = ArgumentCaptor.forClass(SignCode.class);
            verify(signCodeMapper).insert(captor.capture());
            SignCode savedSignCode = captor.getValue();

            assertThat(savedSignCode.getTotalStudents()).isEqualTo(0);
        }
    }

    @Test
    @DisplayName("生成签到码 - 教师不存在")
    void testGenerateSignCode_TeacherNotFound() {
        try (MockedStatic<SecurityUtils> securityUtilsMock = mockStatic(SecurityUtils.class)) {
            securityUtilsMock.when(SecurityUtils::getCurrentUserId).thenReturn(2001L);

            when(userService.getUserById(2001L)).thenReturn(null);

            // 执行并验证异常
            assertThrows(BusinessException.class, 
                    () -> signCodeService.generateSignCode(generateDTO));

            verify(signCodeMapper, never()).insert(any(SignCode.class));
        }
    }

    @Test
    @DisplayName("生成签到码 - 课程不存在")
    void testGenerateSignCode_CourseNotFound() {
        try (MockedStatic<SecurityUtils> securityUtilsMock = mockStatic(SecurityUtils.class)) {
            securityUtilsMock.when(SecurityUtils::getCurrentUserId).thenReturn(2001L);

            when(userService.getUserById(2001L)).thenReturn(testTeacher);
            when(courseService.getById(101L)).thenReturn(null);

            // 执行并验证异常
            BusinessException exception = assertThrows(BusinessException.class,
                    () -> signCodeService.generateSignCode(generateDTO));
            assertTrue(exception.getMessage().contains("课程不存在"));

            verify(signCodeMapper, never()).insert(any(SignCode.class));
        }
    }

    @Test
    @DisplayName("验证签到码 - 有效签到码")
    void testValidateSignCode_Valid() {
        LocalDateTime now = LocalDateTime.now();
        SignCode validSignCode = new SignCode();
        validSignCode.setId(1L);
        validSignCode.setCourseId(101L);
        validSignCode.setSignCode("123456");
        validSignCode.setIsActive(true);
        validSignCode.setValidStartTime(now.minusMinutes(2));
        validSignCode.setValidEndTime(now.plusMinutes(3));

        when(signCodeMapper.selectOne(any(), eq(true))).thenReturn(validSignCode);

        // 执行验证
        SignCode result = signCodeService.validateSignCode(101L, "123456");

        // 验证结果
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getCourseId()).isEqualTo(101L);
    }

    @Test
    @DisplayName("验证签到码 - 签到码不存在")
    void testValidateSignCode_NotExists() {
        when(signCodeMapper.selectOne(any(), eq(true))).thenReturn(null);

        // 执行验证
        SignCode result = signCodeService.validateSignCode(101L, "999999");

        // 验证结果为null
        assertThat(result).isNull();
    }

    @Test
    @DisplayName("验证签到码 - 签到码已过期")
    void testValidateSignCode_Expired() {
        LocalDateTime now = LocalDateTime.now();
        SignCode expiredSignCode = new SignCode();
        expiredSignCode.setId(1L);
        expiredSignCode.setCourseId(101L);
        expiredSignCode.setSignCode("123456");
        expiredSignCode.setIsActive(true);
        expiredSignCode.setValidStartTime(now.minusMinutes(10));
        expiredSignCode.setValidEndTime(now.minusMinutes(5)); // 已过期

        when(signCodeMapper.selectOne(any(), eq(true))).thenReturn(expiredSignCode);

        // 执行验证
        SignCode result = signCodeService.validateSignCode(101L, "123456");

        // 验证结果为null（已过期）
        assertThat(result).isNull();
    }
}
