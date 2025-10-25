package com.smartcampus.dorm.vo;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

/**
 * 宿舍房间视图对象
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 用于展示宿舍房间详细信息
 */
@Data
@Schema(description = "宿舍房间视图对象")
public class DormRoomVO {

    @Schema(description = "房间ID")
    private Long id;

    @Schema(description = "宿舍楼ID")
    private Long buildingId;

    @Schema(description = "宿舍楼名称")
    private String buildingName;

    @Schema(description = "房间号")
    private String roomNumber;

    @Schema(description = "楼层")
    private Integer floor;

    @Schema(description = "容纳人数")
    private Integer capacity;

    @Schema(description = "已入住人数")
    private Integer occupied;

    @Schema(description = "房间类型")
    private String roomType;

    @Schema(description = "设施描述")
    private String facilities;

    @Schema(description = "状态（0-停用，1-可用，2-维修中）")
    private Integer status;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
