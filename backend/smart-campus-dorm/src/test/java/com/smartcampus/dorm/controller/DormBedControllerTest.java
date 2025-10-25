package com.smartcampus.dorm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.dorm.dto.DormBedDTO;
import com.smartcampus.dorm.dto.OccupyBedDTO;
import com.smartcampus.dorm.service.DormBedService;
import com.smartcampus.dorm.vo.DormBedVO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;

/**
 * 宿舍床位管理Controller测试类
 *
 * 测试覆盖:
 * 1. POST   /api/dorm/beds                  - 新增床位
 * 2. DELETE /api/dorm/beds/{id}             - 删除床位
 * 3. PUT    /api/dorm/beds                  - 更新床位
 * 4. GET    /api/dorm/beds/{id}             - 查询详情
 * 5. GET    /api/dorm/beds/page             - 分页查询
 * 6. GET    /api/dorm/beds/available/{roomId} - 查询房间可用床位
 * 7. POST   /api/dorm/beds/occupy           - 占用床位
 * 8. POST   /api/dorm/beds/release/{bedId}  - 释放床位
 *
 * @author BaSui
 * @date 2025-10-10
 */
@WebMvcTest(DormBedController.class)
@AutoConfigureMockMvc(addFilters = false) // 艹！禁用Security过滤器避免403
@ExtendWith(MockitoExtension.class)
@DisplayName("宿舍床位管理Controller测试")
class DormBedControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DormBedService dormBedService;

    @Test
    @DisplayName("新增床位 - 成功")
    void testAdd_Success() throws Exception {
        // 准备Mock数据
        when(dormBedService.add(any(DormBedDTO.class))).thenReturn(1L);

        // 执行测试
        mockMvc.perform(post("/api/dorm/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "roomId": 1,
                                    "bedNumber": "A1",
                                    "bedType": 1,
                                    "bedStatus": 1
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(1));

        // 验证调用
        verify(dormBedService, times(1)).add(any(DormBedDTO.class));
    }

    @Test
    @DisplayName("删除床位 - 成功")
    void testDelete_Success() throws Exception {
        // 准备Mock数据
        doNothing().when(dormBedService).delete(1L);

        // 执行测试
        mockMvc.perform(delete("/api/dorm/beds/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        // 验证调用
        verify(dormBedService, times(1)).delete(1L);
    }

    @Test
    @DisplayName("更新床位 - 成功")
    void testUpdate_Success() throws Exception {
        // 准备Mock数据
        doNothing().when(dormBedService).update(any(DormBedDTO.class));

        // 执行测试
        mockMvc.perform(put("/api/dorm/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "id": 1,
                                    "roomId": 1,
                                    "bedNumber": "A1",
                                    "bedType": 1,
                                    "bedStatus": 2
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        // 验证调用
        verify(dormBedService, times(1)).update(any(DormBedDTO.class));
    }

    @Test
    @DisplayName("查询床位详情 - 成功")
    void testGetDetail_Success() throws Exception {
        // 准备Mock数据
        DormBedVO vo = new DormBedVO();
        vo.setId(1L);
        vo.setRoomId(1L);
        vo.setRoomNumber("301");
        vo.setBuildingName("1号宿舍楼");
        vo.setBedNumber("A1");
        vo.setBedStatus(1);
        vo.setBedStatus(1);

        when(dormBedService.getDetail(1L)).thenReturn(vo);

        // 执行测试
        mockMvc.perform(get("/api/dorm/beds/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.bedNumber").value("A1"))
                .andExpect(jsonPath("$.data.roomNumber").value("301"));

        // 验证调用
        verify(dormBedService, times(1)).getDetail(1L);
    }

    @Test
    @DisplayName("分页查询床位 - 成功")
    void testPage_Success() throws Exception {
        // 准备Mock数据
        DormBedVO vo = new DormBedVO();
        vo.setId(1L);
        vo.setRoomId(1L);
        vo.setBedNumber("A1");
        vo.setBedStatus(1);

        Page<DormBedVO> page = new Page<>(1, 10);
        page.setRecords(Arrays.asList(vo));
        page.setTotal(1);

        when(dormBedService.page(1L, 10L, 1L, 1)).thenReturn(page);

        // 执行测试
        mockMvc.perform(get("/api/dorm/beds/page")
                        .param("current", "1")
                        .param("size", "10")
                        .param("roomId", "1")
                        .param("bedStatus", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].bedNumber").value("A1"));

        // 验证调用
        verify(dormBedService, times(1)).page(1L, 10L, 1L, 1);
    }

    @Test
    @DisplayName("查询房间可用床位 - 成功")
    void testGetAvailableBeds_Success() throws Exception {
        // 准备Mock数据
        DormBedVO vo1 = new DormBedVO();
        vo1.setId(1L);
        vo1.setBedNumber("A1");
        vo1.setBedStatus(1);

        DormBedVO vo2 = new DormBedVO();
        vo2.setId(2L);
        vo2.setBedNumber("A2");
        vo2.setBedStatus(1);

        List<DormBedVO> beds = Arrays.asList(vo1, vo2);
        when(dormBedService.getAvailableBeds(1L)).thenReturn(beds);

        // 执行测试
        mockMvc.perform(get("/api/dorm/beds/available/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].bedNumber").value("A1"));

        // 验证调用
        verify(dormBedService, times(1)).getAvailableBeds(1L);
    }

    @Test
    @DisplayName("占用床位 - 成功")
    void testOccupyBed_Success() throws Exception {
        // 准备Mock数据
        doNothing().when(dormBedService).occupyBed(any(OccupyBedDTO.class));

        // 执行测试
        mockMvc.perform(post("/api/dorm/beds/occupy")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "bedId": 1,
                                    "studentId": 1001
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        // 验证调用
        verify(dormBedService, times(1)).occupyBed(any(OccupyBedDTO.class));
    }

    @Test
    @DisplayName("释放床位 - 成功")
    void testReleaseBed_Success() throws Exception {
        // 准备Mock数据
        doNothing().when(dormBedService).releaseBed(1L);

        // 执行测试
        mockMvc.perform(post("/api/dorm/beds/release/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        // 验证调用
        verify(dormBedService, times(1)).releaseBed(1L);
    }
}
