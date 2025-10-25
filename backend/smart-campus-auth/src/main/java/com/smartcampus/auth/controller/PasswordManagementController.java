package com.smartcampus.auth.controller;

import com.smartcampus.auth.dto.AdminResetPasswordRequest;
import com.smartcampus.auth.dto.BatchResetPasswordRequest;
import com.smartcampus.auth.dto.ChangePasswordRequest;
import com.smartcampus.auth.service.PasswordManagementService;
import com.smartcampus.common.core.annotation.OperationLog;
import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.common.util.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 密码管理控制器（统一密码管理入口）
 *
 * @author BaSui
 * @date 2025-10-16
 * @description 统一管理所有密码操作：用户修改密码、管理员重置密码、批量重置密码
 */
@Tag(name = "密码管理", description = "统一密码管理接口（修改/重置/批量重置）")
@Slf4j
@RestController
@RequestMapping("/api/auth/password")
@RequiredArgsConstructor
public class PasswordManagementController {

    private final PasswordManagementService passwordManagementService;

    /**
     * 用户修改密码（需验证原密码）
     *
     * @param request 修改密码请求
     * @return 操作结果
     */
    @OperationLog(module = "密码管理", type = "UPDATE", description = "用户修改密码")
    @Operation(summary = "用户修改密码", description = "用户修改自己的密码，需要验证原密码")
    @PutMapping("/change")
    public ApiResult<Boolean> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        // 1. 验证新密码和确认密码是否一致
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "两次输入的新密码不一致");
        }

        // 2. 获取当前登录用户ID
        Long userId = SecurityUtils.getCurrentUserId();

        // 3. 修改密码
        boolean success = passwordManagementService.changePassword(
                userId,
                request.getOldPassword(),
                request.getNewPassword()
        );

        return ApiResult.success(success);
    }

    /**
     * 管理员重置用户密码
     *
     * @param request 重置密码请求
     * @return 操作结果（如果生成了随机密码，会在message中返回）
     */
    @OperationLog(module = "密码管理", type = "UPDATE", description = "管理员重置用户密码")
    @Operation(summary = "管理员重置密码", description = "管理员重置指定用户的密码（可指定密码或生成随机密码）")
    @RequirePermission("system:user:resetPassword")
    @PostMapping("/reset")
    public ApiResult<String> resetPassword(@Valid @RequestBody AdminResetPasswordRequest request) {
        // 1. 获取当前管理员ID
        Long adminId = SecurityUtils.getCurrentUserId();
        if (adminId == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "请先登录");
        }

        // 2. 如果没有指定密码，生成随机密码
        String newPassword = request.getNewPassword();
        boolean isRandomPassword = (newPassword == null || newPassword.isEmpty());
        if (isRandomPassword) {
            newPassword = passwordManagementService.generateRandomPassword();
            log.info("管理员重置密码：生成随机密码 adminId={}, targetUserId={}", adminId, request.getUserId());
        }

        // 3. 重置密码
        boolean success = passwordManagementService.resetPasswordByAdmin(
                adminId,
                request.getUserId(),
                newPassword
        );

        // 4. 返回结果（如果是随机密码，返回给管理员）
        if (success && isRandomPassword) {
            return ApiResult.success(newPassword, "密码重置成功，随机密码为：" + newPassword);
        }

        return ApiResult.success(null, "密码重置成功");
    }

    /**
     * 批量重置密码
     *
     * @param request 批量重置请求
     * @return 成功重置的用户数量
     */
    @OperationLog(module = "密码管理", type = "UPDATE", description = "批量重置用户密码")
    @Operation(summary = "批量重置密码", description = "管理员批量重置多个用户的密码（可指定统一密码或为每个用户生成随机密码）")
    @RequirePermission("system:user:resetPassword")
    @PostMapping("/reset/batch")
    public ApiResult<Integer> batchResetPassword(@Valid @RequestBody BatchResetPasswordRequest request) {
        // 1. 获取当前管理员ID
        Long adminId = SecurityUtils.getCurrentUserId();

        // 2. 批量重置密码
        int successCount = passwordManagementService.batchResetPassword(
                adminId,
                request.getUserIds(),
                request.getNewPassword()
        );

        // 3. 返回结果
        String message = String.format("批量重置密码完成，成功重置 %d/%d 个用户",
                successCount, request.getUserIds().size());
        return ApiResult.success(message, successCount);
    }

    /**
     * 生成随机密码（供管理员查看符合策略的密码格式）
     *
     * @return 随机密码
     */
    @Operation(summary = "生成随机密码", description = "生成一个符合密码策略的随机密码（仅供参考）")
    @RequirePermission("system:user:resetPassword")
    @GetMapping("/generate")
    public ApiResult<String> generateRandomPassword() {
        String password = passwordManagementService.generateRandomPassword();
        return ApiResult.success(password, "随机密码生成成功");
    }
}
