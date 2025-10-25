package com.smartcampus.file.controller;
import com.smartcampus.file.BaseTest;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.file.domain.FileInfo;
import com.smartcampus.file.service.FileService;
import com.smartcampus.common.util.security.SecurityUtils;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.mock.web.MockMultipartFile;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 用户头像控制器测试类
 *
 * 测试覆盖:
 * 1. 上传头像（成功、未登录、文件类型不支持）
 * 2. 更新头像（成功、无旧头像、旧头像删除失败）
 * 3. 删除头像（成功、无头像、文件删除失败）
 *
 * @author BaSui
 * @date 2025-10-10
 */
@DisplayName("用户头像Controller测试")
class AvatarControllerTest extends BaseTest {

    @Mock(lenient = true)  // 艹！避免UnnecessaryStubbing异常
    private FileService fileService;

    @Mock(lenient = true)
    private UserService userService;

    @InjectMocks
    private AvatarController avatarController;

    private MockMultipartFile testAvatar;
    private FileInfo testFile;
    private User testUser;
    private final Long currentUserId = 1001L;
    private final String fileUrl = "http://localhost:8100/api/files/1";

    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        // 准备测试头像文件
        testAvatar = new MockMultipartFile(
                "file",
                "avatar.jpg",
                "image/jpeg",
                "avatar content".getBytes()
        );

        // 准备测试文件信息
        testFile = new FileInfo();
        testFile.setId(1L);
        testFile.setFileName("avatar.jpg");
        testFile.setOriginalName("avatar.jpg");
        testFile.setFileType("image/jpeg");

        // 准备测试用户
        testUser = new User();
        testUser.setId(currentUserId);
        testUser.setUsername("testuser");
        testUser.setAvatar(null);
    }

    @Test
    @DisplayName("上传头像 - 成功")
    void testUploadAvatar_Success() {
        // Mock SecurityUtil
        try (MockedStatic<SecurityUtils> mockedSecurity = Mockito.mockStatic(SecurityUtils.class)) {
            mockedSecurity.when(SecurityUtils::getCurrentUserId).thenReturn(currentUserId);

            // Mock行为
            when(fileService.uploadFile(any(), eq("AVATAR"), eq(currentUserId))).thenReturn(testFile);
            when(fileService.getFileUrl(1L)).thenReturn(fileUrl);
            when(userService.updateAvatar(currentUserId, fileUrl)).thenReturn(true);

            // 执行测试
            var result = avatarController.uploadAvatar(testAvatar);

            // 验证结果
            assertNotNull(result);
            assertEquals(200, result.getCode());
            assertEquals(fileUrl, result.getData());

            // 验证调用
            verify(fileService, times(1)).uploadFile(any(), eq("AVATAR"), eq(currentUserId));
            verify(fileService, times(1)).getFileUrl(1L);
            verify(userService, times(1)).updateAvatar(currentUserId, fileUrl);
        }
    }

    @Test
    @DisplayName("上传头像 - 未登录")
    void testUploadAvatar_Unauthorized() {
        // Mock SecurityUtil - 未登录
        try (MockedStatic<SecurityUtils> mockedSecurity = Mockito.mockStatic(SecurityUtils.class)) {
            mockedSecurity.when(SecurityUtils::getCurrentUserId).thenReturn(null);

            // 执行测试并验证异常
            BusinessException exception = assertThrows(BusinessException.class, () -> {
                avatarController.uploadAvatar(testAvatar);
            });

            // 验证异常信息
            assertEquals("未登录", exception.getMessage());

            // 验证没有调用fileService
            verify(fileService, never()).uploadFile(any(), anyString(), any());
            verify(userService, never()).updateAvatar(any(), anyString());
        }
    }

    @Test
    @DisplayName("上传头像 - 文件类型不支持")
    void testUploadAvatar_UnsupportedFileType() {
        // Mock SecurityUtil
        try (MockedStatic<SecurityUtils> mockedSecurity = Mockito.mockStatic(SecurityUtils.class)) {
            mockedSecurity.when(SecurityUtils::getCurrentUserId).thenReturn(currentUserId);

            // Mock行为 - 文件类型不支持时抛异常
            when(fileService.uploadFile(any(), eq("AVATAR"), eq(currentUserId)))
                    .thenThrow(new BusinessException("不支持的文件类型"));

            // 执行测试并验证异常
            BusinessException exception = assertThrows(BusinessException.class, () -> {
                avatarController.uploadAvatar(testAvatar);
            });

            // 验证异常信息
            assertEquals("不支持的文件类型", exception.getMessage());

            // 验证没有更新用户头像
            verify(userService, never()).updateAvatar(any(), anyString());
        }
    }

    @Test
    @DisplayName("更新头像 - 成功（有旧头像）")
    void testUpdateAvatar_WithOldAvatar() {
        // 设置用户有旧头像
        String oldAvatarUrl = "http://localhost:8100/api/files/100";
        testUser.setAvatar(oldAvatarUrl);

        // Mock SecurityUtil
        try (MockedStatic<SecurityUtils> mockedSecurity = Mockito.mockStatic(SecurityUtils.class)) {
            mockedSecurity.when(SecurityUtils::getCurrentUserId).thenReturn(currentUserId);

            // Mock行为
            when(userService.getUserById(currentUserId)).thenReturn(testUser);
            when(fileService.getFileIdFromUrl(oldAvatarUrl)).thenReturn(100L);
            doNothing().when(fileService).deleteFile(100L);
            when(fileService.uploadFile(any(), eq("AVATAR"), eq(currentUserId))).thenReturn(testFile);
            when(fileService.getFileUrl(1L)).thenReturn(fileUrl);
            when(userService.updateAvatar(currentUserId, fileUrl)).thenReturn(true);

            // 执行测试
            var result = avatarController.updateAvatar(testAvatar);

            // 验证结果
            assertNotNull(result);
            assertEquals(200, result.getCode());
            assertEquals(fileUrl, result.getData());

            // 验证调用 - 应该删除旧头像并上传新头像
            verify(fileService, times(1)).getFileIdFromUrl(oldAvatarUrl);
            verify(fileService, times(1)).deleteFile(100L);
            verify(fileService, times(1)).uploadFile(any(), eq("AVATAR"), eq(currentUserId));
            verify(userService, times(1)).updateAvatar(currentUserId, fileUrl);
        }
    }

    @Test
    @DisplayName("更新头像 - 成功（无旧头像）")
    void testUpdateAvatar_WithoutOldAvatar() {
        // Mock SecurityUtil
        try (MockedStatic<SecurityUtils> mockedSecurity = Mockito.mockStatic(SecurityUtils.class)) {
            mockedSecurity.when(SecurityUtils::getCurrentUserId).thenReturn(currentUserId);

            // Mock行为
            when(userService.getUserById(currentUserId)).thenReturn(testUser);
            when(fileService.uploadFile(any(), eq("AVATAR"), eq(currentUserId))).thenReturn(testFile);
            when(fileService.getFileUrl(1L)).thenReturn(fileUrl);
            when(userService.updateAvatar(currentUserId, fileUrl)).thenReturn(true);

            // 执行测试
            var result = avatarController.updateAvatar(testAvatar);

            // 验证结果
            assertNotNull(result);
            assertEquals(200, result.getCode());
            assertEquals(fileUrl, result.getData());

            // 验证调用 - 应该直接上传新头像，不删除旧头像
            verify(fileService, never()).getFileIdFromUrl(anyString());
            verify(fileService, never()).deleteFile(any());
            verify(fileService, times(1)).uploadFile(any(), eq("AVATAR"), eq(currentUserId));
        }
    }

    @Test
    @DisplayName("更新头像 - 旧头像删除失败不影响新头像上传")
    void testUpdateAvatar_DeleteOldFailed() {
        // 设置用户有旧头像
        String oldAvatarUrl = "http://localhost:8100/api/files/100";
        testUser.setAvatar(oldAvatarUrl);

        // Mock SecurityUtil
        try (MockedStatic<SecurityUtils> mockedSecurity = Mockito.mockStatic(SecurityUtils.class)) {
            mockedSecurity.when(SecurityUtils::getCurrentUserId).thenReturn(currentUserId);

            // Mock行为 - 旧头像删除失败
            when(userService.getUserById(currentUserId)).thenReturn(testUser);
            when(fileService.getFileIdFromUrl(oldAvatarUrl)).thenReturn(100L);
            doThrow(new BusinessException("文件删除失败")).when(fileService).deleteFile(100L);
            when(fileService.uploadFile(any(), eq("AVATAR"), eq(currentUserId))).thenReturn(testFile);
            when(fileService.getFileUrl(1L)).thenReturn(fileUrl);
            when(userService.updateAvatar(currentUserId, fileUrl)).thenReturn(true);

            // 执行测试 - 应该不抛异常
            var result = avatarController.updateAvatar(testAvatar);

            // 验证结果 - 新头像上传成功
            assertNotNull(result);
            assertEquals(200, result.getCode());
            assertEquals(fileUrl, result.getData());

            // 验证调用 - 尝试删除旧头像，但继续上传新头像
            verify(fileService, times(1)).deleteFile(100L);
            verify(fileService, times(1)).uploadFile(any(), eq("AVATAR"), eq(currentUserId));
        }
    }

    @Test
    @DisplayName("删除头像 - 成功")
    void testDeleteAvatar_Success() {
        // 设置用户有头像
        String avatarUrl = "http://localhost:8100/api/files/1";
        testUser.setAvatar(avatarUrl);

        // Mock SecurityUtil
        try (MockedStatic<SecurityUtils> mockedSecurity = Mockito.mockStatic(SecurityUtils.class)) {
            mockedSecurity.when(SecurityUtils::getCurrentUserId).thenReturn(currentUserId);

            // Mock行为
            when(userService.getUserById(currentUserId)).thenReturn(testUser);
            when(fileService.getFileIdFromUrl(avatarUrl)).thenReturn(1L);
            doNothing().when(fileService).deleteFile(1L);
            when(userService.updateAvatar(currentUserId, null)).thenReturn(true);

            // 执行测试
            var result = avatarController.deleteAvatar();

            // 验证结果
            assertNotNull(result);
            assertEquals(200, result.getCode());

            // 验证调用
            verify(fileService, times(1)).getFileIdFromUrl(avatarUrl);
            verify(fileService, times(1)).deleteFile(1L);
            verify(userService, times(1)).updateAvatar(currentUserId, null);
        }
    }

    @Test
    @DisplayName("删除头像 - 用户无头像")
    void testDeleteAvatar_NoAvatar() {
        // Mock SecurityUtil
        try (MockedStatic<SecurityUtils> mockedSecurity = Mockito.mockStatic(SecurityUtils.class)) {
            mockedSecurity.when(SecurityUtils::getCurrentUserId).thenReturn(currentUserId);

            // Mock行为
            when(userService.getUserById(currentUserId)).thenReturn(testUser);

            // 执行测试
            var result = avatarController.deleteAvatar();

            // 验证结果
            assertNotNull(result);
            assertEquals(200, result.getCode());

            // 验证调用 - 应该不删除文件
            verify(fileService, never()).getFileIdFromUrl(anyString());
            verify(fileService, never()).deleteFile(any());
            verify(userService, never()).updateAvatar(any(), any());
        }
    }

    @Test
    @DisplayName("删除头像 - 文件删除失败不影响清空头像字段")
    void testDeleteAvatar_DeleteFileFailed() {
        // 设置用户有头像
        String avatarUrl = "http://localhost:8100/api/files/1";
        testUser.setAvatar(avatarUrl);

        // Mock SecurityUtil
        try (MockedStatic<SecurityUtils> mockedSecurity = Mockito.mockStatic(SecurityUtils.class)) {
            mockedSecurity.when(SecurityUtils::getCurrentUserId).thenReturn(currentUserId);

            // Mock行为 - 文件删除失败
            when(userService.getUserById(currentUserId)).thenReturn(testUser);
            when(fileService.getFileIdFromUrl(avatarUrl)).thenReturn(1L);
            doThrow(new BusinessException("文件删除失败")).when(fileService).deleteFile(1L);
            when(userService.updateAvatar(currentUserId, null)).thenReturn(true);

            // 执行测试 - 应该不抛异常
            var result = avatarController.deleteAvatar();

            // 验证结果
            assertNotNull(result);
            assertEquals(200, result.getCode());

            // 验证调用 - 尽管文件删除失败，但仍清空头像字段
            verify(fileService, times(1)).deleteFile(1L);
            verify(userService, times(1)).updateAvatar(currentUserId, null);
        }
    }
}
