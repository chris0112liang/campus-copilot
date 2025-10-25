package com.smartcampus.publicinfo.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 招生信息VO
 * 
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "招生信息")
public class RecruitmentInfoVO {

    @Schema(description = "信息ID")
    private Long id;

    @Schema(description = "招生年份")
    private Integer year;

    @Schema(description = "类别")
    private String category;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "内容")
    private String content;

    @Schema(description = "摘要")
    private String summary;

    @Schema(description = "省份")
    private String province;

    @Schema(description = "专业")
    private String major;

    @Schema(description = "录取类型")
    private String admissionType;

    @Schema(description = "招生计划数")
    private Integer planCount;

    @Schema(description = "实际录取数")
    private Integer actualCount;

    @Schema(description = "最低分")
    private BigDecimal minScore;

    @Schema(description = "平均分")
    private BigDecimal avgScore;

    @Schema(description = "最高分")
    private BigDecimal maxScore;

    @Schema(description = "附件URL")
    private String fileUrl;

    @Schema(description = "发布日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate publishDate;

    @Schema(description = "浏览次数")
    private Integer views;

    @Schema(description = "是否置顶")
    private Boolean isTop;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}
