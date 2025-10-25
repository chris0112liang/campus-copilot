package com.smartcampus.edu.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalTime;

/**
 * 教室查询条件DTO
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 用于教室查询的条件封装
 */
@Data
@Schema(description = "教室查询条件DTO")
public class ClassroomQueryDTO {

    @Schema(description = "教室名称（模糊查询）")
    private String name;

    @Schema(description = "楼栋")
    private String building;

    @Schema(description = "楼层")
    private Integer floor;

    @Schema(description = "最小容量")
    private Integer minCapacity;

    @Schema(description = "最大容量")
    private Integer maxCapacity;

    @Schema(description = "教室类型（1-普通教室，2-多媒体教室，3-实验室，4-阶梯教室）")
    private Integer type;

    @Schema(description = "状态（0-停用，1-启用）")
    private Integer status;

    @Schema(description = "学期（查询空闲教室时使用）")
    private String semester;

    @Schema(description = "星期几（1-7，查询空闲教室时使用）")
    private Integer weekDay;

    @Schema(description = "开始周次（查询空闲教室时使用）")
    private Integer startWeek;

    @Schema(description = "结束周次（查询空闲教室时使用）")
    private Integer endWeek;

    @Schema(description = "开始时间（查询空闲教室时使用）")
    private LocalTime startTime;

    @Schema(description = "结束时间（查询空闲教室时使用）")
    private LocalTime endTime;

    @Schema(description = "页码")
    private Long page;

    @Schema(description = "每页大小")
    private Long size;
}
