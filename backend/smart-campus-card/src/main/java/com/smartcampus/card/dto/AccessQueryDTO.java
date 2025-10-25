package com.smartcampus.card.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 门禁记录查询DTO
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 用于查询门禁记录的数据传输对象
 */
@Data
@Schema(description = "门禁记录查询DTO")

public class AccessQueryDTO {

    @Schema(description = "卡片ID")
    private Long cardId;

    @Schema(description = "卡号")
    private String cardNumber;

    @Schema(description = "门禁点ID")
    private Long accessPointId;

    @Schema(description = "门禁点名称")
    private String accessPointName;

    @Schema(description = "进出类型：IN-进入，OUT-离开")
    private String accessType;

    @Schema(description = "验证结果：SUCCESS-成功，DENIED-拒绝")
    private String accessResult;

    @Schema(description = "开始时间")
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    private LocalDateTime endTime;

    @Schema(description = "页码", example = "1")
    private Integer pageNum = 1;

    @Schema(description = "每页大小", example = "10")
    private Integer pageSize = 10;
}