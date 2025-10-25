package com.smartcampus.system.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.system.entity.Role;
import com.smartcampus.system.service.RoleMenuService;
import com.smartcampus.system.service.RoleService;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = com.smartcampus.system.SpringBootTestConfig.class)
@DisplayName("RoleController 测试")
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class RoleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private RoleService roleService;

    @MockBean
    private RoleMenuService roleMenuService;

    // Mock other services that are pulled in by TestConfig's @ComponentScan

    private Role testRole;

    @BeforeEach
    void setUp() {
        testRole = new Role();
        testRole.setId(1L);
        testRole.setRoleName("管理员");
        testRole.setRoleKey("ADMIN");
        testRole.setStatus(1);
    }

    @Test
    @DisplayName("should_ReturnPagedRoles_when_ListRoles")
    @WithMockUser(authorities = "system:role:query")
    void should_ReturnPagedRoles_when_ListRoles() throws Exception {
        // Arrange
        Page<Role> page = new Page<>(1L, 10L);
        page.setRecords(Collections.singletonList(testRole));
        page.setTotal(1L);
        given(roleService.listRoles(anyLong(), anyLong(), any(), any(), any())).willReturn(page);

        // Act & Assert
        mockMvc.perform(get("/api/roles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records[0].roleName").value("管理员"));
    }

    @Test
    @DisplayName("should_ReturnAllRoles_when_ListAllRoles")
    @WithMockUser(authorities = "system:role:query")
    void should_ReturnAllRoles_when_ListAllRoles() throws Exception {
        // Arrange
        given(roleService.listAllRoles()).willReturn(Collections.singletonList(testRole));

        // Act & Assert
        mockMvc.perform(get("/api/roles/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].roleName").value("管理员"));
    }

    @Test
    @DisplayName("should_ReturnRole_when_GetRoleById")
    @WithMockUser(authorities = "system:role:query")
    void should_ReturnRole_when_GetRoleById() throws Exception {
        // Arrange
        given(roleService.getRoleById(1L)).willReturn(testRole);

        // Act & Assert
        mockMvc.perform(get("/api/roles/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.roleName").value("管理员"));
    }

    @Test
    @DisplayName("should_ReturnSuccess_when_CreateRole")
    @WithMockUser(authorities = "system:role:create")
    void should_ReturnSuccess_when_CreateRole() throws Exception {
        // Arrange
        given(roleService.createRole(any(Role.class))).willReturn(true);

        // Act & Assert
        mockMvc.perform(post("/api/roles")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testRole)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    @DisplayName("should_ReturnSuccess_when_UpdateRole")
    @WithMockUser(authorities = "system:role:update")
    void should_ReturnSuccess_when_UpdateRole() throws Exception {
        // Arrange
        given(roleService.updateRole(any(Role.class))).willReturn(true);

        // Act & Assert
        mockMvc.perform(put("/api/roles/{id}", 1L)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testRole)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    @DisplayName("should_ReturnSuccess_when_DeleteRole")
    @WithMockUser(authorities = "system:role:delete")
    void should_ReturnSuccess_when_DeleteRole() throws Exception {
        // Arrange
        given(roleService.deleteRole(1L)).willReturn(true);

        // Act & Assert
        mockMvc.perform(delete("/api/roles/{id}", 1L)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    @DisplayName("should_ReturnSuccess_when_BatchDeleteRoles")
    @WithMockUser(authorities = "system:role:delete")
    void should_ReturnSuccess_when_BatchDeleteRoles() throws Exception {
        // Arrange
        List<Long> ids = Arrays.asList(1L, 2L);
        given(roleService.batchDeleteRoles(ids)).willReturn(true);

        // Act & Assert
        mockMvc.perform(delete("/api/roles/batch")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ids)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    @DisplayName("should_ReturnSuccess_when_AssignMenusToRole")
    @WithMockUser(authorities = "system:role:assign")
    void should_ReturnSuccess_when_AssignMenusToRole() throws Exception {
        // Arrange
        List<Long> menuIds = Arrays.asList(101L, 102L);
        given(roleMenuService.assignMenusToRole(anyLong(), any())).willReturn(true);

        // Act & Assert
        mockMvc.perform(put("/api/roles/{roleId}/menus", 1L)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(menuIds)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    @DisplayName("should_ReturnMenuIds_when_ListMenuIdsByRoleId")
    @WithMockUser(authorities = "system:role:query")
    void should_ReturnMenuIds_when_ListMenuIdsByRoleId() throws Exception {
        // Arrange
        List<Long> menuIds = Arrays.asList(101L, 102L);
        given(roleMenuService.listMenuIdsByRoleId(1L)).willReturn(menuIds);

        // Act & Assert
        mockMvc.perform(get("/api/roles/{roleId}/menus", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0]").value(101L))
                .andExpect(jsonPath("$.data[1]").value(102L));
    }
}