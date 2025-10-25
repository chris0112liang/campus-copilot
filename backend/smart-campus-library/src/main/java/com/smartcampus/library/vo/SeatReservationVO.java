package com.smartcampus.library.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 座位预约VO
 *
 * @author BaSui
 * @date 2025-10-12
 */
@Data
@Schema(description = "座位预约信息")
public class SeatReservationVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "预约ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户姓名")
    private String userName;

    @Schema(description = "座位ID")
    private Long seatId;

    @Schema(description = "座位号")
    private String seatNumber;

    @Schema(description = "阅览室ID")
    private Long roomId;

    @Schema(description = "阅览室名称")
    private String roomName;

    @Schema(description = "预约日期")
    private String reserveDate;

    @Schema(description = "开始时间")
    private String startTime;

    @Schema(description = "结束时间")
    private String endTime;

    @Schema(description = "签到时间")
    private LocalDateTime checkInTime;

    @Schema(description = "签退时间")
    private LocalDateTime checkOutTime;

    @Schema(description = "实际使用时长（分钟）")
    private Integer actualDuration;

    @Schema(description = "状态（RESERVED-已预约，CHECKED_IN-已签到，CHECKED_OUT-已签退，CANCELLED-已取消，VIOLATED-违约）")
    private String status;

    @Schema(description = "状态名称")
    private String statusName;

    @Schema(description = "是否违约")
    private Boolean isViolated;

    @Schema(description = "违约原因")
    private String violationReason;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
