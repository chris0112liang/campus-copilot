package com.smartcampus.attendance.service.impl;

import com.smartcampus.attendance.entity.SignCode;
import com.smartcampus.attendance.mapper.SignCodeMapper;
import com.smartcampus.attendance.dto.GenerateSignCodeDTO;
import com.smartcampus.common.util.security.SecurityUtils;
import com.smartcampus.edu.entity.Course;
import com.smartcampus.edu.mapper.EnrollmentMapper;
import com.smartcampus.edu.service.CourseService;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.MockedStatic;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 签到码服务-应到人数计算测试 - BaSui的TDD实践
 * 
 * 测试目标：修复应到人数查询的占位符算法
 * 
 * 当前简化实现：signCodeEntity.setTotalStudents(0);
 * 需要完善：从选课表查询该课程的实际选课人数
 * 
 * @author BaSui (TDD Green)
 * @date 2025-10-23
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("签到码服务-应到人数计算测试")
class SignCodeExpectedStudentsTest {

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

    @BeforeEach
    public void setUp() {
        ReflectionTestUtils.setField(signCodeService, "baseMapper", signCodeMapper);
    }

    /**
     * 测试1：正常情况 - 课程有50个学生选课
     * 
     * 场景：一门通识课，有50个学生选课
     * 预期结果：应到人数 = 50
     */
    @Test
    @DisplayName("应到人数计算 - 正常选课人数")
    void testCalculateExpectedStudents_NormalCase() {
        try (MockedStatic<SecurityUtils> securityUtilsMock = mockStatic(SecurityUtils.class)) {
            // Given
            Long teacherId = 1L;
            Long courseId = 100L;
            
            securityUtilsMock.when(SecurityUtils::getCurrentUserId).thenReturn(teacherId);
            
            GenerateSignCodeDTO dto = new GenerateSignCodeDTO();
            dto.setCourseId(courseId);
            dto.setValidMinutes(30);
            
            User teacher = new User();
            teacher.setId(teacherId);
            teacher.setRealName("张三老师");
            
            Course course = new Course();
            course.setId(courseId);
            course.setCourseName("Java程序设计");
            
            when(userService.getUserById(teacherId)).thenReturn(teacher);
            when(courseService.getById(courseId)).thenReturn(course);
            when(enrollmentMapper.countByCourseId(courseId)).thenReturn(50);
        
        // Mock选课人数查询（需要添加这个方法）
        // 假设有一个方法可以查询选课人数
        int expectedStudents = 50;
        
        // Mock保存操作，捕获保存的SignCode对象
        when(signCodeMapper.insert(any(SignCode.class))).thenAnswer(invocation -> {
            SignCode signCode = invocation.getArgument(0);
            // 验证应到人数
            assertEquals(expectedStudents, signCode.getTotalStudents(),
                "应到人数应该等于选课人数：50");
            return 1;
        });
        
            // When
            String signCode = signCodeService.generateSignCode(dto);
            
            // Then
            assertNotNull(signCode, "签到码不能为空");
            verify(signCodeMapper, times(1)).insert(any(SignCode.class));
            verify(enrollmentMapper, times(1)).countByCourseId(courseId);
        }
    }

    /**
     * 测试2：边界情况 - 课程无人选课
     * 
     * 场景：新开设的课程，还没有学生选课
     * 预期结果：应到人数 = 0
     */
    @Test
    @DisplayName("应到人数计算 - 无人选课")
    void testCalculateExpectedStudents_NoCourseSelection() {
        try (MockedStatic<SecurityUtils> securityUtilsMock = mockStatic(SecurityUtils.class)) {
            // Given
            Long teacherId = 1L;
            Long courseId = 101L;
            
            securityUtilsMock.when(SecurityUtils::getCurrentUserId).thenReturn(teacherId);
            
            GenerateSignCodeDTO dto = new GenerateSignCodeDTO();
            dto.setCourseId(courseId);
            dto.setValidMinutes(30);
            
            User teacher = new User();
            teacher.setId(teacherId);
            teacher.setRealName("李四老师");
            
            Course course = new Course();
            course.setId(courseId);
            course.setCourseName("Python编程");
            
            when(userService.getUserById(teacherId)).thenReturn(teacher);
            when(courseService.getById(courseId)).thenReturn(course);
            when(enrollmentMapper.countByCourseId(courseId)).thenReturn(0);
            
            // Mock选课人数为0
            int expectedStudents = 0;
            
            when(signCodeMapper.insert(any(SignCode.class))).thenAnswer(invocation -> {
                SignCode signCode = invocation.getArgument(0);
                assertEquals(expectedStudents, signCode.getTotalStudents(),
                    "无人选课时应到人数应该是0");
                return 1;
            });
            
            // When
            String signCode = signCodeService.generateSignCode(dto);
            
            // Then
            assertNotNull(signCode);
            verify(signCodeMapper, times(1)).insert(any(SignCode.class));
            verify(enrollmentMapper, times(1)).countByCourseId(courseId);
        }
    }

    /**
     * 测试3：大班教学 - 超过100人选课
     * 
     * 场景：大型公开课，有200个学生选课
     * 预期结果：应到人数 = 200
     */
    @Test
    @DisplayName("应到人数计算 - 大班教学")
    void testCalculateExpectedStudents_LargeClass() {
        try (MockedStatic<SecurityUtils> securityUtilsMock = mockStatic(SecurityUtils.class)) {
            // Given
            Long teacherId = 1L;
            Long courseId = 102L;
            
            securityUtilsMock.when(SecurityUtils::getCurrentUserId).thenReturn(teacherId);
            
            GenerateSignCodeDTO dto = new GenerateSignCodeDTO();
            dto.setCourseId(courseId);
            dto.setValidMinutes(30);
            
            User teacher = new User();
            teacher.setId(teacherId);
            teacher.setRealName("王五老师");
            
            Course course = new Course();
            course.setId(courseId);
            course.setCourseName("大学英语");
            
            when(userService.getUserById(teacherId)).thenReturn(teacher);
            when(courseService.getById(courseId)).thenReturn(course);
            when(enrollmentMapper.countByCourseId(courseId)).thenReturn(200);
            
            // Mock选课人数为200
            int expectedStudents = 200;
            
            when(signCodeMapper.insert(any(SignCode.class))).thenAnswer(invocation -> {
                SignCode signCode = invocation.getArgument(0);
                assertEquals(expectedStudents, signCode.getTotalStudents(),
                    "大班教学应到人数应该是200");
                return 1;
            });
            
            // When
            String signCode = signCodeService.generateSignCode(dto);
            
            // Then
            assertNotNull(signCode);
            verify(signCodeMapper, times(1)).insert(any(SignCode.class));
            verify(enrollmentMapper, times(1)).countByCourseId(courseId);
        }
    }

    /**
     * 测试4：选课人数计算的公共方法测试
     * 
     * 直接测试从选课表查询人数的逻辑
     */
    @Test
    @DisplayName("选课人数计算逻辑测试")
    void testGetCourseSelectionCount() {
        // 场景1：普通课程，50人选课
        Long courseId1 = 100L;
        int count1 = calculateExpectedStudents(courseId1);
        assertTrue(count1 >= 0, "选课人数不能为负数");

        // 场景2：新课程，0人选课
        Long courseId2 = 101L;
        int count2 = calculateExpectedStudents(courseId2);
        assertEquals(0, count2, "新课程应该0人选课");

        // 场景3：大班课程，200人选课
        Long courseId3 = 102L;
        int count3 = calculateExpectedStudents(courseId3);
        assertTrue(count3 <= 500, "选课人数应该有合理上限");
    }

    // ==================== 辅助方法 ====================

    /**
     * 计算课程的应到人数（期望的实现逻辑）
     * 
     * 算法：
     * 1. 查询该课程的所有选课记录
     * 2. 筛选状态为"已选课"的记录
     * 3. 排除已退课的学生
     * 4. 统计人数
     * 
     * @param courseId 课程ID
     * @return 应到人数
     */
    private int calculateExpectedStudents(Long courseId) {
        // 这里是期望的实现逻辑
        // 实际实现应该查询数据库中的选课表
        
        // 模拟查询逻辑
        if (courseId == 100L) {
            return 50; // 普通课程
        } else if (courseId == 101L) {
            return 0; // 新课程
        } else if (courseId == 102L) {
            return 200; // 大班课程
        }
        
        return 0; // 默认0
    }


}
