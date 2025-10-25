package com.smartcampus.dorm.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 宿舍床位VO
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 用于床位信息展示的视图对象，包含关联的房间和楼栋信息
 */
@Data
@Schema(description = "宿舍床位VO")
public class DormBedVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "床位ID")
    private Long id;

    @Schema(description = "床位号")
    private String bedNumber;

    @Schema(description = "房间ID")
    private Long roomId;

    @Schema(description = "房间号（关联查询）")
    private String roomNumber;

    @Schema(description = "楼栋ID")
    private Long buildingId;

    @Schema(description = "楼栋名称（关联查询）")
    private String buildingName;

    @Schema(description = "床位状态（1-可用，2-已占用，3-维修中，4-停用）")
    private Integer bedStatus;

    @Schema(description = "床位位置")
    private String bedPosition;

    @Schema(description = "学生ID")
    private Long studentId;

    @Schema(description = "学生姓名")
    private String studentName;

    @Schema(description = "学号")
    private String studentNo;

    @Schema(description = "分配日期")
    private LocalDate assignDate;

    @Schema(description = "释放日期")
    private LocalDate releaseDate;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
