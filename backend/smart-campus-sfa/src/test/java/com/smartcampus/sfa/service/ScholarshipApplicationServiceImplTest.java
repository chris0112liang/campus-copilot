package com.smartcampus.sfa.service;
import com.smartcampus.sfa.BaseTest;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.sfa.dto.ScholarshipApplicationCreateDTO;
import com.smartcampus.sfa.dto.ScholarshipApplicationQueryDTO;
import com.smartcampus.sfa.entity.Scholarship;
import com.smartcampus.sfa.entity.ScholarshipApplication;
import com.smartcampus.sfa.enums.ApplicationStatus;
import com.smartcampus.sfa.enums.ScholarshipLevel;
import com.smartcampus.sfa.enums.ScholarshipStatus;
import com.smartcampus.sfa.mapper.ScholarshipApplicationMapper;
import com.smartcampus.sfa.mapper.ScholarshipMapper;
import com.smartcampus.sfa.service.impl.ScholarshipApplicationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 奖学金申请服务测试类 - TDD方式开发
 *
 * @author BaSui
 * @date 2025-10-17
 */
@DisplayName("奖学金申请服务测试")
class ScholarshipApplicationServiceImplTest extends BaseTest {

    @Mock
    private ScholarshipApplicationMapper applicationMapper;

    @Mock
    private ScholarshipMapper scholarshipMapper;

    @Mock
    private ScholarshipService scholarshipService;

    @InjectMocks
    private ScholarshipApplicationServiceImpl applicationService;

    private ScholarshipApplicationCreateDTO createDTO;
    private Scholarship scholarship;
    private ScholarshipApplication application;

    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        // 准备奖学金数据
        scholarship = new Scholarship();
        scholarship.setId(1L);
        scholarship.setName("国家奖学金");
        scholarship.setLevel(ScholarshipLevel.NATIONAL);
        scholarship.setAmount(new BigDecimal("8000"));
        scholarship.setAcademicYear("2024-2025");
        scholarship.setSemester("1");
        scholarship.setQuota(10);
        scholarship.setUsedQuota(5);
        scholarship.setStatus(ScholarshipStatus.ENABLED);
        scholarship.setGpaRequirement(new BigDecimal("3.8"));
        scholarship.setEvaluationRequirement(new BigDecimal("90"));
        scholarship.setApplicationStartTime(LocalDateTime.now().minusDays(1));
        scholarship.setApplicationEndTime(LocalDateTime.now().plusDays(30));

        // 准备申请数据
        createDTO = new ScholarshipApplicationCreateDTO();
        createDTO.setScholarshipId(1L);
        createDTO.setStudentId(1001L);
        createDTO.setStudentName("张三");
        createDTO.setStudentNo("2024001");
        createDTO.setMajorId(101L);
        createDTO.setMajorName("计算机科学与技术");
        createDTO.setClassId(1001L);
        createDTO.setClassName("计科2401班");
        createDTO.setGpa(new BigDecimal("3.9"));
        createDTO.setEvaluationScore(new BigDecimal("92"));
        createDTO.setGradeRank(3);
        createDTO.setClassTotalCount(50);
        createDTO.setReason("成绩优异，积极参加学校活动");

        application = new ScholarshipApplication();
        application.setId(1L);
        application.setScholarshipId(1L);
        application.setStudentId(1001L);
        application.setStudentName("张三");
        application.setStudentNo("2024001");
        application.setAcademicYear("2024-2025");
        application.setSemester("1");
        application.setGpa(new BigDecimal("3.9"));
        application.setEvaluationScore(new BigDecimal("92"));
        application.setGradeRank(3);
        application.setClassTotalCount(50);
        application.setStatus(ApplicationStatus.PENDING);
        application.setCreateTime(LocalDateTime.now());
    }

    @Test
    @DisplayName("测试用例1: 学生提交申请 - 成功")
    @SuppressWarnings("unchecked") // MyBatis-Plus LambdaQueryWrapper 类型擦除
    void testSubmitApplication_Success() {
        // Given: Mock奖学金和插入操作
        when(scholarshipMapper.selectById(1L)).thenReturn(scholarship);
        when(scholarshipService.isScholarshipApplicable(scholarship)).thenReturn(true);
        when(applicationMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(applicationMapper.insert(any(ScholarshipApplication.class))).thenAnswer(invocation -> {
            ScholarshipApplication app = invocation.getArgument(0);
            app.setId(1L);
            return 1;
        });

        // When: 执行提交申请
        Long applicationId = applicationService.submitApplication(createDTO);

        // Then: 验证结果
        assertNotNull(applicationId);
        assertEquals(1L, applicationId);
        verify(scholarshipMapper, times(1)).selectById(1L);
        verify(applicationMapper, times(1)).insert(any(ScholarshipApplication.class));
    }

    @Test
    @DisplayName("测试用例2: 学生提交申请 - 奖学金不存在")
    void testSubmitApplication_ScholarshipNotFound_ThrowsException() {
        // Given: 奖学金不存在
        when(scholarshipMapper.selectById(999L)).thenReturn(null);
        createDTO.setScholarshipId(999L);

        // When & Then: 验证异常
        assertThrows(BusinessException.class, () -> {
            applicationService.submitApplication(createDTO);
        }, "奖学金不存在应抛出异常");

        verify(applicationMapper, never()).insert(any(ScholarshipApplication.class));
    }

    @Test
    @DisplayName("测试用例3: 学生提交申请 - 奖学金不可申请")
    void testSubmitApplication_ScholarshipNotApplicable_ThrowsException() {
        // Given: 奖学金不可申请（时间已过或名额已满）
        when(scholarshipMapper.selectById(1L)).thenReturn(scholarship);
        when(scholarshipService.isScholarshipApplicable(scholarship)).thenReturn(false);

        // When & Then: 验证异常
        assertThrows(BusinessException.class, () -> {
            applicationService.submitApplication(createDTO);
        }, "奖学金不可申请应抛出异常");

        verify(applicationMapper, never()).insert(any(ScholarshipApplication.class));
    }

    @Test
    @DisplayName("测试用例4: 学生提交申请 - 已申请该奖学金")
    @SuppressWarnings("unchecked") // MyBatis-Plus LambdaQueryWrapper 类型擦除
    void testSubmitApplication_AlreadyApplied_ThrowsException() {
        // Given: 学生已申请该奖学金
        when(scholarshipMapper.selectById(1L)).thenReturn(scholarship);
        when(scholarshipService.isScholarshipApplicable(scholarship)).thenReturn(true);
        when(applicationMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);

        // When & Then: 验证异常
        assertThrows(BusinessException.class, () -> {
            applicationService.submitApplication(createDTO);
        }, "已申请该奖学金应抛出异常");

        verify(applicationMapper, never()).insert(any(ScholarshipApplication.class));
    }

    @Test
    @DisplayName("测试用例5: 学生提交申请 - 绩点不满足要求")
    @SuppressWarnings("unchecked") // MyBatis-Plus LambdaQueryWrapper 类型擦除
    void testSubmitApplication_GpaNotMeetRequirement_ThrowsException() {
        // Given: 绩点不满足要求
        when(scholarshipMapper.selectById(1L)).thenReturn(scholarship);
        when(scholarshipService.isScholarshipApplicable(scholarship)).thenReturn(true);
        when(applicationMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        
        createDTO.setGpa(new BigDecimal("3.5")); // 低于要求的3.8

        // When & Then: 验证异常
        assertThrows(BusinessException.class, () -> {
            applicationService.submitApplication(createDTO);
        }, "绩点不满足要求应抛出异常");

        verify(applicationMapper, never()).insert(any(ScholarshipApplication.class));
    }

    @Test
    @DisplayName("测试用例6: 学生提交申请 - 综合测评不满足要求")
    @SuppressWarnings("unchecked") // MyBatis-Plus LambdaQueryWrapper 类型擦除
    void testSubmitApplication_EvaluationNotMeetRequirement_ThrowsException() {
        // Given: 综合测评不满足要求
        when(scholarshipMapper.selectById(1L)).thenReturn(scholarship);
        when(scholarshipService.isScholarshipApplicable(scholarship)).thenReturn(true);
        when(applicationMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        
        createDTO.setEvaluationScore(new BigDecimal("85")); // 低于要求的90

        // When & Then: 验证异常
        assertThrows(BusinessException.class, () -> {
            applicationService.submitApplication(createDTO);
        }, "综合测评不满足要求应抛出异常");

        verify(applicationMapper, never()).insert(any(ScholarshipApplication.class));
    }

    @Test
    @DisplayName("测试用例7: 查询我的申请记录 - 成功")
    @SuppressWarnings("unchecked") // MyBatis-Plus LambdaQueryWrapper 类型擦除
    void testGetMyApplications_Success() {
        // Given: Mock查询结果
        when(applicationMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Arrays.asList(application));

        // When: 执行查询
        var result = applicationService.getMyApplications(1001L, "2024-2025", "1");

        // Then: 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("张三", result.get(0).getStudentName());
        verify(applicationMapper, times(1)).selectList(any(LambdaQueryWrapper.class));
    }

    @Test
    @DisplayName("测试用例8: 分页查询所有申请记录 - 成功")
    void testPageApplications_Success() {
        // Given: 准备查询条件和Mock数据
        ScholarshipApplicationQueryDTO queryDTO = new ScholarshipApplicationQueryDTO();
        queryDTO.setScholarshipId(1L);
        queryDTO.setStatus(ApplicationStatus.PENDING);

        Page<ScholarshipApplication> page = new Page<>(1, 10);
        page.setRecords(Arrays.asList(application));
        page.setTotal(1);

        when(applicationMapper.selectPage(any(), any())).thenReturn(page);

        // When: 执行查询
        IPage<ScholarshipApplication> result = applicationService.pageApplications(queryDTO, 1, 10);

        // Then: 验证结果
        assertNotNull(result);
        assertEquals(1, result.getTotal());
        assertEquals(1, result.getRecords().size());
        verify(applicationMapper, times(1)).selectPage(any(), any());
    }

    @Test
    @DisplayName("测试用例9: 根据ID查询申请详情 - 成功")
    void testGetApplicationById_Success() {
        // Given: Mock查询结果
        when(applicationMapper.selectById(1L)).thenReturn(application);

        // When: 执行查询
        ScholarshipApplication result = applicationService.getApplicationById(1L);

        // Then: 验证结果
        assertNotNull(result);
        assertEquals("张三", result.getStudentName());
        assertEquals(ApplicationStatus.PENDING, result.getStatus());
        verify(applicationMapper, times(1)).selectById(1L);
    }

    @Test
    @DisplayName("测试用例10: 根据ID查询申请详情 - 不存在")
    void testGetApplicationById_NotFound_ThrowsException() {
        // Given: Mock返回null
        when(applicationMapper.selectById(999L)).thenReturn(null);

        // When & Then: 验证异常
        assertThrows(BusinessException.class, () -> {
            applicationService.getApplicationById(999L);
        }, "申请不存在应抛出异常");
    }

    @Test
    @DisplayName("测试用例11: 取消申请 - 成功")
    void testCancelApplication_Success() {
        // Given: Mock数据
        when(applicationMapper.selectById(1L)).thenReturn(application);
        when(applicationMapper.updateById(any(ScholarshipApplication.class))).thenReturn(1);

        // When: 执行取消
        applicationService.cancelApplication(1L, 1001L);

        // Then: 验证状态变更
        verify(applicationMapper, times(1)).selectById(1L);
        verify(applicationMapper, times(1)).updateById((ScholarshipApplication) argThat(app ->
                ((ScholarshipApplication) app).getStatus() == ApplicationStatus.CANCELLED
        ));
    }

    @Test
    @DisplayName("测试用例12: 取消申请 - 非待审核状态不能取消")
    void testCancelApplication_NotPendingStatus_ThrowsException() {
        // Given: 申请已批准
        application.setStatus(ApplicationStatus.APPROVED);
        when(applicationMapper.selectById(1L)).thenReturn(application);

        // When & Then: 验证异常
        assertThrows(BusinessException.class, () -> {
            applicationService.cancelApplication(1L, 1001L);
        }, "非待审核状态不能取消应抛出异常");

        verify(applicationMapper, never()).updateById(any(ScholarshipApplication.class));
    }

    @Test
    @DisplayName("测试用例13: 取消申请 - 只能取消自己的申请")
    void testCancelApplication_OnlyCancelOwnApplication_ThrowsException() {
        // Given: 申请属于其他学生
        when(applicationMapper.selectById(1L)).thenReturn(application);

        // When & Then: 验证异常（学生ID不匹配）
        assertThrows(BusinessException.class, () -> {
            applicationService.cancelApplication(1L, 9999L);
        }, "只能取消自己的申请应抛出异常");

        verify(applicationMapper, never()).updateById(any(ScholarshipApplication.class));
    }
}
