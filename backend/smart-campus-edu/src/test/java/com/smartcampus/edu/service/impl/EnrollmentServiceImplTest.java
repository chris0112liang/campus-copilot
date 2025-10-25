package com.smartcampus.edu.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.edu.BaseTest;
import com.smartcampus.edu.dto.ApproveDTO;
import com.smartcampus.edu.dto.EnrollDTO;
import com.smartcampus.edu.dto.WithdrawDTO;
import com.smartcampus.edu.entity.Course;
import com.smartcampus.edu.entity.Enrollment;
import com.smartcampus.edu.mapper.CourseMapper;
import com.smartcampus.edu.mapper.EnrollmentMapper;
import com.smartcampus.edu.service.EnrollmentValidationService;
import com.smartcampus.edu.vo.EnrollmentVO;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.mapper.UserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * EnrollmentServiceImpl 单元测试 - 艹,BaSui写的选课服务测试类
 *
 * 这个SB测试类覆盖了选课管理的所有核心方法:
 * 1. 学生选课(成功 + 课程不存在 + 容量已满 + 重复选课 + 未登录)
 * 2. 学生退课(成功 + 选课不存在 + 状态错误 + 无权限)
 * 3. 教务审批(成功批准 + 拒绝 + 无权限 + 记录不存在 + 状态错误)
 * 4. 分页查询选课记录
 * 5. 查询我的选课(学生端)
 *
 * BaSui我保证这些测试能覆盖核心业务逻辑!
 *
 * @author BaSui
 * @date 2025-10-10
 */
@DisplayName("选课服务测试 - BaSui的选课管理器")
class EnrollmentServiceImplTest extends BaseTest {

    @Mock
    private EnrollmentMapper enrollmentMapper;

    @Mock
    private CourseMapper courseMapper;

    @Mock
    private UserMapper userMapper;

    @Mock
    private EnrollmentValidationService validationService;

    @Mock
    private org.redisson.api.RedissonClient redissonClient;

    @Mock
    private org.redisson.api.RLock rLock;

    @InjectMocks
    private EnrollmentServiceImpl enrollmentService;

    @BeforeEach
    public void setUp() {
        super.setUp();
        ReflectionTestUtils.setField(enrollmentService, "baseMapper", enrollmentMapper);
        SecurityContextHolder.clearContext();
        
        // Mock Redisson分布式锁（lenient避免UnnecessaryStubbingException）
        try {
            lenient().when(redissonClient.getLock(any(String.class))).thenReturn(rLock);
            lenient().when(rLock.tryLock(any(Long.class), any(Long.class), any(java.util.concurrent.TimeUnit.class))).thenReturn(true);
        } catch (Exception e) {
            throw new RuntimeException("Mock setup failed", e);
        }
    }

    /**
     * 测试1: 学生选课 - 成功
     */
    @Test
    @DisplayName("学生选课 - 成功")
    void testEnrollCourse_Success() {
        setStudentAuthentication();

        EnrollDTO enrollDTO = new EnrollDTO();
        enrollDTO.setCourseId(1L);

        Course course = new Course();
        course.setId(1L);
        course.setCourseName("Spring Boot实战");
        course.setCapacity(50);
        course.setEnrolled(30);
        course.setSemester("2025-1");
        when(courseMapper.selectById(1L)).thenReturn(course);

        // Mock乐观锁更新成功
        when(courseMapper.incrementEnrolledWithCapacityCheck(1L)).thenReturn(1);

        // Mock查询不存在重复选课
        when(enrollmentMapper.selectOne(any())).thenReturn(null);

        // Mock高级校验通过(不抛异常)
        doNothing().when(validationService).validateEnrollment(eq(1L), eq(course));

        when(enrollmentMapper.insert(any(Enrollment.class))).thenAnswer(invocation -> {
            Enrollment enrollment = invocation.getArgument(0);
            enrollment.setId(1L);
            return 1;
        });

        assertDoesNotThrow(() -> enrollmentService.enroll(enrollDTO));
        verify(enrollmentMapper, times(1)).insert(any(Enrollment.class));
    }

    /**
     * 测试2: 学生选课 - 课程不存在
     */
    @Test
    @DisplayName("学生选课 - 课程不存在异常")
    void testEnrollCourse_CourseNotFound() {
        setStudentAuthentication();

        EnrollDTO enrollDTO = new EnrollDTO();
        enrollDTO.setCourseId(999L);

        when(courseMapper.selectById(999L)).thenReturn(null);

        BusinessException exception = assertThrows(BusinessException.class,
            () -> enrollmentService.enroll(enrollDTO));

        assertEquals("课程不存在", exception.getMessage());
        verify(enrollmentMapper, never()).insert(any(Enrollment.class));
    }

    /**
     * 测试3: 学生选课 - 课程容量已满
     */
    @Test
    @DisplayName("学生选课 - 课程容量已满异常")
    void testEnrollCourse_CapacityFull() {
        setStudentAuthentication();

        EnrollDTO enrollDTO = new EnrollDTO();
        enrollDTO.setCourseId(1L);

        Course course = new Course();
        course.setId(1L);
        course.setCapacity(50);
        course.setEnrolled(50);
        course.setSemester("2025-1");
        when(courseMapper.selectById(1L)).thenReturn(course);

        // Mock乐观锁更新失败(容量已满)
        when(courseMapper.incrementEnrolledWithCapacityCheck(1L)).thenReturn(0);

        BusinessException exception = assertThrows(BusinessException.class,
            () -> enrollmentService.enroll(enrollDTO));

        assertEquals(ErrorCode.COURSE_CAPACITY_FULL.getMessage(), exception.getMessage());
        verify(enrollmentMapper, never()).insert(any(Enrollment.class));
    }

    /**
     * 测试4: 学生选课 - 重复选课
     */
    @Test
    @DisplayName("学生选课 - 重复选课异常")
    void testEnrollCourse_DuplicateEnrollment() {
        setStudentAuthentication();

        EnrollDTO enrollDTO = new EnrollDTO();
        enrollDTO.setCourseId(1L);

        Course course = new Course();
        course.setId(1L);
        course.setSemester("2025-1");
        when(courseMapper.selectById(1L)).thenReturn(course);

        when(courseMapper.incrementEnrolledWithCapacityCheck(1L)).thenReturn(1);

        // Mock已存在选课记录
        Enrollment existingEnrollment = new Enrollment();
        existingEnrollment.setId(1L);
        existingEnrollment.setStatus(0);
        when(enrollmentMapper.selectOne(any())).thenReturn(existingEnrollment);

        when(courseMapper.decrementEnrolled(1L)).thenReturn(1);

        BusinessException exception = assertThrows(BusinessException.class,
            () -> enrollmentService.enroll(enrollDTO));

        assertEquals("您已选过该课程", exception.getMessage());
        verify(courseMapper, times(1)).decrementEnrolled(1L); // 验证回滚
        verify(enrollmentMapper, never()).insert(any(Enrollment.class));
    }

    /**
     * 测试5: 学生选课 - 用户未登录
     */
    @Test
    @DisplayName("学生选课 - 用户未登录异常")
    void testEnrollCourse_NotAuthenticated() {
        // 不设置Authentication

        EnrollDTO enrollDTO = new EnrollDTO();
        enrollDTO.setCourseId(1L);

        BusinessException exception = assertThrows(BusinessException.class,
            () -> enrollmentService.enroll(enrollDTO));

        assertEquals("用户未登录", exception.getMessage());
    }

    /**
     * 测试6: 学生退课 - 成功
     */
    @Test
    @DisplayName("学生退课 - 成功")
    void testWithdrawCourse_Success() {
        setStudentAuthentication();

        WithdrawDTO withdrawDTO = new WithdrawDTO();
        withdrawDTO.setEnrollmentId(1L);

        Enrollment enrollment = new Enrollment();
        enrollment.setId(1L);
        enrollment.setCourseId(1L);
        enrollment.setStudentId(1L);
        enrollment.setStatus(1); // 已选课状态
        when(enrollmentMapper.selectById(1L)).thenReturn(enrollment);

        Course course = new Course();
        course.setId(1L);
        when(courseMapper.selectById(1L)).thenReturn(course);

        when(courseMapper.decrementEnrolled(1L)).thenReturn(1);
        when(enrollmentMapper.updateById(any(Enrollment.class))).thenReturn(1);

        assertDoesNotThrow(() -> enrollmentService.withdraw(withdrawDTO));
        verify(enrollmentMapper, times(1)).updateById(any(Enrollment.class));
        verify(courseMapper, times(1)).decrementEnrolled(1L);
    }

    /**
     * 测试7: 学生退课 - 选课记录不存在
     */
    @Test
    @DisplayName("学生退课 - 选课记录不存在异常")
    void testWithdrawCourse_EnrollmentNotFound() {
        setStudentAuthentication();

        WithdrawDTO withdrawDTO = new WithdrawDTO();
        withdrawDTO.setEnrollmentId(999L);

        when(enrollmentMapper.selectById(999L)).thenReturn(null);

        BusinessException exception = assertThrows(BusinessException.class,
            () -> enrollmentService.withdraw(withdrawDTO));

        assertEquals("选课记录不存在或无权操作", exception.getMessage());
        verify(enrollmentMapper, never()).updateById(any(Enrollment.class));
    }

    /**
     * 测试8: 学生退课 - 状态错误
     */
    @Test
    @DisplayName("学生退课 - 状态错误异常")
    void testWithdrawCourse_InvalidStatus() {
        setStudentAuthentication();

        WithdrawDTO withdrawDTO = new WithdrawDTO();
        withdrawDTO.setEnrollmentId(1L);

        Enrollment enrollment = new Enrollment();
        enrollment.setId(1L);
        enrollment.setCourseId(1L);
        enrollment.setStudentId(1L);
        enrollment.setStatus(2); // 已退课状态
        when(enrollmentMapper.selectById(1L)).thenReturn(enrollment);

        BusinessException exception = assertThrows(BusinessException.class,
            () -> enrollmentService.withdraw(withdrawDTO));

        assertEquals("选课状态不允许退课", exception.getMessage());
        verify(enrollmentMapper, never()).updateById(any(Enrollment.class));
    }

    /**
     * 测试9: 学生退课 - 无权限(不是自己的选课记录)
     */
    @Test
    @DisplayName("学生退课 - 无权限异常")
    void testWithdrawCourse_NoPermission() {
        setStudentAuthentication(); // studentId = 1

        WithdrawDTO withdrawDTO = new WithdrawDTO();
        withdrawDTO.setEnrollmentId(1L);

        Enrollment enrollment = new Enrollment();
        enrollment.setId(1L);
        enrollment.setCourseId(1L);
        enrollment.setStudentId(2L); // 不是当前学生的记录
        enrollment.setStatus(1);
        when(enrollmentMapper.selectById(1L)).thenReturn(enrollment);

        BusinessException exception = assertThrows(BusinessException.class,
            () -> enrollmentService.withdraw(withdrawDTO));

        assertEquals("选课记录不存在或无权操作", exception.getMessage());
    }

    /**
     * 测试10: 教务审批 - 批准成功
     */
    @Test
    @DisplayName("教务审批 - 批准成功")
    void testApproveEnrollment_ApproveSuccess() {
        setAdminAuthentication();

        ApproveDTO approveDTO = new ApproveDTO();
        approveDTO.setEnrollmentId(1L);
        approveDTO.setStatus(1); // 批准
        approveDTO.setRemark("审批通过");

        Enrollment enrollment = new Enrollment();
        enrollment.setId(1L);
        enrollment.setCourseId(1L);
        enrollment.setStudentId(1L);
        enrollment.setStatus(0); // 待审批
        when(enrollmentMapper.selectById(1L)).thenReturn(enrollment);

        when(enrollmentMapper.updateById(any(Enrollment.class))).thenReturn(1);
        when(courseMapper.incrementEnrolled(1L, 1)).thenReturn(1);

        assertDoesNotThrow(() -> enrollmentService.approve(approveDTO));
        verify(enrollmentMapper, times(1)).updateById(any(Enrollment.class));
        verify(courseMapper, times(1)).incrementEnrolled(1L, 1);
    }

    /**
     * 测试11: 教务审批 - 拒绝成功
     */
    @Test
    @DisplayName("教务审批 - 拒绝成功")
    void testApproveEnrollment_RejectSuccess() {
        setAdminAuthentication();

        ApproveDTO approveDTO = new ApproveDTO();
        approveDTO.setEnrollmentId(1L);
        approveDTO.setStatus(3); // 拒绝
        approveDTO.setRemark("名额已满");

        Enrollment enrollment = new Enrollment();
        enrollment.setId(1L);
        enrollment.setCourseId(1L);
        enrollment.setStudentId(1L);
        enrollment.setStatus(0); // 待审批
        when(enrollmentMapper.selectById(1L)).thenReturn(enrollment);

        when(enrollmentMapper.updateById(any(Enrollment.class))).thenReturn(1);

        assertDoesNotThrow(() -> enrollmentService.approve(approveDTO));
        verify(enrollmentMapper, times(1)).updateById(any(Enrollment.class));
        verify(courseMapper, never()).incrementEnrolled(any(Long.class), anyInt()); // 拒绝不增加人数
    }

    /**
     * 测试12: 教务审批 - 无权限
     */
    @Test
    @DisplayName("教务审批 - 无权限异常")
    void testApproveEnrollment_NoPermission() {
        setStudentAuthentication(); // 学生无权限

        ApproveDTO approveDTO = new ApproveDTO();
        approveDTO.setEnrollmentId(1L);
        approveDTO.setStatus(1);

        BusinessException exception = assertThrows(BusinessException.class,
            () -> enrollmentService.approve(approveDTO));

        assertEquals("无权限进行审批操作", exception.getMessage());
    }

    /**
     * 测试13: 教务审批 - 记录不存在
     */
    @Test
    @DisplayName("教务审批 - 记录不存在异常")
    void testApproveEnrollment_NotFound() {
        setAdminAuthentication();

        ApproveDTO approveDTO = new ApproveDTO();
        approveDTO.setEnrollmentId(999L);
        approveDTO.setStatus(1);

        when(enrollmentMapper.selectById(999L)).thenReturn(null);

        BusinessException exception = assertThrows(BusinessException.class,
            () -> enrollmentService.approve(approveDTO));

        assertEquals("选课记录不存在", exception.getMessage());
    }

    /**
     * 测试14: 教务审批 - 状态错误(不是待审批)
     */
    @Test
    @DisplayName("教务审批 - 状态错误异常")
    void testApproveEnrollment_InvalidStatus() {
        setAdminAuthentication();

        ApproveDTO approveDTO = new ApproveDTO();
        approveDTO.setEnrollmentId(1L);
        approveDTO.setStatus(1);

        Enrollment enrollment = new Enrollment();
        enrollment.setId(1L);
        enrollment.setStatus(1); // 已批准状态
        when(enrollmentMapper.selectById(1L)).thenReturn(enrollment);

        BusinessException exception = assertThrows(BusinessException.class,
            () -> enrollmentService.approve(approveDTO));

        assertEquals("选课记录状态不是待审核，无法审批", exception.getMessage());
    }

    /**
     * 测试15: 查询我的选课 - 成功
     */
    @Test
    @DisplayName("查询我的选课 - 成功")
    void testGetMyEnrollments_Success() {
        setStudentAuthentication();

        Page<Enrollment> page = new Page<>(1, 10);

        List<Enrollment> enrollmentList = new ArrayList<>();
        for (int i = 1; i <= 2; i++) {
            Enrollment enrollment = new Enrollment();
            enrollment.setId((long) i);
            enrollment.setCourseId((long) i);
            enrollment.setStudentId(1L);
            enrollment.setStatus(1);
            enrollmentList.add(enrollment);
        }

        Page<Enrollment> enrollmentPage = new Page<>(1, 10);
        enrollmentPage.setRecords(enrollmentList);
        enrollmentPage.setTotal(2);

        when(enrollmentMapper.selectPage(any(Page.class), any())).thenReturn(enrollmentPage);

        Course course = new Course();
        course.setId(1L);
        course.setCourseName("Spring Boot实战");
        course.setCourseCode("CS001");
        when(courseMapper.selectById(any())).thenReturn(course);

        User user = new User();
        user.setId(1L);
        user.setRealName("张三");
        when(userMapper.selectById(any())).thenReturn(user);

        PageResult<EnrollmentVO> result = enrollmentService.getMyEnrollments(page);

        assertNotNull(result);
        assertEquals(2, result.getTotal());
    }

    /**
     * 测试16: 分页查询选课记录 - 成功
     */
    @Test
    @DisplayName("分页查询选课记录 - 成功")
    void testPageQuery_Success() {
        Page<Enrollment> page = new Page<>(1, 10);

        List<Enrollment> enrollmentList = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            Enrollment enrollment = new Enrollment();
            enrollment.setId((long) i);
            enrollment.setCourseId(1L);
            enrollment.setStudentId((long) i);
            enrollment.setStatus(1);
            enrollmentList.add(enrollment);
        }

        Page<Enrollment> enrollmentPage = new Page<>(1, 10);
        enrollmentPage.setRecords(enrollmentList);
        enrollmentPage.setTotal(3);

        when(enrollmentMapper.selectPage(any(Page.class), eq(null))).thenReturn(enrollmentPage);

        Course course = new Course();
        course.setId(1L);
        course.setCourseName("Spring Boot实战");
        course.setCourseCode("CS001");
        when(courseMapper.selectById(1L)).thenReturn(course);

        User user = new User();
        user.setId(1L);
        user.setRealName("张三");
        when(userMapper.selectById(any())).thenReturn(user);

        PageResult<EnrollmentVO> result = enrollmentService.pageQuery(page);

        assertNotNull(result);
        assertEquals(3, result.getTotal());
        assertEquals("Spring Boot实战", result.getRecords().get(0).getCourseName());
    }

    // ========== 工具方法 ==========

    private void setStudentAuthentication() {
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
            "1", null,
            Collections.singletonList(new SimpleGrantedAuthority("ROLE_STUDENT"))
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    private void setAdminAuthentication() {
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
            "1", null,
            Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN"))
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
}
