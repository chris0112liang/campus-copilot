package com.smartcampus.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AgentConfirmRequest {

    @NotBlank(message = "确认令牌不能为空")
    private String confirmToken;

    @NotNull(message = "必须提供确认状态")
    private Boolean confirmed;

    private String cancelReason;
}
