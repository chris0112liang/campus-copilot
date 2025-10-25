package com.smartcampus.edu.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 转专业申请DTO
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 转专业申请数据传输对象
 */
@Data
@Schema(description = "转专业申请DTO")
public class MajorChangeRequestDTO {

    @Schema(description = "学生ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "学生ID不能为空")
    private Long studentId;

    @Schema(description = "新专业ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "新专业ID不能为空")
    private Long newMajorId;

    @Schema(description = "新专业名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "新专业名称不能为空")
    private String newMajorName;

    @Schema(description = "转专业原因", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "转专业原因不能为空")
    private String reason;

    @Schema(description = "附件URL（申请材料）")
    private String attachmentUrl;

    @Schema(description = "操作人ID")
    private Long operatorId;

    @Schema(description = "操作人姓名")
    private String operatorName;
}
