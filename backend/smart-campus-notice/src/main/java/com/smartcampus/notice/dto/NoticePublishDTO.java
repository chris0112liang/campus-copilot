package com.smartcampus.notice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * 发布通知请求DTO
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Data
@Schema(description = "发布通知请求对象")
public class NoticePublishDTO {

    @NotNull(message = "通知ID不能为空")
    @Schema(description = "通知ID", example = "1")
    private Long id;

    @Schema(description = "发布时间（NULL表示立即发布，填写时间表示定时发布）", example = "2025-10-15T09:00:00")
    private LocalDateTime publishTime;
}
