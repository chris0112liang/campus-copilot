package com.smartcampus.sfa.controller;
import com.smartcampus.sfa.BaseTest;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartcampus.sfa.dto.ScholarshipCreateDTO;
import com.smartcampus.sfa.dto.ScholarshipQueryDTO;
import com.smartcampus.sfa.dto.ScholarshipUpdateDTO;
import com.smartcampus.sfa.entity.Scholarship;
import com.smartcampus.sfa.enums.ScholarshipLevel;
import com.smartcampus.sfa.enums.ScholarshipStatus;
import com.smartcampus.sfa.service.ScholarshipService;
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
 * 奖学金Controller测试类
 * TDD开发 - 测试优先编写
 *
 * @author BaSui
 * @date 2025-10-17
 */
@WebMvcTest(ScholarshipController.class)
@WithMockUser(username = "admin", roles = {"ADMIN"})
@DisplayName("奖学金Controller测试")
class ScholarshipControllerTest extends BaseTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ScholarshipService scholarshipService;

    private ScholarshipCreateDTO createDTO;
    private ScholarshipUpdateDTO updateDTO;
    private Scholarship scholarship;

    @BeforeEach
    public void setUp() {
        super.setUp();
        // 准备创建DTO
        createDTO = new ScholarshipCreateDTO();
        createDTO.setName("国家奖学金");
        createDTO.setLevel(ScholarshipLevel.NATIONAL);
        createDTO.setAmount(new BigDecimal("8000.00"));
        createDTO.setAcademicYear("2024-2025");
        createDTO.setSemester("1");
        createDTO.setCriteria("综合测评前3%");
        createDTO.setGpaRequirement(new BigDecimal("3.8"));
        createDTO.setEvaluationRequirement(new BigDecimal("90.0"));
        createDTO.setQuota(10);
        createDTO.setApplicationStartTime(LocalDateTime.now().plusDays(1));
        createDTO.setApplicationEndTime(LocalDateTime.now().plusDays(15));
        createDTO.setRemark("国家级最高荣誉");

        // 准备更新DTO
        updateDTO = new ScholarshipUpdateDTO();
        updateDTO.setId(1L);
        updateDTO.setName("国家奖学金（更新）");
        updateDTO.setAmount(new BigDecimal("8500.00"));
        updateDTO.setQuota(12);

        // 准备返回的实体
        scholarship = new Scholarship();
        scholarship.setId(1L);
        scholarship.setName("国家奖学金");
        scholarship.setLevel(ScholarshipLevel.NATIONAL);
        scholarship.setAmount(new BigDecimal("8000.00"));
        scholarship.setAcademicYear("2024-2025");
        scholarship.setSemester("1");
        scholarship.setCriteria("综合测评前3%");
        scholarship.setGpaRequirement(new BigDecimal("3.8"));
        scholarship.setEvaluationRequirement(new BigDecimal("90.0"));
        scholarship.setQuota(10);
        scholarship.setUsedQuota(0);
        scholarship.setApplicationStartTime(LocalDateTime.now().plusDays(1));
        scholarship.setApplicationEndTime(LocalDateTime.now().plusDays(15));
        scholarship.setStatus(ScholarshipStatus.ENABLED);
        scholarship.setRemark("国家级最高荣誉");
        scholarship.setCreateTime(LocalDateTime.now());
        scholarship.setUpdateTime(LocalDateTime.now());
    }

    @Test
    @DisplayName("测试1: 创建奖学金 - 成功")
    void testCreateScholarship_Success() throws Exception {
        // Given
        when(scholarshipService.createScholarship(any(ScholarshipCreateDTO.class)))
                .thenReturn(1L);

        // When & Then
        mockMvc.perform(post("/api/sfa/scholarships")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(1L))
                .andExpect(jsonPath("$.message").value("创建成功"));

        verify(scholarshipService, times(1)).createScholarship(any(ScholarshipCreateDTO.class));
    }

    @Test
    @DisplayName("测试2: 创建奖学金 - 参数校验失败（名称为空）")
    void testCreateScholarship_ValidationFailed_NameBlank() throws Exception {
        // Given
        createDTO.setName("");

        // When & Then
        mockMvc.perform(post("/api/sfa/scholarships")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDTO)))
                .andExpect(status().isBadRequest());

        verify(scholarshipService, never()).createScholarship(any(ScholarshipCreateDTO.class));
    }

    @Test
    @DisplayName("测试3: 根据ID查询奖学金 - 成功")
    void testGetScholarshipById_Success() throws Exception {
        // Given
        when(scholarshipService.getScholarshipById(1L)).thenReturn(scholarship);

        // When & Then
        mockMvc.perform(get("/api/sfa/scholarships/1")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.name").value("国家奖学金"))
                .andExpect(jsonPath("$.data.level").value("国家奖学金"));

        verify(scholarshipService, times(1)).getScholarshipById(1L);
    }

    @Test
    @DisplayName("测试4: 分页查询奖学金 - 成功")
    void testPageScholarships_Success() throws Exception {
        // Given
        IPage<Scholarship> page = new Page<>(1, 10);
        page.setRecords(Arrays.asList(scholarship));
        page.setTotal(1);

        when(scholarshipService.pageScholarships(any(ScholarshipQueryDTO.class), eq(1), eq(10)))
                .thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/sfa/scholarships")
                        .with(csrf())
                        .param("pageNum", "1")
                        .param("pageSize", "10")
                        .param("academicYear", "2024-2025"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records[0].name").value("国家奖学金"))
                .andExpect(jsonPath("$.data.total").value(1));

        verify(scholarshipService, times(1))
                .pageScholarships(any(ScholarshipQueryDTO.class), eq(1), eq(10));
    }

    @Test
    @DisplayName("测试5: 更新奖学金 - 成功")
    void testUpdateScholarship_Success() throws Exception {
        // Given
        doNothing().when(scholarshipService).updateScholarship(any(ScholarshipUpdateDTO.class));

        // When & Then
        mockMvc.perform(put("/api/sfa/scholarships/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("更新成功"));

        verify(scholarshipService, times(1)).updateScholarship(any(ScholarshipUpdateDTO.class));
    }

    @Test
    @DisplayName("测试6: 启用奖学金 - 成功")
    void testEnableScholarship_Success() throws Exception {
        // Given
        doNothing().when(scholarshipService).enableScholarship(1L);

        // When & Then
        mockMvc.perform(put("/api/sfa/scholarships/1/enable")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("启用成功"));

        verify(scholarshipService, times(1)).enableScholarship(1L);
    }

    @Test
    @DisplayName("测试7: 禁用奖学金 - 成功")
    void testDisableScholarship_Success() throws Exception {
        // Given
        doNothing().when(scholarshipService).disableScholarship(1L);

        // When & Then
        mockMvc.perform(put("/api/sfa/scholarships/1/disable")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("禁用成功"));

        verify(scholarshipService, times(1)).disableScholarship(1L);
    }

    @Test
    @DisplayName("测试8: 删除奖学金 - 成功")
    void testDeleteScholarship_Success() throws Exception {
        // Given
        doNothing().when(scholarshipService).deleteScholarship(1L);

        // When & Then
        mockMvc.perform(delete("/api/sfa/scholarships/1")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("删除成功"));

        verify(scholarshipService, times(1)).deleteScholarship(1L);
    }

    @Test
    @DisplayName("测试9: 查询所有启用的奖学金 - 成功")
    void testListEnabledScholarships_Success() throws Exception {
        // Given
        List<Scholarship> scholarships = Arrays.asList(scholarship);
        when(scholarshipService.listEnabledScholarships("2024-2025", "1"))
                .thenReturn(scholarships);

        // When & Then
        mockMvc.perform(get("/api/sfa/scholarships/enabled")
                        .with(csrf())
                        .param("academicYear", "2024-2025")
                        .param("semester", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].name").value("国家奖学金"))
                .andExpect(jsonPath("$.data[0].status").value("启用"));

        verify(scholarshipService, times(1))
                .listEnabledScholarships("2024-2025", "1");
    }

    @Test
    @DisplayName("测试10: 检查奖学金是否可申请 - 成功")
    void testCheckApplicable_Success() throws Exception {
        // Given
        when(scholarshipService.getScholarshipById(1L)).thenReturn(scholarship);
        when(scholarshipService.isScholarshipApplicable(scholarship)).thenReturn(true);

        // When & Then
        mockMvc.perform(get("/api/sfa/scholarships/1/applicable")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));

        verify(scholarshipService, times(1)).getScholarshipById(1L);
        verify(scholarshipService, times(1)).isScholarshipApplicable(scholarship);
    }

    @Test
    @DisplayName("测试11: 检查奖学金是否可申请 - 不可申请")
    void testCheckApplicable_NotApplicable() throws Exception {
        // Given
        scholarship.setApplicationEndTime(LocalDateTime.now().minusDays(1)); // 申请已结束
        when(scholarshipService.getScholarshipById(1L)).thenReturn(scholarship);
        when(scholarshipService.isScholarshipApplicable(scholarship)).thenReturn(false);

        // When & Then
        mockMvc.perform(get("/api/sfa/scholarships/1/applicable")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(false));

        verify(scholarshipService, times(1)).getScholarshipById(1L);
        verify(scholarshipService, times(1)).isScholarshipApplicable(scholarship);
    }
}
