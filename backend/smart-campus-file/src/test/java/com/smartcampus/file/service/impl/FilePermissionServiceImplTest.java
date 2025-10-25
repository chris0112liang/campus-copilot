package com.smartcampus.file.service.impl;
import com.smartcampus.common.test.BaseUnitTest;

import com.smartcampus.file.domain.FileInfo;
import com.smartcampus.system.service.UserRoleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 文件权限服务测试类
 *
 * @author BaSui
 * @date 2025-10-10
 */
class FilePermissionServiceImplTest extends BaseUnitTest {

    @Mock(lenient = true)
    private UserRoleService userRoleService;

    @InjectMocks
    private FilePermissionServiceImpl filePermissionService;

    @BeforeEach
    public void setUp() {
        // @ExtendWith(MockitoExtension.class) 已在父类BaseUnitTest中配置
        // 无需手动初始化Mock
    }

    /**
     * 测试下载权限 - 管理员
     */
    @Test
    void testCanDownload_Admin() {
        // Arrange
        Long userId = 1L;
        FileInfo fileInfo = new FileInfo();
        fileInfo.setId(1L);
        fileInfo.setBusinessType("DOCUMENT");

        when(userRoleService.getUserRoleIds(userId)).thenReturn(List.of(1L)); // 1L = ROLE_ID_SUPER_ADMIN

        // Act
        boolean result = filePermissionService.canDownload(userId, fileInfo);

        // Assert
        assertTrue(result);
        verify(userRoleService).getUserRoleIds(userId);
    }

    /**
     * 测试下载权限 - 文件所有者
     */
    @Test
    void testCanDownload_Owner() {
        // Arrange
        Long userId = 2L;
        FileInfo fileInfo = new FileInfo();
        fileInfo.setId(1L);
        fileInfo.setUploaderId(userId);
        fileInfo.setBusinessType("DOCUMENT");

        when(userRoleService.getUserRoleIds(userId)).thenReturn(Collections.emptyList());

        // Act
        boolean result = filePermissionService.canDownload(userId, fileInfo);

        // Assert
        assertTrue(result);
    }

    /**
     * 测试下载权限 - 头像文件（所有人可查看）
     */
    @Test
    void testCanDownload_Avatar() {
        // Arrange
        Long userId = 3L;
        FileInfo fileInfo = new FileInfo();
        fileInfo.setId(1L);
        fileInfo.setBusinessType("AVATAR");

        when(userRoleService.getUserRoleIds(userId)).thenReturn(Collections.emptyList());

        // Act
        boolean result = filePermissionService.canDownload(userId, fileInfo);

        // Assert
        assertTrue(result);
    }

    /**
     * 测试下载权限 - 无权限
     */
    @Test
    void testCanDownload_NoPermission() {
        // Arrange
        Long userId = 3L;
        FileInfo fileInfo = new FileInfo();
        fileInfo.setId(1L);
        fileInfo.setUploaderId(999L);
        fileInfo.setBusinessType("UNKNOWN_TYPE");

        when(userRoleService.getUserRoleIds(userId)).thenReturn(Collections.emptyList());

        // Act
        boolean result = filePermissionService.canDownload(userId, fileInfo);

        // Assert
        assertFalse(result);
    }

    /**
     * 测试删除权限 - 管理员
     */
    @Test
    void testCanDelete_Admin() {
        // Arrange
        Long userId = 1L;
        FileInfo fileInfo = new FileInfo();
        fileInfo.setId(1L);

        when(userRoleService.getUserRoleIds(userId)).thenReturn(List.of(1L)); // 1L = ROLE_ID_SUPER_ADMIN

        // Act
        boolean result = filePermissionService.canDelete(userId, fileInfo);

        // Assert
        assertTrue(result);
    }

    /**
     * 测试删除权限 - 文件所有者
     */
    @Test
    void testCanDelete_Owner() {
        // Arrange
        Long userId = 2L;
        FileInfo fileInfo = new FileInfo();
        fileInfo.setId(1L);
        fileInfo.setUploaderId(userId);

        when(userRoleService.getUserRoleIds(userId)).thenReturn(Collections.emptyList());

        // Act
        boolean result = filePermissionService.canDelete(userId, fileInfo);

        // Assert
        assertTrue(result);
    }

    /**
     * 测试删除权限 - 无权限
     */
    @Test
    void testCanDelete_NoPermission() {
        // Arrange
        Long userId = 3L;
        FileInfo fileInfo = new FileInfo();
        fileInfo.setId(1L);
        fileInfo.setUploaderId(999L);

        when(userRoleService.getUserRoleIds(userId)).thenReturn(Collections.emptyList());

        // Act
        boolean result = filePermissionService.canDelete(userId, fileInfo);

        // Assert
        assertFalse(result);
    }

    /**
     * 测试查看权限 - 与下载权限一致
     */
    @Test
    void testCanView() {
        // Arrange
        Long userId = 1L;
        FileInfo fileInfo = new FileInfo();
        fileInfo.setId(1L);
        fileInfo.setBusinessType("AVATAR");

        when(userRoleService.getUserRoleIds(userId)).thenReturn(Collections.emptyList());

        // Act
        boolean result = filePermissionService.canView(userId, fileInfo);

        // Assert
        assertTrue(result);
    }

    /**
     * 测试下载权限 - userId为null
     */
    @Test
    void testCanDownload_NullUserId() {
        // Arrange
        FileInfo fileInfo = new FileInfo();
        fileInfo.setId(1L);

        // Act
        boolean result = filePermissionService.canDownload(null, fileInfo);

        // Assert
        assertFalse(result);
    }

    /**
     * 测试下载权限 - fileInfo为null
     */
    @Test
    void testCanDownload_NullFileInfo() {
        // Act
        boolean result = filePermissionService.canDownload(1L, null);

        // Assert
        assertFalse(result);
    }
}
