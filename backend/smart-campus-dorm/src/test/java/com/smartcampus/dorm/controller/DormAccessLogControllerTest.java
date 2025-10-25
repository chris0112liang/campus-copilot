package com.smartcampus.dorm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.dorm.dto.AccessLogDTO;
import com.smartcampus.dorm.service.DormAccessLogService;
import com.smartcampus.dorm.vo.DormAccessLogVO;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;

/**
 * 宿舍门禁管理Controller测试类
 *
 * 测试覆盖:
 * 1. POST /api/dorm/access-logs                - 新增门禁记录
 * 2. GET  /api/dorm/access-logs/page           - 分页查询门禁记录
 * 3. GET  /api/dorm/access-logs/today/{userId} - 查询今日进出记录
 * 4. GET  /api/dorm/access-logs/count/today/{buildingId} - 统计今日进出人数
 *
 * @author BaSui
 * @date 2025-10-10
 */
@WebMvcTest(DormAccessLogController.class)
@AutoConfigureMockMvc(addFilters = false) // 艹！禁用Security过滤器避免403
@ExtendWith(MockitoExtension.class)
@DisplayName("宿舍门禁管理Controller测试")
class DormAccessLogControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DormAccessLogService accessLogService;

    @Test
    @DisplayName("新增门禁记录 - 成功")
    void testAdd_Success() throws Exception {
        // 准备Mock数据
        when(accessLogService.add(any(AccessLogDTO.class))).thenReturn(1L);

        // 执行测试
        mockMvc.perform(post("/api/dorm/access-logs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "userId": 1001,
                                    "buildingId": 1,
                                    "accessType": 1,
                                    "accessResult": 1,
                                    "deviceId": "DEVICE001"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(1));

        // 验证调用
        verify(accessLogService, times(1)).add(any(AccessLogDTO.class));
    }

    @Test
    @DisplayName("分页查询门禁记录 - 成功")
    void testPage_Success() throws Exception {
        // 准备Mock数据
        DormAccessLogVO vo = new DormAccessLogVO();
        vo.setId(1L);
        vo.setUserId(1001L);
        vo.setUserName("张三");
        vo.setBuildingId(1L);
        vo.setBuildingName("1号宿舍楼");
        vo.setAccessType(1);
        vo.setAccessResult(1);
        vo.setAccessTime(LocalDateTime.now());

        Page<DormAccessLogVO> page = new Page<>(1, 10);
        page.setRecords(Arrays.asList(vo));
        page.setTotal(1);

        when(accessLogService.page(1L, 10L, 1001L, 1L, 1, 1, null, null))
                .thenReturn(page);

        // 执行测试
        mockMvc.perform(get("/api/dorm/access-logs/page")
                        .param("current", "1")
                        .param("size", "10")
                        .param("userId", "1001")
                        .param("buildingId", "1")
                        .param("accessType", "1")
                        .param("accessResult", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].userName").value("张三"));

        // 验证调用
        verify(accessLogService, times(1))
                .page(1L, 10L, 1001L, 1L, 1, 1, null, null);
    }

    @Test
    @DisplayName("查询用户今日进出记录 - 成功")
    void testGetTodayAccessLogs_Success() throws Exception {
        // 准备Mock数据
        DormAccessLogVO vo1 = new DormAccessLogVO();
        vo1.setId(1L);
        vo1.setUserId(1001L);
        vo1.setAccessType(1); // 进入
        vo1.setAccessResult(1);
        vo1.setAccessTime(LocalDateTime.now());

        DormAccessLogVO vo2 = new DormAccessLogVO();
        vo2.setId(2L);
        vo2.setUserId(1001L);
        vo2.setAccessType(2); // 离开
        vo2.setAccessResult(1);
        vo2.setAccessTime(LocalDateTime.now());

        List<DormAccessLogVO> logs = Arrays.asList(vo1, vo2);
        when(accessLogService.getTodayAccessLogs(1001L)).thenReturn(logs);

        // 执行测试
        mockMvc.perform(get("/api/dorm/access-logs/today/1001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].accessType").value(1))
                .andExpect(jsonPath("$.data[1].accessType").value(2));

        // 验证调用
        verify(accessLogService, times(1)).getTodayAccessLogs(1001L);
    }

    @Test
    @DisplayName("统计楼栋今日进出人数 - 成功")
    void testCountTodayAccess_Success() throws Exception {
        // 准备Mock数据
        Map<String, Long> countMap = new HashMap<>();
        countMap.put("enterCount", 120L);
        countMap.put("leaveCount", 80L);
        countMap.put("currentCount", 40L);

        when(accessLogService.countTodayAccess(1L)).thenReturn(countMap);

        // 执行测试
        mockMvc.perform(get("/api/dorm/access-logs/count/today/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.enterCount").value(120))
                .andExpect(jsonPath("$.data.leaveCount").value(80))
                .andExpect(jsonPath("$.data.currentCount").value(40));

        // 验证调用
        verify(accessLogService, times(1)).countTodayAccess(1L);
    }
}
