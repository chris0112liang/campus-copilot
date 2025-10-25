package com.smartcampus.library.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.Version;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.time.LocalTime;

/**
 * 阅览室实体
 *
 * @author BaSui
 * @date 2025-10-14
 * @description 图书馆阅览室实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("library_reading_room")
public class ReadingRoom extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 阅览室名称
     */
    @TableField("room_name")
    private String roomName;

    /**
     * 阅览室编号
     */
    @TableField("room_no")
    private String roomNo;

    /**
     * 楼层
     */
    @TableField("floor")
    private String floor;

    /**
     * 建筑物
     */
    @TableField("building")
    private String building;

    /**
     * 阅览室类型（GENERAL-普通阅览室，VIP-贵宾阅览室，SILENT-静音阅览室，GROUP-讨论室）
     */
    @TableField("room_type")
    private String roomType;

    /**
     * 总座位数
     */
    @TableField("total_seats")
    private Integer totalSeats;

    /**
     * 可用座位数
     */
    @TableField("available_seats")
    private Integer availableSeats;

    /**
     * 开放时间（开始）
     */
    @TableField("open_time")
    private LocalTime openTime;

    /**
     * 开放时间（结束）
     */
    @TableField("close_time")
    private LocalTime closeTime;

    /**
     * 状态（OPEN-开放中，CLOSED-关闭，MAINTENANCE-维护中，FULL-已满）
     */
    @TableField("status")
    private String status;

    /**
     * 面积（平方米）
     */
    @TableField("area")
    private Double area;

    /**
     * 容纳人数
     */
    @TableField("capacity")
    private Integer capacity;

    /**
     * 是否支持在线预约
     */
    @TableField("bookable")
    private Boolean bookable;

    /**
     * 是否需要权限（VIP等）
     */
    @TableField("requires_permission")
    private Boolean requiresPermission;

    /**
     * 允许的用户类型（多个用逗号分隔）
     */
    @TableField("allowed_user_types")
    private String allowedUserTypes;

    /**
     * 设施描述（WiFi、空调、打印机等）
     */
    @TableField("facilities")
    private String facilities;

    /**
     * 阅览室图片
     */
    @TableField("image_url")
    private String imageUrl;

    /**
     * 阅览室简介
     */
    @TableField("description")
    private String description;

    /**
     * 管理员ID
     */
    @TableField("manager_id")
    private Long managerId;

    /**
     * 管理员姓名
     */
    @TableField("manager_name")
    private String managerName;

    /**
     * 联系电话
     */
    @TableField("contact_phone")
    private String contactPhone;

    /**
     * 今日预约数
     */
    @TableField("today_reservations")
    private Integer todayReservations;

    /**
     * 总预约数
     */
    @TableField("total_reservations")
    private Integer totalReservations;

    /**
     * 热度值
     */
    @TableField("popularity")
    private Integer popularity;

    /**
     * 排序号
     */
    @TableField("sort_order")
    private Integer sortOrder;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;

    /**
     * 乐观锁版本
     */
    @Version
    @TableField("version")
    private Integer version;
}
