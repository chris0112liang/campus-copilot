package com.smartcampus.club.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 社团创建DTO
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 社团申请创建时的数据传输对象
 */
@Data
@Schema(description = "社团创建DTO")
public class ClubCreateDTO {

    @NotBlank(message = "社团名称不能为空")
    @Schema(description = "社团名称", example = "计算机协会")
    private String clubName;

    @NotBlank(message = "社团编号不能为空")
    @Schema(description = "社团编号", example = "CS2025001")
    private String clubCode;

    @NotNull(message = "社团级别不能为空")
    @Schema(description = "社团级别（1-校级，2-院级）", example = "1")
    private Integer clubLevel;

    @NotNull(message = "社团类型不能为空")
    @Schema(description = "社团类型（1-学术，2-文艺，3-体育，4-公益，5-创新创业）", example = "1")
    private Integer clubType;

    @Schema(description = "社团简介", example = "专注于计算机技术学习与交流")
    private String description;

    @Schema(description = "社团Logo URL", example = "http://example.com/logo.png")
    private String logoUrl;

    @NotNull(message = "指导老师ID不能为空")
    @Schema(description = "指导老师ID", example = "1001")
    private Long advisorId;

    @NotBlank(message = "指导老师姓名不能为空")
    @Schema(description = "指导老师姓名", example = "张教授")
    private String advisorName;

    @NotNull(message = "社长ID不能为空")
    @Schema(description = "社长ID", example = "2001")
    private Long presidentId;

    @NotBlank(message = "社长姓名不能为空")
    @Schema(description = "社长姓名", example = "李明")
    private String presidentName;

    @Schema(description = "备注")
    private String remark;
}
