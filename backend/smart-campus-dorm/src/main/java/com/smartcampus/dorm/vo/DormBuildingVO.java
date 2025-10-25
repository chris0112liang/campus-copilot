package com.smartcampus.dorm.vo;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

/**
 * 宿舍楼视图对象
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 用于展示宿舍楼详细信息
 */
@Data
@Schema(description = "宿舍楼视图对象")
public class DormBuildingVO {

    @Schema(description = "宿舍楼ID")
    private Long id;

    @Schema(description = "宿舍楼名称")
    private String buildingName;

    @Schema(description = "楼栋编号")
    private String buildingCode;

    @Schema(description = "性别限制（0-不限，1-男生，2-女生）")
    private Integer gender;

    @Schema(description = "楼层数")
    private Integer floorCount;

    @Schema(description = "房间总数")
    private Integer roomCount;

    @Schema(description = "管理员姓名")
    private String managerName;

    @Schema(description = "管理员电话")
    private String managerPhone;

    @Schema(description = "地址")
    private String address;

    @Schema(description = "状态（0-停用，1-启用）")
    private Integer status;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
