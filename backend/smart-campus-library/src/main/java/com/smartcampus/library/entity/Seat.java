package com.smartcampus.library.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.Version;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 座位实体
 *
 * @author BaSui
 * @date 2025-10-14
 * @description 图书馆座位实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("library_seat")
public class Seat extends BaseEntity {
    private static final long serialVersionUID = 1L;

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
     * 座位号
     */
    @TableField("seat_no")
    private String seatNo;

    /**
     * 楼层
     */
    @TableField("floor")
    private String floor;

    /**
     * 区域（A区、B区等）
     */
    @TableField("area")
    private String area;

    /**
     * 座位类型（SINGLE-单人，DOUBLE-双人，GROUP-多人）
     */
    @TableField("seat_type")
    private String seatType;

    /**
     * 位置X坐标
     */
    @TableField("position_x")
    private Integer positionX;

    /**
     * 位置Y坐标
     */
    @TableField("position_y")
    private Integer positionY;

    /**
     * 是否靠窗
     */
    @TableField("is_window")
    private Boolean isWindow;

    /**
     * 是否有电源
     */
    @TableField("has_power")
    private Boolean hasPower;

    /**
     * 是否有台灯
     */
    @TableField("has_lamp")
    private Boolean hasLamp;

    /**
     * 是否有储物柜
     */
    @TableField("has_locker")
    private Boolean hasLocker;

    /**
     * 状态（AVAILABLE-可用，OCCUPIED-使用中，RESERVED-已预约，MAINTENANCE-维护中，DISABLED-禁用）
     */
    @TableField("status")
    private String status;

    /**
     * 二维码
     */
    @TableField("qr_code")
    private String qrCode;

    /**
     * 当前预约ID
     */
    @TableField("current_reservation_id")
    private Long currentReservationId;

    /**
     * 今日使用次数
     */
    @TableField("today_usage_count")
    private Integer todayUsageCount;

    /**
     * 总使用次数
     */
    @TableField("total_usage_count")
    private Integer totalUsageCount;

    /**
     * 热度值（基于使用频率）
     */
    @TableField("popularity")
    private Integer popularity;

    /**
     * 是否支持在线预约
     */
    @TableField("bookable")
    private Boolean bookable;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;

    /**
     * 排序号
     */
    @TableField("sort_order")
    private Integer sortOrder;

    /**
     * 乐观锁版本
     */
    @Version
    @TableField("version")
    private Integer version;
}
