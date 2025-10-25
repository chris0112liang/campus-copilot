package com.smartcampus.dorm.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 宿舍调换申请VO
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 用于宿舍调换申请展示的视图对象
 */
@Data
@Schema(description = "宿舍调换申请VO")
public class DormTransferRequestVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "申请ID")
    private Long id;

    @Schema(description = "申请单号")
    private String requestNo;

    @Schema(description = "申请学生ID")
    private Long studentId;

    @Schema(description = "申请学生姓名")
    private String studentName;

    @Schema(description = "学号")
    private String studentNo;

    @Schema(description = "原房间ID")
    private Long fromRoomId;

    @Schema(description = "原房间号")
    private String fromRoomNumber;

    @Schema(description = "原楼栋名称")
    private String fromBuildingName;

    @Schema(description = "目标房间ID")
    private Long toRoomId;

    @Schema(description = "目标房间号")
    private String toRoomNumber;

    @Schema(description = "目标楼栋名称")
    private String toBuildingName;

    @Schema(description = "调换原因")
    private String transferReason;

    @Schema(description = "申请状态（0-待审批，1-已通过，2-已拒绝，3-已取消）")
    private Integer requestStatus;

    @Schema(description = "审批人ID")
    private Long approverId;

    @Schema(description = "审批人姓名")
    private String approverName;

    @Schema(description = "审批时间")
    private LocalDateTime approveTime;

    @Schema(description = "审批意见")
    private String approveComment;

    @Schema(description = "执行时间")
    private LocalDateTime executeTime;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
