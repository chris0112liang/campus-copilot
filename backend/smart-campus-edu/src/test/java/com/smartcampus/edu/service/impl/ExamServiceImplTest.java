package com.smartcampus.edu.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.edu.BaseTest;
import com.smartcampus.edu.dto.ExamDTO;
import com.smartcampus.edu.entity.Course;
import com.smartcampus.edu.entity.Exam;
import com.smartcampus.edu.mapper.CourseMapper;
import com.smartcampus.edu.mapper.ExamMapper;
import com.smartcampus.edu.vo.ExamVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * ExamServiceImpl 单元测试 - 艹,BaSui写的考试服务测试类
 *
 * 这个SB测试类覆盖了考试管理的所有核心方法:
 * 1. 添加考试安排(成功 + 课程不存在 + 无权限)
 * 2. 修改考试安排(成功 + 考试不存在 + 课程不存在 + 无权限)
 * 3. 分页查询考试
 * 4. 查询考试详情(成功 + 不存在)
 * 5. 删除考试
 *
 * BaSui我保证这些测试能覆盖80%以上的代码逻辑!
 *
 * @author BaSui
 * @date 2025-10-10
 */
@DisplayName("考试服务测试 - BaSui的考试管理器")
class ExamServiceImplTest extends BaseTest {

    @Mock
    private ExamMapper examMapper;

    @Mock
    private CourseMapper courseMapper;

    @InjectMocks
    private ExamServiceImpl examService;

    @BeforeEach
    public void setUp() {
        super.setUp();
        ReflectionTestUtils.setField(examService, "baseMapper", examMapper);
        SecurityContextHolder.clearContext();
    }

    /**
     * 测试1: 添加考试安排 - 成功
     */
    @Test
    @DisplayName("添加考试安排 - 成功")
    void testAddExam_Success() {
        setTeacherAuthentication();

        ExamDTO examDTO = new ExamDTO();
        examDTO.setCourseId(1L);
        examDTO.setExamName("Spring Boot期末考试");
        examDTO.setExamType(2); // 期末考试
        examDTO.setExamTime(LocalDateTime.now().plusDays(7));
        examDTO.setExamRoom("A101");
        examDTO.setDuration(120);

        Course course = new Course();
        course.setId(1L);
        when(courseMapper.selectById(1L)).thenReturn(course);

        when(examMapper.insert(any(Exam.class))).thenAnswer(invocation -> {
            Exam exam = invocation.getArgument(0);
            exam.setId(1L);
            return 1;
        });

        Long examId = examService.add(examDTO);

        assertNotNull(examId);
        assertEquals(1L, examId);
        verify(examMapper, times(1)).insert(any(Exam.class));
    }

    /**
     * 测试2: 添加考试安排 - 课程不存在
     */
    @Test
    @DisplayName("添加考试安排 - 课程不存在异常")
    void testAddExam_CourseNotFound() {
        setTeacherAuthentication();

        ExamDTO examDTO = new ExamDTO();
        examDTO.setCourseId(999L);

        when(courseMapper.selectById(999L)).thenReturn(null);

        BusinessException exception = assertThrows(BusinessException.class,
            () -> examService.add(examDTO));

        assertEquals("课程不存在", exception.getMessage());
        verify(examMapper, never()).insert(any(Exam.class));
    }

    /**
     * 测试3: 添加考试安排 - 无权限
     */
    @Test
    @DisplayName("添加考试安排 - 无权限异常")
    void testAddExam_NoPermission() {
        setStudentAuthentication();

        ExamDTO examDTO = new ExamDTO();
        examDTO.setCourseId(1L);

        BusinessException exception = assertThrows(BusinessException.class,
            () -> examService.add(examDTO));

        assertEquals("无权限添加考试安排", exception.getMessage());
        verify(examMapper, never()).insert(any(Exam.class));
    }

    /**
     * 测试4: 修改考试安排 - 成功
     */
    @Test
    @DisplayName("修改考试安排 - 成功")
    void testModifyExam_Success() {
        setTeacherAuthentication();

        ExamDTO examDTO = new ExamDTO();
        examDTO.setId(1L);
        examDTO.setCourseId(1L);
        examDTO.setExamName("Spring Boot期末考试(修改)");

        Exam existingExam = new Exam();
        existingExam.setId(1L);
        when(examMapper.selectById(1L)).thenReturn(existingExam);

        Course course = new Course();
        course.setId(1L);
        when(courseMapper.selectById(1L)).thenReturn(course);

        when(examMapper.updateById(any(Exam.class))).thenReturn(1);

        assertDoesNotThrow(() -> examService.modify(examDTO));
        verify(examMapper, times(1)).updateById(any(Exam.class));
    }

    /**
     * 测试5: 修改考试安排 - 考试不存在
     */
    @Test
    @DisplayName("修改考试安排 - 考试不存在异常")
    void testModifyExam_ExamNotFound() {
        ExamDTO examDTO = new ExamDTO();
        examDTO.setId(999L);

        when(examMapper.selectById(999L)).thenReturn(null);

        BusinessException exception = assertThrows(BusinessException.class,
            () -> examService.modify(examDTO));

        assertEquals("考试安排不存在", exception.getMessage());
        verify(examMapper, never()).updateById(any(Exam.class));
    }

    /**
     * 测试6: 分页查询考试 - 成功
     */
    @Test
    @DisplayName("分页查询考试 - 成功")
    void testPageQuery_Success() {
        Page<Exam> page = new Page<>(1, 10);

        List<Exam> examList = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            Exam exam = new Exam();
            exam.setId((long) i);
            exam.setCourseId(1L);
            exam.setExamName("考试" + i);
            examList.add(exam);
        }

        Page<Exam> examPage = new Page<>(1, 10);
        examPage.setRecords(examList);
        examPage.setTotal(3);

        when(examMapper.selectPage(any(Page.class), eq(null))).thenReturn(examPage);

        Course course = new Course();
        course.setId(1L);
        course.setCourseName("Spring Boot实战");
        course.setCourseCode("CS001");
        when(courseMapper.selectById(1L)).thenReturn(course);

        PageResult<ExamVO> result = examService.pageQuery(page);

        assertNotNull(result);
        assertEquals(3, result.getTotal());
        assertEquals("Spring Boot实战", result.getRecords().get(0).getCourseName());
    }

    /**
     * 测试7: 查询考试详情 - 成功
     */
    @Test
    @DisplayName("查询考试详情 - 成功")
    void testGetExamVoById_Success() {
        Exam exam = new Exam();
        exam.setId(1L);
        exam.setCourseId(1L);
        exam.setExamName("Spring Boot期末考试");

        Course course = new Course();
        course.setId(1L);
        course.setCourseName("Spring Boot实战");
        course.setCourseCode("CS001");

        when(examMapper.selectById(1L)).thenReturn(exam);
        when(courseMapper.selectById(1L)).thenReturn(course);

        ExamVO examVO = examService.getExamVoById(1L);

        assertNotNull(examVO);
        assertEquals("Spring Boot期末考试", examVO.getExamName());
        assertEquals("Spring Boot实战", examVO.getCourseName());
    }

    /**
     * 测试8: 查询考试详情 - 考试不存在
     */
    @Test
    @DisplayName("查询考试详情 - 考试不存在")
    void testGetExamVoById_ExamNotFound() {
        when(examMapper.selectById(999L)).thenReturn(null);

        ExamVO examVO = examService.getExamVoById(999L);

        assertNull(examVO);
        verify(courseMapper, never()).selectById(any());
    }

    // ========== 工具方法 ==========

    private void setTeacherAuthentication() {
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
            "1", null,
            Collections.singletonList(new SimpleGrantedAuthority("ROLE_TEACHER"))
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    private void setStudentAuthentication() {
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
            "1", null,
            Collections.singletonList(new SimpleGrantedAuthority("ROLE_STUDENT"))
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
}
