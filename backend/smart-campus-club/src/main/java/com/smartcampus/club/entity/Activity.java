package com.smartcampus.club.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 活动信息实体类
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 社团活动信息，包括活动基本信息、时间地点、报名限制等
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("activity")
public class Activity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 社团ID
     */
    private Long clubId;

    /**
     * 社团名称
     */
    private String clubName;

    /**
     * 活动名称
     */
    private String activityName;

    /**
     * 活动类型（1-讲座，2-竞赛，3-文艺，4-体育，5-志愿服务）
     *
     * @see com.smartcampus.club.enums.ActivityType
     */
    private Integer activityType;

    /**
     * 活动描述
     */
    private String description;

    /**
     * 封面图片URL
     */
    private String coverUrl;

    /**
     * 开始时间
     */
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    private LocalDateTime endTime;

    /**
     * 活动地点
     */
    private String location;

    /**
     * 最大参与人数（0表示不限制）
     */
    private Integer maxParticipants;

    /**
     * 当前报名人数
     */
    private Integer currentParticipants;

    /**
     * 第二课堂学分
     */
    private Integer secondClassCredit;

    /**
     * 是否需要审核（0-否，1-是）
     */
    private Integer requireApproval;

    /**
     * 状态（0-待审批，1-报名中，2-进行中，3-已结束，4-已取消）
     *
     * @see com.smartcampus.club.enums.ActivityStatus
     */
    private Integer status;

    /**
     * 驳回原因（审批不通过时填写）
     */
    private String rejectReason;

    /**
     * 签到二维码（活动签到时使用）
     */
    private String qrCode;

    /**
     * 备注
     */
    private String remark;
}
