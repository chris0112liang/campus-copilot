package com.smartcampus.dorm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.dorm.dto.AssignmentDTO;
import com.smartcampus.dorm.dto.CheckOutDTO;
import com.smartcampus.dorm.service.DormAssignmentService;
import com.smartcampus.dorm.vo.DormAssignmentVO;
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
 * 宿舍分配管理Controller测试类
 *
 * 测试覆盖:
 * 1. POST   /api/dorm/assignments/assign         - 分配宿舍
 * 2. POST   /api/dorm/assignments/checkout       - 学生退宿
 * 3. DELETE /api/dorm/assignments/{id}           - 删除分配记录
 * 4. GET    /api/dorm/assignments/page           - 分页查询
 * 5. GET    /api/dorm/assignments/student/{id}   - 查询学生当前宿舍
 *
 * @author BaSui
 * @date 2025-10-10
 */
@WebMvcTest(DormAssignmentController.class)
@AutoConfigureMockMvc(addFilters = false) // 艹！禁用Security过滤器避免403
@ExtendWith(MockitoExtension.class)
@DisplayName("宿舍分配管理Controller测试")
class DormAssignmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DormAssignmentService dormAssignmentService;

    @Test
    @DisplayName("分配宿舍 - 成功")
    void testAssign_Success() throws Exception {
        // 准备Mock数据
        when(dormAssignmentService.assign(any(AssignmentDTO.class))).thenReturn(1L);

        // 执行测试
        mockMvc.perform(post("/api/dorm/assignments/assign")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "roomId": 1,
                                    "studentId": 1001,
                                    "bedNumber": "A1",
                                    "checkInDate": "2025-09-01"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(1));

        // 验证调用
        verify(dormAssignmentService, times(1)).assign(any(AssignmentDTO.class));
    }

    @Test
    @DisplayName("学生退宿 - 成功")
    void testCheckOut_Success() throws Exception {
        // 准备Mock数据
        doNothing().when(dormAssignmentService).checkOut(any(CheckOutDTO.class));

        // 执行测试
        mockMvc.perform(post("/api/dorm/assignments/checkout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "assignmentId": 1,
                                    "checkOutDate": "2025-06-30"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        // 验证调用
        verify(dormAssignmentService, times(1)).checkOut(any(CheckOutDTO.class));
    }

    @Test
    @DisplayName("删除分配记录 - 成功")
    void testDelete_Success() throws Exception {
        // 准备Mock数据
        when(dormAssignmentService.removeById(1L)).thenReturn(true);

        // 执行测试
        mockMvc.perform(delete("/api/dorm/assignments/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        // 验证调用
        verify(dormAssignmentService, times(1)).removeById(1L);
    }

    @Test
    @DisplayName("分页查询分配记录 - 成功")
    @SuppressWarnings("unchecked") // MyBatis-Plus Page 类型擦除
    void testPage_Success() throws Exception {
        // 准备Mock数据
        DormAssignmentVO vo = new DormAssignmentVO();
        vo.setId(1L);
        vo.setRoomId(1L);
        vo.setStudentId(1001L);
        vo.setStudentName("张三");
        vo.setBuildingName("1号宿舍楼");
        vo.setRoomNumber("301");
        vo.setBedNumber("A1");
        vo.setCheckInDate(LocalDate.now());
        vo.setStatus(1);

        PageResult<DormAssignmentVO> pageResult = new PageResult<>();
        pageResult.setRecords(Arrays.asList(vo));
        pageResult.setTotal(1L);

        when(dormAssignmentService.pageQuery(any(Page.class), eq(1L), eq(1001L)))
                .thenReturn(pageResult);

        // 执行测试
        mockMvc.perform(get("/api/dorm/assignments/page")
                        .param("current", "1")
                        .param("size", "10")
                        .param("roomId", "1")
                        .param("studentId", "1001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].studentName").value("张三"))
                .andExpect(jsonPath("$.data.records[0].roomNumber").value("301"));

        // 验证调用
        verify(dormAssignmentService, times(1))
                .pageQuery(any(Page.class), eq(1L), eq(1001L));
    }

    @Test
    @DisplayName("查询学生当前宿舍 - 成功")
    void testGetStudentCurrentDorm_Success() throws Exception {
        // 准备Mock数据
        DormAssignmentVO vo = new DormAssignmentVO();
        vo.setId(1L);
        vo.setStudentId(1001L);
        vo.setStudentName("张三");
        vo.setBuildingName("1号宿舍楼");
        vo.setRoomNumber("301");
        vo.setBedNumber("A1");
        vo.setStatus(1);

        when(dormAssignmentService.getStudentCurrentDorm(1001L)).thenReturn(vo);

        // 执行测试
        mockMvc.perform(get("/api/dorm/assignments/student/1001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.studentName").value("张三"))
                .andExpect(jsonPath("$.data.roomNumber").value("301"));

        // 验证调用
        verify(dormAssignmentService, times(1)).getStudentCurrentDorm(1001L);
    }

    @Test
    @DisplayName("查询学生当前宿舍 - 未分配")
    void testGetStudentCurrentDorm_NotAssigned() throws Exception {
        // 准备Mock数据 - 学生未分配宿舍
        when(dormAssignmentService.getStudentCurrentDorm(1001L)).thenReturn(null);

        // 执行测试
        mockMvc.perform(get("/api/dorm/assignments/student/1001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isEmpty());

        // 验证调用
        verify(dormAssignmentService, times(1)).getStudentCurrentDorm(1001L);
    }
}
