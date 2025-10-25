package com.smartcampus.finance.service.impl;

import com.smartcampus.finance.BaseTest;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.finance.dto.TuitionStandardDTO;
import com.smartcampus.finance.entity.TuitionStandard;
import com.smartcampus.finance.mapper.TuitionStandardMapper;
import com.smartcampus.finance.vo.TuitionStandardVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 学费标准服务测试类
 *
 * 测试覆盖:
 * 1. 创建学费标准（成功、重复数据校验、总费用自动计算）
 * 2. 更新学费标准（成功、不存在、冲突检测）
 * 3. 删除学费标准（成功、不存在）
 * 4. 批量删除（成功、空列表）
 * 5. 查询学费标准（按ID、分页、启用列表、按条件）
 *
 * @author BaSui
 * @date 2025-10-09
 */
@DisplayName("学费标准服务测试")
class TuitionStandardServiceImplTest extends BaseTest {

    @Mock
    private TuitionStandardMapper tuitionStandardMapper;

    @InjectMocks
    private TuitionStandardServiceImpl tuitionStandardService;

    private TuitionStandardDTO testDTO;
    private TuitionStandard testEntity;

    @BeforeEach
    @Override
    public void setUp() {

        // 准备测试数据
        testDTO = new TuitionStandardDTO();
        testDTO.setMajorId(1L);
        testDTO.setMajorName("计算机科学与技术");
        testDTO.setGrade(2024);
        testDTO.setTuitionFee(new BigDecimal("5000.00"));
        testDTO.setAccommodationFee(new BigDecimal("1200.00"));
        testDTO.setBookFee(new BigDecimal("500.00"));
        testDTO.setInsuranceFee(new BigDecimal("100.00"));
        testDTO.setOtherFee(BigDecimal.ZERO);
        testDTO.setSemester(1);
        testDTO.setAcademicYear("2024-2025");
        testDTO.setStatus(1);
        testDTO.setRemark("测试学费标准");

        testEntity = new TuitionStandard();
        testEntity.setId(1L);
        testEntity.setMajorId(1L);
        testEntity.setMajorName("计算机科学与技术");
        testEntity.setGrade(2024);
        testEntity.setTuitionFee(new BigDecimal("5000.00"));
        testEntity.setAccommodationFee(new BigDecimal("1200.00"));
        testEntity.setBookFee(new BigDecimal("500.00"));
        testEntity.setInsuranceFee(new BigDecimal("100.00"));
        testEntity.setOtherFee(BigDecimal.ZERO);
        testEntity.setTotalFee(new BigDecimal("6800.00"));
        testEntity.setSemester(1);
        testEntity.setAcademicYear("2024-2025");
        testEntity.setStatus(1);
    }

    @Test
    @DisplayName("创建学费标准 - 成功")
    void testCreate_Success() {
        // 准备Mock数据 - 不存在重复记录
        when(tuitionStandardMapper.selectCount(any())).thenReturn(0L);
        when(tuitionStandardMapper.insert(any(TuitionStandard.class))).thenAnswer(invocation -> {
            TuitionStandard standard = invocation.getArgument(0);
            standard.setId(1L);
            return 1;
        });

        // 执行测试
        Long id = tuitionStandardService.create(testDTO);

        // 验证结果
        assertNotNull(id);
        assertEquals(1L, id);

        // 验证调用
        verify(tuitionStandardMapper, times(1)).selectCount(any());
        verify(tuitionStandardMapper, times(1)).insert(any(TuitionStandard.class));
    }

    @Test
    @DisplayName("创建学费标准 - 重复数据校验")
    void testCreate_DuplicateCheck() {
        // 准备Mock数据 - 存在重复记录
        when(tuitionStandardMapper.selectCount(any())).thenReturn(1L);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            tuitionStandardService.create(testDTO);
        });

        // 验证异常信息
        assertEquals("该专业、年级、学年、学期的学费标准已存在", exception.getMessage());

        // 验证没有调用insert
        verify(tuitionStandardMapper, never()).insert(any(TuitionStandard.class));
    }

    @Test
    @DisplayName("创建学费标准 - 总费用自动计算")
    void testCreate_TotalFeeCalculation() {
        // 准备Mock数据
        when(tuitionStandardMapper.selectCount(any())).thenReturn(0L);
        when(tuitionStandardMapper.insert(any(TuitionStandard.class))).thenAnswer(invocation -> {
            TuitionStandard standard = invocation.getArgument(0);
            // 验证总费用计算正确: 5000 + 1200 + 500 + 100 + 0 = 6800
            assertEquals(new BigDecimal("6800.00"), standard.getTotalFee());
            standard.setId(1L);
            return 1;
        });

        // 执行测试
        tuitionStandardService.create(testDTO);

        // 验证insert方法被调用
        verify(tuitionStandardMapper, times(1)).insert(any(TuitionStandard.class));
    }

    @Test
    @DisplayName("更新学费标准 - 成功")
    void testUpdate_Success() {
        // 准备Mock数据
        when(tuitionStandardMapper.selectById(1L)).thenReturn(testEntity);
        when(tuitionStandardMapper.selectCount(any())).thenReturn(0L);
        when(tuitionStandardMapper.updateById(any(TuitionStandard.class))).thenReturn(1);

        // 修改DTO数据
        testDTO.setTuitionFee(new BigDecimal("5500.00"));

        // 执行测试
        assertDoesNotThrow(() -> tuitionStandardService.update(1L, testDTO));

        // 验证调用
        verify(tuitionStandardMapper, times(1)).selectById(1L);
        verify(tuitionStandardMapper, times(1)).updateById(any(TuitionStandard.class));
    }

    @Test
    @DisplayName("更新学费标准 - 记录不存在")
    void testUpdate_NotFound() {
        // 准备Mock数据 - 记录不存在
        when(tuitionStandardMapper.selectById(1L)).thenReturn(null);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            tuitionStandardService.update(1L, testDTO);
        });

        // 验证异常信息
        assertEquals("学费标准不存在", exception.getMessage());

        // 验证没有调用updateById
        verify(tuitionStandardMapper, never()).updateById(any(TuitionStandard.class));
    }

    @Test
    @DisplayName("更新学费标准 - 冲突检测（排除当前记录）")
    void testUpdate_ConflictCheck() {
        // 准备Mock数据
        when(tuitionStandardMapper.selectById(1L)).thenReturn(testEntity);
        when(tuitionStandardMapper.selectCount(any())).thenReturn(1L); // 存在冲突记录

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            tuitionStandardService.update(1L, testDTO);
        });

        // 验证异常信息
        assertEquals("该专业、年级、学年、学期的学费标准已存在", exception.getMessage());

        // 验证没有调用updateById
        verify(tuitionStandardMapper, never()).updateById(any(TuitionStandard.class));
    }

    @Test
    @DisplayName("删除学费标准 - 成功")
    void testDelete_Success() {
        // 准备Mock数据
        when(tuitionStandardMapper.selectById(1L)).thenReturn(testEntity);
        when(tuitionStandardMapper.deleteById(1L)).thenReturn(1);

        // 执行测试
        assertDoesNotThrow(() -> tuitionStandardService.delete(1L));

        // 验证调用
        verify(tuitionStandardMapper, times(1)).selectById(1L);
        verify(tuitionStandardMapper, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("删除学费标准 - 记录不存在")
    void testDelete_NotFound() {
        // 准备Mock数据 - 记录不存在
        when(tuitionStandardMapper.selectById(1L)).thenReturn(null);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            tuitionStandardService.delete(1L);
        });

        // 验证异常信息
        assertEquals("学费标准不存在", exception.getMessage());

        // 验证没有调用deleteById
        verify(tuitionStandardMapper, never()).deleteById(any(Long.class));
    }

    @Test
    @DisplayName("批量删除学费标准 - 成功")
    @SuppressWarnings("deprecation")
    void testDeleteBatch_Success() {
        // 准备测试数据
        List<Long> ids = Arrays.asList(1L, 2L, 3L);

        // 准备Mock数据
        when(tuitionStandardMapper.deleteBatchIds(ids)).thenReturn(ids.size());

        // 执行测试
        assertDoesNotThrow(() -> tuitionStandardService.deleteBatch(ids));

        // 验证调用
        verify(tuitionStandardMapper, times(1)).deleteBatchIds(ids);
    }

    @Test
    @DisplayName("批量删除学费标准 - 空列表")
    @SuppressWarnings("deprecation")
    void testDeleteBatch_EmptyList() {
        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            tuitionStandardService.deleteBatch(new ArrayList<>());
        });

        // 验证异常信息
        assertEquals("删除的ID列表不能为空", exception.getMessage());

        // 验证没有调用deleteBatchIds
        verify(tuitionStandardMapper, never()).deleteBatchIds(any());
    }

    @Test
    @DisplayName("根据ID查询学费标准 - 成功")
    void testGetById_Success() {
        // 准备Mock数据
        when(tuitionStandardMapper.selectById(1L)).thenReturn(testEntity);

        // 执行测试
        TuitionStandardVO vo = tuitionStandardService.getById(1L);

        // 验证结果
        assertNotNull(vo);
        assertEquals(1L, vo.getId());
        assertEquals("计算机科学与技术", vo.getMajorName());
        assertEquals(2024, vo.getGrade());
        assertEquals(new BigDecimal("6800.00"), vo.getTotalFee());

        // 验证调用
        verify(tuitionStandardMapper, times(1)).selectById(1L);
    }

    @Test
    @DisplayName("根据ID查询学费标准 - 记录不存在")
    void testGetById_NotFound() {
        // 准备Mock数据 - 记录不存在
        when(tuitionStandardMapper.selectById(1L)).thenReturn(null);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            tuitionStandardService.getById(1L);
        });

        // 验证异常信息
        assertEquals("学费标准不存在", exception.getMessage());
    }

    @Test
    @DisplayName("分页查询学费标准 - 成功")
    void testPage_Success() {
        // 准备Mock数据
        Page<TuitionStandard> mockPage = new Page<>(1, 10);
        List<TuitionStandard> records = Arrays.asList(testEntity);
        mockPage.setRecords(records);
        mockPage.setTotal(1);

        when(tuitionStandardMapper.selectPage(any(), any()))
                .thenReturn(mockPage);

        // 执行测试
        Page<TuitionStandardVO> voPage = tuitionStandardService.page(
                1, 10, "计算机", 2024, "2024-2025", 1);

        // 验证结果
        assertNotNull(voPage);
        assertEquals(1, voPage.getTotal());
        assertEquals(1, voPage.getRecords().size());
        assertEquals("计算机科学与技术", voPage.getRecords().get(0).getMajorName());

        // 验证调用
        verify(tuitionStandardMapper, times(1)).selectPage(any(), any());
    }

    @Test
    @DisplayName("查询所有启用的学费标准 - 成功")
    void testListEnabled_Success() {
        // 准备Mock数据
        List<TuitionStandard> mockList = Arrays.asList(testEntity);
        when(tuitionStandardMapper.selectList(any())).thenReturn(mockList);

        // 执行测试
        List<TuitionStandardVO> voList = tuitionStandardService.listEnabled();

        // 验证结果
        assertNotNull(voList);
        assertEquals(1, voList.size());
        assertEquals("计算机科学与技术", voList.get(0).getMajorName());
        assertEquals(1, voList.get(0).getStatus());

        // 验证调用
        verify(tuitionStandardMapper, times(1)).selectList(any());
    }

    @Test
    @DisplayName("按条件查询学费标准 - 成功")
    void testGetByCondition_Success() {
        // 准备Mock数据
        when(tuitionStandardMapper.selectOne(any())).thenReturn(testEntity);

        // 执行测试
        TuitionStandardVO vo = tuitionStandardService.getByCondition(
                1L, 2024, "2024-2025", 1);

        // 验证结果
        assertNotNull(vo);
        assertEquals(1L, vo.getMajorId());
        assertEquals(2024, vo.getGrade());
        assertEquals("2024-2025", vo.getAcademicYear());
        assertEquals(1, vo.getSemester());

        // 验证调用
        verify(tuitionStandardMapper, times(1)).selectOne(any());
    }

    @Test
    @DisplayName("按条件查询学费标准 - 未找到")
    void testGetByCondition_NotFound() {
        // 准备Mock数据 - 未找到记录
        when(tuitionStandardMapper.selectOne(any())).thenReturn(null);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            tuitionStandardService.getByCondition(1L, 2024, "2024-2025", 1);
        });

        // 验证异常信息
        assertEquals("未找到符合条件的学费标准", exception.getMessage());
    }
}
