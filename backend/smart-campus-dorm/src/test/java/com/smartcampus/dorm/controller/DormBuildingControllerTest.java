package com.smartcampus.dorm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.dorm.dto.DormBuildingDTO;
import com.smartcampus.dorm.service.DormBuildingService;
import com.smartcampus.dorm.vo.DormBuildingVO;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;

/**
 * 宿舍楼管理Controller测试类
 *
 * 测试覆盖:
 * 1. POST   /api/dorm/buildings      - 新增宿舍楼
 * 2. DELETE /api/dorm/buildings/{id} - 删除宿舍楼
 * 3. PUT    /api/dorm/buildings      - 修改宿舍楼
 * 4. GET    /api/dorm/buildings/{id} - 查询详情
 * 5. GET    /api/dorm/buildings/page - 分页查询
 *
 * @author BaSui
 * @date 2025-10-10
 */
@WebMvcTest(DormBuildingController.class)
@AutoConfigureMockMvc(addFilters = false) // 艹！禁用Security过滤器避免403
@ExtendWith(MockitoExtension.class)
@DisplayName("宿舍楼管理Controller测试")
class DormBuildingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DormBuildingService dormBuildingService;

    @Test
    @DisplayName("新增宿舍楼 - 成功")
    void testAdd_Success() throws Exception {
        // 准备Mock数据
        when(dormBuildingService.add(any(DormBuildingDTO.class))).thenReturn(1L);

        // 执行测试
        mockMvc.perform(post("/api/dorm/buildings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "buildingName": "1号宿舍楼",
                                    "buildingCode": "BUILD-001",
                                    "gender": 1,
                                    "floorCount": 6,
                                    "roomCount": 120,
                                    "managerName": "张三",
                                    "managerPhone": "13800138000",
                                    "status": 1
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(1));

        // 验证调用
        verify(dormBuildingService, times(1)).add(any(DormBuildingDTO.class));
    }

    @Test
    @DisplayName("删除宿舍楼 - 成功")
    void testDelete_Success() throws Exception {
        // 准备Mock数据
        when(dormBuildingService.removeById(1L)).thenReturn(true);

        // 执行测试
        mockMvc.perform(delete("/api/dorm/buildings/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        // 验证调用
        verify(dormBuildingService, times(1)).removeById(1L);
    }

    @Test
    @DisplayName("修改宿舍楼 - 成功")
    void testModify_Success() throws Exception {
        // 准备Mock数据
        doNothing().when(dormBuildingService).modify(any(DormBuildingDTO.class));

        // 执行测试
        mockMvc.perform(put("/api/dorm/buildings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "id": 1,
                                    "buildingName": "1号宿舍楼（更新）",
                                    "buildingCode": "BUILD-001",
                                    "gender": 1,
                                    "floorCount": 6,
                                    "roomCount": 120,
                                    "managerName": "李四",
                                    "managerPhone": "13800138001",
                                    "status": 1
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        // 验证调用
        verify(dormBuildingService, times(1)).modify(any(DormBuildingDTO.class));
    }

    @Test
    @DisplayName("查询宿舍楼详情 - 成功")
    void testGet_Success() throws Exception {
        // 准备Mock数据
        DormBuildingVO vo = new DormBuildingVO();
        vo.setId(1L);
        vo.setBuildingName("1号宿舍楼");
        vo.setGender(1);
        vo.setFloorCount(6);
        vo.setRoomCount(120);
        vo.setManagerName("张三");
        vo.setManagerPhone("13800138000");
        vo.setStatus(1);

        when(dormBuildingService.getVoById(1L)).thenReturn(vo);

        // 执行测试
        mockMvc.perform(get("/api/dorm/buildings/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.buildingName").value("1号宿舍楼"))
                .andExpect(jsonPath("$.data.managerName").value("张三"));

        // 验证调用
        verify(dormBuildingService, times(1)).getVoById(1L);
    }

    @Test
    @DisplayName("分页查询宿舍楼 - 成功")
    @SuppressWarnings("unchecked") // MyBatis-Plus Page 类型擦除
    void testPage_Success() throws Exception {
        // 准备Mock数据
        DormBuildingVO vo = new DormBuildingVO();
        vo.setId(1L);
        vo.setBuildingName("1号宿舍楼");
        vo.setGender(1);
        vo.setFloorCount(6);
        vo.setRoomCount(120);

        PageResult<DormBuildingVO> pageResult = new PageResult<>();
        pageResult.setRecords(Arrays.asList(vo));
        pageResult.setTotal(1L);

        when(dormBuildingService.pageQuery(any(Page.class))).thenReturn(pageResult);

        // 执行测试
        mockMvc.perform(get("/api/dorm/buildings/page")
                        .param("current", "1")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].buildingName").value("1号宿舍楼"));

        // 验证调用
        verify(dormBuildingService, times(1)).pageQuery(any(Page.class));
    }
}
