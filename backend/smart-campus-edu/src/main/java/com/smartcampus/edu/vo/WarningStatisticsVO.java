package com.smartcampus.edu.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 预警统计VO
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 预警数据统计
 */
@Data
@Schema(description = "预警统计数据")
public class WarningStatisticsVO {

    @Schema(description = "总预警数")
    private Long totalWarnings;

    @Schema(description = "待处理预警数")
    private Long pendingWarnings;

    @Schema(description = "黄色预警数")
    private Long yellowWarnings;

    @Schema(description = "橙色预警数")
    private Long orangeWarnings;

    @Schema(description = "红色预警数")
    private Long redWarnings;

    @Schema(description = "学分预警数")
    private Long creditWarnings;

    @Schema(description = "GPA预警数")
    private Long gpaWarnings;

    @Schema(description = "挂科预警数")
    private Long failureWarnings;

    @Schema(description = "考勤预警数")
    private Long attendanceWarnings;

    @Schema(description = "毕业预警数")
    private Long graduationWarnings;
}
