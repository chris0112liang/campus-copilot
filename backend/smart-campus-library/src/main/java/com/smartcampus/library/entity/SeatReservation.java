package com.smartcampus.library.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.Version;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 座位预约实体
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 图书馆座位预约实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("library_seat_reservation")
public class SeatReservation extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 用户姓名
     */
    @TableField("user_name")
    private String userName;

    /**
     * 阅览室ID
     */
    @TableField("room_id")
    private Long roomId;

    /**
     * 阅览室名称
     */
    @TableField("room_name")
    private String roomName;

    /**
     * 座位ID
     */
    @TableField("seat_id")
    private Long seatId;

    /**
     * 座位号
     */
    @TableField("seat_no")
    private String seatNo;

    /**
     * 预约日期
     */
    @TableField("reserve_date")
    private LocalDate reserveDate;

    /**
     * 开始时间
     */
    @TableField("start_time")
    private LocalTime startTime;

    /**
     * 结束时间
     */
    @TableField("end_time")
    private LocalTime endTime;

    /**
     * 签到时间
     */
    @TableField("checkin_time")
    private LocalDateTime checkinTime;

    /**
     * 签退时间
     */
    @TableField("checkout_time")
    private LocalDateTime checkoutTime;

    /**
     * 暂离时间
     */
    @TableField("leave_time")
    private LocalDateTime leaveTime;

    /**
     * 暂离返回时间
     */
    @TableField("return_time")
    private LocalDateTime returnTime;

    /**
     * 状态（RESERVED-已预约，CHECKED_IN-已签到，TEMPORARY_LEAVE-暂离，COMPLETED-已完成，
     * CANCELLED-已取消，VIOLATED-违约，EXPIRED-已过期）
     */
    @TableField("status")
    private String status;

    /**
     * 违约类型（NO_SHOW-未签到，LATE_CHECKIN-迟到签到，EARLY_LEAVE-早退，
     * LONG_LEAVE-长时间离开，NO_CHECKOUT-未签退）
     */
    @TableField("violation_type")
    private String violationType;

    /**
     * 违约次数（累计）
     */
    @TableField("violation_count")
    private Integer violationCount;

    /**
     * 预约来源（WEB-网页，APP-手机应用，WECHAT-微信，ONSITE-现场）
     */
    @TableField("source")
    private String source;

    /**
     * 座位二维码
     */
    @TableField("qr_code")
    private String qrCode;

    /**
     * 取消原因
     */
    @TableField("cancel_reason")
    private String cancelReason;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;

    /**
     * 是否已发送提醒
     */
    @TableField("reminded")
    private Boolean reminded;

    /**
     * 信用分扣除
     */
    @TableField("credit_deducted")
    private Integer creditDeducted;

    /**
     * 乐观锁版本
     */
    @Version
    @TableField("version")
    private Integer version;
}
