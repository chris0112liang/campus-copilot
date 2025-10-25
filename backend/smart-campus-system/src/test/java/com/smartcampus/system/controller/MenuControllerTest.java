package com.smartcampus.system.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartcampus.common.model.vo.MenuTreeVO;
import com.smartcampus.system.entity.Menu;
import com.smartcampus.system.service.MenuService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = com.smartcampus.system.SpringBootTestConfig.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@DisplayName("MenuController 测试")
class MenuControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private MenuService menuService;

    // Mock other services that are pulled in by TestConfig's @ComponentScan
    @MockBean
    private com.smartcampus.system.service.UserService userService;

    private Menu testMenu;

    @BeforeEach
    void setUp() {
        testMenu = new Menu();
        testMenu.setId(1L);
        testMenu.setMenuName("系统管理");
        testMenu.setPerms("system");
        testMenu.setType(1); // 1 for Directory
        testMenu.setStatus(1);
    }

    @Test
    @DisplayName("should_ReturnMenuTree_when_ListMenuTree")
    @WithMockUser(authorities = "system:menu:query")
    void should_ReturnMenuTree_when_ListMenuTree() throws Exception {
        given(menuService.listMenuTree(any(), any())).willReturn(Collections.singletonList(testMenu));

        mockMvc.perform(get("/api/menus/tree"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].menuName").value("系统管理"));
    }

    @Test
    @DisplayName("should_ReturnAllMenus_when_ListAllMenus")
    @WithMockUser(authorities = "system:menu:query")
    void should_ReturnAllMenus_when_ListAllMenus() throws Exception {
        given(menuService.listAllMenus()).willReturn(Collections.singletonList(testMenu));

        mockMvc.perform(get("/api/menus"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].menuName").value("系统管理"));
    }

    @Test
    @DisplayName("should_ReturnUserMenuTree_when_ListMenuTreeByUserId")
    @WithMockUser(authorities = "system:menu:query")
    void should_ReturnUserMenuTree_when_ListMenuTreeByUserId() throws Exception {
        given(menuService.listMenuTreeByUserId(1L)).willReturn(Collections.singletonList(testMenu));

        mockMvc.perform(get("/api/menus/user/{userId}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].menuName").value("系统管理"));
    }

    @Test
    @DisplayName("should_ReturnUserRoutes_when_GetMenuRoutesByUserId")
    @WithMockUser(authorities = "system:menu:query")
    void should_ReturnUserRoutes_when_GetMenuRoutesByUserId() throws Exception {
        MenuTreeVO route = new MenuTreeVO();
        route.setName("System");
        given(menuService.getMenuTreeByUserId(1L)).willReturn(Collections.singletonList(route));

        mockMvc.perform(get("/api/menus/user/{userId}/routes", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].name").value("System"));
    }

    @Test
    @DisplayName("should_ReturnMenu_when_GetMenuById")
    @WithMockUser(authorities = "system:menu:query")
    void should_ReturnMenu_when_GetMenuById() throws Exception {
        given(menuService.getMenuById(1L)).willReturn(testMenu);

        mockMvc.perform(get("/api/menus/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.menuName").value("系统管理"));
    }

    @Test
    @DisplayName("should_ReturnSuccess_when_CreateMenu")
    @WithMockUser(authorities = "system:menu:create")
    void should_ReturnSuccess_when_CreateMenu() throws Exception {
        given(menuService.createMenu(any(Menu.class))).willReturn(true);

        mockMvc.perform(post("/api/menus")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testMenu)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    @DisplayName("should_ReturnSuccess_when_UpdateMenu")
    @WithMockUser(authorities = "system:menu:update")
    void should_ReturnSuccess_when_UpdateMenu() throws Exception {
        given(menuService.updateMenu(any(Menu.class))).willReturn(true);

        mockMvc.perform(put("/api/menus/{id}", 1L)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testMenu)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    @DisplayName("should_ReturnSuccess_when_DeleteMenu")
    @WithMockUser(authorities = "system:menu:delete")
    void should_ReturnSuccess_when_DeleteMenu() throws Exception {
        given(menuService.deleteMenu(1L)).willReturn(true);

        mockMvc.perform(delete("/api/menus/{id}", 1L)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));
    }
}