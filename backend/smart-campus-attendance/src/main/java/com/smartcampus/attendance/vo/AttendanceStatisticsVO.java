package com.smartcampus.attendance.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 考勤统计视图对象
 *
 * 艹，这个VO用于返回考勤统计数据，包括总数、各状态数量、出勤率等
 *
 * @author BaSui
 * @date 2025-10-11
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "考勤统计VO")
public class AttendanceStatisticsVO {

    @Schema(description = "总考勤次数")
    private Integer total;

    @Schema(description = "正常次数")
    private Integer present;

    @Schema(description = "迟到次数")
    private Integer late;

    @Schema(description = "早退次数")
    private Integer earlyLeave;

    @Schema(description = "旷课次数")
    private Integer absent;

    @Schema(description = "请假次数")
    private Integer leave;

    @Schema(description = "出勤率（百分比）")
    private BigDecimal attendanceRate;

    @Schema(description = "迟到率（百分比）")
    private BigDecimal lateRate;

    @Schema(description = "旷课率（百分比）")
    private BigDecimal absentRate;
}
