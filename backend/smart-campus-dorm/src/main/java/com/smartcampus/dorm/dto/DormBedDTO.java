package com.smartcampus.dorm.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 宿舍床位DTO
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 用于床位创建和更新的数据传输对象
 */
@Data
@Schema(description = "宿舍床位DTO")
public class DormBedDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "床位ID（更新时必填）")
    private Long id;

    @Schema(description = "床位号", requiredMode = Schema.RequiredMode.REQUIRED, example = "A1")
    private String bedNumber;

    @Schema(description = "房间ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long roomId;

    @Schema(description = "楼栋ID（冗余）", example = "1")
    private Long buildingId;

    @Schema(description = "床位状态（1-可用，2-已占用，3-维修中，4-停用）", example = "1")
    private Integer bedStatus;

    @Schema(description = "床位位置（上铺/下铺/左/右）", example = "上铺")
    private String bedPosition;

    @Schema(description = "备注")
    private String remark;
}
