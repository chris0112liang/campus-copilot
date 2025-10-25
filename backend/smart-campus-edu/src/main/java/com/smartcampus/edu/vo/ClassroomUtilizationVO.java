package com.smartcampus.edu.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 教室利用率统计视图对象
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 用于返回教室利用率统计信息
 */
@Data
@Schema(description = "教室利用率统计视图对象")
public class ClassroomUtilizationVO {

    @Schema(description = "教室ID")
    private Long id;

    @Schema(description = "教室名称")
    private String name;

    @Schema(description = "所在楼栋")
    private String building;

    @Schema(description = "楼层")
    private Integer floor;

    @Schema(description = "容量")
    private Integer capacity;

    @Schema(description = "教室类型")
    private Integer type;

    @Schema(description = "教室类型名称")
    private String typeName;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "优先级")
    private Integer priority;

    @Schema(description = "利用率（%）")
    private BigDecimal usageRate;

    @Schema(description = "已使用时间段数")
    private Integer usedSlots;

    @Schema(description = "总可用时间段数")
    private Integer totalSlots;

    @Schema(description = "利用率等级（高/中/低）")
    private String utilizationLevel;

    /**
     * 获取教室类型名称
     */
    public String getTypeName() {
        if (type == null) {
            return "未知";
        }
        return switch (type) {
            case 1 -> "普通教室";
            case 2 -> "多媒体教室";
            case 3 -> "实验室";
            case 4 -> "阶梯教室";
            default -> "未知";
        };
    }

    /**
     * 获取利用率等级
     */
    public String getUtilizationLevel() {
        if (usageRate == null) {
            return "未知";
        }
        if (usageRate.compareTo(BigDecimal.valueOf(80)) >= 0) {
            return "高";
        } else if (usageRate.compareTo(BigDecimal.valueOf(50)) >= 0) {
            return "中";
        } else {
            return "低";
        }
    }
}
