package com.smartcampus.card.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 门禁统计VO
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 门禁统计视图对象
 */
@Data
@Schema(description = "门禁统计视图对象")

public class AccessStatisticsVO {

    @Schema(description = "统计日期")
    private java.time.LocalDate date;

    @Schema(description = "统计时间范围-开始")
    private LocalDateTime startTime;

    @Schema(description = "统计时间范围-结束")
    private LocalDateTime endTime;

    @Schema(description = "总通行次数")
    private Integer totalAccess;

    @Schema(description = "成功通行次数")
    private Integer successAccess;

    @Schema(description = "拒绝通行次数")
    private Integer deniedAccess;

    @Schema(description = "进入次数")
    private Integer inCount;

    @Schema(description = "离开次数")
    private Integer outCount;

    @Schema(description = "当前在场人数")
    private Integer currentPresent;

    @Schema(description = "异常告警数")
    private Integer alertCount;

    @Schema(description = "各门禁点通行统计")
    private Map<String, Integer> accessPointStatistics;

    @Schema(description = "各时段通行统计")
    private Map<String, Integer> hourlyStatistics;

    @Schema(description = "用户类型统计")
    private Map<String, Integer> userTypeStatistics;

    @Schema(description = "验证方式统计")
    private Map<String, Integer> verifyMethodStatistics;

    @Schema(description = "拒绝原因统计")
    private Map<String, Integer> denyReasonStatistics;

    @Schema(description = "高峰时段")
    private List<PeakHour> peakHours;

    @Schema(description = "异常记录")
    private List<AccessRecordVO> abnormalRecords;

    /**
     * 高峰时段内部类
     */
    @Data
    public static class PeakHour {
        @Schema(description = "时段")
        private String hour;

        @Schema(description = "通行人数")
        private Integer count;

        @Schema(description = "平均等待时间（秒）")
        private Integer avgWaitTime;
    }
}