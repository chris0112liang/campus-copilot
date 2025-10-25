package com.smartcampus.sfa.controller;
import com.smartcampus.sfa.BaseTest;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartcampus.sfa.dto.ScholarshipApplicationCreateDTO;
import com.smartcampus.sfa.dto.ScholarshipApplicationQueryDTO;
import com.smartcampus.sfa.entity.ScholarshipApplication;
import com.smartcampus.sfa.enums.ApplicationStatus;
import com.smartcampus.sfa.service.ScholarshipApplicationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 奖学金申请Controller测试类
 * TDD开发 - 测试优先编写
 *
 * @author BaSui
 * @date 2025-10-17
 */
@WebMvcTest(ScholarshipApplicationController.class)
@WithMockUser(username = "student", roles = {"STUDENT"})
@DisplayName("奖学金申请Controller测试")
class ScholarshipApplicationControllerTest extends BaseTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ScholarshipApplicationService applicationService;

    private ScholarshipApplicationCreateDTO createDTO;
    private ScholarshipApplication application;

    @BeforeEach
    public void setUp() {
        super.setUp();
        // 准备创建DTO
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
        createDTO.setEvaluationScore(new BigDecimal("92.0"));
        createDTO.setGradeRank(3);
        createDTO.setClassTotalCount(50);
        createDTO.setReason("成绩优异，积极参加学校活动");
        createDTO.setAttachments("/files/cert1.pdf,/files/cert2.pdf");

        // 准备返回的实体
        application = new ScholarshipApplication();
        application.setId(1L);
        application.setScholarshipId(1L);
        application.setStudentId(1001L);
        application.setStudentName("张三");
        application.setStudentNo("2024001");
        application.setMajorId(101L);
        application.setMajorName("计算机科学与技术");
        application.setClassId(1001L);
        application.setClassName("计科2401班");
        application.setAcademicYear("2024-2025");
        application.setSemester("1");
        application.setGpa(new BigDecimal("3.9"));
        application.setEvaluationScore(new BigDecimal("92.0"));
        application.setGradeRank(3);
        application.setClassTotalCount(50);
        application.setReason("成绩优异，积极参加学校活动");
        application.setAttachments("/files/cert1.pdf,/files/cert2.pdf");
        application.setStatus(ApplicationStatus.PENDING);
        application.setCreateTime(LocalDateTime.now());
        application.setUpdateTime(LocalDateTime.now());
    }

    @Test
    @DisplayName("测试1: 学生提交申请 - 成功")
    void testSubmitApplication_Success() throws Exception {
        // Given
        when(applicationService.submitApplication(any(ScholarshipApplicationCreateDTO.class)))
                .thenReturn(1L);

        // When & Then
        mockMvc.perform(post("/api/sfa/applications")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(1L))
                .andExpect(jsonPath("$.message").value("提交申请成功"));

        verify(applicationService, times(1)).submitApplication(any(ScholarshipApplicationCreateDTO.class));
    }

    @Test
    @DisplayName("测试2: 学生提交申请 - 参数校验失败（学生姓名为空）")
    void testSubmitApplication_ValidationFailed_StudentNameBlank() throws Exception {
        // Given
        createDTO.setStudentName("");

        // When & Then
        mockMvc.perform(post("/api/sfa/applications")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDTO)))
                .andExpect(status().isBadRequest());

        verify(applicationService, never()).submitApplication(any(ScholarshipApplicationCreateDTO.class));
    }

    @Test
    @DisplayName("测试3: 学生提交申请 - 参数校验失败（绩点超出范围）")
    void testSubmitApplication_ValidationFailed_GpaOutOfRange() throws Exception {
        // Given
        createDTO.setGpa(new BigDecimal("5.0")); // 超出4.0的最大值

        // When & Then
        mockMvc.perform(post("/api/sfa/applications")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDTO)))
                .andExpect(status().isBadRequest());

        verify(applicationService, never()).submitApplication(any(ScholarshipApplicationCreateDTO.class));
    }

    @Test
    @DisplayName("测试4: 查询我的申请记录 - 成功")
    void testGetMyApplications_Success() throws Exception {
        // Given
        List<ScholarshipApplication> applications = Arrays.asList(application);
        when(applicationService.getMyApplications(1001L, "2024-2025", "1"))
                .thenReturn(applications);

        // When & Then
        mockMvc.perform(get("/api/sfa/applications/my")
                        .with(csrf())
                        .param("studentId", "1001")
                        .param("academicYear", "2024-2025")
                        .param("semester", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].studentName").value("张三"))
                .andExpect(jsonPath("$.data[0].status").value("待审核"));

        verify(applicationService, times(1)).getMyApplications(1001L, "2024-2025", "1");
    }

    @Test
    @DisplayName("测试5: 查询我的申请记录 - 无学年学期参数")
    void testGetMyApplications_NoAcademicYearAndSemester() throws Exception {
        // Given
        List<ScholarshipApplication> applications = Arrays.asList(application);
        when(applicationService.getMyApplications(eq(1001L), isNull(), isNull()))
                .thenReturn(applications);

        // When & Then
        mockMvc.perform(get("/api/sfa/applications/my")
                        .with(csrf())
                        .param("studentId", "1001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].studentName").value("张三"));

        verify(applicationService, times(1)).getMyApplications(eq(1001L), isNull(), isNull());
    }

    @Test
    @DisplayName("测试6: 分页查询申请记录 - 成功")
    void testPageApplications_Success() throws Exception {
        // Given
        IPage<ScholarshipApplication> page = new Page<>(1, 10);
        page.setRecords(Arrays.asList(application));
        page.setTotal(1);

        when(applicationService.pageApplications(any(ScholarshipApplicationQueryDTO.class), eq(1), eq(10)))
                .thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/sfa/applications")
                        .with(csrf())
                        .param("pageNum", "1")
                        .param("pageSize", "10")
                        .param("scholarshipId", "1")
                        .param("status", "PENDING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records[0].studentName").value("张三"))
                .andExpect(jsonPath("$.data.total").value(1));

        verify(applicationService, times(1))
                .pageApplications(any(ScholarshipApplicationQueryDTO.class), eq(1), eq(10));
    }

    @Test
    @DisplayName("测试7: 根据ID查询申请详情 - 成功")
    void testGetApplicationById_Success() throws Exception {
        // Given
        when(applicationService.getApplicationById(1L)).thenReturn(application);

        // When & Then
        mockMvc.perform(get("/api/sfa/applications/1")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.studentName").value("张三"))
                .andExpect(jsonPath("$.data.status").value("待审核"));

        verify(applicationService, times(1)).getApplicationById(1L);
    }

    @Test
    @DisplayName("测试8: 取消申请 - 成功")
    void testCancelApplication_Success() throws Exception {
        // Given
        doNothing().when(applicationService).cancelApplication(1L, 1001L);

        // When & Then
        mockMvc.perform(put("/api/sfa/applications/1/cancel")
                        .with(csrf())
                        .param("studentId", "1001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("取消申请成功"));

        verify(applicationService, times(1)).cancelApplication(1L, 1001L);
    }

    @Test
    @DisplayName("测试9: 取消申请 - 学生ID参数缺失")
    void testCancelApplication_MissingStudentId() throws Exception {
        // When & Then
        mockMvc.perform(put("/api/sfa/applications/1/cancel")
                        .with(csrf()))
                .andExpect(status().isBadRequest());

        verify(applicationService, never()).cancelApplication(anyLong(), anyLong());
    }
}
