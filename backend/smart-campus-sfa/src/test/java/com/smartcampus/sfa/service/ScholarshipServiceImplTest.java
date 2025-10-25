package com.smartcampus.sfa.service;
import com.smartcampus.sfa.BaseTest;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.sfa.dto.ScholarshipCreateDTO;
import com.smartcampus.sfa.dto.ScholarshipQueryDTO;
import com.smartcampus.sfa.dto.ScholarshipUpdateDTO;
import com.smartcampus.sfa.entity.Scholarship;
import com.smartcampus.sfa.enums.ScholarshipLevel;
import com.smartcampus.sfa.enums.ScholarshipStatus;
import com.smartcampus.sfa.mapper.ScholarshipMapper;
import com.smartcampus.sfa.service.impl.ScholarshipServiceImpl;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 奖学金服务测试类 - TDD方式开发
 *
 * @author BaSui
 * @date 2025-10-17
 */
@DisplayName("奖学金服务测试")
class ScholarshipServiceImplTest extends BaseTest {

    @Mock
    private ScholarshipMapper scholarshipMapper;

    @InjectMocks
    private ScholarshipServiceImpl scholarshipService;

    private ScholarshipCreateDTO createDTO;
    private Scholarship scholarship;

    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        // 准备测试数据
        createDTO = new ScholarshipCreateDTO();
        createDTO.setName("国家奖学金");
        createDTO.setLevel(ScholarshipLevel.NATIONAL);
        createDTO.setAmount(new BigDecimal("8000"));
        createDTO.setAcademicYear("2024-2025");
        createDTO.setSemester("1");
        createDTO.setCriteria("成绩优异，综合测评排名前5%");
        createDTO.setGpaRequirement(new BigDecimal("3.8"));
        createDTO.setEvaluationRequirement(new BigDecimal("90"));
        createDTO.setQuota(10);
        createDTO.setApplicationStartTime(LocalDateTime.now());
        createDTO.setApplicationEndTime(LocalDateTime.now().plusDays(30));

        scholarship = new Scholarship();
        scholarship.setId(1L);
        scholarship.setName("国家奖学金");
        scholarship.setLevel(ScholarshipLevel.NATIONAL);
        scholarship.setAmount(new BigDecimal("8000"));
        scholarship.setAcademicYear("2024-2025");
        scholarship.setSemester("1");
        scholarship.setQuota(10);
        scholarship.setUsedQuota(0);
        scholarship.setStatus(ScholarshipStatus.ENABLED);
        scholarship.setCreateTime(LocalDateTime.now());
    }

    @Test
    @DisplayName("测试用例1: 创建奖学金 - 成功")
    void testCreateScholarship_Success() {
        // Given: 准备Mock数据，模拟MyBatis-Plus自动填充ID
        when(scholarshipMapper.insert(any(Scholarship.class))).thenAnswer(invocation -> {
            Scholarship s = invocation.getArgument(0);
            s.setId(1L); // 模拟自动填充ID
            return 1;
        });

        // When: 执行创建操作
        Long scholarshipId = scholarshipService.createScholarship(createDTO);

        // Then: 验证结果
        assertNotNull(scholarshipId, "创建的奖学金ID不应该为空");
        assertEquals(1L, scholarshipId);
        verify(scholarshipMapper, times(1)).insert(any(Scholarship.class));
    }

    @Test
    @DisplayName("测试用例2: 创建奖学金 - 名称为空抛出异常")
    void testCreateScholarship_NameIsNull_ThrowsException() {
        // Given: 名称为空
        createDTO.setName(null);

        // When & Then: 执行并验证异常
        assertThrows(BusinessException.class, () -> {
            scholarshipService.createScholarship(createDTO);
        }, "名称为空应该抛出BusinessException");

        verify(scholarshipMapper, never()).insert(any(Scholarship.class));
    }

    @Test
    @DisplayName("测试用例3: 创建奖学金 - 金额小于0抛出异常")
    void testCreateScholarship_AmountIsNegative_ThrowsException() {
        // Given: 金额小于0
        createDTO.setAmount(new BigDecimal("-100"));

        // When & Then: 执行并验证异常
        assertThrows(BusinessException.class, () -> {
            scholarshipService.createScholarship(createDTO);
        }, "金额小于0应该抛出BusinessException");

        verify(scholarshipMapper, never()).insert(any(Scholarship.class));
    }

    @Test
    @DisplayName("测试用例4: 创建奖学金 - 名额小于1抛出异常")
    void testCreateScholarship_QuotaIsInvalid_ThrowsException() {
        // Given: 名额小于1
        createDTO.setQuota(0);

        // When & Then: 执行并验证异常
        assertThrows(BusinessException.class, () -> {
            scholarshipService.createScholarship(createDTO);
        }, "名额小于1应该抛出BusinessException");

        verify(scholarshipMapper, never()).insert(any(Scholarship.class));
    }

    @Test
    @DisplayName("测试用例5: 根据ID查询奖学金 - 成功")
    void testGetScholarshipById_Success() {
        // Given: Mock查询结果
        when(scholarshipMapper.selectById(1L)).thenReturn(scholarship);

        // When: 执行查询
        Scholarship result = scholarshipService.getScholarshipById(1L);

        // Then: 验证结果
        assertNotNull(result, "查询结果不应该为空");
        assertEquals("国家奖学金", result.getName());
        assertEquals(ScholarshipLevel.NATIONAL, result.getLevel());
        verify(scholarshipMapper, times(1)).selectById(1L);
    }

    @Test
    @DisplayName("测试用例6: 根据ID查询奖学金 - ID不存在抛出异常")
    void testGetScholarshipById_NotFound_ThrowsException() {
        // Given: Mock返回null
        when(scholarshipMapper.selectById(999L)).thenReturn(null);

        // When & Then: 执行并验证异常
        assertThrows(BusinessException.class, () -> {
            scholarshipService.getScholarshipById(999L);
        }, "奖学金不存在应该抛出BusinessException");
    }

    @Test
    @DisplayName("测试用例7: 分页查询奖学金列表 - 成功")
    void testPageScholarships_Success() {
        // Given: 准备查询条件和Mock数据
        ScholarshipQueryDTO queryDTO = new ScholarshipQueryDTO();
        queryDTO.setAcademicYear("2024-2025");
        queryDTO.setStatus(ScholarshipStatus.ENABLED);

        Page<Scholarship> page = new Page<>(1, 10);
        page.setRecords(Arrays.asList(scholarship));
        page.setTotal(1);

        when(scholarshipMapper.selectPage(any(), any())).thenReturn(page);

        // When: 执行查询
        IPage<Scholarship> result = scholarshipService.pageScholarships(queryDTO, 1, 10);

        // Then: 验证结果
        assertNotNull(result, "查询结果不应该为空");
        assertEquals(1, result.getTotal());
        assertEquals(1, result.getRecords().size());
        verify(scholarshipMapper, times(1)).selectPage(any(), any());
    }

    @Test
    @DisplayName("测试用例8: 更新奖学金 - 成功")
    void testUpdateScholarship_Success() {
        // Given: 准备更新数据
        ScholarshipUpdateDTO updateDTO = new ScholarshipUpdateDTO();
        updateDTO.setId(1L);
        updateDTO.setName("国家奖学金（更新）");
        updateDTO.setAmount(new BigDecimal("8500"));

        when(scholarshipMapper.selectById(1L)).thenReturn(scholarship);
        when(scholarshipMapper.updateById(any(Scholarship.class))).thenReturn(1);

        // When: 执行更新
        scholarshipService.updateScholarship(updateDTO);

        // Then: 验证
        verify(scholarshipMapper, times(1)).selectById(1L);
        verify(scholarshipMapper, times(1)).updateById(any(Scholarship.class));
    }

    @Test
    @DisplayName("测试用例9: 启用奖学金 - 成功")
    void testEnableScholarship_Success() {
        // Given: Mock数据
        scholarship.setStatus(ScholarshipStatus.DISABLED);
        when(scholarshipMapper.selectById(1L)).thenReturn(scholarship);
        when(scholarshipMapper.updateById(any(Scholarship.class))).thenReturn(1);

        // When: 执行启用
        scholarshipService.enableScholarship(1L);

        // Then: 验证状态变更
        verify(scholarshipMapper, times(1)).selectById(1L);
        verify(scholarshipMapper, times(1)).updateById((Scholarship) argThat(s ->
                ((Scholarship)s).getStatus() == ScholarshipStatus.ENABLED
        ));
    }

    @Test
    @DisplayName("测试用例10: 禁用奖学金 - 成功")
    void testDisableScholarship_Success() {
        // Given: Mock数据
        when(scholarshipMapper.selectById(1L)).thenReturn(scholarship);
        when(scholarshipMapper.updateById(any(Scholarship.class))).thenReturn(1);

        // When: 执行禁用
        scholarshipService.disableScholarship(1L);

        // Then: 验证状态变更
        verify(scholarshipMapper, times(1)).selectById(1L);
        verify(scholarshipMapper, times(1)).updateById((Scholarship) argThat(s ->
                ((Scholarship)s).getStatus() == ScholarshipStatus.DISABLED
        ));
    }

    @Test
    @DisplayName("测试用例11: 删除奖学金 - 成功")
    void testDeleteScholarship_Success() {
        // Given: Mock数据
        when(scholarshipMapper.selectById(1L)).thenReturn(scholarship);
        when(scholarshipMapper.deleteById(1L)).thenReturn(1);

        // When: 执行删除
        scholarshipService.deleteScholarship(1L);

        // Then: 验证
        verify(scholarshipMapper, times(1)).selectById(1L);
        verify(scholarshipMapper, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("测试用例12: 删除奖学金 - 有学生已申请不允许删除")
    void testDeleteScholarship_HasApplications_ThrowsException() {
        // Given: 已有学生申请
        scholarship.setUsedQuota(5);
        when(scholarshipMapper.selectById(1L)).thenReturn(scholarship);

        // When & Then: 执行并验证异常
        assertThrows(BusinessException.class, () -> {
            scholarshipService.deleteScholarship(1L);
        }, "已有学生申请的奖学金不允许删除");

        verify(scholarshipMapper, never()).deleteById(1L);
    }

    @Test
    @DisplayName("测试用例13: 查询所有启用的奖学金 - 成功")
    void testListEnabledScholarships_Success() {
        // Given: Mock数据
        List<Scholarship> scholarships = Arrays.asList(scholarship);
        when(scholarshipMapper.selectList(any())).thenReturn(scholarships);

        // When: 执行查询
        List<Scholarship> result = scholarshipService.listEnabledScholarships("2024-2025", "1");

        // Then: 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(ScholarshipStatus.ENABLED, result.get(0).getStatus());
        verify(scholarshipMapper, times(1)).selectList(any());
    }

    @Test
    @DisplayName("测试用例14: 检查奖学金是否可申请 - 未到申请时间")
    void testCheckScholarshipApplicable_NotStarted_ReturnsFalse() {
        // Given: 申请时间未开始
        scholarship.setApplicationStartTime(LocalDateTime.now().plusDays(1));
        scholarship.setApplicationEndTime(LocalDateTime.now().plusDays(30));

        // When: 检查是否可申请
        boolean result = scholarshipService.isScholarshipApplicable(scholarship);

        // Then: 验证结果
        assertFalse(result, "未到申请时间应返回false");
    }

    @Test
    @DisplayName("测试用例15: 检查奖学金是否可申请 - 申请时间已结束")
    void testCheckScholarshipApplicable_Ended_ReturnsFalse() {
        // Given: 申请时间已结束
        scholarship.setApplicationStartTime(LocalDateTime.now().minusDays(30));
        scholarship.setApplicationEndTime(LocalDateTime.now().minusDays(1));

        // When: 检查是否可申请
        boolean result = scholarshipService.isScholarshipApplicable(scholarship);

        // Then: 验证结果
        assertFalse(result, "申请时间已结束应返回false");
    }
}
