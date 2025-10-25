package com.smartcampus.edu.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 成绩修改审批DTO
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 审批人审批成绩修改申请的请求对象
 */
@Data
@Schema(description = "成绩修改审批DTO")
public class ScoreModificationApprovalDTO {

    @Schema(description = "是否通过", example = "true")
    @NotNull(message = "审批结果不能为空")
    private Boolean approved;

    @Schema(description = "审批意见", example = "同意修改")
    @NotBlank(message = "审批意见不能为空")
    private String approvalComment;

    @Schema(description = "审批级别（1-系主任/2-教务处）", example = "1")
    @NotNull(message = "审批级别不能为空")
    private Integer approvalLevel;
}
