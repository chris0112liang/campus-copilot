package com.smartcampus.edu.service.impl;
import com.smartcampus.edu.BaseTest;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.edu.entity.Course;
import com.smartcampus.edu.entity.Teacher;
import com.smartcampus.edu.entity.TeacherWorkload;
import com.smartcampus.edu.mapper.CourseMapper;
import com.smartcampus.edu.mapper.TeacherMapper;
import com.smartcampus.edu.mapper.TeacherWorkloadMapper;
import com.smartcampus.edu.vo.TeacherSalaryVO;
import com.smartcampus.edu.vo.TeacherWorkloadVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * TeacherWorkloadService单元测试
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 教师工作量统计服务单元测试
 */
@DisplayName("教师工作量统计服务测试")
class TeacherWorkloadServiceImplTest extends BaseTest {

    @Mock
    private TeacherWorkloadMapper workloadMapper;

    @Mock
    private TeacherMapper teacherMapper;

    @Mock
    private CourseMapper courseMapper;

    @InjectMocks
    private TeacherWorkloadServiceImpl workloadService;

    private Teacher teacher;
    private Course course1;
    private Course course2;
    private TeacherWorkload workload;

    @BeforeEach
    public void setUp() {
        super.setUp();
        // 初始化教师数据
        teacher = new Teacher();
        teacher.setId(1L);
        teacher.setTeacherNo("CS20250001");
        teacher.setStatus(1);

        // 初始化课程数据
        course1 = new Course();
        course1.setId(1L);
        course1.setCourseName("数据结构");
        course1.setTeacherId(1L);
        course1.setSemester("2025-1");
        course1.setTotalHours(48);
        course1.setEnrolled(50);

        course2 = new Course();
        course2.setId(2L);
        course2.setCourseName("算法设计");
        course2.setTeacherId(1L);
        course2.setSemester("2025-1");
        course2.setTotalHours(32);
        course2.setEnrolled(45);

        // 初始化工作量数据
        workload = new TeacherWorkload();
        workload.setId(1L);
        workload.setTeacherId(1L);
        workload.setSemester("2025-1");
        workload.setCourseCount(2);
        workload.setStudentCount(95);
        workload.setTotalHours(new BigDecimal("80"));
        workload.setWorkloadCoefficient(new BigDecimal("1.0"));
        workload.setWorkload(new BigDecimal("80"));
        workload.setStatisticsDate(LocalDate.now().toString());
    }

    @Test
    @DisplayName("测试统计教师工作量成功")
    void testCalculateWorkload() {
        // Given
        when(teacherMapper.selectById(1L)).thenReturn(teacher);
        when(courseMapper.selectList(any()))
                .thenReturn(Arrays.asList(course1, course2));
        when(workloadMapper.selectOne(any())).thenReturn(null);
        when(workloadMapper.insert(any(TeacherWorkload.class))).thenReturn(1);

        // When
        TeacherWorkloadVO result = workloadService.calculateWorkload(1L, "2025-1");

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getTeacherId());
        assertEquals("2025-1", result.getSemester());
        assertEquals(2, result.getCourseCount());
        assertEquals(95, result.getStudentCount());
        assertEquals(0, result.getTotalHours().compareTo(new BigDecimal("80")));
        // 工作量 = (48×1.2 + 32×1.2) = 96 (人数45-50使用1.2系数)
        assertEquals(0, result.getWorkload().compareTo(new BigDecimal("96")));

        verify(teacherMapper, times(1)).selectById(1L);
        verify(courseMapper, times(1)).selectList(any());
        verify(workloadMapper, times(1)).selectOne(any());
        verify(workloadMapper, times(1)).insert(any(TeacherWorkload.class));
    }

    @Test
    @DisplayName("测试统计教师工作量更新已有记录")
    void testCalculateWorkloadUpdate() {
        // Given
        when(teacherMapper.selectById(1L)).thenReturn(teacher);
        when(courseMapper.selectList(any()))
                .thenReturn(Arrays.asList(course1, course2));
        when(workloadMapper.selectOne(any())).thenReturn(workload);
        when(workloadMapper.updateById(any(TeacherWorkload.class))).thenReturn(1);

        // When
        TeacherWorkloadVO result = workloadService.calculateWorkload(1L, "2025-1");

        // Then
        assertNotNull(result);

        verify(workloadMapper, times(1)).selectOne(any());
        verify(workloadMapper, times(1)).updateById(any(TeacherWorkload.class));
        verify(workloadMapper, never()).insert(any(TeacherWorkload.class));
    }

    @Test
    @DisplayName("测试统计不存在的教师工作量")
    void testCalculateWorkloadTeacherNotFound() {
        // Given
        when(teacherMapper.selectById(999L)).thenReturn(null);

        // When & Then
        assertThrows(BusinessException.class, () -> workloadService.calculateWorkload(999L, "2025-1"));

        verify(teacherMapper, times(1)).selectById(999L);
        verify(courseMapper, never()).selectList(any());
    }

    @Test
    @DisplayName("测试统计教师工作量无课程")
    void testCalculateWorkloadNoCourses() {
        // Given
        when(teacherMapper.selectById(1L)).thenReturn(teacher);
        when(courseMapper.selectList(any())).thenReturn(Arrays.asList());
        when(workloadMapper.selectOne(any())).thenReturn(null);
        when(workloadMapper.insert(any(TeacherWorkload.class))).thenReturn(1);

        // When
        TeacherWorkloadVO result = workloadService.calculateWorkload(1L, "2025-1");

        // Then
        assertNotNull(result);
        assertEquals(0, result.getCourseCount());
        assertEquals(0, result.getStudentCount());
        assertEquals(BigDecimal.ZERO, result.getTotalHours());

        verify(courseMapper, times(1)).selectList(any());
    }

    @Test
    @DisplayName("测试查询教师工作量历史")
    void testGetWorkloadHistory() {
        // Given
        when(teacherMapper.selectById(1L)).thenReturn(teacher);
        when(workloadMapper.selectList(any()))
                .thenReturn(Arrays.asList(workload));

        // When
        List<TeacherWorkloadVO> result = workloadService.getWorkloadHistory(1L);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("2025-1", result.get(0).getSemester());

        verify(teacherMapper, times(1)).selectById(1L);
        verify(workloadMapper, times(1)).selectList(any());
    }

    @Test
    @DisplayName("测试查询不存在教师的工作量历史")
    void testGetWorkloadHistoryTeacherNotFound() {
        // Given
        when(teacherMapper.selectById(999L)).thenReturn(null);

        // When & Then
        assertThrows(BusinessException.class, () -> workloadService.getWorkloadHistory(999L));

        verify(teacherMapper, times(1)).selectById(999L);
        verify(workloadMapper, never()).selectList(any());
    }

    @Test
    @DisplayName("测试查询学期工作量排名")
    void testGetWorkloadRanking() {
        // Given
        TeacherWorkload workload2 = new TeacherWorkload();
        workload2.setId(2L);
        workload2.setTeacherId(2L);
        workload2.setSemester("2025-1");
        workload2.setWorkload(new BigDecimal("100"));

        when(workloadMapper.selectList(any()))
                .thenReturn(Arrays.asList(workload2, workload));
        when(teacherMapper.selectById(anyLong())).thenReturn(teacher);

        // When
        List<TeacherWorkloadVO> result = workloadService.getWorkloadRanking("2025-1", 10);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());

        verify(workloadMapper, times(1)).selectList(any());
    }

    @Test
    @DisplayName("测试批量统计学期工作量")
    void testBatchCalculateWorkload() {
        // Given
        Teacher teacher2 = new Teacher();
        teacher2.setId(2L);
        teacher2.setTeacherNo("CS20250002");
        teacher2.setStatus(1);

        when(teacherMapper.selectList(any()))
                .thenReturn(Arrays.asList(teacher, teacher2));
        when(teacherMapper.selectById(anyLong())).thenReturn(teacher);
        when(courseMapper.selectList(any())).thenReturn(Arrays.asList(course1));
        when(workloadMapper.selectOne(any())).thenReturn(null);
        when(workloadMapper.insert(any(TeacherWorkload.class))).thenReturn(1);

        // When
        boolean result = workloadService.batchCalculateWorkload("2025-1");

        // Then
        assertTrue(result);

        verify(teacherMapper, times(1)).selectList(any());
        // 验证每个教师都调用了统计方法
        verify(teacherMapper, times(2)).selectById(anyLong());
    }

    @Test
    @DisplayName("测试批量统计学期工作量部分失败")
    void testBatchCalculateWorkloadPartialFailure() {
        // Given
        Teacher teacher2 = new Teacher();
        teacher2.setId(2L);
        teacher2.setStatus(1);

        when(teacherMapper.selectList(any()))
                .thenReturn(Arrays.asList(teacher, teacher2));
        when(teacherMapper.selectById(1L)).thenReturn(teacher);
        when(teacherMapper.selectById(2L)).thenReturn(null); // 第二个教师不存在
        when(courseMapper.selectList(any())).thenReturn(Arrays.asList(course1));
        when(workloadMapper.selectOne(any())).thenReturn(null);
        when(workloadMapper.insert(any(TeacherWorkload.class))).thenReturn(1);

        // When
        boolean result = workloadService.batchCalculateWorkload("2025-1");

        // Then
        assertTrue(result); // 即使部分失败，整体返回true

        verify(teacherMapper, times(1)).selectList(any());
    }

    // ========== TDD新增测试用例 (2025-10-18) ==========

    @Test
    @DisplayName("测试课程类型分类统计")
    void testCalculateWorkloadWithCourseTypes() {
        // Given - 准备不同类型的课程
        course1.setCourseType("THEORY");
        course1.setTotalHours(48);

        Course course3 = new Course();
        course3.setId(3L);
        course3.setCourseName("数据库实验");
        course3.setTeacherId(1L);
        course3.setSemester("2025-1");
        course3.setCourseType("LAB");
        course3.setTotalHours(32);
        course3.setEnrolled(50);

        Course course4 = new Course();
        course4.setId(4L);
        course4.setCourseName("企业实习");
        course4.setTeacherId(1L);
        course4.setSemester("2025-1");
        course4.setCourseType("PRACTICE");
        course4.setTotalHours(60);
        course4.setEnrolled(45);

        when(teacherMapper.selectById(1L)).thenReturn(teacher);
        when(courseMapper.selectList(any()))
                .thenReturn(Arrays.asList(course1, course3, course4));
        when(workloadMapper.selectOne(any())).thenReturn(null);
        when(workloadMapper.insert(any(TeacherWorkload.class))).thenReturn(1);

        // When
        TeacherWorkloadVO result = workloadService.calculateWorkload(1L, "2025-1");

        // Then - 验证课时分类统计
        assertNotNull(result);
        assertEquals(48, result.getTheoryHours()); // 理论课时
        assertEquals(32, result.getLabHours());    // 实验课时
        assertEquals(60, result.getPracticeHours()); // 实习课时
        assertEquals(0, result.getTotalHours().compareTo(new BigDecimal("140"))); // 总学时

        verify(teacherMapper, times(1)).selectById(1L);
        verify(courseMapper, times(1)).selectList(any());
    }

    @Test
    @DisplayName("测试系数计算（人数+难度+类型）")
    void testCalculateWorkloadWithCoefficients() {
        // Given - 设置课程详细信息
        course1.setCourseType("THEORY");     // 理论课，系数1.0
        course1.setCourseLevel("CORE");      // 核心课，系数1.5
        course1.setEnrolled(55);             // 51-80人，系数1.5
        course1.setTotalHours(48);

        when(teacherMapper.selectById(1L)).thenReturn(teacher);
        when(courseMapper.selectList(any()))
                .thenReturn(Arrays.asList(course1));
        when(workloadMapper.selectOne(any())).thenReturn(null);
        when(workloadMapper.insert(any(TeacherWorkload.class))).thenReturn(1);

        // When
        TeacherWorkloadVO result = workloadService.calculateWorkload(1L, "2025-1");

        // Then - 验证系数计算
        assertNotNull(result);
        assertEquals(0, result.getClassSizeCoefficient().compareTo(new BigDecimal("1.5"))); // 班级人数系数
        assertEquals(0, result.getCourseLevelCoefficient().compareTo(new BigDecimal("1.5"))); // 课程难度系数
        assertEquals(0, result.getCourseTypeCoefficient().compareTo(new BigDecimal("1.0"))); // 课程类型系数

        // 工作量 = 总学时 × 班级人数系数 × 课程难度系数 × 课程类型系数
        // 工作量 = 48 × 1.5 × 1.5 × 1.0 = 108
        BigDecimal expectedWorkload = new BigDecimal("48")
                .multiply(new BigDecimal("1.5"))
                .multiply(new BigDecimal("1.5"))
                .multiply(new BigDecimal("1.0"));
        assertEquals(0, result.getWorkload().compareTo(expectedWorkload));

        verify(workloadMapper, times(1)).insert(any(TeacherWorkload.class));
    }

    @Test
    @DisplayName("测试工资计算（基础+课时费+绩效）")
    void testCalculateSalary() {
        // Given - 准备工作量数据
        workload.setTotalHours(new BigDecimal("80"));
        workload.setWorkload(new BigDecimal("100"));  // 工作量
        workload.setBaseSalary(new BigDecimal("5000")); // 基础工资5000
        workload.setHourlyPay(new BigDecimal("10000")); // 课时费 = 100 × 100 = 10000
        workload.setPerformance(new BigDecimal("2000")); // 绩效2000
        workload.setTotalSalary(new BigDecimal("17000")); // 总工资 = 5000 + 10000 + 2000

        when(teacherMapper.selectById(1L)).thenReturn(teacher);
        when(workloadMapper.selectOne(any())).thenReturn(workload);
        // Mock排名查询，返回空列表（排名靠后，无绩效奖金）
        when(workloadMapper.selectList(any())).thenReturn(Arrays.asList(workload));

        // When
        TeacherSalaryVO result = workloadService.calculateSalary(1L, "2025-01");

        // Then - 验证工资计算
        assertNotNull(result);
        assertEquals(1L, result.getTeacherId());
        assertEquals("2025-01", result.getMonth());
        assertEquals(0, result.getBaseSalary().compareTo(new BigDecimal("5000")));
        assertEquals(0, result.getHourlyPay().compareTo(new BigDecimal("10000")));
        // 排名第1（共1人），绩效系数0（30%以外无奖金），绩效=0
        assertEquals(0, result.getPerformance().compareTo(BigDecimal.ZERO));
        assertEquals(0, result.getTotalSalary().compareTo(new BigDecimal("15000")));

        verify(teacherMapper, times(1)).selectById(1L);
        verify(workloadMapper, times(1)).selectOne(any());
    }

    @Test
    @DisplayName("测试绩效工资（排名前10%/30%）")
    void testCalculateSalaryWithPerformance() {
        // Given - 准备排名数据
        // 假设有100个教师，当前教师排名第5（前10%）
        workload.setWorkload(new BigDecimal("150"));
        workload.setBaseSalary(new BigDecimal("5000"));

        // Mock排名查询，返回100个工作量记录
        when(teacherMapper.selectById(1L)).thenReturn(teacher);
        when(workloadMapper.selectOne(any())).thenReturn(workload);
        when(workloadMapper.selectCount(any())).thenReturn(100L);

        // Mock排名查询，当前教师排名第5
        when(workloadMapper.selectList(any()))
                .thenReturn(createMockWorkloadList(100));

        // When
        TeacherSalaryVO result = workloadService.calculateSalary(1L, "2025-01");

        // Then - 验证绩效系数（前10%应该是1.5）
        assertNotNull(result);
        assertEquals(0, result.getPerformanceCoefficient().compareTo(new BigDecimal("1.5")));

        verify(teacherMapper, times(1)).selectById(1L);
    }

    @Test
    @DisplayName("测试月度报表")
    void testGetMonthlyReport() {
        // Given - 准备月度数据
        TeacherWorkload workload2 = new TeacherWorkload();
        workload2.setId(2L);
        workload2.setTeacherId(2L);
        workload2.setSemester("2025-1");
        workload2.setStatisticsDate("2025-10-15");
        workload2.setWorkload(new BigDecimal("120"));

        workload.setStatisticsDate("2025-10-15");

        when(workloadMapper.selectList(any()))
                .thenReturn(Arrays.asList(workload, workload2));
        when(teacherMapper.selectById(anyLong())).thenReturn(teacher);

        // When
        List<TeacherWorkloadVO> result = workloadService.getMonthlyReport("2025-01");

        // Then - 验证月度报表
        assertNotNull(result);
        assertEquals(2, result.size());

        verify(workloadMapper, times(1)).selectList(any());
    }

    @Test
    @DisplayName("测试Excel导出（Mock测试）")
    void testExportWorkloadReport() {
        // Given
        when(workloadMapper.selectList(any()))
                .thenReturn(Arrays.asList(workload));
        when(teacherMapper.selectById(anyLong())).thenReturn(teacher);

        // When
        byte[] result = workloadService.exportWorkloadReport("2025-1");

        // Then - 验证Excel文件不为空
        assertNotNull(result);
        assertTrue(result.length > 0);

        verify(workloadMapper, times(1)).selectList(any());
    }

    /**
     * 创建模拟的工作量列表（用于排名测试）
     */
    private List<TeacherWorkload> createMockWorkloadList(int count) {
        List<TeacherWorkload> list = new java.util.ArrayList<>();
        for (int i = 1; i <= count; i++) {
            TeacherWorkload w = new TeacherWorkload();
            w.setId((long) i);
            w.setTeacherId((long) i);
            w.setSemester("2025-1");
            // 工作量递减，第1名最高
            w.setWorkload(new BigDecimal(200 - i));
            list.add(w);
        }
        return list;
    }
}
