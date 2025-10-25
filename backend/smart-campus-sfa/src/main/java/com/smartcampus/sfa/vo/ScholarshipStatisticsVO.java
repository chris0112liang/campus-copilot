package com.smartcampus.sfa.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 奖学金统计VO
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "奖学金统计VO")
public class ScholarshipStatisticsVO {

    @Schema(description = "学年")
    private String academicYear;

    @Schema(description = "学期")
    private String semester;

    @Schema(description = "奖学金ID")
    private Long scholarshipId;

    @Schema(description = "奖学金名称")
    private String scholarshipName;

    @Schema(description = "申请总数")
    private Integer totalApplications;

    @Schema(description = "已批准数量")
    private Integer approvedCount;

    @Schema(description = "已发放数量")
    private Integer paidCount;

    @Schema(description = "发放总金额")
    private BigDecimal totalAmount;

    @Schema(description = "平均发放金额")
    private BigDecimal avgAmount;

    @Schema(description = "覆盖率（已发放/申请总数）")
    private BigDecimal coverageRate;
}
