package com.smartcampus.dorm.vo;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 宿舍分配视图对象
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 用于展示宿舍分配详细信息
 */
@Data
@Schema(description = "宿舍分配视图对象")
public class DormAssignmentVO {

    @Schema(description = "分配记录ID")
    private Long id;

    @Schema(description = "房间ID")
    private Long roomId;

    @Schema(description = "宿舍楼名称")
    private String buildingName;

    @Schema(description = "房间号")
    private String roomNumber;

    @Schema(description = "学生ID")
    private Long studentId;

    @Schema(description = "学生姓名")
    private String studentName;

    @Schema(description = "床位号")
    private String bedNumber;

    @Schema(description = "入住日期")
    private LocalDate checkInDate;

    @Schema(description = "退住日期")
    private LocalDate checkOutDate;

    @Schema(description = "状态（0-已退住，1-已入住，2-待入住）")
    private Integer status;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
