package com.smartcampus.dorm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartcampus.dorm.dto.HygieneInspectionDTO;
import com.smartcampus.dorm.dto.RectificationUpdateDTO;
import com.smartcampus.dorm.entity.DormHygieneInspection;
import com.smartcampus.dorm.service.DormHygieneInspectionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 宿舍卫生检查控制器测试类
 *
 * @author BaSui
 * @date 2025-10-17
 */
@WebMvcTest(DormHygieneInspectionController.class)
@ExtendWith(MockitoExtension.class)
@DisplayName("宿舍卫生检查控制器测试")
class DormHygieneInspectionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private DormHygieneInspectionService hygieneInspectionService;

    private HygieneInspectionDTO inspectionDTO;
    private DormHygieneInspection inspection;

    @BeforeEach
    public void setUp() {
        inspectionDTO = new HygieneInspectionDTO();
        inspectionDTO.setRoomId(101L);
        inspectionDTO.setInspectionDate(LocalDate.now());
        inspectionDTO.setScore(85);
        inspectionDTO.setInspectorId(1L);
        inspectionDTO.setInspectorName("张三");
        inspectionDTO.setPhotoUrls("http://example.com/photo1.jpg");
        inspectionDTO.setIssueDescription("地面有垃圾");
        inspectionDTO.setRectificationRequired(true);
        inspectionDTO.setRectificationDeadline(LocalDate.now().plusDays(3));

        inspection = new DormHygieneInspection();
        inspection.setId(1L);
        inspection.setRoomId(101L);
        inspection.setInspectionDate(LocalDate.now());
        inspection.setScore(85);
    }

    @Test
    @WithMockUser(authorities = "dorm:hygiene:create")
    @DisplayName("创建卫生检查记录 - 成功")
    void createInspection_Success() throws Exception {
        // Given
        given(hygieneInspectionService.createInspection(any(DormHygieneInspection.class))).willReturn(true);

        // When & Then
        mockMvc.perform(post("/api/dorm/hygiene")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(inspectionDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    @WithMockUser(authorities = "dorm:hygiene:update")
    @DisplayName("更新整改状态 - 成功")
    void updateRectificationStatus_Success() throws Exception {
        // Given
        RectificationUpdateDTO updateDTO = new RectificationUpdateDTO();
        updateDTO.setStatus(1);
        updateDTO.setNote("已整改完成");
        
        given(hygieneInspectionService.updateRectificationStatus(eq(1L), eq(1), eq("已整改完成"))).willReturn(true);

        // When & Then
        mockMvc.perform(put("/api/dorm/hygiene/1/rectification")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    @WithMockUser(authorities = "dorm:hygiene:query")
    @DisplayName("查询房间卫生检查记录 - 成功")
    void getRoomInspections_Success() throws Exception {
        // Given
        List<DormHygieneInspection> inspections = Arrays.asList(inspection);
        given(hygieneInspectionService.getRoomInspections(101L)).willReturn(inspections);

        // When & Then
        mockMvc.perform(get("/api/dorm/hygiene/room/101")
                .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].roomId").value(101));
    }

    @Test
    @WithMockUser(authorities = "dorm:hygiene:query")
    @DisplayName("查询待整改记录 - 成功")
    @SuppressWarnings("unchecked") // MyBatis-Plus Page 类型擦除
    void getPendingRectifications_Success() throws Exception {
        // Given
        Page<DormHygieneInspection> page = new Page<>(1, 10);
        page.setRecords(Arrays.asList(inspection));
        page.setTotal(1);
        
        given(hygieneInspectionService.getPendingRectifications(any(Page.class))).willReturn(page);

        // When & Then
        mockMvc.perform(get("/api/dorm/hygiene/pending")
                .with(csrf())
                .param("current", "1")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records").isArray())
                .andExpect(jsonPath("$.data.total").value(1));
    }

    @Test
    @WithMockUser(authorities = "dorm:hygiene:query")
    @DisplayName("查询日期范围内的检查记录 - 成功")
    void getInspectionsByDateRange_Success() throws Exception {
        // Given
        LocalDate startDate = LocalDate.now().minusDays(7);
        LocalDate endDate = LocalDate.now();
        List<DormHygieneInspection> inspections = Arrays.asList(inspection);
        
        given(hygieneInspectionService.getInspectionsByDateRange(startDate, endDate)).willReturn(inspections);

        // When & Then
        mockMvc.perform(get("/api/dorm/hygiene/date-range")
                .with(csrf())
                .param("startDate", startDate.toString())
                .param("endDate", endDate.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    @WithMockUser(authorities = "dorm:hygiene:query")
    @DisplayName("计算房间平均分数 - 成功")
    void calculateAverageScore_Success() throws Exception {
        // Given
        given(hygieneInspectionService.calculateAverageScore(eq(101L), any(), any())).willReturn(87.5);

        // When & Then
        mockMvc.perform(get("/api/dorm/hygiene/room/101/average-score")
                .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(87.5));
    }

    @Test
    @WithMockUser(authorities = "dorm:hygiene:query")
    @DisplayName("获取卫生排名 - 成功")
    void getHygieneRanking_Success() throws Exception {
        // Given
        LocalDate startDate = LocalDate.now().minusMonths(1);
        LocalDate endDate = LocalDate.now();
        List<Object> ranking = Arrays.asList(
            Arrays.asList(101L, "A101", 95.0),
            Arrays.asList(102L, "A102", 90.0)
        );
        
        given(hygieneInspectionService.getHygieneRanking(startDate, endDate, 10)).willReturn(ranking);

        // When & Then
        mockMvc.perform(get("/api/dorm/hygiene/ranking")
                .with(csrf())
                .param("startDate", startDate.toString())
                .param("endDate", endDate.toString())
                .param("limit", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    @WithMockUser(authorities = "dorm:hygiene:delete")
    @DisplayName("删除检查记录 - 成功")
    void deleteInspection_Success() throws Exception {
        // Given
        given(hygieneInspectionService.deleteInspection(1L)).willReturn(true);

        // When & Then
        mockMvc.perform(delete("/api/dorm/hygiene/1")
                .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));
    }
}
