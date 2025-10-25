package com.smartcampus.edu.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 考试安排数据传输对象
 *
 * @author BaSui
 * @date 2025-10-08
 */
@Data
@Schema(description = "考试安排数据传输对象")
public class ExamDTO {

    @Schema(description = "考试ID，更新时必填")
    private Long id;

    @NotBlank(message = "考试名称不能为空")
    @Schema(description = "考试名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String examName;

    @NotNull(message = "课程ID不能为空")
    @Schema(description = "课程ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long courseId;

    @Schema(description = "考试类型（1-期中，2-期末，3-补考）")
    private Integer examType;

    @NotNull(message = "考试时间不能为空")
    @Schema(description = "考试时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime examTime;

    @Schema(description = "考试时长（分钟）")
    private Integer duration;

    @Schema(description = "考场")
    private String examRoom;

    @Schema(description = "监考老师ID列表（JSON数组格式的字符串）")
    private String invigilators;

    @Schema(description = "备注")
    private String remark;
}