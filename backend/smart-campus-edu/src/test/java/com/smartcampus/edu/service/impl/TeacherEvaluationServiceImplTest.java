package com.smartcampus.edu.service.impl;
import com.smartcampus.edu.BaseTest;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.edu.dto.TeacherEvaluationDTO;
import com.smartcampus.edu.entity.Course;
import com.smartcampus.edu.entity.Teacher;
import com.smartcampus.edu.entity.TeacherEvaluation;
import com.smartcampus.edu.mapper.CourseMapper;
import com.smartcampus.edu.mapper.TeacherEvaluationMapper;
import com.smartcampus.edu.mapper.TeacherMapper;
import com.smartcampus.edu.vo.TeacherEvaluationVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * TeacherEvaluationService单元测试
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 教师评价服务单元测试
 */
@DisplayName("教师评价服务测试")
class TeacherEvaluationServiceImplTest extends BaseTest {

    @Mock
    private TeacherEvaluationMapper evaluationMapper;

    @Mock
    private TeacherMapper teacherMapper;

    @Mock
    private CourseMapper courseMapper;

    @InjectMocks
    private TeacherEvaluationServiceImpl evaluationService;

    private Teacher teacher;
    private Course course;
    private TeacherEvaluation evaluation;
    private TeacherEvaluationDTO evaluationDTO;

    @BeforeEach
    public void setUp() {
        super.setUp();
        // 初始化教师数据
        teacher = new Teacher();
        teacher.setId(1L);
        teacher.setTeacherNo("CS20250001");

        // 初始化课程数据
        course = new Course();
        course.setId(1L);
        course.setCourseName("数据结构");
        course.setTeacherId(1L);

        // 初始化评价数据
        evaluation = new TeacherEvaluation();
        evaluation.setId(1L);
        evaluation.setTeacherId(1L);
        evaluation.setCourseId(1L);
        evaluation.setStudentId(100L);
        evaluation.setScore(5);
        evaluation.setAttitudeScore(5);
        evaluation.setContentScore(5);
        evaluation.setMethodScore(5);
        evaluation.setComment("教学认真负责，讲解清晰");
        evaluation.setSemester("2025-1");
        evaluation.setAnonymous(1);

        // 初始化评价DTO
        evaluationDTO = new TeacherEvaluationDTO();
        evaluationDTO.setTeacherId(1L);
        evaluationDTO.setCourseId(1L);
        evaluationDTO.setScore(5);
        evaluationDTO.setAttitudeScore(5);
        evaluationDTO.setContentScore(5);
        evaluationDTO.setMethodScore(5);
        evaluationDTO.setComment("教学认真负责，讲解清晰");
        evaluationDTO.setSemester("2025-1");
        evaluationDTO.setAnonymous(1);
    }

    @Test
    @DisplayName("测试学生提交教师评价成功")
    void testSubmitEvaluation() {
        // Given
        when(evaluationMapper.selectCount(any())).thenReturn(0L);
        when(teacherMapper.selectById(1L)).thenReturn(teacher);
        when(courseMapper.selectById(1L)).thenReturn(course);
        when(evaluationMapper.insert(any(TeacherEvaluation.class))).thenReturn(1);

        // When
        boolean result = evaluationService.submitEvaluation(evaluationDTO, 100L);

        // Then
        assertTrue(result);

        verify(evaluationMapper, times(1)).selectCount(any());
        verify(teacherMapper, times(1)).selectById(1L);
        verify(courseMapper, times(1)).selectById(1L);
        verify(evaluationMapper, times(1)).insert(any(TeacherEvaluation.class));
    }

    @Test
    @DisplayName("测试重复评价抛出异常")
    void testSubmitEvaluationDuplicate() {
        // Given
        when(evaluationMapper.selectCount(any())).thenReturn(1L);

        // When & Then
        assertThrows(BusinessException.class, () -> evaluationService.submitEvaluation(evaluationDTO, 100L));

        verify(evaluationMapper, times(1)).selectCount(any());
        verify(evaluationMapper, never()).insert(any(TeacherEvaluation.class));
    }

    @Test
    @DisplayName("测试评价不存在的教师")
    void testSubmitEvaluationTeacherNotFound() {
        // Given
        when(evaluationMapper.selectCount(any())).thenReturn(0L);
        when(teacherMapper.selectById(1L)).thenReturn(null);

        // When & Then
        assertThrows(BusinessException.class, () -> evaluationService.submitEvaluation(evaluationDTO, 100L));

        verify(teacherMapper, times(1)).selectById(1L);
        verify(evaluationMapper, never()).insert(any(TeacherEvaluation.class));
    }

    @Test
    @DisplayName("测试评价不存在的课程")
    void testSubmitEvaluationCourseNotFound() {
        // Given
        when(evaluationMapper.selectCount(any())).thenReturn(0L);
        when(teacherMapper.selectById(1L)).thenReturn(teacher);
        when(courseMapper.selectById(1L)).thenReturn(null);

        // When & Then
        assertThrows(BusinessException.class, () -> evaluationService.submitEvaluation(evaluationDTO, 100L));

        verify(courseMapper, times(1)).selectById(1L);
        verify(evaluationMapper, never()).insert(any(TeacherEvaluation.class));
    }

    @Test
    @DisplayName("测试分页查询教师评价列表")
    void testGetEvaluations() {
        // Given
        Page<TeacherEvaluation> page = new Page<>(1, 10);
        page.setRecords(Arrays.asList(evaluation));
        page.setTotal(1);

        when(evaluationMapper.selectPage(any(), any())).thenReturn(page);
        when(teacherMapper.selectById(1L)).thenReturn(teacher);
        when(courseMapper.selectById(1L)).thenReturn(course);

        // When
        Page<TeacherEvaluationVO> result = evaluationService.getEvaluations(new Page<>(1, 10), 1L, 1L, "2025-1");

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotal());
        assertEquals(1, result.getRecords().size());

        verify(evaluationMapper, times(1)).selectPage(any(), any());
    }

    @Test
    @DisplayName("测试查询教师平均评分")
    void testGetAverageScore() {
        // Given
        TeacherEvaluation evaluation2 = new TeacherEvaluation();
        evaluation2.setScore(4);
        evaluation2.setAttitudeScore(4);
        evaluation2.setContentScore(4);
        evaluation2.setMethodScore(4);

        when(evaluationMapper.selectList(any()))
                .thenReturn(Arrays.asList(evaluation, evaluation2));

        // When
        Map<String, Object> result = evaluationService.getAverageScore(1L, "2025-1");

        // Then
        assertNotNull(result);
        assertEquals(4.5, result.get("averageScore"));
        assertEquals(4.5, result.get("averageAttitudeScore"));
        assertEquals(4.5, result.get("averageContentScore"));
        assertEquals(4.5, result.get("averageMethodScore"));
        assertEquals(2, result.get("evaluationCount"));

        verify(evaluationMapper, times(1)).selectList(any());
    }

    @Test
    @DisplayName("测试查询无评价的教师平均评分")
    void testGetAverageScoreNoEvaluations() {
        // Given
        when(evaluationMapper.selectList(any())).thenReturn(Arrays.asList());

        // When
        Map<String, Object> result = evaluationService.getAverageScore(1L, "2025-1");

        // Then
        assertNotNull(result);
        assertEquals(0.0, result.get("averageScore"));
        assertEquals(0, result.get("evaluationCount"));

        verify(evaluationMapper, times(1)).selectList(any());
    }

    @Test
    @DisplayName("测试查询教师评价汇总")
    void testGetEvaluationSummary() {
        // Given
        TeacherEvaluation evaluation2 = new TeacherEvaluation();
        evaluation2.setScore(4);
        evaluation2.setAttitudeScore(4);
        evaluation2.setContentScore(4);
        evaluation2.setMethodScore(4);

        when(evaluationMapper.selectList(any()))
                .thenReturn(Arrays.asList(evaluation, evaluation2));

        // When
        Map<String, Object> result = evaluationService.getEvaluationSummary(1L);

        // Then
        assertNotNull(result);
        assertEquals(2, result.get("totalCount"));
        assertNotNull(result.get("scoreDistribution"));
        assertNotNull(result.get("latestAverage"));

        verify(evaluationMapper, times(2)).selectList(any());
    }

    @Test
    @DisplayName("测试删除评价")
    void testDeleteEvaluation() {
        // Given
        when(evaluationMapper.selectById(1L)).thenReturn(evaluation);
        when(evaluationMapper.deleteById(1L)).thenReturn(1);

        // When
        boolean result = evaluationService.deleteEvaluation(1L);

        // Then
        assertTrue(result);

        verify(evaluationMapper, times(1)).selectById(1L);
        verify(evaluationMapper, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("测试删除不存在的评价")
    void testDeleteEvaluationNotFound() {
        // Given
        when(evaluationMapper.selectById(999L)).thenReturn(null);

        // When & Then
        assertThrows(BusinessException.class, () -> evaluationService.deleteEvaluation(999L));

        verify(evaluationMapper, times(1)).selectById(999L);
        verify(evaluationMapper, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("测试检查是否已评价")
    void testHasEvaluated() {
        // Given
        when(evaluationMapper.selectCount(any())).thenReturn(1L);

        // When
        boolean result = evaluationService.hasEvaluated(100L, 1L, "2025-1");

        // Then
        assertTrue(result);

        verify(evaluationMapper, times(1)).selectCount(any());
    }

    @Test
    @DisplayName("测试检查未评价")
    void testHasNotEvaluated() {
        // Given
        when(evaluationMapper.selectCount(any())).thenReturn(0L);

        // When
        boolean result = evaluationService.hasEvaluated(100L, 1L, "2025-1");

        // Then
        assertFalse(result);

        verify(evaluationMapper, times(1)).selectCount(any());
    }
}
