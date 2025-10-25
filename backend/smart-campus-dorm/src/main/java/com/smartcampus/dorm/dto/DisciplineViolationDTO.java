package com.smartcampus.dorm.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 宿舍违纪记录DTO
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "宿舍违纪记录DTO")
public class DisciplineViolationDTO {

    @Schema(description = "学生ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long studentId;

    @Schema(description = "学生姓名")
    private String studentName;

    @Schema(description = "房间ID")
    private Long roomId;

    @Schema(description = "违纪类型（1-晚归，2-违规用电，3-打架斗殴，4-喧哗扰民，5-其他）", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer violationType;

    @Schema(description = "违纪时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime violationTime;

    @Schema(description = "违纪描述")
    private String description;

    @Schema(description = "严重程度（1-轻微，2-一般，3-严重）")
    private Integer severityLevel;

    @Schema(description = "处罚措施")
    private String penalty;

    @Schema(description = "上报人ID")
    private Long reporterId;

    @Schema(description = "上报人姓名")
    private String reporterName;

    @Schema(description = "证据照片URL（多个用逗号分隔）")
    private String evidencePhotoUrls;

    @Schema(description = "备注")
    private String remark;
}
