package com.smartcampus.edu.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 班级数据传输对象
 *
 * @author BaSui
 * @date 2025-10-10
 * @description 用于创建和更新班级信息,包含必要的校验注解
 */
@Data
@Schema(description = "班级信息DTO")
public class ClassDTO {

    /**
     * 班级ID（更新时需要）
     */
    @Schema(description = "班级ID（更新时需要）")
    private Long id;

    /**
     * 班级名称（如：计算机2021级1班）
     */
    @NotBlank(message = "班级名称不能为空")
    @Schema(description = "班级名称", example = "计算机2021级1班", requiredMode = Schema.RequiredMode.REQUIRED)
    private String className;

    /**
     * 班级编码（唯一标识，如：CS2021-01）
     */
    @NotBlank(message = "班级编码不能为空")
    @Schema(description = "班级编码（唯一）", example = "CS2021-01", requiredMode = Schema.RequiredMode.REQUIRED)
    private String classCode;

    /**
     * 所属专业ID
     */
    @NotNull(message = "所属专业不能为空")
    @Schema(description = "所属专业ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long majorId;

    /**
     * 年级
     */
    @NotNull(message = "年级不能为空")
    @Min(value = 2000, message = "年级不能小于2000年")
    @Schema(description = "年级", example = "2021", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer grade;

    /**
     * 班主任ID
     */
    @Schema(description = "班主任ID", example = "10")
    private Long advisorId;

    /**
     * 班级容量上限
     */
    @Min(value = 1, message = "班级容量不能小于1")
    @Schema(description = "班级容量上限", example = "50")
    private Integer maxCapacity;

    /**
     * 固定教室
     */
    @Schema(description = "固定教室", example = "教学楼A-301")
    private String classroom;

    /**
     * 状态（1-正常，0-停用）
     */
    @Schema(description = "状态（1-正常，0-停用）", example = "1")
    private Integer status;

    /**
     * 排序号
     */
    @Schema(description = "排序号", example = "0")
    private Integer sortOrder;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;
}
