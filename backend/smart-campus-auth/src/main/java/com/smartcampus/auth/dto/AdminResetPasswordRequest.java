package com.smartcampus.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 管理员重置密码请求DTO
 *
 * @author BaSui
 * @date 2025-10-16
 */
@Data
@Schema(description = "管理员重置密码请求")
public class AdminResetPasswordRequest {

    @Schema(description = "目标用户ID", example = "123")
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    @Schema(description = "新密码（可选，不填则生成随机密码）", example = "NewPass123!")
    private String newPassword;

    @Schema(description = "是否标记为初始密码（首次登录强制修改）", example = "true")
    private Boolean markAsInitial = true;
}
