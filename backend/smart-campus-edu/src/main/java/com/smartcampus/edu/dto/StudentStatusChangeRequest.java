package com.smartcampus.edu.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 学籍状态变更申请请求DTO
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 学生/辅导员申请状态变更时使用
 */
@Data
public class StudentStatusChangeRequest {

    /**
     * 学生ID
     */
    @NotNull(message = "学生ID不能为空")
    private Long studentId;

    /**
     * 目标状态（1-在读/2-休学/3-退学/4-毕业）
     */
    @NotNull(message = "目标状态不能为空")
    @Min(value = 1, message = "状态值必须在1-4之间")
    @Max(value = 4, message = "状态值必须在1-4之间")
    private Integer newStatus;

    /**
     * 变更原因
     */
    @NotBlank(message = "变更原因不能为空")
    @Size(max = 500, message = "变更原因不能超过500字")
    private String reason;

    /**
     * 附件URL（证明材料，可选）
     */
    @Size(max = 255, message = "附件URL不能超过255字符")
    private String attachmentUrl;
}
