package com.smartcampus.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;

/**
 * 作业批改请求DTO
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 用于接收作业批改请求参数
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "作业批改请求DTO")
public class HomeworkRequest {

    /**
     * 作业内容
     */
    @NotBlank(message = "作业内容不能为空")
    @Schema(description = "作业内容", requiredMode = Schema.RequiredMode.REQUIRED)
    private String homeworkContent;

    /**
     * AI模型（默认gpt-4）
     */
    @Schema(description = "AI模型", example = "gpt-4")
    private String model;
}
