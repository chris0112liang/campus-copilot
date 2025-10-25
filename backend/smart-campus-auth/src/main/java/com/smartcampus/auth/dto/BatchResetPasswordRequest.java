package com.smartcampus.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * 批量重置密码请求DTO
 *
 * @author BaSui
 * @date 2025-10-16
 */
@Data
@Schema(description = "批量重置密码请求")
public class BatchResetPasswordRequest {

    @Schema(description = "用户ID列表", example = "[1, 2, 3]")
    @NotEmpty(message = "用户ID列表不能为空")
    private List<Long> userIds;

    @Schema(description = "新密码（可选，不填则为每个用户生成随机密码）", example = "NewPass123!")
    private String newPassword;

    @Schema(description = "是否标记为初始密码（首次登录强制修改）", example = "true")
    private Boolean markAsInitial = true;
}
