package com.smartcampus.edu.service.impl;
import com.smartcampus.edu.BaseTest;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.edu.dto.TeacherDTO;
import com.smartcampus.edu.dto.TeacherQueryDTO;
import com.smartcampus.edu.entity.Teacher;
import com.smartcampus.edu.mapper.TeacherMapper;
import com.smartcampus.edu.vo.TeacherVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * TeacherService单元测试
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 教师服务层单元测试，覆盖核心业务逻辑
 */
@DisplayName("教师服务测试")
class TeacherServiceImplTest extends BaseTest {

    @Mock
    private TeacherMapper teacherMapper;

    @InjectMocks
    private TeacherServiceImpl teacherService;

    private Teacher teacher;
    private TeacherDTO teacherDTO;

    @BeforeEach
    public void setUp() {
        super.setUp();
        // 初始化测试数据
        teacher = new Teacher();
        teacher.setId(1L);
        teacher.setUserId(100L);
        teacher.setTeacherNo("CS20250001");
        teacher.setDepartment("计算机科学系");
        teacher.setTitle(4); // 教授
        teacher.setQualification(3); // 博士
        teacher.setSpecialty("软件工程");
        teacher.setHireDate(LocalDate.of(2020, 9, 1));
        teacher.setStatus(1); // 在职
        teacher.setResearchDirection("人工智能");
        teacher.setOfficeLocation("教学楼A101");
        teacher.setOfficePhone("010-12345678");
        teacher.setEmail("teacher@example.com");
        teacher.setProfile("资深教授，从事AI研究20年");
        teacher.setCreateTime(LocalDateTime.now());
        teacher.setUpdateTime(LocalDateTime.now());

        teacherDTO = new TeacherDTO();
        teacherDTO.setUserId(100L);
        teacherDTO.setTeacherNo("CS20250001");
        teacherDTO.setDepartment("计算机科学系");
        teacherDTO.setTitle(4);
        teacherDTO.setQualification(3);
        teacherDTO.setSpecialty("软件工程");
        teacherDTO.setHireDate(LocalDate.of(2020, 9, 1));
        teacherDTO.setStatus(1);
        teacherDTO.setEmail("teacher@example.com");
    }

    @Test
    @DisplayName("测试分页查询教师列表")
    void testGetTeachers() {
        // Given
        Page<Teacher> page = new Page<>(1, 10);
        page.setRecords(Arrays.asList(teacher));
        page.setTotal(1);

        TeacherQueryDTO queryDTO = new TeacherQueryDTO();
        queryDTO.setDepartment("计算机科学系");

        when(teacherMapper.selectPage(any(), any()))
                .thenReturn(page);

        // When
        Page<TeacherVO> result = teacherService.getTeachers(new Page<>(1, 10), queryDTO);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotal());
        assertEquals(1, result.getRecords().size());
        assertEquals("CS20250001", result.getRecords().get(0).getTeacherNo());
        assertEquals("教授", result.getRecords().get(0).getTitleName());
        assertEquals("博士", result.getRecords().get(0).getQualificationName());
        assertEquals("在职", result.getRecords().get(0).getStatusName());

        verify(teacherMapper, times(1)).selectPage(any(), any());
    }

    @Test
    @DisplayName("测试根据ID查询教师详情")
    void testGetTeacherById() {
        // Given
        when(teacherMapper.selectById(1L)).thenReturn(teacher);

        // When
        TeacherVO result = teacherService.getTeacherById(1L);

        // Then
        assertNotNull(result);
        assertEquals("CS20250001", result.getTeacherNo());
        assertEquals("计算机科学系", result.getDepartment());
        assertEquals("教授", result.getTitleName());

        verify(teacherMapper, times(1)).selectById(1L);
    }

    @Test
    @DisplayName("测试查询不存在的教师抛出异常")
    void testGetTeacherByIdNotFound() {
        // Given
        when(teacherMapper.selectById(999L)).thenReturn(null);

        // When & Then
        assertThrows(BusinessException.class, () -> teacherService.getTeacherById(999L));

        verify(teacherMapper, times(1)).selectById(999L);
    }

    @Test
    @DisplayName("测试根据工号查询教师")
    void testGetTeacherByNo() {
        // Given
        when(teacherMapper.selectOne(any())).thenReturn(teacher);

        // When
        TeacherVO result = teacherService.getTeacherByNo("CS20250001");

        // Then
        assertNotNull(result);
        assertEquals("CS20250001", result.getTeacherNo());

        verify(teacherMapper, times(1)).selectOne(any());
    }

    @Test
    @DisplayName("测试根据用户ID查询教师")
    void testGetTeacherByUserId() {
        // Given
        when(teacherMapper.selectOne(any())).thenReturn(teacher);

        // When
        TeacherVO result = teacherService.getTeacherByUserId(100L);

        // Then
        assertNotNull(result);
        assertEquals(100L, result.getUserId());

        verify(teacherMapper, times(1)).selectOne(any());
    }

    @Test
    @DisplayName("测试创建教师成功")
    void testCreateTeacher() {
        // Given
        when(teacherMapper.selectCount(any())).thenReturn(0L);
        when(teacherMapper.insert(any(Teacher.class))).thenReturn(1);

        // When
        boolean result = teacherService.createTeacher(teacherDTO);

        // Then
        assertTrue(result);

        verify(teacherMapper, times(2)).selectCount(any());
        verify(teacherMapper, times(1)).insert(any(Teacher.class));
    }

    @Test
    @DisplayName("测试创建教师时用户ID已存在")
    void testCreateTeacherUserIdExists() {
        // Given
        when(teacherMapper.selectCount(any())).thenReturn(1L);

        // When & Then
        assertThrows(BusinessException.class, () -> teacherService.createTeacher(teacherDTO));

        verify(teacherMapper, times(1)).selectCount(any());
        verify(teacherMapper, never()).insert(any(Teacher.class));
    }

    @Test
    @DisplayName("测试创建教师时工号重复")
    void testCreateTeacherNoExists() {
        // Given
        when(teacherMapper.selectCount(any()))
                .thenReturn(0L)  // 第一次检查用户ID不存在
                .thenReturn(1L); // 第二次检查工号已存在

        // When & Then
        assertThrows(BusinessException.class, () -> teacherService.createTeacher(teacherDTO));

        verify(teacherMapper, times(2)).selectCount(any());
        verify(teacherMapper, never()).insert(any(Teacher.class));
    }

    @Test
    @DisplayName("测试更新教师成功")
    void testUpdateTeacher() {
        // Given
        when(teacherMapper.selectById(1L)).thenReturn(teacher);
        when(teacherMapper.selectCount(any())).thenReturn(0L);
        when(teacherMapper.updateById(any(Teacher.class))).thenReturn(1);

        // When
        boolean result = teacherService.updateTeacher(1L, teacherDTO);

        // Then
        assertTrue(result);

        verify(teacherMapper, times(1)).selectById(1L);
        verify(teacherMapper, times(1)).selectCount(any());
        verify(teacherMapper, times(1)).updateById(any(Teacher.class));
    }

    @Test
    @DisplayName("测试更新不存在的教师")
    void testUpdateTeacherNotFound() {
        // Given
        when(teacherMapper.selectById(999L)).thenReturn(null);

        // When & Then
        assertThrows(BusinessException.class, () -> teacherService.updateTeacher(999L, teacherDTO));

        verify(teacherMapper, times(1)).selectById(999L);
        verify(teacherMapper, never()).updateById(any(Teacher.class));
    }

    @Test
    @DisplayName("测试删除教师成功")
    void testDeleteTeacher() {
        // Given
        when(teacherMapper.selectById(1L)).thenReturn(teacher);
        when(teacherMapper.deleteById(1L)).thenReturn(1);

        // When
        boolean result = teacherService.deleteTeacher(1L);

        // Then
        assertTrue(result);

        verify(teacherMapper, times(1)).selectById(1L);
        verify(teacherMapper, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("测试批量删除教师")
    @SuppressWarnings("deprecation")
    void testDeleteTeachers() {
        // Given
        List<Long> ids = Arrays.asList(1L, 2L, 3L);
        when(teacherMapper.deleteBatchIds(ids)).thenReturn(3);

        // When
        boolean result = teacherService.deleteTeachers(ids);

        // Then
        assertTrue(result);

        verify(teacherMapper, times(1)).deleteBatchIds(ids);
    }

    @Test
    @DisplayName("测试生成教师工号")
    void testGenerateTeacherNo() {
        // Given
        when(teacherMapper.selectCount(any())).thenReturn(5L);

        // When
        String teacherNo = teacherService.generateTeacherNo("计算机科学系");

        // Then
        assertNotNull(teacherNo);
        assertTrue(teacherNo.startsWith("计算"));
        assertTrue(teacherNo.contains("2025"));
        assertTrue(teacherNo.endsWith("0006")); // count+1

        verify(teacherMapper, times(1)).selectCount(any());
    }

    @Test
    @DisplayName("测试查询所有在职教师")
    void testGetAllTeachers() {
        // Given
        when(teacherMapper.selectList(any()))
                .thenReturn(Arrays.asList(teacher));

        // When
        List<TeacherVO> result = teacherService.getAllTeachers();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("CS20250001", result.get(0).getTeacherNo());

        verify(teacherMapper, times(1)).selectList(any());
    }

    @Test
    @Disabled("MyBatis Plus Lambda缓存问题：单元测试环境无法正确初始化Lambda元数据")
    @DisplayName("测试按院系统计教师数量")
    void testCountTeachersByDepartment() {
        // Given
        Teacher teacher2 = new Teacher();
        teacher2.setDepartment("计算机科学系");

        when(teacherMapper.selectList(any()))
                .thenReturn(Arrays.asList(teacher, teacher2));

        // When
        List<Object> result = teacherService.countTeachersByDepartment();

        // Then
        assertNotNull(result);
        assertFalse(result.isEmpty());

        verify(teacherMapper, times(1)).selectList(any());
    }
}
