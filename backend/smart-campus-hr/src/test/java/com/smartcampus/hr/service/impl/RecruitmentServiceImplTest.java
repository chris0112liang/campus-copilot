package com.smartcampus.hr.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.hr.BaseTest;
import com.smartcampus.hr.dto.JobApplicationDTO;
import com.smartcampus.hr.dto.JobPostingDTO;
import com.smartcampus.hr.entity.Interview;
import com.smartcampus.hr.entity.JobApplication;
import com.smartcampus.hr.entity.JobPosting;
import com.smartcampus.hr.mapper.InterviewMapper;
import com.smartcampus.hr.mapper.JobApplicationMapper;
import com.smartcampus.hr.mapper.JobPostingMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 招聘服务测试类
 *
 * @author BaSui
 * @date 2025-10-17
 */
@DisplayName("招聘服务测试")
class RecruitmentServiceImplTest extends BaseTest {

    @Mock
    private JobPostingMapper jobPostingMapper;

    @Mock
    private JobApplicationMapper applicationMapper;

    @Mock
    private InterviewMapper interviewMapper;

    @InjectMocks
    private RecruitmentServiceImpl recruitmentService;

    private JobPostingDTO testJobDTO;
    private JobPosting testJob;
    private JobApplicationDTO testApplicationDTO;
    private JobApplication testApplication;

    @BeforeEach
    @Override
    public void setUp() {
        // 准备职位测试数据
        testJobDTO = new JobPostingDTO();
        testJobDTO.setJobTitle("Java开发工程师");
        testJobDTO.setDepartmentId(1L);
        testJobDTO.setPositionId(1L);
        testJobDTO.setJobDescription("负责后端开发");
        testJobDTO.setRequirements("3年以上Java开发经验");
        testJobDTO.setHeadcount(2);
        testJobDTO.setSalaryRange("15K-25K");
        testJobDTO.setPostingDate(LocalDate.now());
        testJobDTO.setClosingDate(LocalDate.now().plusMonths(1));

        testJob = new JobPosting();
        testJob.setId(1L);
        testJob.setJobTitle("Java开发工程师");
        testJob.setDepartmentId(1L);
        testJob.setPositionId(1L);
        testJob.setJobDescription("负责后端开发");
        testJob.setRequirements("3年以上Java开发经验");
        testJob.setHeadcount(2);
        testJob.setSalaryRange("15K-25K");
        testJob.setPostingStatus(1); // 已发布
        testJob.setPostingDate(LocalDate.now());
        testJob.setClosingDate(LocalDate.now().plusMonths(1));

        // 准备申请测试数据
        testApplicationDTO = new JobApplicationDTO();
        testApplicationDTO.setJobPostingId(1L);
        testApplicationDTO.setApplicantName("张三");
        testApplicationDTO.setPhone("13800138000");
        testApplicationDTO.setEmail("zhangsan@example.com");
        testApplicationDTO.setResumeUrl("http://example.com/resume.pdf");

        testApplication = new JobApplication();
        testApplication.setId(1L);
        testApplication.setJobPostingId(1L);
        testApplication.setApplicantName("张三");
        testApplication.setPhone("13800138000");
        testApplication.setEmail("zhangsan@example.com");
        testApplication.setResumeUrl("http://example.com/resume.pdf");
        testApplication.setScreeningStatus(0); // 待筛选
        testApplication.setApplicationDate(LocalDate.now());
    }

    @Test
    @DisplayName("发布职位 - 成功")
    void testPublishJob_Success() {
        // 准备Mock数据
        doAnswer(invocation -> {
            JobPosting job = invocation.getArgument(0);
            job.setId(1L);
            return 1;
        }).when(jobPostingMapper).insert(any(JobPosting.class));

        // 执行测试
        Long id = recruitmentService.publishJob(testJobDTO);

        // 验证结果
        assertNotNull(id);
        assertEquals(1L, id);

        // 验证调用
        verify(jobPostingMapper, times(1)).insert(any(JobPosting.class));
    }

    @Test
    @DisplayName("关闭职位 - 成功")
    void testCloseJob_Success() {
        // 准备Mock数据
        when(jobPostingMapper.selectById(1L)).thenReturn(testJob);
        doReturn(1).when(jobPostingMapper).updateById(any(JobPosting.class));

        // 执行测试
        assertDoesNotThrow(() -> recruitmentService.closeJob(1L));

        // 验证调用
        verify(jobPostingMapper, times(1)).selectById(1L);
        verify(jobPostingMapper, times(1)).updateById(any(JobPosting.class));
    }

    @Test
    @DisplayName("投递简历 - 成功")
    void testSubmitApplication_Success() {
        // 准备Mock数据
        when(jobPostingMapper.selectById(1L)).thenReturn(testJob);
        doAnswer(invocation -> {
            JobApplication app = invocation.getArgument(0);
            app.setId(1L);
            return 1;
        }).when(applicationMapper).insert(any(JobApplication.class));

        // 执行测试
        Long id = recruitmentService.submitApplication(testApplicationDTO);

        // 验证结果
        assertNotNull(id);
        assertEquals(1L, id);

        // 验证调用
        verify(jobPostingMapper, times(1)).selectById(1L);
        verify(applicationMapper, times(1)).insert(any(JobApplication.class));
    }

    @Test
    @DisplayName("筛选简历 - 通过")
    void testScreenApplication_Passed() {
        // 准备Mock数据
        testApplication.setScreeningStatus(0); // 待筛选
        when(applicationMapper.selectById(1L)).thenReturn(testApplication);
        doReturn(1).when(applicationMapper).updateById(any(JobApplication.class));

        // 执行测试
        assertDoesNotThrow(() -> recruitmentService.screenApplication(1L, true, "符合要求"));

        // 验证调用
        verify(applicationMapper, times(1)).selectById(1L);
        verify(applicationMapper, times(1)).updateById(any(JobApplication.class));
    }

    @Test
    @DisplayName("筛选简历 - 拒绝")
    void testScreenApplication_Rejected() {
        // 准备Mock数据
        testApplication.setScreeningStatus(0); // 待筛选
        when(applicationMapper.selectById(1L)).thenReturn(testApplication);
        doReturn(1).when(applicationMapper).updateById(any(JobApplication.class));

        // 执行测试
        assertDoesNotThrow(() -> recruitmentService.screenApplication(1L, false, "不符合要求"));

        // 验证调用
        verify(applicationMapper, times(1)).selectById(1L);
        verify(applicationMapper, times(1)).updateById(any(JobApplication.class));
    }

    @Test
    @DisplayName("安排面试 - 成功")
    void testScheduleInterview_Success() {
        // 准备Mock数据
        testApplication.setScreeningStatus(1); // 已筛选
        when(applicationMapper.selectById(1L)).thenReturn(testApplication);
        doAnswer(invocation -> {
            Interview interview = invocation.getArgument(0);
            interview.setId(1L);
            return 1;
        }).when(interviewMapper).insert(any(Interview.class));

        // 执行测试
        LocalDateTime interviewDate = LocalDateTime.now().plusDays(3);
        Long id = recruitmentService.scheduleInterview(1L, 0, interviewDate, "会议室A", "李经理");

        // 验证结果
        assertNotNull(id);
        assertEquals(1L, id);

        // 验证调用
        verify(applicationMapper, times(1)).selectById(1L);
        verify(interviewMapper, times(1)).insert(any(Interview.class));
    }

    @Test
    @DisplayName("面试评价 - 通过")
    void testEvaluateInterview_Passed() {
        // 准备Mock数据
        Interview interview = new Interview();
        interview.setId(1L);
        interview.setApplicationId(1L);
        interview.setInterviewStatus(1); // 已完成

        when(interviewMapper.selectById(1L)).thenReturn(interview);
        doReturn(1).when(interviewMapper).updateById(any(Interview.class));

        // 执行测试
        BigDecimal score = new BigDecimal("85");
        assertDoesNotThrow(() -> recruitmentService.evaluateInterview(1L, score, "表现优秀", true));

        // 验证调用
        verify(interviewMapper, times(1)).selectById(1L);
        verify(interviewMapper, times(1)).updateById(any(Interview.class));
    }

    @Test
    @DisplayName("面试评价 - 不通过")
    void testEvaluateInterview_Failed() {
        // 准备Mock数据
        Interview interview = new Interview();
        interview.setId(1L);
        interview.setApplicationId(1L);
        interview.setInterviewStatus(1); // 已完成

        when(interviewMapper.selectById(1L)).thenReturn(interview);
        doReturn(1).when(interviewMapper).updateById(any(Interview.class));

        // 执行测试
        BigDecimal score = new BigDecimal("55");
        assertDoesNotThrow(() -> recruitmentService.evaluateInterview(1L, score, "不符合要求", false));

        // 验证调用
        verify(interviewMapper, times(1)).selectById(1L);
        verify(interviewMapper, times(1)).updateById(any(Interview.class));
    }

    @Test
    @DisplayName("发送Offer - 成功")
    void testSendOffer_Success() {
        // 准备Mock数据
        testApplication.setScreeningStatus(2); // 面试中
        when(applicationMapper.selectById(1L)).thenReturn(testApplication);
        doReturn(1).when(applicationMapper).updateById(any(JobApplication.class));

        // 执行测试
        assertDoesNotThrow(() -> recruitmentService.sendOffer(1L));

        // 验证调用
        verify(applicationMapper, times(1)).selectById(1L);
        verify(applicationMapper, times(1)).updateById(any(JobApplication.class));
    }

    @Test
    @DisplayName("Offer确认 - 接受")
    void testConfirmOffer_Accepted() {
        // 准备Mock数据
        testApplication.setScreeningStatus(3); // 已录用
        when(applicationMapper.selectById(1L)).thenReturn(testApplication);
        doReturn(1).when(applicationMapper).updateById(any(JobApplication.class));

        // 执行测试
        assertDoesNotThrow(() -> recruitmentService.confirmOffer(1L, true));

        // 验证调用
        verify(applicationMapper, times(1)).selectById(1L);
        verify(applicationMapper, times(1)).updateById(any(JobApplication.class));
    }

    @Test
    @DisplayName("Offer确认 - 拒绝")
    void testConfirmOffer_Rejected() {
        // 准备Mock数据
        testApplication.setScreeningStatus(3); // 已录用
        when(applicationMapper.selectById(1L)).thenReturn(testApplication);
        doReturn(1).when(applicationMapper).updateById(any(JobApplication.class));

        // 执行测试
        assertDoesNotThrow(() -> recruitmentService.confirmOffer(1L, false));

        // 验证调用
        verify(applicationMapper, times(1)).selectById(1L);
        verify(applicationMapper, times(1)).updateById(any(JobApplication.class));
    }

    @Test
    @DisplayName("分页查询应聘者 - 成功")
    void testPageApplications_Success() {
        // 准备Mock数据
        Page<JobApplication> page = new Page<>(1, 10);
        List<JobApplication> records = new ArrayList<>();
        records.add(testApplication);
        page.setRecords(records);
        page.setTotal(1);

        when(applicationMapper.selectPage(any(), any())).thenReturn(page);

        // 执行测试
        Page<JobApplication> result = recruitmentService.pageApplications(1, 10, 1L);

        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.getTotal());

        // 验证调用
        verify(applicationMapper, times(1)).selectPage(any(), any());
    }

    @Test
    @DisplayName("查询职位详情 - 成功")
    void testGetJobById_Success() {
        // 准备Mock数据
        when(jobPostingMapper.selectById(1L)).thenReturn(testJob);

        // 执行测试
        JobPosting result = recruitmentService.getJobById(1L);

        // 验证结果
        assertNotNull(result);
        assertEquals("Java开发工程师", result.getJobTitle());

        // 验证调用
        verify(jobPostingMapper, times(1)).selectById(1L);
    }

    @Test
    @DisplayName("投递简历 - 职位已关闭")
    void testSubmitApplication_JobClosed() {
        // 准备Mock数据 - 职位已关闭
        testJob.setPostingStatus(2); // 已关闭
        when(jobPostingMapper.selectById(1L)).thenReturn(testJob);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            recruitmentService.submitApplication(testApplicationDTO);
        });

        assertEquals("职位已关闭，不能投递简历", exception.getMessage());
        verify(jobPostingMapper, times(1)).selectById(1L);
        verify(applicationMapper, never()).insert(any(JobApplication.class));
    }
}
