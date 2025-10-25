package com.smartcampus.edu.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.time.LocalDate;

/**
 * 教室预约DTO
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 教室预约创建和更新数据传输对象
 */
@Data
@Schema(description = "教室预约信息")
public class ClassroomReservationDTO {

    @Schema(description = "教室ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "教室ID不能为空")
    private Long classroomId;

    @Schema(description = "预约日期（格式：2025-10-15）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "预约日期不能为空")
    private LocalDate reservationDate;

    @Schema(description = "开始节次（1-12）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "开始节次不能为空")
    @Min(value = 1, message = "开始节次最小值为1")
    @Max(value = 12, message = "开始节次最大值为12")
    private Integer periodStart;

    @Schema(description = "结束节次（1-12）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "结束节次不能为空")
    @Min(value = 1, message = "结束节次最小值为1")
    @Max(value = 12, message = "结束节次最大值为12")
    private Integer periodEnd;

    @Schema(description = "使用目的", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "使用目的不能为空")
    @Size(max = 200, message = "使用目的长度不能超过200字符")
    private String purpose;

    @Schema(description = "活动名称")
    @Size(max = 100, message = "活动名称长度不能超过100字符")
    private String activityName;

    @Schema(description = "参与人数")
    @Min(value = 1, message = "参与人数最少为1人")
    private Integer participantCount;

    @Schema(description = "联系人")
    @Size(max = 50, message = "联系人长度不能超过50字符")
    private String contactPerson;

    @Schema(description = "联系电话")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "联系电话格式不正确")
    private String contactPhone;

    @Schema(description = "备注")
    @Size(max = 500, message = "备注长度不能超过500字符")
    private String remark;
}
