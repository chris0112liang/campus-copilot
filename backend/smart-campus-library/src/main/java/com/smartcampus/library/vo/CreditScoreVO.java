package com.smartcampus.library.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 信用积分VO
 *
 * @author BaSui
 * @date 2025-10-12
 */
@Data
@SuppressWarnings("serial")
@Schema(description = "图书馆信用积分")
public class CreditScoreVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户姓名")
    private String userName;

    @Schema(description = "当前积分")
    private Integer currentScore;

    @Schema(description = "初始积分")
    private Integer initialScore;

    @Schema(description = "信用等级（EXCELLENT-优秀，GOOD-良好，NORMAL-一般，POOR-较差，BAD-差）")
    private String creditLevel;

    @Schema(description = "信用等级名称")
    private String creditLevelName;

    @Schema(description = "总借阅次数")
    private Integer totalBorrowCount;

    @Schema(description = "按时归还次数")
    private Integer onTimeReturnCount;

    @Schema(description = "逾期次数")
    private Integer overdueCount;

    @Schema(description = "违约次数")
    private Integer violationCount;

    @Schema(description = "是否黑名单")
    private Boolean isBlacklisted;

    @Schema(description = "限制措施")
    private List<String> restrictions;

    @Schema(description = "积分变动记录")
    private List<ScoreChange> recentChanges;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "积分值")
    private Integer score;

    @Schema(description = "等级")
    private String level;

    @Data
    @Schema(description = "积分变动")
    public static class ScoreChange implements Serializable {
        private static final long serialVersionUID = 1L;
        @Schema(description = "变动类型")
        private String changeType;

        @Schema(description = "变动分数")
        private Integer changeScore;

        @Schema(description = "原因")
        private String reason;

        @Schema(description = "变动时间")
        private LocalDateTime changeTime;
    }
}
