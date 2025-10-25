package com.smartcampus.edu.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 教室视图对象
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 用于返回教室详细信息
 */
@Data
@Schema(description = "教室视图对象")
public class ClassroomVO {

    @Schema(description = "教室ID")
    private Long id;

    @Schema(description = "教室名称（如：A101）")
    private String name;

    @Schema(description = "所在楼栋（如：教学楼A栋）")
    private String building;

    @Schema(description = "楼层")
    private Integer floor;

    @Schema(description = "容量（座位数）")
    private Integer capacity;

    @Schema(description = "教室类型（1-普通教室，2-多媒体教室，3-实验室，4-阶梯教室）")
    private Integer type;

    @Schema(description = "教室类型名称")
    private String typeName;

    @Schema(description = "设施设备（JSON格式）")
    private String facilities;

    @Schema(description = "状态（0-停用，1-启用）")
    private Integer status;

    @Schema(description = "状态名称")
    private String statusName;

    @Schema(description = "可用时间（JSON格式）")
    private String availableTime;

    @Schema(description = "不可用时间段（JSON格式）")
    private String unavailablePeriods;

    @Schema(description = "教室优先级（1-10）")
    private Integer priority;

    @Schema(description = "教室利用率（%）")
    private BigDecimal usageRate;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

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
     * 获取状态名称
     */
    public String getStatusName() {
        if (status == null) {
            return "未知";
        }
        return status == 1 ? "启用" : "停用";
    }
}
