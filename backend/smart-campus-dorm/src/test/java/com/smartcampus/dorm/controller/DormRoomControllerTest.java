package com.smartcampus.dorm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.dorm.dto.DormRoomDTO;
import com.smartcampus.dorm.service.DormRoomService;
import com.smartcampus.dorm.vo.DormRoomVO;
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
 * 宿舍房间管理Controller测试类
 *
 * 测试覆盖:
 * 1. POST   /api/dorm/rooms           - 新增房间
 * 2. DELETE /api/dorm/rooms/{id}      - 删除房间
 * 3. PUT    /api/dorm/rooms           - 修改房间
 * 4. GET    /api/dorm/rooms/{id}      - 查询详情
 * 5. GET    /api/dorm/rooms/page      - 分页查询
 * 6. GET    /api/dorm/rooms/available - 查询可用房间
 *
 * @author BaSui
 * @date 2025-10-10
 */
@WebMvcTest(DormRoomController.class)
@AutoConfigureMockMvc(addFilters = false) // 艹！禁用Security过滤器避免403
@ExtendWith(MockitoExtension.class)
@DisplayName("宿舍房间管理Controller测试")
class DormRoomControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DormRoomService dormRoomService;

    @Test
    @DisplayName("新增房间 - 成功")
    void testAdd_Success() throws Exception {
        // 准备Mock数据
        when(dormRoomService.add(any(DormRoomDTO.class))).thenReturn(1L);

        // 执行测试
        mockMvc.perform(post("/api/dorm/rooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "buildingId": 1,
                                    "roomNumber": "301",
                                    "floor": 3,
                                    "capacity": 4,
                                    "roomType": 1,
                                    "status": 1
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(1));

        // 验证调用
        verify(dormRoomService, times(1)).add(any(DormRoomDTO.class));
    }

    @Test
    @DisplayName("删除房间 - 成功")
    void testDelete_Success() throws Exception {
        // 准备Mock数据
        when(dormRoomService.removeById(1L)).thenReturn(true);

        // 执行测试
        mockMvc.perform(delete("/api/dorm/rooms/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        // 验证调用
        verify(dormRoomService, times(1)).removeById(1L);
    }

    @Test
    @DisplayName("修改房间 - 成功")
    void testModify_Success() throws Exception {
        // 准备Mock数据
        doNothing().when(dormRoomService).modify(any(DormRoomDTO.class));

        // 执行测试
        mockMvc.perform(put("/api/dorm/rooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "id": 1,
                                    "buildingId": 1,
                                    "roomNumber": "301",
                                    "floor": 3,
                                    "capacity": 6,
                                    "roomType": 1,
                                    "status": 1
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        // 验证调用
        verify(dormRoomService, times(1)).modify(any(DormRoomDTO.class));
    }

    @Test
    @DisplayName("查询房间详情 - 成功")
    void testGet_Success() throws Exception {
        // 准备Mock数据
        DormRoomVO vo = new DormRoomVO();
        vo.setId(1L);
        vo.setBuildingId(1L);
        vo.setBuildingName("1号宿舍楼");
        vo.setRoomNumber("301");
        vo.setFloor(3);
        vo.setCapacity(4);
        vo.setOccupied(2);
        vo.setRoomType("标准间");
        vo.setStatus(1);

        when(dormRoomService.getVoById(1L)).thenReturn(vo);

        // 执行测试
        mockMvc.perform(get("/api/dorm/rooms/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.roomNumber").value("301"))
                .andExpect(jsonPath("$.data.buildingName").value("1号宿舍楼"));

        // 验证调用
        verify(dormRoomService, times(1)).getVoById(1L);
    }

    @Test
    @DisplayName("分页查询房间 - 成功")
    @SuppressWarnings("unchecked") // MyBatis-Plus Page 类型擦除
    void testPage_Success() throws Exception {
        // 准备Mock数据
        DormRoomVO vo = new DormRoomVO();
        vo.setId(1L);
        vo.setBuildingId(1L);
        vo.setRoomNumber("301");
        vo.setFloor(3);
        vo.setCapacity(4);
        vo.setOccupied(2);

        PageResult<DormRoomVO> pageResult = new PageResult<>();
        pageResult.setRecords(Arrays.asList(vo));
        pageResult.setTotal(1L);

        when(dormRoomService.pageQuery(any(Page.class), eq(1L))).thenReturn(pageResult);

        // 执行测试
        mockMvc.perform(get("/api/dorm/rooms/page")
                        .param("current", "1")
                        .param("size", "10")
                        .param("buildingId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].roomNumber").value("301"));

        // 验证调用
        verify(dormRoomService, times(1)).pageQuery(any(Page.class), eq(1L));
    }

    @Test
    @DisplayName("查询可用房间 - 成功")
    void testListAvailable_Success() throws Exception {
        // 准备Mock数据
        DormRoomVO vo1 = new DormRoomVO();
        vo1.setId(1L);
        vo1.setRoomNumber("301");
        vo1.setCapacity(4);
        vo1.setOccupied(2);

        DormRoomVO vo2 = new DormRoomVO();
        vo2.setId(2L);
        vo2.setRoomNumber("302");
        vo2.setCapacity(4);
        vo2.setOccupied(1);

        List<DormRoomVO> availableRooms = Arrays.asList(vo1, vo2);
        when(dormRoomService.listAvailableRooms(1L)).thenReturn(availableRooms);

        // 执行测试
        mockMvc.perform(get("/api/dorm/rooms/available")
                        .param("buildingId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].roomNumber").value("301"));

        // 验证调用
        verify(dormRoomService, times(1)).listAvailableRooms(1L);
    }
}
