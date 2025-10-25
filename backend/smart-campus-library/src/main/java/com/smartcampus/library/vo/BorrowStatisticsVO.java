package com.smartcampus.library.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 借阅统计VO
 *
 * @author BaSui
 * @date 2025-10-12
 */
@Data
@Schema(description = "借阅统计信息")
public class BorrowStatisticsVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "总借阅次数")
    private Integer totalBorrowCount;

    @Schema(description = "当前在借数量")
    private Integer currentBorrowCount;

    @Schema(description = "总归还次数")
    private Integer totalReturnCount;

    @Schema(description = "逾期次数")
    private Integer overdueCount;

    @Schema(description = "续借次数")
    private Integer renewalCount;

    @Schema(description = "今日借阅")
    private Integer todayBorrowCount;

    @Schema(description = "本周借阅")
    private Integer weeklyBorrowCount;

    @Schema(description = "本月借阅")
    private Integer monthlyBorrowCount;

    @Schema(description = "平均借阅周期（天）")
    private Double averageBorrowDays;

    @Schema(description = "借阅率")
    private Double borrowRate;

    @Schema(description = "归还率")
    private Double returnRate;

    @Schema(description = "逾期率")
    private Double overdueRate;
}
