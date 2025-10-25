package com.smartcampus.workflow.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 流程定义视图对象
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "流程定义视图对象")
public class ProcessDefinitionVO {

    @Schema(description = "流程定义ID")
    private String id;

    @Schema(description = "流程定义Key")
    private String key;

    @Schema(description = "流程名称")
    private String name;

    @Schema(description = "流程描述")
    private String description;

    @Schema(description = "流程分类")
    private String category;

    @Schema(description = "版本号")
    private Integer version;

    @Schema(description = "部署ID")
    private String deploymentId;

    @Schema(description = "是否挂起")
    private Boolean suspended;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "部署时间")
    private LocalDateTime deploymentTime;
}
