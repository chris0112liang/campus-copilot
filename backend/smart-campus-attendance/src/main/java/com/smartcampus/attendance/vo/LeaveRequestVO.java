package com.smartcampus.attendance.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 请假申请VO
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Data
@Schema(description = "请假申请")
public class LeaveRequestVO {

    @Schema(description = "请假ID")
    private Long id;

    @Schema(description = "学生ID")
    private Long studentId;

    @Schema(description = "学生姓名")
    private String studentName;

    @Schema(description = "学号")
    private String studentNo;

    @Schema(description = "班级名称")
    private String className;

    @Schema(description = "请假类型")
    private String leaveType;

    @Schema(description = "请假类型描述")
    private String leaveTypeDesc;

    @Schema(description = "请假开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @Schema(description = "请假结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    @Schema(description = "请假天数")
    private BigDecimal leaveDays;

    @Schema(description = "请假原因")
    private String reason;

    @Schema(description = "附件ID列表")
    private String attachmentIds;

    @Schema(description = "审批状态")
    private String status;

    @Schema(description = "审批状态描述")
    private String statusDesc;

    @Schema(description = "审批人姓名")
    private String approverName;

    @Schema(description = "审批时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime approveTime;

    @Schema(description = "审批意见")
    private String approveComment;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
