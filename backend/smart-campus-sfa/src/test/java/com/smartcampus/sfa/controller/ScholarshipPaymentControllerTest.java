package com.smartcampus.sfa.controller;
import com.smartcampus.sfa.BaseTest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartcampus.sfa.dto.PayScholarshipDTO;
import com.smartcampus.sfa.entity.ScholarshipApplication;
import com.smartcampus.sfa.enums.ApplicationStatus;
import com.smartcampus.sfa.service.ScholarshipApplicationService;
import com.smartcampus.sfa.vo.ScholarshipStatisticsVO;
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
 * 奖学金发放Controller测试类
 * TDD开发 - 测试优先编写
 *
 * @author BaSui
 * @date 2025-10-17
 */
@WebMvcTest(ScholarshipPaymentController.class)
@WithMockUser(username = "admin", roles = {"ADMIN"})
@DisplayName("奖学金发放Controller测试")
class ScholarshipPaymentControllerTest extends BaseTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ScholarshipApplicationService applicationService;

    private PayScholarshipDTO payDTO;
    private ScholarshipApplication paidApplication;
    private ScholarshipStatisticsVO statisticsVO;

    @BeforeEach
    public void setUp() {
        super.setUp();
        // 准备发放DTO
        payDTO = new PayScholarshipDTO();
        payDTO.setApplicationIds(Arrays.asList(1L, 2L));
        payDTO.setPayAmount(new BigDecimal("8000.00"));
        payDTO.setRemark("批量发放");

        // 准备已发放申请
        paidApplication = new ScholarshipApplication();
        paidApplication.setId(1L);
        paidApplication.setScholarshipId(1L);
        paidApplication.setStudentId(1001L);
        paidApplication.setStudentName("张三");
        paidApplication.setStudentNo("2024001");
        paidApplication.setAcademicYear("2024-2025");
        paidApplication.setSemester("1");
        paidApplication.setStatus(ApplicationStatus.PAID);
        paidApplication.setPaidTime(LocalDateTime.now());
        paidApplication.setPaidAmount(new BigDecimal("8000.00"));

        // 准备统计VO
        statisticsVO = ScholarshipStatisticsVO.builder()
                .academicYear("2024-2025")
                .semester("1")
                .scholarshipId(1L)
                .scholarshipName("国家奖学金")
                .totalApplications(10)
                .approvedCount(8)
                .paidCount(5)
                .totalAmount(new BigDecimal("40000.00"))
                .avgAmount(new BigDecimal("8000.00"))
                .coverageRate(new BigDecimal("0.5000"))
                .build();
    }

    @Test
    @DisplayName("测试1: 批量发放奖学金 - 成功")
    void testPayScholarships_Success() throws Exception {
        // Given
        doNothing().when(applicationService).payScholarships(
                eq(Arrays.asList(1L, 2L)),
                eq(new BigDecimal("8000.00"))
        );

        // When & Then
        mockMvc.perform(put("/api/sfa/payment/pay")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("发放成功"));

        verify(applicationService, times(1)).payScholarships(
                eq(Arrays.asList(1L, 2L)),
                eq(new BigDecimal("8000.00"))
        );
    }

    @Test
    @DisplayName("测试2: 批量发放奖学金 - 参数校验失败（申请ID列表为空）")
    void testPayScholarships_ValidationFailed_ApplicationIdsEmpty() throws Exception {
        // Given
        payDTO.setApplicationIds(null);

        // When & Then
        mockMvc.perform(put("/api/sfa/payment/pay")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payDTO)))
                .andExpect(status().isBadRequest());

        verify(applicationService, never()).payScholarships(anyList(), any());
    }

    @Test
    @DisplayName("测试3: 查询发放记录 - 成功（按学年学期）")
    void testListPaidApplications_Success_ByAcademicYearAndSemester() throws Exception {
        // Given
        List<ScholarshipApplication> applications = Arrays.asList(paidApplication);
        when(applicationService.listPaidApplications(null, "2024-2025", "1"))
                .thenReturn(applications);

        // When & Then
        mockMvc.perform(get("/api/sfa/payment/paid")
                        .with(csrf())
                        .param("academicYear", "2024-2025")
                        .param("semester", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].studentName").value("张三"))
                .andExpect(jsonPath("$.data[0].status").value("已发放"));

        verify(applicationService, times(1)).listPaidApplications(null, "2024-2025", "1");
    }

    @Test
    @DisplayName("测试4: 查询发放记录 - 成功（按奖学金ID）")
    void testListPaidApplications_Success_ByScholarshipId() throws Exception {
        // Given
        List<ScholarshipApplication> applications = Arrays.asList(paidApplication);
        when(applicationService.listPaidApplications(1L, null, null))
                .thenReturn(applications);

        // When & Then
        mockMvc.perform(get("/api/sfa/payment/paid")
                        .with(csrf())
                        .param("scholarshipId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].studentName").value("张三"));

        verify(applicationService, times(1)).listPaidApplications(1L, null, null);
    }

    @Test
    @DisplayName("测试5: 统计奖学金发放情况 - 成功")
    void testGetStatistics_Success() throws Exception {
        // Given
        when(applicationService.getStatistics(1L, "2024-2025", "1"))
                .thenReturn(statisticsVO);

        // When & Then
        mockMvc.perform(get("/api/sfa/payment/statistics")
                        .with(csrf())
                        .param("scholarshipId", "1")
                        .param("academicYear", "2024-2025")
                        .param("semester", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.scholarshipName").value("国家奖学金"))
                .andExpect(jsonPath("$.data.totalApplications").value(10))
                .andExpect(jsonPath("$.data.paidCount").value(5))
                .andExpect(jsonPath("$.data.totalAmount").value(40000.00));

        verify(applicationService, times(1)).getStatistics(1L, "2024-2025", "1");
    }

    @Test
    @DisplayName("测试6: 统计奖学金发放情况 - 成功（无参数）")
    void testGetStatistics_Success_NoParams() throws Exception {
        // Given
        when(applicationService.getStatistics(null, null, null))
                .thenReturn(statisticsVO);

        // When & Then
        mockMvc.perform(get("/api/sfa/payment/statistics")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(applicationService, times(1)).getStatistics(null, null, null);
    }
}
