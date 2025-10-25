package com.smartcampus.auth.service;

import com.smartcampus.auth.service.impl.PasswordManagementServiceImpl;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.common.util.security.PasswordUtil;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 密码管理服务测试
 *
 * @author BaSui
 * @date 2025-10-16
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("密码管理服务测试")
@ExtendWith(MockitoExtension.class)
class PasswordManagementServiceTest {

    @Mock
    private UserService userService;

    @Mock
    private PasswordPolicyService passwordPolicyService;

    @Mock
    private PasswordResetService passwordResetService;

    private PasswordManagementService passwordManagementService;

    private User testUser;

    @BeforeEach
    public void setUp() {
        passwordManagementService = new PasswordManagementServiceImpl(
                userService,
                passwordPolicyService,
                passwordResetService
        );

        // 准备测试用户
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setPassword(PasswordUtil.encode("OldPass123!"));
        testUser.setRealName("测试用户");
    }

    // ==================== 用户修改密码测试 ====================

    @Test
    @DisplayName("用户修改密码 - 成功")
    void testChangePassword_Success() {
        // Given
        Long userId = 1L;
        String oldPassword = "OldPass123!";
        String newPassword = "NewPass456!";

        when(userService.getUserById(userId)).thenReturn(testUser);
        when(passwordPolicyService.validatePassword(newPassword))
                .thenReturn(PasswordPolicyService.ValidationResult.success());
        when(passwordPolicyService.isPasswordInHistory(eq(userId), anyString())).thenReturn(false);
        when(userService.updateUser(any(User.class))).thenReturn(true);

        // When
        boolean result = passwordManagementService.changePassword(userId, oldPassword, newPassword);

        // Then
        assertThat(result).isTrue();
        verify(userService).getUserById(userId);
        verify(passwordPolicyService).validatePassword(newPassword);
        verify(passwordPolicyService).isPasswordInHistory(eq(userId), anyString());
        verify(userService).updateUser(any(User.class));
        verify(passwordPolicyService).savePasswordHistory(eq(userId), anyString());
        verify(passwordPolicyService).updatePasswordChangeTime(userId);
        verify(passwordPolicyService).clearInitialPasswordFlag(userId);
    }

    @Test
    @DisplayName("用户修改密码 - 用户不存在")
    void testChangePassword_UserNotFound() {
        // Given
        Long userId = 999L;
        String oldPassword = "OldPass123!";
        String newPassword = "NewPass456!";

        when(userService.getUserById(userId)).thenReturn(null);

        // When & Then
        assertThatThrownBy(() -> passwordManagementService.changePassword(userId, oldPassword, newPassword))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("用户不存在")
                .extracting("code")
                .isEqualTo(ErrorCode.USER_NOT_FOUND.getCode());

        verify(userService).getUserById(userId);
        verify(passwordPolicyService, never()).validatePassword(anyString());
    }

    @Test
    @DisplayName("用户修改密码 - 原密码错误")
    void testChangePassword_WrongOldPassword() {
        // Given
        Long userId = 1L;
        String wrongOldPassword = "WrongPass123!";
        String newPassword = "NewPass456!";

        when(userService.getUserById(userId)).thenReturn(testUser);

        // When & Then
        assertThatThrownBy(() -> passwordManagementService.changePassword(userId, wrongOldPassword, newPassword))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("原密码错误")
                .extracting("code")
                .isEqualTo(ErrorCode.OLD_PASSWORD_ERROR.getCode());

        verify(userService).getUserById(userId);
        verify(passwordPolicyService, never()).validatePassword(anyString());
    }

    @Test
    @DisplayName("用户修改密码 - 新密码不符合策略")
    void testChangePassword_InvalidPassword() {
        // Given
        Long userId = 1L;
        String oldPassword = "OldPass123!";
        String weakPassword = "123456";

        when(userService.getUserById(userId)).thenReturn(testUser);
        when(passwordPolicyService.validatePassword(weakPassword))
                .thenReturn(PasswordPolicyService.ValidationResult.failure(
                        Arrays.asList("密码长度不足", "缺少大写字母")
                ));

        // When & Then
        assertThatThrownBy(() -> passwordManagementService.changePassword(userId, oldPassword, weakPassword))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("密码不符合要求")
                .extracting("code")
                .isEqualTo(ErrorCode.PASSWORD_POLICY_VIOLATION.getCode());

        verify(userService).getUserById(userId);
        verify(passwordPolicyService).validatePassword(weakPassword);
        verify(userService, never()).updateUser(any());
    }

    @Test
    @DisplayName("用户修改密码 - 密码在历史中")
    void testChangePassword_PasswordInHistory() {
        // Given
        Long userId = 1L;
        String oldPassword = "OldPass123!";
        String newPassword = "NewPass456!";

        when(userService.getUserById(userId)).thenReturn(testUser);
        when(passwordPolicyService.validatePassword(newPassword))
                .thenReturn(PasswordPolicyService.ValidationResult.success());
        when(passwordPolicyService.isPasswordInHistory(eq(userId), anyString())).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> passwordManagementService.changePassword(userId, oldPassword, newPassword))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("不能使用最近使用过的密码")
                .extracting("code")
                .isEqualTo(ErrorCode.PASSWORD_IN_HISTORY.getCode());

        verify(userService).getUserById(userId);
        verify(passwordPolicyService).validatePassword(newPassword);
        verify(passwordPolicyService).isPasswordInHistory(eq(userId), anyString());
        verify(userService, never()).updateUser(any());
    }

    // ==================== 管理员重置密码测试 ====================

    @Test
    @DisplayName("管理员重置密码 - 指定密码成功")
    void testResetPasswordByAdmin_WithPassword_Success() {
        // Given
        Long adminId = 100L;
        Long targetUserId = 1L;
        String newPassword = "AdminReset123!";

        when(userService.getUserById(targetUserId)).thenReturn(testUser);
        when(passwordPolicyService.validatePassword(newPassword))
                .thenReturn(PasswordPolicyService.ValidationResult.success());
        when(userService.updateUser(any(User.class))).thenReturn(true);

        // When
        boolean result = passwordManagementService.resetPasswordByAdmin(adminId, targetUserId, newPassword);

        // Then
        assertThat(result).isTrue();
        verify(userService).getUserById(targetUserId);
        verify(passwordPolicyService).validatePassword(newPassword);
        verify(userService).updateUser(any(User.class));
        verify(passwordPolicyService).savePasswordHistory(eq(targetUserId), anyString());
        verify(passwordPolicyService).markAsInitialPassword(targetUserId);
    }

    @Test
    @DisplayName("管理员重置密码 - 生成随机密码成功")
    void testResetPasswordByAdmin_RandomPassword_Success() {
        // Given
        Long adminId = 100L;
        Long targetUserId = 1L;

        when(userService.getUserById(targetUserId)).thenReturn(testUser);
        when(passwordPolicyService.validatePassword(anyString()))
                .thenReturn(PasswordPolicyService.ValidationResult.success());
        when(userService.updateUser(any(User.class))).thenReturn(true);

        // When
        boolean result = passwordManagementService.resetPasswordByAdmin(adminId, targetUserId, null);

        // Then
        assertThat(result).isTrue();
        verify(userService).getUserById(targetUserId);
        verify(passwordPolicyService).validatePassword(anyString()); // 验证随机密码
        verify(userService).updateUser(any(User.class));
        verify(passwordPolicyService).savePasswordHistory(eq(targetUserId), anyString());
        verify(passwordPolicyService).markAsInitialPassword(targetUserId);
    }

    @Test
    @DisplayName("管理员重置密码 - 目标用户不存在")
    void testResetPasswordByAdmin_UserNotFound() {
        // Given
        Long adminId = 100L;
        Long targetUserId = 999L;
        String newPassword = "AdminReset123!";

        when(userService.getUserById(targetUserId)).thenReturn(null);

        // When & Then
        assertThatThrownBy(() -> passwordManagementService.resetPasswordByAdmin(adminId, targetUserId, newPassword))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("目标用户不存在")
                .extracting("code")
                .isEqualTo(ErrorCode.USER_NOT_FOUND.getCode());

        verify(userService).getUserById(targetUserId);
        verify(userService, never()).updateUser(any());
    }

    @Test
    @DisplayName("管理员重置密码 - 密码不符合策略")
    void testResetPasswordByAdmin_InvalidPassword() {
        // Given
        Long adminId = 100L;
        Long targetUserId = 1L;
        String weakPassword = "123";

        when(userService.getUserById(targetUserId)).thenReturn(testUser);
        when(passwordPolicyService.validatePassword(weakPassword))
                .thenReturn(PasswordPolicyService.ValidationResult.failure(
                        Arrays.asList("密码长度不足")
                ));

        // When & Then
        assertThatThrownBy(() -> passwordManagementService.resetPasswordByAdmin(adminId, targetUserId, weakPassword))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("密码不符合要求")
                .extracting("code")
                .isEqualTo(ErrorCode.PASSWORD_POLICY_VIOLATION.getCode());

        verify(userService).getUserById(targetUserId);
        verify(passwordPolicyService).validatePassword(weakPassword);
        verify(userService, never()).updateUser(any());
    }

    // ==================== 忘记密码重置测试 ====================

    @Test
    @DisplayName("忘记密码重置 - 成功（调用PasswordResetService）")
    void testResetPasswordByCode_Success() {
        // Given
        String username = "testuser";
        String code = "123456";
        String newPassword = "NewPass789!";

        when(passwordResetService.resetPassword(username, code, newPassword)).thenReturn(true);

        // When
        boolean result = passwordManagementService.resetPasswordByCode(username, code, newPassword);

        // Then
        assertThat(result).isTrue();
        verify(passwordResetService).resetPassword(username, code, newPassword);
    }

    // ==================== 生成随机密码测试 ====================

    @Test
    @DisplayName("生成随机密码 - 验证长度和复杂度")
    void testGenerateRandomPassword() {
        // When
        String password = passwordManagementService.generateRandomPassword();

        // Then
        assertThat(password).isNotNull();
        assertThat(password).hasSize(12);
        assertThat(password).matches(".*[A-Z].*"); // 至少一个大写字母
        assertThat(password).matches(".*[a-z].*"); // 至少一个小写字母
        assertThat(password).matches(".*\\d.*");   // 至少一个数字
        assertThat(password).matches(".*[!@#$%^&*].*"); // 至少一个特殊字符
    }

    @Test
    @DisplayName("生成随机密码 - 多次生成应不同")
    void testGenerateRandomPassword_ShouldBeDifferent() {
        // When
        String password1 = passwordManagementService.generateRandomPassword();
        String password2 = passwordManagementService.generateRandomPassword();
        String password3 = passwordManagementService.generateRandomPassword();

        // Then
        assertThat(password1).isNotEqualTo(password2);
        assertThat(password1).isNotEqualTo(password3);
        assertThat(password2).isNotEqualTo(password3);
    }

    // ==================== 批量重置密码测试 ====================

    @Test
    @DisplayName("批量重置密码 - 全部成功")
    void testBatchResetPassword_AllSuccess() {
        // Given
        Long adminId = 100L;
        List<Long> userIds = Arrays.asList(1L, 2L, 3L);
        String newPassword = "BatchPass123!";

        User user1 = createUser(1L, "user1");
        User user2 = createUser(2L, "user2");
        User user3 = createUser(3L, "user3");

        when(userService.getUserById(1L)).thenReturn(user1);
        when(userService.getUserById(2L)).thenReturn(user2);
        when(userService.getUserById(3L)).thenReturn(user3);
        when(passwordPolicyService.validatePassword(newPassword))
                .thenReturn(PasswordPolicyService.ValidationResult.success());
        when(userService.updateUser(any(User.class))).thenReturn(true);

        // When
        int successCount = passwordManagementService.batchResetPassword(adminId, userIds, newPassword);

        // Then
        assertThat(successCount).isEqualTo(3);
        verify(userService, times(3)).getUserById(anyLong());
        verify(userService, times(3)).updateUser(any(User.class));
    }

    @Test
    @DisplayName("批量重置密码 - 部分失败（容错）")
    void testBatchResetPassword_PartialFailure() {
        // Given
        Long adminId = 100L;
        List<Long> userIds = Arrays.asList(1L, 999L, 3L); // 999不存在
        String newPassword = "BatchPass123!";

        User user1 = createUser(1L, "user1");
        User user3 = createUser(3L, "user3");

        when(userService.getUserById(1L)).thenReturn(user1);
        when(userService.getUserById(999L)).thenReturn(null); // 不存在
        when(userService.getUserById(3L)).thenReturn(user3);
        when(passwordPolicyService.validatePassword(newPassword))
                .thenReturn(PasswordPolicyService.ValidationResult.success());
        when(userService.updateUser(any(User.class))).thenReturn(true);

        // When
        int successCount = passwordManagementService.batchResetPassword(adminId, userIds, newPassword);

        // Then
        assertThat(successCount).isEqualTo(2); // 只成功2个
        verify(userService, times(3)).getUserById(anyLong());
        verify(userService, times(2)).updateUser(any(User.class)); // 只更新2个
    }

    @Test
    @DisplayName("批量重置密码 - 生成随机密码")
    void testBatchResetPassword_RandomPasswords() {
        // Given
        Long adminId = 100L;
        List<Long> userIds = Arrays.asList(1L, 2L);

        User user1 = createUser(1L, "user1");
        User user2 = createUser(2L, "user2");

        when(userService.getUserById(1L)).thenReturn(user1);
        when(userService.getUserById(2L)).thenReturn(user2);
        when(passwordPolicyService.validatePassword(anyString()))
                .thenReturn(PasswordPolicyService.ValidationResult.success());
        when(userService.updateUser(any(User.class))).thenReturn(true);

        // When
        int successCount = passwordManagementService.batchResetPassword(adminId, userIds, null);

        // Then
        assertThat(successCount).isEqualTo(2);
        verify(passwordPolicyService, times(2)).validatePassword(anyString()); // 每个用户独立的随机密码
    }

    // ==================== 辅助方法 ====================

    private User createUser(Long id, String username) {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        user.setPassword(PasswordUtil.encode("OldPass123!"));
        user.setRealName("测试用户" + id);
        return user;
    }
}
