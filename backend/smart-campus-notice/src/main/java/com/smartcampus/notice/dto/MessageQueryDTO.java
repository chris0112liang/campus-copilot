package com.smartcampus.notice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 查询消息请求DTO
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Data
@Schema(description = "查询消息请求对象")
public class MessageQueryDTO {

    @Schema(description = "页码", example = "1")
    private Integer pageNum = 1;

    @Schema(description = "每页大小", example = "10")
    private Integer pageSize = 10;

    @Schema(description = "接收人用户ID", example = "1")
    private Long receiverId;

    @Schema(description = "消息类型", example = "EDUCATION")
    private String messageType;

    @Schema(description = "阅读状态: UNREAD(未读), READ(已读)", example = "UNREAD")
    private String readStatus;

    @Schema(description = "状态", example = "ACTIVE")
    private String status;
}
