package com.smartcampus.dorm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.dorm.dto.ApproveTransferDTO;
import com.smartcampus.dorm.dto.TransferRequestDTO;
import com.smartcampus.dorm.service.DormTransferRequestService;
import com.smartcampus.dorm.vo.DormTransferRequestVO;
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
 * 宿舍调换申请Controller测试类
 *
 * 测试覆盖:
 * 1. POST   /api/dorm/transfer-requests/submit         - 提交调换申请
 * 2. POST   /api/dorm/transfer-requests/approve        - 审批调换申请
 * 3. POST   /api/dorm/transfer-requests/cancel/{id}    - 取消调换申请
 * 4. DELETE /api/dorm/transfer-requests/{id}           - 删除调换申请
 * 5. GET    /api/dorm/transfer-requests/{id}           - 查询详情
 * 6. GET    /api/dorm/transfer-requests/page           - 分页查询
 *
 * @author BaSui
 * @date 2025-10-10
 */
@WebMvcTest(DormTransferRequestController.class)
@AutoConfigureMockMvc(addFilters = false) // 艹！禁用Security过滤器避免403
@ExtendWith(MockitoExtension.class)
@DisplayName("宿舍调换申请Controller测试")
class DormTransferRequestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DormTransferRequestService transferRequestService;

    @Test
    @DisplayName("提交调换申请 - 成功")
    void testSubmit_Success() throws Exception {
        // 准备Mock数据
        when(transferRequestService.submit(any(TransferRequestDTO.class))).thenReturn(1L);

        // 执行测试
        mockMvc.perform(post("/api/dorm/transfer-requests/submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "studentId": 1001,
                                    "fromRoomId": 1,
                                    "toRoomId": 2,
                                    "reason": "离家近一些"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(1));

        // 验证调用
        verify(transferRequestService, times(1)).submit(any(TransferRequestDTO.class));
    }

    @Test
    @DisplayName("审批调换申请 - 成功")
    void testApprove_Success() throws Exception {
        // 准备Mock数据
        doNothing().when(transferRequestService).approve(any(ApproveTransferDTO.class));

        // 执行测试
        mockMvc.perform(post("/api/dorm/transfer-requests/approve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "requestId": 1,
                                    "approved": true,
                                    "reviewReason": "同意调换"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        // 验证调用
        verify(transferRequestService, times(1)).approve(any(ApproveTransferDTO.class));
    }

    @Test
    @DisplayName("取消调换申请 - 成功")
    void testCancel_Success() throws Exception {
        // 准备Mock数据
        doNothing().when(transferRequestService).cancel(1L);

        // 执行测试
        mockMvc.perform(post("/api/dorm/transfer-requests/cancel/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        // 验证调用
        verify(transferRequestService, times(1)).cancel(1L);
    }

    @Test
    @DisplayName("删除调换申请 - 成功")
    void testDelete_Success() throws Exception {
        // 准备Mock数据
        doNothing().when(transferRequestService).delete(1L);

        // 执行测试
        mockMvc.perform(delete("/api/dorm/transfer-requests/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        // 验证调用
        verify(transferRequestService, times(1)).delete(1L);
    }

    @Test
    @DisplayName("查询调换申请详情 - 成功")
    void testGetDetail_Success() throws Exception {
        // 准备Mock数据
        DormTransferRequestVO vo = new DormTransferRequestVO();
        vo.setId(1L);
        vo.setStudentId(1001L);
        vo.setStudentName("张三");
        vo.setFromRoomId(1L);
        vo.setFromRoomNumber("301");
        vo.setToRoomId(2L);
        vo.setToRoomNumber("302");
        vo.setTransferReason("离家近");
        vo.setRequestStatus(0);
        vo.setCreateTime(LocalDateTime.now());

        when(transferRequestService.getDetail(1L)).thenReturn(vo);

        // 执行测试
        mockMvc.perform(get("/api/dorm/transfer-requests/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.studentName").value("张三"))
                .andExpect(jsonPath("$.data.transferReason").value("离家近")); // 艹！字段名是transferReason不是reason

        // 验证调用
        verify(transferRequestService, times(1)).getDetail(1L);
    }

    @Test
    @DisplayName("分页查询调换申请 - 成功")
    void testPage_Success() throws Exception {
        // 准备Mock数据
        DormTransferRequestVO vo = new DormTransferRequestVO();
        vo.setId(1L);
        vo.setStudentId(1001L);
        vo.setStudentName("张三");
        vo.setFromRoomNumber("301");
        vo.setToRoomNumber("302");
        vo.setRequestStatus(0);

        Page<DormTransferRequestVO> page = new Page<>(1, 10);
        page.setRecords(Arrays.asList(vo));
        page.setTotal(1);

        when(transferRequestService.page(1L, 10L, 1001L, 0)).thenReturn(page);

        // 执行测试
        mockMvc.perform(get("/api/dorm/transfer-requests/page")
                        .param("current", "1")
                        .param("size", "10")
                        .param("studentId", "1001")
                        .param("requestStatus", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].studentName").value("张三"));

        // 验证调用
        verify(transferRequestService, times(1)).page(1L, 10L, 1001L, 0);
    }
}
