package com.smartcampus.dorm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.dorm.dto.HandleRepairDTO;
import com.smartcampus.dorm.dto.RepairDTO;
import com.smartcampus.dorm.service.DormRepairService;
import com.smartcampus.dorm.vo.DormRepairVO;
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
 * 宿舍报修管理Controller测试类
 *
 * 测试覆盖:
 * 1. POST   /api/dorm/repairs/submit - 提交报修申请
 * 2. POST   /api/dorm/repairs/handle - 处理报修
 * 3. DELETE /api/dorm/repairs/{id}   - 删除报修记录
 * 4. GET    /api/dorm/repairs/{id}   - 查询报修详情
 * 5. GET    /api/dorm/repairs/page   - 分页查询报修记录
 *
 * @author BaSui
 * @date 2025-10-10
 */
@WebMvcTest(DormRepairController.class)
@AutoConfigureMockMvc(addFilters = false) // 艹！禁用Security过滤器避免403
@ExtendWith(MockitoExtension.class)
@DisplayName("宿舍报修管理Controller测试")
class DormRepairControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DormRepairService dormRepairService;

    @Test
    @DisplayName("提交报修申请 - 成功")
    void testSubmit_Success() throws Exception {
        // 准备Mock数据
        when(dormRepairService.submit(any(RepairDTO.class))).thenReturn(1L);

        // 执行测试
        mockMvc.perform(post("/api/dorm/repairs/submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "roomId": 1,
                                    "title": "空调故障",
                                    "description": "空调制冷效果差",
                                    "repairType": "空调",
                                    "priority": 2
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(1));

        // 验证调用
        verify(dormRepairService, times(1)).submit(any(RepairDTO.class));
    }

    @Test
    @DisplayName("处理报修 - 成功")
    void testHandle_Success() throws Exception {
        // 准备Mock数据
        doNothing().when(dormRepairService).handle(any(HandleRepairDTO.class));

        // 执行测试
        mockMvc.perform(post("/api/dorm/repairs/handle")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "repairId": 1,
                                    "action": "start",
                                    "handlerId": 2001
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        // 验证调用
        verify(dormRepairService, times(1)).handle(any(HandleRepairDTO.class));
    }

    @Test
    @DisplayName("删除报修记录 - 成功")
    void testDelete_Success() throws Exception {
        // 准备Mock数据
        when(dormRepairService.removeById(1L)).thenReturn(true);

        // 执行测试
        mockMvc.perform(delete("/api/dorm/repairs/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        // 验证调用
        verify(dormRepairService, times(1)).removeById(1L);
    }

    @Test
    @DisplayName("查询报修详情 - 成功")
    void testGet_Success() throws Exception {
        // 准备Mock数据
        DormRepairVO vo = new DormRepairVO();
        vo.setId(1L);
        vo.setRoomId(1L);
        vo.setRoomNumber("301");
        vo.setBuildingName("1号宿舍楼");
        vo.setStudentId(1001L);
        vo.setStudentName("张三");
        vo.setTitle("空调故障");
        vo.setDescription("空调制冷效果差");
        vo.setRepairType("空调");
        vo.setPriority(2);
        vo.setStatus(0);
        vo.setCreateTime(LocalDateTime.now());

        when(dormRepairService.getVoById(1L)).thenReturn(vo);

        // 执行测试
        mockMvc.perform(get("/api/dorm/repairs/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.title").value("空调故障"))
                .andExpect(jsonPath("$.data.studentName").value("张三"));

        // 验证调用
        verify(dormRepairService, times(1)).getVoById(1L);
    }

    @Test
    @DisplayName("分页查询报修记录 - 成功")
    @SuppressWarnings("unchecked") // MyBatis-Plus Page 类型擦除
    void testPage_Success() throws Exception {
        // 准备Mock数据
        DormRepairVO vo = new DormRepairVO();
        vo.setId(1L);
        vo.setRoomId(1L);
        vo.setRoomNumber("301");
        vo.setTitle("空调故障");
        vo.setStatus(0);

        PageResult<DormRepairVO> pageResult = new PageResult<>();
        pageResult.setRecords(Arrays.asList(vo));
        pageResult.setTotal(1L);

        when(dormRepairService.pageQuery(any(Page.class), eq(0), eq(1001L)))
                .thenReturn(pageResult);

        // 执行测试
        mockMvc.perform(get("/api/dorm/repairs/page")
                        .param("current", "1")
                        .param("size", "10")
                        .param("status", "0")
                        .param("studentId", "1001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].title").value("空调故障"));

        // 验证调用
        verify(dormRepairService, times(1))
                .pageQuery(any(Page.class), eq(0), eq(1001L));
    }
}
