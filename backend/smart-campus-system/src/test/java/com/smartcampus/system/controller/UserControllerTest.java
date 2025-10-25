package com.smartcampus.system.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import com.smartcampus.system.service.DepartmentService;
import org.springframework.boot.test.mock.mockito.MockBean;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = com.smartcampus.system.SpringBootTestConfig.class)
@DisplayName("UserController 测试")
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @MockBean
    private DepartmentService departmentService; // Mock掉其他Controller的依赖

    @Autowired
    private ObjectMapper objectMapper;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setRealName("Test User");
        testUser.setStatus(1);
    }

    @Test
    @DisplayName("should_ReturnPagedUsers_when_ListUsersWithDefaultParams")
    @WithMockUser(authorities = "system:user:query")
    void should_ReturnPagedUsers_when_ListUsersWithDefaultParams() throws Exception {
        // Arrange
        Page<User> userPage = new Page<>(1, 10);
        userPage.setRecords(Collections.singletonList(testUser));
        userPage.setTotal(1);
        given(userService.listUsers(1L, 10L, null, null, null)).willReturn(userPage);

        // Act & Assert
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records[0].username").value("testuser"))
                .andExpect(jsonPath("$.data.total").value(1));
    }

    @Test
    @DisplayName("should_ReturnUser_when_GetUserById")
    @WithMockUser(authorities = "system:user:query")
    void should_ReturnUser_when_GetUserById() throws Exception {
        // Arrange
        given(userService.getUserById(1L)).willReturn(testUser);

        // Act & Assert
        mockMvc.perform(get("/api/users/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.username").value("testuser"));
    }

    @Test
    @DisplayName("should_ReturnSuccess_when_CreateUser")
    @WithMockUser(authorities = "system:user:create")
    void should_ReturnSuccess_when_CreateUser() throws Exception {
        // Arrange
        given(userService.createUser(any(User.class))).willReturn(true);

        // Act & Assert
        mockMvc.perform(post("/api/users")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testUser)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    @DisplayName("should_ReturnSuccess_when_UpdateUser")
    @WithMockUser(authorities = "system:user:update")
    void should_ReturnSuccess_when_UpdateUser() throws Exception {
        // Arrange
        given(userService.updateUser(any(User.class))).willReturn(true);

        // Act & Assert
        mockMvc.perform(put("/api/users/{id}", 1L)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testUser)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    @DisplayName("should_ReturnSuccess_when_DeleteUser")
    @WithMockUser(authorities = "system:user:delete")
    void should_ReturnSuccess_when_DeleteUser() throws Exception {
        // Arrange
        given(userService.deleteUser(1L)).willReturn(true);

        // Act & Assert
        mockMvc.perform(delete("/api/users/{id}", 1L)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));
    }
}