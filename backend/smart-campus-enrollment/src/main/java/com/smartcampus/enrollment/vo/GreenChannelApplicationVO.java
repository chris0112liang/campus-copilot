package com.smartcampus.enrollment.vo;

import com.smartcampus.enrollment.enums.GreenChannelStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 绿色通道申请VO
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "绿色通道申请VO")
public class GreenChannelApplicationVO {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "学生ID")
    private Long studentId;

    @Schema(description = "学生姓名")
    private String studentName;

    @Schema(description = "学号")
    private String studentNo;

    @Schema(description = "新生ID")
    private Long freshmanId;

    @Schema(description = "学年")
    private String academicYear;

    @Schema(description = "学期")
    private Integer semester;

    @Schema(description = "学期文本")
    private String semesterText;

    @Schema(description = "申请原因")
    private String applicationReason;

    @Schema(description = "家庭情况说明")
    private String familySituation;

    @Schema(description = "缓缴金额")
    private BigDecimal deferAmount;

    @Schema(description = "缓缴截止日期")
    private LocalDate deferDeadline;

    @Schema(description = "实际缴费金额")
    private BigDecimal actualPayAmount;

    @Schema(description = "实际缴费时间")
    private LocalDateTime actualPayTime;

    @Schema(description = "是否已缴清")
    private Boolean isPaid;

    @Schema(description = "状态")
    private GreenChannelStatus status;

    @Schema(description = "状态文本")
    private String statusText;

    @Schema(description = "审批人ID")
    private Long approverId;

    @Schema(description = "审批人姓名")
    private String approverName;

    @Schema(description = "审批时间")
    private LocalDateTime approveTime;

    @Schema(description = "审批意见")
    private String approveComment;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
