package com.smartcampus.edu.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 教室数据传输对象
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 用于创建和更新教室信息
 */
@Data
@Schema(description = "教室数据传输对象")
public class ClassroomDTO {

    @Schema(description = "教室ID，更新时必填")
    private Long id;

    @NotBlank(message = "教室名称不能为空")
    @Schema(description = "教室名称（如：A101）", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @NotBlank(message = "楼栋不能为空")
    @Schema(description = "所在楼栋（如：教学楼A栋）", requiredMode = Schema.RequiredMode.REQUIRED)
    private String building;

    @NotNull(message = "楼层不能为空")
    @Schema(description = "楼层", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer floor;

    @NotNull(message = "容量不能为空")
    @Schema(description = "容量（座位数）", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer capacity;

    @NotNull(message = "教室类型不能为空")
    @Schema(description = "教室类型（1-普通教室，2-多媒体教室，3-实验室，4-阶梯教室）", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer type;

    @Schema(description = "设施设备（JSON格式，如：{\"投影仪\": true, \"空调\": true}）")
    private String facilities;

    @Schema(description = "状态（0-停用，1-启用）")
    private Integer status;

    @Schema(description = "可用时间（JSON格式，如：{\"monday\": [\"1-2\", \"3-4\"], \"tuesday\": [\"5-6\"]}）")
    private String availableTime;

    @Schema(description = "不可用时间段（JSON格式，如：[{\"date\": \"2025-10-15\", \"periods\": [\"1-2\"]}]）")
    private String unavailablePeriods;

    @Schema(description = "教室优先级（1-10，越大越优先分配）")
    private Integer priority;

    @Schema(description = "备注")
    private String remark;
}
