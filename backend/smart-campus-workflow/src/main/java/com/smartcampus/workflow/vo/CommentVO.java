package com.smartcampus.workflow.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 评论视图对象
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "评论视图对象")
public class CommentVO {

    @Schema(description = "评论ID")
    private String id;

    @Schema(description = "评论内容")
    private String message;

    @Schema(description = "评论人ID")
    private String userId;

    @Schema(description = "评论人名称")
    private String userName;

    @Schema(description = "评论时间")
    private LocalDateTime time;

    @Schema(description = "任务ID")
    private String taskId;

    @Schema(description = "任务名称")
    private String taskName;
}
