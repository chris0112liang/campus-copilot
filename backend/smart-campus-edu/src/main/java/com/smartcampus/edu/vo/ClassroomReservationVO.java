package com.smartcampus.edu.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 教室预约VO
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 教室预约视图对象
 */
@Data
@Schema(description = "教室预约详情")
public class ClassroomReservationVO {

    @Schema(description = "预约ID")
    private Long id;

    @Schema(description = "教室ID")
    private Long classroomId;

    @Schema(description = "教室名称")
    private String classroomName;

    @Schema(description = "所在楼栋")
    private String building;

    @Schema(description = "预约日期")
    private LocalDate reservationDate;

    @Schema(description = "开始节次")
    private Integer periodStart;

    @Schema(description = "结束节次")
    private Integer periodEnd;

    @Schema(description = "使用目的")
    private String purpose;

    @Schema(description = "活动名称")
    private String activityName;

    @Schema(description = "参与人数")
    private Integer participantCount;

    @Schema(description = "联系人")
    private String contactPerson;

    @Schema(description = "联系电话")
    private String contactPhone;

    @Schema(description = "申请人ID")
    private Long applyBy;

    @Schema(description = "申请人姓名")
    private String applyByName;

    @Schema(description = "申请时间")
    private LocalDateTime applyTime;

    @Schema(description = "状态（0-待审批，1-已通过，2-已拒绝，3-已取消，4-已完成）")
    private Integer status;

    @Schema(description = "状态描述")
    private String statusText;

    @Schema(description = "审批人ID")
    private Long approveBy;

    @Schema(description = "审批人姓名")
    private String approveByName;

    @Schema(description = "审批时间")
    private LocalDateTime approveTime;

    @Schema(description = "审批意见")
    private String approveRemark;

    @Schema(description = "实际开始时间")
    private LocalDateTime actualStartTime;

    @Schema(description = "实际结束时间")
    private LocalDateTime actualEndTime;

    @Schema(description = "使用反馈")
    private String feedback;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    /**
     * 获取状态文本
     *
     * @return 状态文本
     */
    public String getStatusText() {
        if (status == null) {
            return null;
        }
        return switch (status) {
            case 0 -> "待审批";
            case 1 -> "已通过";
            case 2 -> "已拒绝";
            case 3 -> "已取消";
            case 4 -> "已完成";
            default -> "未知";
        };
    }
}
