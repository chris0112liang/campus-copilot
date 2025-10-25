package com.smartcampus.dorm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.dorm.dto.BlacklistDTO;
import com.smartcampus.dorm.service.DormVisitorBlacklistService;
import com.smartcampus.dorm.vo.DormVisitorBlacklistVO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;

/**
 * 访客黑名单管理Controller测试类
 *
 * 测试覆盖:
 * 1. POST   /api/dorm/blacklist              - 添加黑名单
 * 2. DELETE /api/dorm/blacklist/{id}         - 移除黑名单
 * 3. PUT    /api/dorm/blacklist              - 更新黑名单
 * 4. GET    /api/dorm/blacklist/{id}         - 查询详情
 * 5. GET    /api/dorm/blacklist              - 分页查询
 * 6. PUT    /api/dorm/blacklist/{id}/enable  - 启用黑名单
 * 7. PUT    /api/dorm/blacklist/{id}/disable - 禁用黑名单
 * 8. GET    /api/dorm/blacklist/check        - 检查黑名单
 *
 * @author BaSui
 * @date 2025-10-10
 */
@WebMvcTest(DormVisitorBlacklistController.class)
@AutoConfigureMockMvc(addFilters = false) // 艹！禁用Security过滤器避免403
@ExtendWith(MockitoExtension.class)
@DisplayName("访客黑名单管理Controller测试")
class DormVisitorBlacklistControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DormVisitorBlacklistService blacklistService;

    @Test
    @DisplayName("添加黑名单 - 成功")
    void testAdd_Success() throws Exception {
        // 准备Mock数据
        when(blacklistService.add(any(BlacklistDTO.class))).thenReturn(1L);

        // 执行测试
        mockMvc.perform(post("/api/dorm/blacklist")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "visitorName": "王五",
                                    "idCard": "110101198501011234",
                                    "phone": "13800138002",
                                    "reason": "多次违规",
                                    "blacklistStatus": 1
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(1));

        // 验证调用
        verify(blacklistService, times(1)).add(any(BlacklistDTO.class));
    }

    @Test
    @DisplayName("移除黑名单 - 成功")
    void testDelete_Success() throws Exception {
        // 准备Mock数据
        doNothing().when(blacklistService).delete(1L);

        // 执行测试
        mockMvc.perform(delete("/api/dorm/blacklist/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        // 验证调用
        verify(blacklistService, times(1)).delete(1L);
    }

    @Test
    @DisplayName("更新黑名单 - 成功")
    void testUpdate_Success() throws Exception {
        // 准备Mock数据
        doNothing().when(blacklistService).update(any(BlacklistDTO.class));

        // 执行测试
        mockMvc.perform(put("/api/dorm/blacklist")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "id": 1,
                                    "visitorName": "王五",
                                    "idCard": "110101198501011234",
                                    "phone": "13800138002",
                                    "reason": "多次违规（已整改）",
                                    "blacklistStatus": 2
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        // 验证调用
        verify(blacklistService, times(1)).update(any(BlacklistDTO.class));
    }

    @Test
    @DisplayName("查询黑名单详情 - 成功")
    void testGetDetail_Success() throws Exception {
        // 准备Mock数据
        DormVisitorBlacklistVO vo = new DormVisitorBlacklistVO();
        vo.setId(1L);
        vo.setVisitorName("王五");
        vo.setIdCard("110101198501011234");
        vo.setPhone("13800138002");
        vo.setBlacklistReason("多次违规");
        vo.setBlacklistStatus(1);
        vo.setBlacklistDate(LocalDate.now());

        when(blacklistService.getDetail(1L)).thenReturn(vo);

        // 执行测试
        mockMvc.perform(get("/api/dorm/blacklist/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.visitorName").value("王五"))
                .andExpect(jsonPath("$.data.blacklistReason").value("多次违规"));

        // 验证调用
        verify(blacklistService, times(1)).getDetail(1L);
    }

    @Test
    @DisplayName("分页查询黑名单 - 成功")
    void testPage_Success() throws Exception {
        // 准备Mock数据
        DormVisitorBlacklistVO vo = new DormVisitorBlacklistVO();
        vo.setId(1L);
        vo.setVisitorName("王五");
        vo.setIdCard("110101198501011234");
        vo.setBlacklistStatus(1);

        Page<DormVisitorBlacklistVO> page = new Page<>(1, 10);
        page.setRecords(Arrays.asList(vo));
        page.setTotal(1);

        when(blacklistService.page(1L, 10L, "王五", "110101198501011234", 1))
                .thenReturn(page);

        // 执行测试
        mockMvc.perform(get("/api/dorm/blacklist")
                        .param("current", "1")
                        .param("size", "10")
                        .param("visitorName", "王五")
                        .param("idCard", "110101198501011234")
                        .param("blacklistStatus", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].visitorName").value("王五"));

        // 验证调用
        verify(blacklistService, times(1))
                .page(1L, 10L, "王五", "110101198501011234", 1);
    }

    @Test
    @DisplayName("启用黑名单 - 成功")
    void testEnable_Success() throws Exception {
        // 准备Mock数据
        doNothing().when(blacklistService).enable(1L);

        // 执行测试
        mockMvc.perform(put("/api/dorm/blacklist/1/enable"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        // 验证调用
        verify(blacklistService, times(1)).enable(1L);
    }

    @Test
    @DisplayName("禁用黑名单 - 成功")
    void testDisable_Success() throws Exception {
        // 准备Mock数据
        doNothing().when(blacklistService).disable(1L);

        // 执行测试
        mockMvc.perform(put("/api/dorm/blacklist/1/disable"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        // 验证调用
        verify(blacklistService, times(1)).disable(1L);
    }

    @Test
    @DisplayName("检查黑名单 - 在黑名单中")
    void testCheck_InBlacklist() throws Exception {
        // 准备Mock数据
        when(blacklistService.isInBlacklist("110101198501011234", null))
                .thenReturn(true);

        // 执行测试
        mockMvc.perform(get("/api/dorm/blacklist/check")
                        .param("idCard", "110101198501011234"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));

        // 验证调用
        verify(blacklistService, times(1))
                .isInBlacklist("110101198501011234", null);
    }

    @Test
    @DisplayName("检查黑名单 - 不在黑名单中")
    void testCheck_NotInBlacklist() throws Exception {
        // 准备Mock数据
        when(blacklistService.isInBlacklist(null, "13800138003"))
                .thenReturn(false);

        // 执行测试
        mockMvc.perform(get("/api/dorm/blacklist/check")
                        .param("phone", "13800138003"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(false));

        // 验证调用
        verify(blacklistService, times(1))
                .isInBlacklist(null, "13800138003");
    }
}
