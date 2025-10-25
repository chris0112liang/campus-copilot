package com.smartcampus.edu.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.List;

/**
 * 成绩发布数据传输对象
 *
 * @author BaSui
 * @date 2025-10-08
 */
@Data
@Schema(description = "成绩发布请求")
public class PublishScoreDTO {

    @NotNull(message = "课程ID不能为空")
    @Schema(description = "要发布成绩的课程ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long courseId;

    @Schema(description = "要发布的学生ID列表，如果为空则发布该课程所有未发布的成绩")
    private List<Long> studentIds;
}