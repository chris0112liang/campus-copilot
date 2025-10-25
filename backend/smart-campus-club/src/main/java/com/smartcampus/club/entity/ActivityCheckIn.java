package com.smartcampus.club.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 活动签到实体类
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 学生活动签到记录，包括签到时间、签到方式、学分发放等
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("activity_check_in")
public class ActivityCheckIn extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 活动ID
     */
    private Long activityId;

    /**
     * 报名记录ID
     */
    private Long enrollmentId;

    /**
     * 学生ID
     */
    private Long studentId;

    /**
     * 学生姓名
     */
    private String studentName;

    /**
     * 签到时间
     */
    private LocalDateTime checkInTime;

    /**
     * 签到位置（经纬度，格式：纬度,经度）
     */
    private String checkInLocation;

    /**
     * 签到方式（1-二维码，2-手动）
     */
    private Integer checkInType;

    /**
     * 签到二维码（活动维度，所有人扫同一个码）
     */
    private String qrCode;

    /**
     * 是否已发放学分（0-否，1-是）
     */
    private Integer creditAwarded;

    /**
     * 备注
     */
    private String remark;
}
