package com.smartcampus.club.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 活动信息更新DTO
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 活动信息更新时的数据传输对象
 */
@Data
@Schema(description = "活动信息更新DTO")
public class ActivityUpdateDTO {

    @Schema(description = "活动描述", example = "更新后的活动描述")
    private String description;

    @Schema(description = "活动地点", example = "新的活动地点")
    private String location;

    @Schema(description = "封面图片URL", example = "http://example.com/new-cover.jpg")
    private String coverUrl;

    @Schema(description = "最大参与人数", example = "150")
    private Integer maxParticipants;
}
