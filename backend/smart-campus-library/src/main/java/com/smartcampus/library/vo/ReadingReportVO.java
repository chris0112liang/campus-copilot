package com.smartcampus.library.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * 阅读报告VO
 *
 * @author BaSui
 * @date 2025-10-12
 */
@Data
@SuppressWarnings("serial")
@Schema(description = "年度阅读报告")
public class ReadingReportVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户姓名")
    private String userName;

    @Schema(description = "统计年份")
    private Integer year;

    @Schema(description = "总借阅数")
    private Integer totalBorrowCount;

    @Schema(description = "阅读天数")
    private Integer readingDays;

    @Schema(description = "阅读总页数")
    private Integer totalPages;

    @Schema(description = "最喜欢的分类")
    private String favoriteCategory;

    @Schema(description = "最喜欢的作者")
    private String favoriteAuthor;

    @Schema(description = "阅读广度（不同分类数）")
    private Integer categoryCount;

    @Schema(description = "平均借阅周期（天）")
    private Double averageBorrowDays;

    @Schema(description = "本年排名")
    private Integer ranking;

    @Schema(description = "超越百分比")
    private Double percentile;

    @Schema(description = "阅读标签")
    private List<String> readingTags;

    @Schema(description = "月度阅读统计")
    private List<Map<String, Serializable>> monthlyStats;

    @Schema(description = "分类分布")
    private Map<String, Integer> categoryDistribution;

    @Schema(description = "推荐语")
    private String recommendation;

    @Schema(description = "总阅读书籍数")
    private Integer totalBooks;

    @Schema(description = "总阅读天数")
    private Integer totalDays;

    @Schema(description = "生成时间")
    private java.time.LocalDateTime generateTime;

    @Schema(description = "月度趋势")
    private Map<Integer, Integer> monthlyTrend;

    @Schema(description = "推荐图书列表")
    private List<BookVO> recommendedBooks;
}
