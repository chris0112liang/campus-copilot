package com.smartcampus.sfa.controller;
import com.smartcampus.sfa.BaseTest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartcampus.sfa.dto.PublicizeDTO;
import com.smartcampus.sfa.dto.ReviewDTO;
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

import java.time.LocalDateTime;
import java.util.Arrays;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 奖学金评审Controller测试类
 * TDD开发 - 测试优先编写
 *
 * @author BaSui
 * @date 2025-10-17
 */
@WebMvcTest(ScholarshipReviewController.class)
@WithMockUser(username = "reviewer", roles = {"REVIEWER"})
@DisplayName("奖学金评审Controller测试")
class ScholarshipReviewControllerTest extends BaseTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ScholarshipApplicationService applicationService;

    private ReviewDTO reviewDTO;
    private PublicizeDTO publicizeDTO;

    @BeforeEach
    public void setUp() {
        super.setUp();
        // 准备审核DTO
        reviewDTO = new ReviewDTO();
        reviewDTO.setApplicationId(1L);
        reviewDTO.setApproved(true);
        reviewDTO.setReviewerId(2001L);
        reviewDTO.setReviewerName("李老师");
        reviewDTO.setComment("成绩优异，符合要求");

        // 准备公示DTO
        publicizeDTO = new PublicizeDTO();
        publicizeDTO.setApplicationIds(Arrays.asList(1L, 2L));
        publicizeDTO.setStartTime(LocalDateTime.now());
        publicizeDTO.setEndTime(LocalDateTime.now().plusDays(7));
        publicizeDTO.setRemark("2024-2025学年第一学期奖学金公示");
    }

    @Test
    @DisplayName("测试1: 初审 - 成功")
    void testFirstReview_Success() throws Exception {
        // Given
        doNothing().when(applicationService).firstReview(
                eq(1L), eq(true), eq(2001L), eq("李老师"), eq("成绩优异，符合要求")
        );

        // When & Then
        mockMvc.perform(put("/api/sfa/review/first")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reviewDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("初审完成"));

        verify(applicationService, times(1)).firstReview(
                eq(1L), eq(true), eq(2001L), eq("李老师"), eq("成绩优异，符合要求")
        );
    }

    @Test
    @DisplayName("测试2: 初审 - 参数校验失败（审核人姓名为空）")
    void testFirstReview_ValidationFailed_ReviewerNameBlank() throws Exception {
        // Given
        reviewDTO.setReviewerName("");

        // When & Then
        mockMvc.perform(put("/api/sfa/review/first")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reviewDTO)))
                .andExpect(status().isBadRequest());

        verify(applicationService, never()).firstReview(anyLong(), anyBoolean(), anyLong(), anyString(), anyString());
    }

    @Test
    @DisplayName("测试3: 复审 - 成功")
    void testSecondReview_Success() throws Exception {
        // Given
        reviewDTO.setReviewerId(3001L);
        reviewDTO.setReviewerName("王主任");
        reviewDTO.setComment("复审通过，建议公示");

        doNothing().when(applicationService).secondReview(
                eq(1L), eq(true), eq(3001L), eq("王主任"), eq("复审通过，建议公示")
        );

        // When & Then
        mockMvc.perform(put("/api/sfa/review/second")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reviewDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("复审完成"));

        verify(applicationService, times(1)).secondReview(
                eq(1L), eq(true), eq(3001L), eq("王主任"), eq("复审通过，建议公示")
        );
    }

    @Test
    @DisplayName("测试4: 复审 - 参数校验失败（审核意见为空）")
    void testSecondReview_ValidationFailed_CommentBlank() throws Exception {
        // Given
        reviewDTO.setComment("");

        // When & Then
        mockMvc.perform(put("/api/sfa/review/second")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reviewDTO)))
                .andExpect(status().isBadRequest());

        verify(applicationService, never()).secondReview(anyLong(), anyBoolean(), anyLong(), anyString(), anyString());
    }

    @Test
    @DisplayName("测试5: 批量开始公示 - 成功")
    void testStartPublicize_Success() throws Exception {
        // Given
        doNothing().when(applicationService).startPublicize(
                eq(Arrays.asList(1L, 2L)),
                any(LocalDateTime.class),
                any(LocalDateTime.class)
        );

        // When & Then
        mockMvc.perform(put("/api/sfa/review/publicize")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(publicizeDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("开始公示"));

        verify(applicationService, times(1)).startPublicize(
                eq(Arrays.asList(1L, 2L)),
                any(LocalDateTime.class),
                any(LocalDateTime.class)
        );
    }

    @Test
    @DisplayName("测试6: 批量开始公示 - 参数校验失败（申请ID列表为空）")
    void testStartPublicize_ValidationFailed_ApplicationIdsNull() throws Exception {
        // Given
        publicizeDTO.setApplicationIds(null);

        // When & Then
        mockMvc.perform(put("/api/sfa/review/publicize")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(publicizeDTO)))
                .andExpect(status().isBadRequest());

        verify(applicationService, never()).startPublicize(anyList(), any(LocalDateTime.class), any(LocalDateTime.class));
    }

    @Test
    @DisplayName("测试7: 批准申请 - 成功")
    void testApproveApplication_Success() throws Exception {
        // Given
        doNothing().when(applicationService).approveApplication(1L);

        // When & Then
        mockMvc.perform(put("/api/sfa/review/approve/1")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("批准申请"));

        verify(applicationService, times(1)).approveApplication(1L);
    }
}
