package com.smartcampus.edu.service.impl;
import com.smartcampus.edu.BaseTest;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.edu.dto.ClassDTO;
import com.smartcampus.edu.entity.Class;
import com.smartcampus.edu.entity.Major;
import com.smartcampus.edu.mapper.ClassMapper;
import com.smartcampus.edu.mapper.MajorMapper;
import com.smartcampus.edu.vo.ClassVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 班级管理Service单元测试
 *
 * @author BaSui
 * @date 2025-10-10
 * @description 测试ClassServiceImpl的所有业务逻辑,目标覆盖率≥80%
 */
@DisplayName("班级管理Service单元测试")
class ClassServiceImplTest extends BaseTest {

    @Mock
    private ClassMapper classMapper;

    @Mock
    private MajorMapper majorMapper;

    @InjectMocks
    private ClassServiceImpl classService;

    private Class testClass;
    private ClassDTO testClassDTO;
    private Major testMajor;

    @BeforeEach
    public void setUp() {
        super.setUp();
        // 准备测试专业数据
        testMajor = new Major();
        testMajor.setId(1L);
        testMajor.setMajorCode("CS2024");
        testMajor.setMajorName("计算机科学与技术");

        // 准备测试班级数据
        testClass = new Class();
        testClass.setId(1L);
        testClass.setClassName("计算机2021级1班");
        testClass.setClassCode("CS2021-01");
        testClass.setMajorId(1L);
        testClass.setGrade(2021);
        testClass.setAdvisorId(10L);
        testClass.setStudentCount(0);
        testClass.setMaxCapacity(50);
        testClass.setClassroom("教学楼A-301");
        testClass.setStatus(1);
        testClass.setSortOrder(1);

        testClassDTO = new ClassDTO();
        testClassDTO.setClassName("计算机2021级1班");
        testClassDTO.setClassCode("CS2021-01");
        testClassDTO.setMajorId(1L);
        testClassDTO.setGrade(2021);
        testClassDTO.setAdvisorId(10L);
        testClassDTO.setMaxCapacity(50);
        testClassDTO.setClassroom("教学楼A-301");
    }

    @Test
    @DisplayName("分页查询班级列表 - 无筛选条件")
    void testGetClassPage_NoFilters() {
        // Given
        List<Class> classes = Arrays.asList(testClass);
        Page<Class> classPage = new Page<>(1, 10);
        classPage.setRecords(classes);
        classPage.setTotal(1);

        when(classMapper.selectPage(any(), any()))
                .thenReturn(classPage);
        when(majorMapper.selectById(1L)).thenReturn(testMajor);

        // When
        Page<ClassVO> result = classService.getClassPage(1, 10, null, null, null, null);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getRecords()).hasSize(1);
        assertThat(result.getTotal()).isEqualTo(1);
        assertThat(result.getRecords().get(0).getClassName()).isEqualTo("计算机2021级1班");
        assertThat(result.getRecords().get(0).getMajorName()).isEqualTo("计算机科学与技术");
        assertThat(result.getRecords().get(0).getStatusText()).isEqualTo("启用");

        verify(classMapper, times(1)).selectPage(any(), any());
    }

    @Test
    @DisplayName("分页查询班级列表 - 按年级筛选")
    void testGetClassPage_WithGradeFilter() {
        // Given
        List<Class> classes = Arrays.asList(testClass);
        Page<Class> classPage = new Page<>(1, 10);
        classPage.setRecords(classes);
        classPage.setTotal(1);

        when(classMapper.selectPage(any(), any()))
                .thenReturn(classPage);
        when(majorMapper.selectById(1L)).thenReturn(testMajor);

        // When
        Page<ClassVO> result = classService.getClassPage(1, 10, null, null, 2021, null);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getRecords()).hasSize(1);
        verify(classMapper, times(1)).selectPage(any(), any());
    }

    @Test
    @DisplayName("查询所有班级 - 无状态筛选")
    void testGetAllClasses_NoStatusFilter() {
        // Given
        List<Class> classes = Arrays.asList(testClass);
        when(classMapper.selectList(any())).thenReturn(classes);
        when(majorMapper.selectById(1L)).thenReturn(testMajor);

        // When
        List<ClassVO> result = classService.getAllClasses(null);

        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getClassName()).isEqualTo("计算机2021级1班");
        verify(classMapper, times(1)).selectList(any());
    }

    @Test
    @DisplayName("根据ID查询班级详情 - 成功")
    void testGetClassById_Success() {
        // Given
        when(classMapper.selectById(1L)).thenReturn(testClass);
        when(majorMapper.selectById(1L)).thenReturn(testMajor);

        // When
        ClassVO result = classService.getClassById(1L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getClassName()).isEqualTo("计算机2021级1班");
        assertThat(result.getMajorName()).isEqualTo("计算机科学与技术");
        assertThat(result.getStatusText()).isEqualTo("启用");
        verify(classMapper, times(1)).selectById(1L);
    }

    @Test
    @DisplayName("根据ID查询班级详情 - 班级不存在")
    void testGetClassById_NotFound() {
        // Given
        when(classMapper.selectById(999L)).thenReturn(null);

        // When & Then
        assertThatThrownBy(() -> classService.getClassById(999L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("班级不存在");

        verify(classMapper, times(1)).selectById(999L);
    }

    @Test
    @DisplayName("根据班级编码查询 - 成功")
    void testGetClassByCode_Success() {
        // Given
        when(classMapper.selectOne(any())).thenReturn(testClass);

        // When
        Class result = classService.getClassByCode("CS2021-01");

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getClassCode()).isEqualTo("CS2021-01");
        verify(classMapper, times(1)).selectOne(any());
    }

    @Test
    @DisplayName("创建班级 - 成功")
    void testCreateClass_Success() {
        // Given
        when(classMapper.selectOne(any())).thenReturn(null); // 编码不存在
        when(majorMapper.selectById(1L)).thenReturn(testMajor); // 专业存在
        when(classMapper.insert(any(Class.class))).thenReturn(1);

        // When
        boolean result = classService.createClass(testClassDTO);

        // Then
        assertThat(result).isTrue();

        ArgumentCaptor<Class> classCaptor = ArgumentCaptor.forClass(Class.class);
        verify(classMapper, times(1)).insert(classCaptor.capture());

        Class insertedClass = classCaptor.getValue();
        assertThat(insertedClass.getClassCode()).isEqualTo("CS2021-01");
        assertThat(insertedClass.getClassName()).isEqualTo("计算机2021级1班");
        assertThat(insertedClass.getStatus()).isEqualTo(1); // 默认启用
        assertThat(insertedClass.getSortOrder()).isEqualTo(0); // 默认排序
        assertThat(insertedClass.getStudentCount()).isEqualTo(0); // 默认学生数0
        assertThat(insertedClass.getMaxCapacity()).isEqualTo(50); // 默认容量50
    }

    @Test
    @DisplayName("创建班级 - 编码已存在")
    void testCreateClass_CodeAlreadyExists() {
        // Given
        when(classMapper.selectOne(any())).thenReturn(testClass);

        // When & Then
        assertThatThrownBy(() -> classService.createClass(testClassDTO))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("班级编码已存在");

        verify(classMapper, never()).insert(any(Class.class));
    }

    @Test
    @DisplayName("创建班级 - 专业不存在")
    void testCreateClass_MajorNotFound() {
        // Given
        when(classMapper.selectOne(any())).thenReturn(null);
        when(majorMapper.selectById(1L)).thenReturn(null); // 专业不存在

        // When & Then
        assertThatThrownBy(() -> classService.createClass(testClassDTO))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("专业不存在");

        verify(classMapper, never()).insert(any(Class.class));
    }

    @Test
    @DisplayName("更新班级 - 成功")
    void testUpdateClass_Success() {
        // Given
        when(classMapper.selectById(1L)).thenReturn(testClass);
        when(classMapper.selectOne(any())).thenReturn(null); // 编码不重复
        when(majorMapper.selectById(1L)).thenReturn(testMajor);
        when(classMapper.updateById(any(Class.class))).thenReturn(1);

        testClassDTO.setClassName("计算机2021级1班(更新)");

        // When
        boolean result = classService.updateClass(1L, testClassDTO);

        // Then
        assertThat(result).isTrue();

        ArgumentCaptor<Class> classCaptor = ArgumentCaptor.forClass(Class.class);
        verify(classMapper, times(1)).updateById(classCaptor.capture());

        Class updatedClass = classCaptor.getValue();
        assertThat(updatedClass.getId()).isEqualTo(1L);
        assertThat(updatedClass.getClassName()).isEqualTo("计算机2021级1班(更新)");
    }

    @Test
    @DisplayName("更新班级 - 班级不存在")
    void testUpdateClass_NotFound() {
        // Given
        when(classMapper.selectById(999L)).thenReturn(null);

        // When & Then
        assertThatThrownBy(() -> classService.updateClass(999L, testClassDTO))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("班级不存在");

        verify(classMapper, never()).updateById(any(Class.class));
    }

    @Test
    @DisplayName("更新班级 - 编码与其他班级重复")
    void testUpdateClass_CodeConflict() {
        // Given
        Class anotherClass = new Class();
        anotherClass.setId(2L);
        anotherClass.setClassCode("CS2021-01");

        when(classMapper.selectById(1L)).thenReturn(testClass);
        when(classMapper.selectOne(any())).thenReturn(anotherClass);

        // When & Then
        assertThatThrownBy(() -> classService.updateClass(1L, testClassDTO))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("班级编码已被使用");

        verify(classMapper, never()).updateById(any(Class.class));
    }

    @Test
    @DisplayName("删除班级 - 成功")
    void testDeleteClass_Success() {
        // Given
        when(classMapper.selectById(1L)).thenReturn(testClass);
        when(classMapper.deleteById(1L)).thenReturn(1);

        // When
        boolean result = classService.deleteClass(1L);

        // Then
        assertThat(result).isTrue();
        verify(classMapper, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("删除班级 - 班级不存在")
    void testDeleteClass_NotFound() {
        // Given
        when(classMapper.selectById(999L)).thenReturn(null);

        // When & Then
        assertThatThrownBy(() -> classService.deleteClass(999L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("班级不存在");

        verify(classMapper, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("批量删除班级 - 成功")
    @SuppressWarnings("unchecked") // MyBatis-Plus LambdaQueryWrapper 类型擦除
    void testBatchDeleteClasses_Success() {
        // Given
        List<Long> ids = Arrays.asList(1L, 2L, 3L);
        when(classMapper.delete(any(LambdaQueryWrapper.class))).thenReturn(3);

        // When
        boolean result = classService.batchDeleteClasses(ids);

        // Then
        assertThat(result).isTrue();
        verify(classMapper, times(1)).delete(any(LambdaQueryWrapper.class));
    }

    @Test
    @DisplayName("批量删除班级 - ID列表为空")
    void testBatchDeleteClasses_EmptyList() {
        // Given
        List<Long> emptyIds = Arrays.asList();

        // When & Then
        assertThatThrownBy(() -> classService.batchDeleteClasses(emptyIds))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("删除的班级ID列表不能为空");

        verify(classMapper, never()).deleteById(any());
    }

    @Test
    @DisplayName("查询指定专业下的所有班级 - 成功")
    void testGetClassesByMajorId_Success() {
        // Given
        List<Class> classes = Arrays.asList(testClass);
        when(majorMapper.selectById(1L)).thenReturn(testMajor);
        when(classMapper.selectList(any())).thenReturn(classes);

        // When
        List<ClassVO> result = classService.getClassesByMajorId(1L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getMajorName()).isEqualTo("计算机科学与技术");
        verify(majorMapper, times(2)).selectById(1L); // 1次检查专业存在 + 1次查询专业名称
        verify(classMapper, times(1)).selectList(any());
    }

    @Test
    @DisplayName("查询指定专业下的所有班级 - 专业不存在")
    void testGetClassesByMajorId_MajorNotFound() {
        // Given
        when(majorMapper.selectById(999L)).thenReturn(null);

        // When & Then
        assertThatThrownBy(() -> classService.getClassesByMajorId(999L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("专业不存在");

        verify(classMapper, never()).selectList(any());
    }

    @Test
    @DisplayName("VO转换 - 状态文本正确")
    void testConvertToVO_StatusText() {
        // Given
        when(classMapper.selectById(1L)).thenReturn(testClass);
        when(majorMapper.selectById(1L)).thenReturn(testMajor);

        // When - 启用状态
        testClass.setStatus(1);
        ClassVO enabledVO = classService.getClassById(1L);

        // Then
        assertThat(enabledVO.getStatusText()).isEqualTo("启用");

        // When - 停用状态
        testClass.setStatus(0);
        when(classMapper.selectById(2L)).thenReturn(testClass);
        when(majorMapper.selectById(1L)).thenReturn(testMajor);
        ClassVO disabledVO = classService.getClassById(2L);

        // Then
        assertThat(disabledVO.getStatusText()).isEqualTo("停用");
    }
}
