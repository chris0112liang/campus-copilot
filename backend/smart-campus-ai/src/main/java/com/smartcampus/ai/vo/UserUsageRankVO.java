package com.smartcampus.ai.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 用户使用排行VO
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 返回用户AI使用排行数据
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "用户使用排行VO")
public class UserUsageRankVO {

    /**
     * 用户ID
     */
    @Schema(description = "用户ID")
    private Long userId;

    /**
     * 用户名
     */
    @Schema(description = "用户名")
    private String username;

    /**
     * 真实姓名
     */
    @Schema(description = "真实姓名")
    private String realName;

    /**
     * 总请求次数
     */
    @Schema(description = "总请求次数")
    private Long totalRequests;

    /**
     * 总Token消耗
     */
    @Schema(description = "总Token消耗")
    private Long totalTokens;

    /**
     * 总费用（美元）
     */
    @Schema(description = "总费用（美元）")
    private BigDecimal totalCost;

    /**
     * 排名
     */
    @Schema(description = "排名")
    private Integer rank;
}
