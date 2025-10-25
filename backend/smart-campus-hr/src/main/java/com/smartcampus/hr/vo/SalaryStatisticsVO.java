package com.smartcampus.hr.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 薪资统计VO
 *
 * @author BaSui
 * @date 2025-10-19
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "薪资统计VO")
public class SalaryStatisticsVO {
    
    @Schema(description = "统计年份")
    private Integer year;
    
    @Schema(description = "统计月份（null表示全年）")
    private Integer month;
    
    @Schema(description = "总人数")
    private Long totalCount;
    
    @Schema(description = "已发放人数")
    private Long paidCount;
    
    @Schema(description = "待发放人数")
    private Long unpaidCount;
    
    @Schema(description = "总薪资支出")
    private BigDecimal totalSalary;
    
    @Schema(description = "平均工资")
    private BigDecimal averageSalary;
    
    @Schema(description = "最高工资")
    private BigDecimal maxSalary;
    
    @Schema(description = "最低工资")
    private BigDecimal minSalary;
}
