package com.smartcampus.edu.service.impl;
import com.smartcampus.edu.BaseTest;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.edu.dto.MajorDTO;
import com.smartcampus.edu.entity.Major;
import com.smartcampus.edu.mapper.MajorMapper;
import com.smartcampus.edu.vo.MajorVO;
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
 * 专业管理Service单元测试
 *
 * @author BaSui
 * @date 2025-10-10
 * @description 测试MajorServiceImpl的所有业务逻辑,目标覆盖率≥80%
 */
@DisplayName("专业管理Service单元测试")
class MajorServiceImplTest extends BaseTest {

    @Mock
    private MajorMapper majorMapper;

    @InjectMocks
    private MajorServiceImpl majorService;

    private Major testMajor;
    private MajorDTO testMajorDTO;

    @BeforeEach
    public void setUp() {
        super.setUp();
        // 准备测试数据
        testMajor = new Major();
        testMajor.setId(1L);
        testMajor.setMajorCode("CS2024");
        testMajor.setMajorName("计算机科学与技术");
        testMajor.setFaculty("计算机学院");
        testMajor.setDegreeType("工学学士");
        testMajor.setDuration(4);
        testMajor.setTotalCredits(160);
        testMajor.setRequiredCredits(120);
        testMajor.setElectiveCredits(40);
        testMajor.setStatus(1);
        testMajor.setSortOrder(1);

        testMajorDTO = new MajorDTO();
        testMajorDTO.setMajorCode("CS2024");
        testMajorDTO.setMajorName("计算机科学与技术");
        testMajorDTO.setFaculty("计算机学院");
        testMajorDTO.setDegreeType("工学学士");
        testMajorDTO.setDuration(4);
        testMajorDTO.setTotalCredits(160);
        testMajorDTO.setRequiredCredits(120);
        testMajorDTO.setElectiveCredits(40);
    }

    @Test
    @DisplayName("分页查询专业列表 - 无筛选条件")
    void testGetMajorPage_NoFilters() {
        // Given
        List<Major> majors = Arrays.asList(testMajor);
        Page<Major> majorPage = new Page<>(1, 10);
        majorPage.setRecords(majors);
        majorPage.setTotal(1);

        when(majorMapper.selectPage(any(), any()))
                .thenReturn(majorPage);

        // When
        Page<MajorVO> result = majorService.getMajorPage(1, 10, null, null, null);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getRecords()).hasSize(1);
        assertThat(result.getTotal()).isEqualTo(1);
        assertThat(result.getRecords().get(0).getMajorName()).isEqualTo("计算机科学与技术");
        assertThat(result.getRecords().get(0).getStatusText()).isEqualTo("启用");

        verify(majorMapper, times(1)).selectPage(any(), any());
    }

    @Test
    @DisplayName("分页查询专业列表 - 按专业名称筛选")
    void testGetMajorPage_WithMajorNameFilter() {
        // Given
        List<Major> majors = Arrays.asList(testMajor);
        Page<Major> majorPage = new Page<>(1, 10);
        majorPage.setRecords(majors);
        majorPage.setTotal(1);

        when(majorMapper.selectPage(any(), any()))
                .thenReturn(majorPage);

        // When
        Page<MajorVO> result = majorService.getMajorPage(1, 10, "计算机", null, null);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getRecords()).hasSize(1);
        verify(majorMapper, times(1)).selectPage(any(), any());
    }

    @Test
    @DisplayName("查询所有专业 - 无状态筛选")
    void testGetAllMajors_NoStatusFilter() {
        // Given
        List<Major> majors = Arrays.asList(testMajor);
        when(majorMapper.selectList(any())).thenReturn(majors);

        // When
        List<MajorVO> result = majorService.getAllMajors(null);

        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getMajorName()).isEqualTo("计算机科学与技术");
        verify(majorMapper, times(1)).selectList(any());
    }

    @Test
    @DisplayName("查询所有专业 - 仅查询启用状态")
    void testGetAllMajors_WithStatusFilter() {
        // Given
        List<Major> majors = Arrays.asList(testMajor);
        when(majorMapper.selectList(any())).thenReturn(majors);

        // When
        List<MajorVO> result = majorService.getAllMajors(1);

        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);
        verify(majorMapper, times(1)).selectList(any());
    }

    @Test
    @DisplayName("根据ID查询专业详情 - 成功")
    void testGetMajorById_Success() {
        // Given
        when(majorMapper.selectById(1L)).thenReturn(testMajor);

        // When
        MajorVO result = majorService.getMajorById(1L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getMajorName()).isEqualTo("计算机科学与技术");
        assertThat(result.getStatusText()).isEqualTo("启用");
        verify(majorMapper, times(1)).selectById(1L);
    }

    @Test
    @DisplayName("根据ID查询专业详情 - 专业不存在")
    void testGetMajorById_NotFound() {
        // Given
        when(majorMapper.selectById(999L)).thenReturn(null);

        // When & Then
        assertThatThrownBy(() -> majorService.getMajorById(999L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("专业不存在");

        verify(majorMapper, times(1)).selectById(999L);
    }

    @Test
    @DisplayName("根据专业编码查询 - 成功")
    void testGetMajorByCode_Success() {
        // Given
        when(majorMapper.selectOne(any())).thenReturn(testMajor);

        // When
        Major result = majorService.getMajorByCode("CS2024");

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getMajorCode()).isEqualTo("CS2024");
        verify(majorMapper, times(1)).selectOne(any());
    }

    @Test
    @DisplayName("创建专业 - 成功")
    void testCreateMajor_Success() {
        // Given
        when(majorMapper.selectOne(any())).thenReturn(null); // 编码不存在
        when(majorMapper.insert(any(Major.class))).thenReturn(1);

        // When
        boolean result = majorService.createMajor(testMajorDTO);

        // Then
        assertThat(result).isTrue();

        // 验证insert调用并捕获参数
        ArgumentCaptor<Major> majorCaptor = ArgumentCaptor.forClass(Major.class);
        verify(majorMapper, times(1)).insert(majorCaptor.capture());

        Major insertedMajor = majorCaptor.getValue();
        assertThat(insertedMajor.getMajorCode()).isEqualTo("CS2024");
        assertThat(insertedMajor.getMajorName()).isEqualTo("计算机科学与技术");
        assertThat(insertedMajor.getStatus()).isEqualTo(1); // 默认启用
        assertThat(insertedMajor.getSortOrder()).isEqualTo(0); // 默认排序
    }

    @Test
    @DisplayName("创建专业 - 编码已存在")
    void testCreateMajor_CodeAlreadyExists() {
        // Given
        when(majorMapper.selectOne(any())).thenReturn(testMajor); // 编码已存在

        // When & Then
        assertThatThrownBy(() -> majorService.createMajor(testMajorDTO))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("专业编码已存在");

        verify(majorMapper, never()).insert(any(Major.class));
    }

    @Test
    @DisplayName("更新专业 - 成功")
    void testUpdateMajor_Success() {
        // Given
        when(majorMapper.selectById(1L)).thenReturn(testMajor);
        when(majorMapper.selectOne(any())).thenReturn(null); // 编码不重复
        when(majorMapper.updateById(any(Major.class))).thenReturn(1);

        testMajorDTO.setMajorName("计算机科学与技术(更新)");

        // When
        boolean result = majorService.updateMajor(1L, testMajorDTO);

        // Then
        assertThat(result).isTrue();

        ArgumentCaptor<Major> majorCaptor = ArgumentCaptor.forClass(Major.class);
        verify(majorMapper, times(1)).updateById(majorCaptor.capture());

        Major updatedMajor = majorCaptor.getValue();
        assertThat(updatedMajor.getId()).isEqualTo(1L);
        assertThat(updatedMajor.getMajorName()).isEqualTo("计算机科学与技术(更新)");
    }

    @Test
    @DisplayName("更新专业 - 专业不存在")
    void testUpdateMajor_NotFound() {
        // Given
        when(majorMapper.selectById(999L)).thenReturn(null);

        // When & Then
        assertThatThrownBy(() -> majorService.updateMajor(999L, testMajorDTO))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("专业不存在");

        verify(majorMapper, never()).updateById(any(Major.class));
    }

    @Test
    @DisplayName("更新专业 - 编码与其他专业重复")
    void testUpdateMajor_CodeConflict() {
        // Given
        Major anotherMajor = new Major();
        anotherMajor.setId(2L);
        anotherMajor.setMajorCode("CS2024");

        when(majorMapper.selectById(1L)).thenReturn(testMajor);
        when(majorMapper.selectOne(any())).thenReturn(anotherMajor); // 编码被其他专业使用

        // When & Then
        assertThatThrownBy(() -> majorService.updateMajor(1L, testMajorDTO))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("专业编码已被使用");

        verify(majorMapper, never()).updateById(any(Major.class));
    }

    @Test
    @DisplayName("删除专业 - 成功")
    void testDeleteMajor_Success() {
        // Given
        when(majorMapper.selectById(1L)).thenReturn(testMajor);
        when(majorMapper.deleteById(1L)).thenReturn(1);

        // When
        boolean result = majorService.deleteMajor(1L);

        // Then
        assertThat(result).isTrue();
        verify(majorMapper, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("删除专业 - 专业不存在")
    void testDeleteMajor_NotFound() {
        // Given
        when(majorMapper.selectById(999L)).thenReturn(null);

        // When & Then
        assertThatThrownBy(() -> majorService.deleteMajor(999L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("专业不存在");

        verify(majorMapper, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("批量删除专业 - 成功")
    @SuppressWarnings("deprecation")
    void testBatchDeleteMajors_Success() {
        // Given
        List<Long> ids = Arrays.asList(1L, 2L, 3L);
        when(majorMapper.deleteBatchIds(ids)).thenReturn(ids.size());

        // When
        boolean result = majorService.batchDeleteMajors(ids);

        // Then
        assertThat(result).isTrue();
        verify(majorMapper, times(1)).deleteBatchIds(ids);
    }

    @Test
    @DisplayName("批量删除专业 - ID列表为空")
    @SuppressWarnings("deprecation")
    void testBatchDeleteMajors_EmptyList() {
        // Given
        List<Long> emptyIds = Arrays.asList();

        // When & Then
        assertThatThrownBy(() -> majorService.batchDeleteMajors(emptyIds))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("删除的专业ID列表不能为空");

        verify(majorMapper, never()).deleteBatchIds(anyList());
    }

    @Test
    @DisplayName("批量删除专业 - ID列表为null")
    @SuppressWarnings("deprecation")
    void testBatchDeleteMajors_NullList() {
        // When & Then
        assertThatThrownBy(() -> majorService.batchDeleteMajors(null))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("删除的专业ID列表不能为空");

        verify(majorMapper, never()).deleteBatchIds(anyList());
    }

    @Test
    @DisplayName("VO转换 - 状态文本正确")
    void testConvertToVO_StatusText() {
        // Given
        when(majorMapper.selectById(1L)).thenReturn(testMajor);

        // When - 启用状态
        testMajor.setStatus(1);
        MajorVO enabledVO = majorService.getMajorById(1L);

        // Then
        assertThat(enabledVO.getStatusText()).isEqualTo("启用");

        // When - 停用状态
        testMajor.setStatus(0);
        when(majorMapper.selectById(2L)).thenReturn(testMajor);
        MajorVO disabledVO = majorService.getMajorById(2L);

        // Then
        assertThat(disabledVO.getStatusText()).isEqualTo("停用");
    }
}
