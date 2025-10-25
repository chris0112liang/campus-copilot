package com.smartcampus.enrollment.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 报到统计VO
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CheckinStatisticsVO {

    /**
     * 报到年份
     */
    private Integer year;

    /**
     * 总人数
     */
    private Integer totalStudents;

    /**
     * 已报到人数
     */
    private Integer checkedInStudents;

    /**
     * 报到率
     */
    private BigDecimal checkinRate;

    /**
     * 各部门签到完成率
     */
    private Map<String, DeptStatistics> deptStatistics;

    /**
     * 每日报到人数趋势
     */
    private List<DailyCheckin> dailyTrend;

    /**
     * 部门统计
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DeptStatistics {

        /**
         * 部门代码
         */
        private String deptCode;

        /**
         * 部门名称
         */
        private String deptName;

        /**
         * 已签到人数
         */
        private Integer signedCount;

        /**
         * 总人数
         */
        private Integer totalCount;

        /**
         * 完成率
         */
        private BigDecimal completionRate;
    }

    /**
     * 每日报到
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DailyCheckin {

        /**
         * 日期
         */
        private String date;

        /**
         * 报到人数
         */
        private Integer count;

        /**
         * 累计报到人数
         */
        private Integer cumulativeCount;
    }
}
