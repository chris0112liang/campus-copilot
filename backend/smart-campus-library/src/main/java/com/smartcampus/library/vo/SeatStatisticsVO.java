package com.smartcampus.library.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 座位统计VO
 *
 * @author BaSui
 * @date 2025-10-12
 */
@Data
@Schema(description = "座位使用统计")
public class SeatStatisticsVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "总预约次数")
    private Integer totalReservations;

    @Schema(description = "今日预约")
    private Integer todayReservations;

    @Schema(description = "签到次数")
    private Integer checkInCount;

    @Schema(description = "违约次数")
    private Integer violationCount;

    @Schema(description = "平均使用时长（分钟）")
    private Double averageDuration;

    @Schema(description = "座位利用率")
    private Double utilizationRate;

    @Schema(description = "签到率")
    private Double checkInRate;

    @Schema(description = "违约率")
    private Double violationRate;

    @Schema(description = "热门时段")
    private String peakHours;

    @Schema(description = "热门座位数")
    private Integer hotSeatCount;
}
