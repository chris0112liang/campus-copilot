package com.smartcampus.dorm.vo;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

/**
 * 宿舍报修视图对象
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 用于展示宿舍报修详细信息
 */
@Data
@Schema(description = "宿舍报修视图对象")
public class DormRepairVO {

    @Schema(description = "报修ID")
    private Long id;

    @Schema(description = "房间ID")
    private Long roomId;

    @Schema(description = "宿舍楼名称")
    private String buildingName;

    @Schema(description = "房间号")
    private String roomNumber;

    @Schema(description = "报修学生ID")
    private Long studentId;

    @Schema(description = "报修学生姓名")
    private String studentName;

    @Schema(description = "报修标题")
    private String title;

    @Schema(description = "问题描述")
    private String description;

    @Schema(description = "报修类型")
    private String repairType;

    @Schema(description = "优先级（1-低，2-中，3-高，4-紧急）")
    private Integer priority;

    @Schema(description = "状态（0-待处理，1-处理中，2-已完成，3-已关闭）")
    private Integer status;

    @Schema(description = "处理人ID")
    private Long handlerId;

    @Schema(description = "处理人姓名")
    private String handlerName;

    @Schema(description = "开始处理时间")
    private LocalDateTime handleTime;

    @Schema(description = "完成时间")
    private LocalDateTime completeTime;

    @Schema(description = "处理反馈")
    private String feedback;

    @Schema(description = "学生评分（1-5星）")
    private Integer rating;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
