package com.smartcampus.system.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.system.dto.PositionDTO;
import com.smartcampus.system.service.PositionService;
import com.smartcampus.system.vo.PositionVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doNothing;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 岗位控制器测试类 - TDD Test First
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 岗位管理API测试 - 完整的CRUD + 关联管理测试
 */
@SpringBootTest(classes = com.smartcampus.system.SpringBootTestConfig.class)
@DisplayName("PositionController 测试")
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class PositionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PositionService positionService;

    // Mock other services that are pulled in by TestConfig's @ComponentScan
    @MockBean
    private com.smartcampus.system.service.UserService userService;
    @MockBean
    private com.smartcampus.system.service.RoleService roleService;

    private PositionVO testPosition;
    private PositionDTO testPositionDTO;

    @BeforeEach
    void setUp() {
        // 测试数据：辅导员岗位
        testPosition = new PositionVO();
        testPosition.setId(1L);
        testPosition.setName("辅导员");
        testPosition.setCode("COUNSELOR");
        testPosition.setDescription("负责学生思想政治教育、日常管理等工作");
        testPosition.setDepartmentId(1000L);
        testPosition.setDepartmentName("计算机学院");
        testPosition.setSortOrder(1);
        testPosition.setStatus(1);
        testPosition.setUserCount(5L);

        testPositionDTO = new PositionDTO();
        testPositionDTO.setName("辅导员");
        testPositionDTO.setCode("COUNSELOR");
        testPositionDTO.setDescription("负责学生思想政治教育、日常管理等工作");
        testPositionDTO.setDepartmentId(1000L);
        testPositionDTO.setSortOrder(1);
        testPositionDTO.setStatus(1);
    }

    // ========== 基本CRUD测试 ==========

    @Test
    @DisplayName("should_ReturnPagedPositions_when_ListPositions")
    @WithMockUser(authorities = "system:position:query")
    void should_ReturnPagedPositions_when_ListPositions() throws Exception {
        // Arrange
        PageResult<PositionVO> pageResult = new PageResult<>();
        pageResult.setRecords(Collections.singletonList(testPosition));
        pageResult.setTotal(1L);
        given(positionService.getPositionPage(anyInt(), anyInt(), any(), any(), any()))
                .willReturn(pageResult);

        // Act & Assert
        mockMvc.perform(get("/api/positions")
                        .param("page", "1")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records[0].name").value("辅导员"))
                .andExpect(jsonPath("$.data.records[0].code").value("COUNSELOR"));
    }

    @Test
    @DisplayName("should_ReturnPosition_when_GetPositionById")
    @WithMockUser(authorities = "system:position:query")
    void should_ReturnPosition_when_GetPositionById() throws Exception {
        // Arrange
        given(positionService.getPosition(1L)).willReturn(testPosition);

        // Act & Assert
        mockMvc.perform(get("/api/positions/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.name").value("辅导员"))
                .andExpect(jsonPath("$.data.userCount").value(5));
    }

    @Test
    @DisplayName("should_ReturnSuccess_when_CreatePosition")
    @WithMockUser(authorities = "system:position:create")
    void should_ReturnSuccess_when_CreatePosition() throws Exception {
        // Arrange
        given(positionService.createPosition(any(PositionDTO.class))).willReturn(1L);

        // Act & Assert
        mockMvc.perform(post("/api/positions")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testPositionDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(1));
    }

    @Test
    @DisplayName("should_ReturnSuccess_when_UpdatePosition")
    @WithMockUser(authorities = "system:position:update")
    void should_ReturnSuccess_when_UpdatePosition() throws Exception {
        // Arrange
        testPositionDTO.setId(1L);
        doNothing().when(positionService).updatePosition(any(PositionDTO.class));

        // Act & Assert
        mockMvc.perform(put("/api/positions/{id}", 1L)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testPositionDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("should_ReturnSuccess_when_DeletePosition")
    @WithMockUser(authorities = "system:position:delete")
    void should_ReturnSuccess_when_DeletePosition() throws Exception {
        // Arrange
        doNothing().when(positionService).deletePosition(1L);

        // Act & Assert
        mockMvc.perform(delete("/api/positions/{id}", 1L)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    // ========== 启用/禁用测试 ==========

    @Test
    @DisplayName("should_ReturnSuccess_when_EnablePosition")
    @WithMockUser(authorities = "system:position:update")
    void should_ReturnSuccess_when_EnablePosition() throws Exception {
        // Arrange
        doNothing().when(positionService).enablePosition(1L);

        // Act & Assert
        mockMvc.perform(post("/api/positions/{id}/enable", 1L)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("should_ReturnSuccess_when_DisablePosition")
    @WithMockUser(authorities = "system:position:update")
    void should_ReturnSuccess_when_DisablePosition() throws Exception {
        // Arrange
        doNothing().when(positionService).disablePosition(1L);

        // Act & Assert
        mockMvc.perform(post("/api/positions/{id}/disable", 1L)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    // ========== 岗位-角色关联测试 ==========

    @Test
    @DisplayName("should_ReturnSuccess_when_AssignRolesToPosition")
    @WithMockUser(authorities = "system:position:assign")
    void should_ReturnSuccess_when_AssignRolesToPosition() throws Exception {
        // Arrange
        List<Long> roleIds = Arrays.asList(1L, 2L, 3L);
        doNothing().when(positionService).assignRolesToPosition(1L, roleIds);

        // Act & Assert
        mockMvc.perform(post("/api/positions/{id}/roles", 1L)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(roleIds)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("should_ReturnRoleIds_when_GetPositionRoles")
    @WithMockUser(authorities = "system:position:query")
    void should_ReturnRoleIds_when_GetPositionRoles() throws Exception {
        // Arrange
        List<Long> roleIds = Arrays.asList(1L, 2L, 3L);
        given(positionService.getPositionRoleIds(1L)).willReturn(roleIds);

        // Act & Assert
        mockMvc.perform(get("/api/positions/{id}/roles", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.length()").value(3));
    }

    // ========== 岗位-用户关联测试 ==========

    @Test
    @DisplayName("should_ReturnSuccess_when_AssignUsersToPosition")
    @WithMockUser(authorities = "system:position:assign")
    void should_ReturnSuccess_when_AssignUsersToPosition() throws Exception {
        // Arrange
        List<Long> userIds = Arrays.asList(101L, 102L, 103L);
        doNothing().when(positionService).batchAssignUsersToPosition(1L, userIds);

        // Act & Assert
        mockMvc.perform(post("/api/positions/{id}/users", 1L)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userIds)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("should_ReturnUserIds_when_GetPositionUsers")
    @WithMockUser(authorities = "system:position:query")
    void should_ReturnUserIds_when_GetPositionUsers() throws Exception {
        // Arrange
        List<Long> userIds = Arrays.asList(101L, 102L, 103L);
        given(positionService.getPositionUserIds(1L)).willReturn(userIds);

        // Act & Assert
        mockMvc.perform(get("/api/positions/{id}/users", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.length()").value(3));
    }

    @Test
    @DisplayName("should_ReturnSuccess_when_RemoveUserFromPosition")
    @WithMockUser(authorities = "system:position:assign")
    void should_ReturnSuccess_when_RemoveUserFromPosition() throws Exception {
        // Arrange
        doNothing().when(positionService).removeUserFromPosition(1L, 101L);

        // Act & Assert
        mockMvc.perform(delete("/api/positions/{positionId}/users/{userId}", 1L, 101L)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    // ========== 综合查询测试 ==========

    @Test
    @DisplayName("should_ReturnDepartmentPositions_when_GetDepartmentPositions")
    @WithMockUser(authorities = "system:position:query")
    void should_ReturnDepartmentPositions_when_GetDepartmentPositions() throws Exception {
        // Arrange
        List<PositionVO> positions = Collections.singletonList(testPosition);
        given(positionService.getDepartmentPositions(1000L)).willReturn(positions);

        // Act & Assert
        mockMvc.perform(get("/api/positions/department/{departmentId}", 1000L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].name").value("辅导员"));
    }

    @Test
    @DisplayName("should_ReturnUserCount_when_GetPositionUserCount")
    @WithMockUser(authorities = "system:position:query")
    void should_ReturnUserCount_when_GetPositionUserCount() throws Exception {
        // Arrange
        given(positionService.getPositionUserCount(1L)).willReturn(5L);

        // Act & Assert
        mockMvc.perform(get("/api/positions/{id}/user-count", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(5));
    }
}
