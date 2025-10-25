package com.smartcampus.ai.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class AgentChatRequest {

    @NotBlank(message = "消息内容不能为空")
    private String message;

    private String sessionId;

    private String modelName;

    private Boolean enableTools = true;

    private List<String> availableTools;

    private Integer maxToolCalls = 5;

    private Boolean stream = false;

    private Double temperature = 0.7;

    private String context;

    private Boolean verbose = false;
}
