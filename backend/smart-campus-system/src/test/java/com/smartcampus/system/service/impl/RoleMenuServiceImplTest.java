package com.smartcampus.system.service.impl;
import com.smartcampus.system.BaseTest;

import com.smartcampus.system.entity.RoleMenu;
import com.smartcampus.system.mapper.RoleMenuMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

/**
 * RoleMenuServiceImpl 单元测试
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 角色菜单关联服务实现类的单元测试
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("角色菜单关联服务测试")
class RoleMenuServiceImplTest extends BaseTest {

    @Mock
    private RoleMenuMapper roleMenuMapper;

    @InjectMocks
    private RoleMenuServiceImpl roleMenuService;

    @Captor
    private ArgumentCaptor<List<RoleMenu>> roleMenuListCaptor;

    private Long testRoleId;
    private List<Long> testMenuIds;

    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        testRoleId = 1L;
        testMenuIds = Arrays.asList(1L, 2L, 3L);
    }

    @Test
    @DisplayName("分配菜单权限 - 成功场景")
    void assignMenusToRole_Success() {
        // Arrange
        when(roleMenuMapper.deleteByRoleId(testRoleId)).thenReturn(2);
        when(roleMenuMapper.batchInsert(anyList())).thenReturn(3);

        // Act
        Boolean result = roleMenuService.assignMenusToRole(testRoleId, testMenuIds);

        // Assert
        assertTrue(result, "分配菜单权限应该成功");
        verify(roleMenuMapper, times(1)).deleteByRoleId(testRoleId);
        verify(roleMenuMapper, times(1)).batchInsert(roleMenuListCaptor.capture());

        List<RoleMenu> capturedList = roleMenuListCaptor.getValue();
        assertEquals(3, capturedList.size(), "应插入3条记录");
        assertEquals(testRoleId, capturedList.get(0).getRoleId(), "角色ID应正确");
        assertTrue(capturedList.stream()
                        .map(RoleMenu::getMenuId)
                        .allMatch(testMenuIds::contains),
                "菜单ID应全部正确");
    }

    @Test
    @DisplayName("分配菜单权限 - 角色ID为null")
    void assignMenusToRole_RoleIdNull() {
        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> roleMenuService.assignMenusToRole(null, testMenuIds));

        assertEquals("角色ID不能为空或小于等于0", exception.getMessage());
        verify(roleMenuMapper, never()).deleteByRoleId(any());
        verify(roleMenuMapper, never()).batchInsert(anyList());
    }

    @Test
    @DisplayName("分配菜单权限 - 角色ID为0")
    void assignMenusToRole_RoleIdZero() {
        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> roleMenuService.assignMenusToRole(0L, testMenuIds));

        assertEquals("角色ID不能为空或小于等于0", exception.getMessage());
        verify(roleMenuMapper, never()).deleteByRoleId(any());
        verify(roleMenuMapper, never()).batchInsert(anyList());
    }

    @Test
    @DisplayName("分配菜单权限 - 角色ID为负数")
    void assignMenusToRole_RoleIdNegative() {
        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> roleMenuService.assignMenusToRole(-1L, testMenuIds));

        assertEquals("角色ID不能为空或小于等于0", exception.getMessage());
        verify(roleMenuMapper, never()).deleteByRoleId(any());
        verify(roleMenuMapper, never()).batchInsert(anyList());
    }

    @Test
    @DisplayName("分配菜单权限 - 菜单ID列表为null（清空权限）")
    void assignMenusToRole_MenuIdsNull() {
        // Arrange
        when(roleMenuMapper.deleteByRoleId(testRoleId)).thenReturn(2);

        // Act
        Boolean result = roleMenuService.assignMenusToRole(testRoleId, null);

        // Assert
        assertTrue(result, "清空权限应该成功");
        verify(roleMenuMapper, times(1)).deleteByRoleId(testRoleId);
        verify(roleMenuMapper, never()).batchInsert(anyList());
    }

    @Test
    @DisplayName("分配菜单权限 - 菜单ID列表为空（清空权限）")
    void assignMenusToRole_MenuIdsEmpty() {
        // Arrange
        when(roleMenuMapper.deleteByRoleId(testRoleId)).thenReturn(2);

        // Act
        Boolean result = roleMenuService.assignMenusToRole(testRoleId, Collections.emptyList());

        // Assert
        assertTrue(result, "清空权限应该成功");
        verify(roleMenuMapper, times(1)).deleteByRoleId(testRoleId);
        verify(roleMenuMapper, never()).batchInsert(anyList());
    }

    @Test
    @DisplayName("分配菜单权限 - 批量插入失败")
    void assignMenusToRole_BatchInsertFailed() {
        // Arrange
        when(roleMenuMapper.deleteByRoleId(testRoleId)).thenReturn(2);
        when(roleMenuMapper.batchInsert(anyList())).thenReturn(0);

        // Act
        Boolean result = roleMenuService.assignMenusToRole(testRoleId, testMenuIds);

        // Assert
        assertFalse(result, "批量插入失败应返回false");
        verify(roleMenuMapper, times(1)).deleteByRoleId(testRoleId);
        verify(roleMenuMapper, times(1)).batchInsert(anyList());
    }

    @Test
    @DisplayName("分配菜单权限 - 删除旧关联后插入新关联")
    void assignMenusToRole_ReplaceOldAssociations() {
        // Arrange
        when(roleMenuMapper.deleteByRoleId(testRoleId)).thenReturn(5);
        when(roleMenuMapper.batchInsert(anyList())).thenReturn(3);

        // Act
        Boolean result = roleMenuService.assignMenusToRole(testRoleId, testMenuIds);

        // Assert
        assertTrue(result, "替换关联应该成功");
        verify(roleMenuMapper, times(1)).deleteByRoleId(testRoleId);
        verify(roleMenuMapper, times(1)).batchInsert(anyList());
    }

    @Test
    @DisplayName("分配菜单权限 - 单个菜单ID")
    void assignMenusToRole_SingleMenuId() {
        // Arrange
        List<Long> singleMenuId = Collections.singletonList(1L);
        when(roleMenuMapper.deleteByRoleId(testRoleId)).thenReturn(0);
        when(roleMenuMapper.batchInsert(anyList())).thenReturn(1);

        // Act
        Boolean result = roleMenuService.assignMenusToRole(testRoleId, singleMenuId);

        // Assert
        assertTrue(result, "分配单个菜单权限应该成功");
        verify(roleMenuMapper, times(1)).batchInsert(roleMenuListCaptor.capture());

        List<RoleMenu> capturedList = roleMenuListCaptor.getValue();
        assertEquals(1, capturedList.size(), "应插入1条记录");
        assertEquals(1L, capturedList.get(0).getMenuId(), "菜单ID应正确");
    }

    @Test
    @DisplayName("查询角色菜单ID列表 - 成功场景")
    void listMenuIdsByRoleId_Success() {
        // Arrange
        List<Long> expectedMenuIds = Arrays.asList(1L, 2L, 3L, 4L);
        when(roleMenuMapper.selectMenuIdsByRoleId(testRoleId)).thenReturn(expectedMenuIds);

        // Act
        List<Long> result = roleMenuService.listMenuIdsByRoleId(testRoleId);

        // Assert
        assertEquals(4, result.size(), "应返回4个菜单ID");
        assertEquals(expectedMenuIds, result, "菜单ID列表应正确");
        verify(roleMenuMapper, times(1)).selectMenuIdsByRoleId(testRoleId);
    }

    @Test
    @DisplayName("查询角色菜单ID列表 - 角色ID为null")
    void listMenuIdsByRoleId_RoleIdNull() {
        // Act
        List<Long> result = roleMenuService.listMenuIdsByRoleId(null);

        // Assert
        assertTrue(result.isEmpty(), "角色ID为null应返回空列表");
        verify(roleMenuMapper, never()).selectMenuIdsByRoleId(any());
    }

    @Test
    @DisplayName("查询角色菜单ID列表 - 角色ID为0")
    void listMenuIdsByRoleId_RoleIdZero() {
        // Act
        List<Long> result = roleMenuService.listMenuIdsByRoleId(0L);

        // Assert
        assertTrue(result.isEmpty(), "角色ID为0应返回空列表");
        verify(roleMenuMapper, never()).selectMenuIdsByRoleId(any());
    }

    @Test
    @DisplayName("查询角色菜单ID列表 - 角色ID为负数")
    void listMenuIdsByRoleId_RoleIdNegative() {
        // Act
        List<Long> result = roleMenuService.listMenuIdsByRoleId(-1L);

        // Assert
        assertTrue(result.isEmpty(), "角色ID为负数应返回空列表");
        verify(roleMenuMapper, never()).selectMenuIdsByRoleId(any());
    }

    @Test
    @DisplayName("查询角色菜单ID列表 - 角色无权限")
    void listMenuIdsByRoleId_NoPermissions() {
        // Arrange
        when(roleMenuMapper.selectMenuIdsByRoleId(testRoleId)).thenReturn(Collections.emptyList());

        // Act
        List<Long> result = roleMenuService.listMenuIdsByRoleId(testRoleId);

        // Assert
        assertTrue(result.isEmpty(), "角色无权限应返回空列表");
        verify(roleMenuMapper, times(1)).selectMenuIdsByRoleId(testRoleId);
    }

    @Test
    @DisplayName("根据角色ID删除关联 - 成功场景")
    void deleteByRoleId_Success() {
        // Arrange
        when(roleMenuMapper.deleteByRoleId(testRoleId)).thenReturn(3);

        // Act
        Boolean result = roleMenuService.deleteByRoleId(testRoleId);

        // Assert
        assertTrue(result, "删除关联应该成功");
        verify(roleMenuMapper, times(1)).deleteByRoleId(testRoleId);
    }

    @Test
    @DisplayName("根据角色ID删除关联 - 角色ID为null")
    void deleteByRoleId_RoleIdNull() {
        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> roleMenuService.deleteByRoleId(null));

        assertEquals("角色ID不能为空或小于等于0", exception.getMessage());
        verify(roleMenuMapper, never()).deleteByRoleId(any());
    }

    @Test
    @DisplayName("根据角色ID删除关联 - 角色ID为0")
    void deleteByRoleId_RoleIdZero() {
        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> roleMenuService.deleteByRoleId(0L));

        assertEquals("角色ID不能为空或小于等于0", exception.getMessage());
        verify(roleMenuMapper, never()).deleteByRoleId(any());
    }

    @Test
    @DisplayName("根据角色ID删除关联 - 角色ID为负数")
    void deleteByRoleId_RoleIdNegative() {
        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> roleMenuService.deleteByRoleId(-1L));

        assertEquals("角色ID不能为空或小于等于0", exception.getMessage());
        verify(roleMenuMapper, never()).deleteByRoleId(any());
    }

    @Test
    @DisplayName("根据角色ID删除关联 - 角色无关联记录")
    void deleteByRoleId_NoAssociations() {
        // Arrange
        when(roleMenuMapper.deleteByRoleId(testRoleId)).thenReturn(0);

        // Act
        Boolean result = roleMenuService.deleteByRoleId(testRoleId);

        // Assert
        assertTrue(result, "角色无关联记录也应返回true（删除0条也成功）");
        verify(roleMenuMapper, times(1)).deleteByRoleId(testRoleId);
    }

    @Test
    @DisplayName("根据角色ID删除关联 - 返回负数也视为成功")
    void deleteByRoleId_NegativeReturnValue() {
        // Arrange
        when(roleMenuMapper.deleteByRoleId(testRoleId)).thenReturn(-1);

        // Act
        Boolean result = roleMenuService.deleteByRoleId(testRoleId);

        // Assert
        assertFalse(result, "返回负数应返回false");
        verify(roleMenuMapper, times(1)).deleteByRoleId(testRoleId);
    }

    @Test
    @DisplayName("综合场景 - 先删除后插入新关联")
    void integrationTest_DeleteAndInsert() {
        // Arrange
        when(roleMenuMapper.deleteByRoleId(testRoleId)).thenReturn(5);
        when(roleMenuMapper.batchInsert(anyList())).thenReturn(3);

        // Act - 第一次分配权限（插入）
        Boolean result1 = roleMenuService.assignMenusToRole(testRoleId, testMenuIds);

        // Assert
        assertTrue(result1, "第一次分配应成功");
        verify(roleMenuMapper, times(1)).deleteByRoleId(testRoleId);
        verify(roleMenuMapper, times(1)).batchInsert(anyList());

        // Reset mock
        reset(roleMenuMapper);
        when(roleMenuMapper.deleteByRoleId(testRoleId)).thenReturn(3);

        // Act - 第二次分配权限（清空）
        Boolean result2 = roleMenuService.assignMenusToRole(testRoleId, null);

        // Assert
        assertTrue(result2, "清空权限应成功");
        verify(roleMenuMapper, times(1)).deleteByRoleId(testRoleId);
        verify(roleMenuMapper, never()).batchInsert(anyList());
    }

    @Test
    @DisplayName("边界值测试 - 大量菜单ID")
    void boundaryTest_LargeMenuList() {
        // Arrange
        List<Long> largeMenuIds = Arrays.asList(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L,
                11L, 12L, 13L, 14L, 15L, 16L, 17L, 18L, 19L, 20L);
        when(roleMenuMapper.deleteByRoleId(testRoleId)).thenReturn(0);
        when(roleMenuMapper.batchInsert(anyList())).thenReturn(20);

        // Act
        Boolean result = roleMenuService.assignMenusToRole(testRoleId, largeMenuIds);

        // Assert
        assertTrue(result, "大量菜单权限分配应成功");
        verify(roleMenuMapper, times(1)).batchInsert(roleMenuListCaptor.capture());

        List<RoleMenu> capturedList = roleMenuListCaptor.getValue();
        assertEquals(20, capturedList.size(), "应插入20条记录");
    }
}
