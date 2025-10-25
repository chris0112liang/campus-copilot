package com.smartcampus.workflow.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 流程定义部署请求
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "流程定义部署请求")
public class ProcessDefinitionDeployRequest {

    @NotBlank(message = "流程名称不能为空")
    @Schema(description = "流程名称")
    private String name;

    @NotBlank(message = "流程Key不能为空")
    @Schema(description = "流程Key（唯一标识）")
    private String key;

    @NotBlank(message = "BPMN内容不能为空")
    @Schema(description = "BPMN 2.0 XML内容")
    private String bpmnXml;

    @Schema(description = "流程描述")
    private String description;

    @Schema(description = "流程分类")
    private String category;

    @NotNull(message = "租户ID不能为空")
    @Schema(description = "租户ID")
    private Long tenantId;
}
