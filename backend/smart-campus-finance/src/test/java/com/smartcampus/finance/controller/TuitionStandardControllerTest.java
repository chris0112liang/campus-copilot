package com.smartcampus.finance.controller;
import com.smartcampus.finance.BaseTest;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.finance.dto.TuitionStandardDTO;
import com.smartcampus.finance.service.TuitionStandardService;
import com.smartcampus.finance.vo.TuitionStandardVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 学费标准Controller测试类
 *
 * 测试覆盖:
 * 1. 创建学费标准（成功、重复创建、参数校验）
 * 2. 更新学费标准（成功、不存在）
 * 3. 删除学费标准（成功、不存在、已被引用）
 * 4. 批量删除学费标准（成功、部分失败）
 * 5. 查询学费标准详情（成功、不存在）
 * 6. 分页查询（成功、多条件筛选）
 * 7. 查询所有启用的学费标准（成功）
 * 8. 根据条件查询学费标准（成功、不存在）
 *
 * @author BaSui
 * @date 2025-10-10
 */
@DisplayName("学费标准Controller测试")
class TuitionStandardControllerTest extends BaseTest {

    @Mock
    private TuitionStandardService tuitionStandardService;

    @InjectMocks
    private TuitionStandardController tuitionStandardController;

    private TuitionStandardDTO testDTO;
    private TuitionStandardVO testVO;

    @BeforeEach
    public void setUp() {
        super.setUp();
        // 准备学费标准DTO
        testDTO = new TuitionStandardDTO();
        testDTO.setMajorId(1L);
        testDTO.setGrade(2024);
        testDTO.setAcademicYear("2024-2025");
        testDTO.setSemester(1);
        testDTO.setTuitionFee(new BigDecimal("8000.00"));
        testDTO.setAccommodationFee(new BigDecimal("800.00"));
        testDTO.setBookFee(new BigDecimal("500.00"));
        testDTO.setOtherFee(new BigDecimal("200.00"));
        testDTO.setStatus(1); // 启用

        // 准备学费标准VO
        testVO = new TuitionStandardVO();
        testVO.setId(1L);
        testVO.setMajorId(1L);
        testVO.setMajorName("计算机科学与技术");
        testVO.setGrade(2024);
        testVO.setAcademicYear("2024-2025");
        testVO.setSemester(1);
        testVO.setTuitionFee(new BigDecimal("8000.00"));
        testVO.setAccommodationFee(new BigDecimal("800.00"));
        testVO.setBookFee(new BigDecimal("500.00"));
        testVO.setOtherFee(new BigDecimal("200.00"));
        testVO.setTotalFee(new BigDecimal("9500.00"));
        testVO.setStatus(1);
        testVO.setStatusName("启用");
        testVO.setCreateTime(LocalDateTime.now());
    }

    @Test
    @DisplayName("创建学费标准 - 成功")
    void testCreate_Success() {
        // Mock行为
        when(tuitionStandardService.create(any())).thenReturn(1L);

        // 执行测试
        var result = tuitionStandardController.create(testDTO);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals(1L, result.getData());

        // 验证调用
        verify(tuitionStandardService, times(1)).create(any());
    }

    @Test
    @DisplayName("创建学费标准 - 重复创建")
    void testCreate_Duplicate() {
        // Mock行为 - 重复创建时抛异常
        when(tuitionStandardService.create(any()))
                .thenThrow(new BusinessException("该专业该年级该学年学期的学费标准已存在"));

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            tuitionStandardController.create(testDTO);
        });

        // 验证异常信息
        assertEquals("该专业该年级该学年学期的学费标准已存在", exception.getMessage());
    }

    @Test
    @DisplayName("创建学费标准 - 参数校验失败")
    void testCreate_ValidationFailed() {
        // Mock行为 - 参数校验失败时抛异常
        when(tuitionStandardService.create(any()))
                .thenThrow(new BusinessException("学费金额不能为负数"));

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            tuitionStandardController.create(testDTO);
        });

        // 验证异常信息
        assertEquals("学费金额不能为负数", exception.getMessage());
    }

    @Test
    @DisplayName("更新学费标准 - 成功")
    void testUpdate_Success() {
        // Mock行为
        doNothing().when(tuitionStandardService).update(eq(1L), any());

        // 执行测试
        var result = tuitionStandardController.update(1L, testDTO);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());

        // 验证调用
        verify(tuitionStandardService, times(1)).update(eq(1L), any());
    }

    @Test
    @DisplayName("更新学费标准 - 不存在")
    void testUpdate_NotFound() {
        // Mock行为 - 学费标准不存在时抛异常
        doThrow(new BusinessException("学费标准不存在")).when(tuitionStandardService).update(eq(999L), any());

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            tuitionStandardController.update(999L, testDTO);
        });

        // 验证异常信息
        assertEquals("学费标准不存在", exception.getMessage());
    }

    @Test
    @DisplayName("删除学费标准 - 成功")
    void testDelete_Success() {
        // Mock行为
        doNothing().when(tuitionStandardService).delete(1L);

        // 执行测试
        var result = tuitionStandardController.delete(1L);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());

        // 验证调用
        verify(tuitionStandardService, times(1)).delete(1L);
    }

    @Test
    @DisplayName("删除学费标准 - 不存在")
    void testDelete_NotFound() {
        // Mock行为 - 学费标准不存在时抛异常
        doThrow(new BusinessException("学费标准不存在")).when(tuitionStandardService).delete(999L);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            tuitionStandardController.delete(999L);
        });

        // 验证异常信息
        assertEquals("学费标准不存在", exception.getMessage());
    }

    @Test
    @DisplayName("删除学费标准 - 已被引用")
    void testDelete_InUse() {
        // Mock行为 - 学费标准已被引用时抛异常
        doThrow(new BusinessException("该学费标准已被引用，无法删除")).when(tuitionStandardService).delete(1L);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            tuitionStandardController.delete(1L);
        });

        // 验证异常信息
        assertEquals("该学费标准已被引用，无法删除", exception.getMessage());
    }

    @Test
    @DisplayName("批量删除学费标准 - 成功")
    void testDeleteBatch_Success() {
        // 准备测试数据
        List<Long> ids = Arrays.asList(1L, 2L, 3L);

        // Mock行为
        doNothing().when(tuitionStandardService).deleteBatch(ids);

        // 执行测试
        var result = tuitionStandardController.deleteBatch(ids);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());

        // 验证调用
        verify(tuitionStandardService, times(1)).deleteBatch(ids);
    }

    @Test
    @DisplayName("批量删除学费标准 - 部分失败")
    void testDeleteBatch_PartialFailure() {
        // 准备测试数据
        List<Long> ids = Arrays.asList(1L, 2L, 999L);

        // Mock行为 - 部分失败时抛异常
        doThrow(new BusinessException("部分学费标准删除失败")).when(tuitionStandardService).deleteBatch(ids);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            tuitionStandardController.deleteBatch(ids);
        });

        // 验证异常信息
        assertEquals("部分学费标准删除失败", exception.getMessage());
    }

    @Test
    @DisplayName("批量删除学费标准 - 空列表")
    void testDeleteBatch_EmptyList() {
        // 准备测试数据
        List<Long> ids = Arrays.asList();

        // Mock行为 - 空列表时抛异常
        doThrow(new BusinessException("ID列表不能为空")).when(tuitionStandardService).deleteBatch(ids);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            tuitionStandardController.deleteBatch(ids);
        });

        // 验证异常信息
        assertEquals("ID列表不能为空", exception.getMessage());
    }

    @Test
    @DisplayName("查询学费标准详情 - 成功")
    void testGetById_Success() {
        // Mock行为
        when(tuitionStandardService.getById(1L)).thenReturn(testVO);

        // 执行测试
        var result = tuitionStandardController.getById(1L);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals("计算机科学与技术", result.getData().getMajorName());
        assertEquals(2024, result.getData().getGrade());
        assertEquals(new BigDecimal("9500.00"), result.getData().getTotalFee());

        // 验证调用
        verify(tuitionStandardService, times(1)).getById(1L);
    }

    @Test
    @DisplayName("查询学费标准详情 - 不存在")
    void testGetById_NotFound() {
        // Mock行为 - 学费标准不存在时抛异常
        when(tuitionStandardService.getById(999L))
                .thenThrow(new BusinessException("学费标准不存在"));

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            tuitionStandardController.getById(999L);
        });

        // 验证异常信息
        assertEquals("学费标准不存在", exception.getMessage());
    }

    @Test
    @DisplayName("分页查询学费标准 - 成功")
    void testPage_Success() {
        // 准备Mock分页数据
        Page<TuitionStandardVO> mockPage = new Page<>(1, 10);
        mockPage.setRecords(Arrays.asList(testVO));
        mockPage.setTotal(1);

        // Mock行为
        when(tuitionStandardService.page(eq(1), eq(10), isNull(), isNull(), isNull(), isNull()))
                .thenReturn(mockPage);

        // 执行测试
        var result = tuitionStandardController.page(1, 10, null, null, null, null);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals(1, result.getData().getTotal());
        assertEquals(1, result.getData().getRecords().size());

        // 验证调用
        verify(tuitionStandardService, times(1)).page(eq(1), eq(10), isNull(), isNull(), isNull(), isNull());
    }

    @Test
    @DisplayName("分页查询学费标准 - 多条件筛选")
    void testPage_WithFilters() {
        // 准备Mock分页数据
        Page<TuitionStandardVO> mockPage = new Page<>(1, 10);
        mockPage.setRecords(Arrays.asList(testVO));
        mockPage.setTotal(1);

        // Mock行为
        when(tuitionStandardService.page(eq(1), eq(10), eq("计算机"), eq(2024), eq("2024-2025"), eq(1)))
                .thenReturn(mockPage);

        // 执行测试
        var result = tuitionStandardController.page(1, 10, "计算机", 2024, "2024-2025", 1);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals(1, result.getData().getTotal());

        // 验证调用
        verify(tuitionStandardService, times(1)).page(eq(1), eq(10), eq("计算机"), eq(2024), eq("2024-2025"), eq(1));
    }

    @Test
    @DisplayName("查询所有启用的学费标准 - 成功")
    void testListEnabled_Success() {
        // 准备测试数据
        List<TuitionStandardVO> enabledList = Arrays.asList(testVO);

        // Mock行为
        when(tuitionStandardService.listEnabled()).thenReturn(enabledList);

        // 执行测试
        var result = tuitionStandardController.listEnabled();

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals(1, result.getData().size());
        assertEquals(1, result.getData().get(0).getStatus()); // 启用状态

        // 验证调用
        verify(tuitionStandardService, times(1)).listEnabled();
    }

    @Test
    @DisplayName("查询所有启用的学费标准 - 无数据")
    void testListEnabled_NoData() {
        // Mock行为 - 返回空列表
        when(tuitionStandardService.listEnabled()).thenReturn(Arrays.asList());

        // 执行测试
        var result = tuitionStandardController.listEnabled();

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals(0, result.getData().size());

        // 验证调用
        verify(tuitionStandardService, times(1)).listEnabled();
    }

    @Test
    @DisplayName("根据条件查询学费标准 - 成功")
    void testGetByCondition_Success() {
        // 准备测试数据
        Long majorId = 1L;
        Integer grade = 2024;
        String academicYear = "2024-2025";
        Integer semester = 1;

        // Mock行为
        when(tuitionStandardService.getByCondition(majorId, grade, academicYear, semester))
                .thenReturn(testVO);

        // 执行测试
        var result = tuitionStandardController.getByCondition(majorId, grade, academicYear, semester);

        // 验证结果
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals("计算机科学与技术", result.getData().getMajorName());
        assertEquals(2024, result.getData().getGrade());
        assertEquals("2024-2025", result.getData().getAcademicYear());

        // 验证调用
        verify(tuitionStandardService, times(1)).getByCondition(majorId, grade, academicYear, semester);
    }

    @Test
    @DisplayName("根据条件查询学费标准 - 不存在")
    void testGetByCondition_NotFound() {
        // 准备测试数据
        Long majorId = 999L;
        Integer grade = 2024;
        String academicYear = "2024-2025";
        Integer semester = 1;

        // Mock行为 - 不存在时抛异常
        when(tuitionStandardService.getByCondition(majorId, grade, academicYear, semester))
                .thenThrow(new BusinessException("未找到符合条件的学费标准"));

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            tuitionStandardController.getByCondition(majorId, grade, academicYear, semester);
        });

        // 验证异常信息
        assertEquals("未找到符合条件的学费标准", exception.getMessage());
    }

    @Test
    @DisplayName("根据条件查询学费标准 - 参数不完整")
    void testGetByCondition_IncompleteParams() {
        // 准备测试数据 - 缺少必要参数
        Long majorId = null;
        Integer grade = 2024;
        String academicYear = "2024-2025";
        Integer semester = 1;

        // Mock行为 - 参数不完整时抛异常
        when(tuitionStandardService.getByCondition(majorId, grade, academicYear, semester))
                .thenThrow(new BusinessException("查询参数不完整"));

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            tuitionStandardController.getByCondition(majorId, grade, academicYear, semester);
        });

        // 验证异常信息
        assertEquals("查询参数不完整", exception.getMessage());
    }
}
