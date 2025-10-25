package com.smartcampus.feedback.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 投诉建议提交请求DTO
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "投诉建议提交请求")
public class ComplaintSubmitDTO {

    @Schema(description = "类型（投诉/建议）", example = "投诉")
    @NotBlank(message = "类型不能为空")
    private String type;

    @Schema(description = "类别", example = "教学质量")
    @NotBlank(message = "类别不能为空")
    private String category;

    @Schema(description = "标题", example = "关于某课程教学质量的投诉")
    @NotBlank(message = "标题不能为空")
    @Size(max = 200, message = "标题长度不能超过200字符")
    private String title;

    @Schema(description = "内容", example = "具体投诉内容...")
    @NotBlank(message = "内容不能为空")
    @Size(max = 5000, message = "内容长度不能超过5000字符")
    private String content;

    @Schema(description = "提交人姓名（可选，匿名时为空）", example = "张三")
    @Size(max = 100, message = "姓名长度不能超过100字符")
    private String submitterName;

    @Schema(description = "提交人联系方式（可选，匿名时为空）", example = "13800138000")
    @Size(max = 100, message = "联系方式长度不能超过100字符")
    private String submitterContact;

    @Schema(description = "是否匿名", example = "false")
    private Boolean isAnonymous = false;
}
