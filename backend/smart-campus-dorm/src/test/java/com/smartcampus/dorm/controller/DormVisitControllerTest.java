package com.smartcampus.dorm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.dorm.dto.ApproveVisitDTO;
import com.smartcampus.dorm.dto.VisitDTO;
import com.smartcampus.dorm.service.DormVisitService;
import com.smartcampus.dorm.vo.DormVisitVO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;

/**
 * 宿舍来访管理Controller测试类
 *
 * 测试覆盖:
 * 1. POST   /api/dorm/visits         - 新增来访登记
 * 2. POST   /api/dorm/visits/approve - 审批来访申请
 * 3. DELETE /api/dorm/visits/{id}    - 删除来访记录
 * 4. GET    /api/dorm/visits/{id}    - 查询来访详情
 * 5. GET    /api/dorm/visits/page    - 分页查询来访记录
 *
 * @author BaSui
 * @date 2025-10-10
 */
@WebMvcTest(DormVisitController.class)
@AutoConfigureMockMvc(addFilters = false) // 艹！禁用Security过滤器避免403
@ExtendWith(MockitoExtension.class)
@DisplayName("宿舍来访管理Controller测试")
class DormVisitControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DormVisitService visitService;

    @Test
    @DisplayName("新增来访登记 - 成功")
    void testAdd_Success() throws Exception {
        // 准备Mock数据
        when(visitService.add(any(VisitDTO.class))).thenReturn(1L);

        // 执行测试
        mockMvc.perform(post("/api/dorm/visits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "visitorName": "李四",
                                    "visitorIdCard": "110101199001011234",
                                    "visitorPhone": "13800138001",
                                    "targetStudentId": 1001,
                                    "buildingId": 1,
                                    "visitPurpose": "探访朋友",
                                    "expectedStartTime": "2025-10-10T14:00:00",
                                    "expectedEndTime": "2025-10-10T18:00:00"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(1));

        // 验证调用
        verify(visitService, times(1)).add(any(VisitDTO.class));
    }

    @Test
    @DisplayName("审批来访申请 - 成功")
    void testApprove_Success() throws Exception {
        // 准备Mock数据
        doNothing().when(visitService).approve(any(ApproveVisitDTO.class));

        // 执行测试
        mockMvc.perform(post("/api/dorm/visits/approve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "visitId": 1,
                                    "action": "approve"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        // 验证调用
        verify(visitService, times(1)).approve(any(ApproveVisitDTO.class));
    }

    @Test
    @DisplayName("删除来访记录 - 成功")
    void testDelete_Success() throws Exception {
        // 准备Mock数据
        doNothing().when(visitService).delete(1L);

        // 执行测试
        mockMvc.perform(delete("/api/dorm/visits/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        // 验证调用
        verify(visitService, times(1)).delete(1L);
    }

    @Test
    @DisplayName("查询来访详情 - 成功")
    void testGetDetail_Success() throws Exception {
        // 准备Mock数据
        DormVisitVO vo = new DormVisitVO();
        vo.setId(1L);
        vo.setVisitorName("李四");
        vo.setVisitorIdCard("110101199001011234");
        vo.setVisitorPhone("13800138001");
        vo.setTargetStudentId(1001L);
        vo.setTargetStudentName("张三");
        vo.setBuildingId(1L);
        vo.setBuildingName("1号宿舍楼");
        vo.setVisitReason("探访朋友");
        vo.setVisitStatus(1);
        vo.setStartTime(LocalDateTime.now());

        when(visitService.getDetail(1L)).thenReturn(vo);

        // 执行测试
        mockMvc.perform(get("/api/dorm/visits/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.visitorName").value("李四"))
                .andExpect(jsonPath("$.data.targetStudentName").value("张三"));

        // 验证调用
        verify(visitService, times(1)).getDetail(1L);
    }

    @Test
    @DisplayName("分页查询来访记录 - 成功")
    void testPage_Success() throws Exception {
        // 准备Mock数据
        DormVisitVO vo = new DormVisitVO();
        vo.setId(1L);
        vo.setVisitorName("李四");
        vo.setTargetStudentName("张三");
        vo.setBuildingName("1号宿舍楼");
        vo.setVisitStatus(1);

        Page<DormVisitVO> page = new Page<>(1, 10);
        page.setRecords(Arrays.asList(vo));
        page.setTotal(1);

        when(visitService.page(1L, 10L, 1001L, 1L, 1)).thenReturn(page);

        // 执行测试
        mockMvc.perform(get("/api/dorm/visits/page")
                        .param("current", "1")
                        .param("size", "10")
                        .param("targetStudentId", "1001")
                        .param("buildingId", "1")
                        .param("visitStatus", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].visitorName").value("李四"));

        // 验证调用
        verify(visitService, times(1)).page(1L, 10L, 1001L, 1L, 1);
    }
}
