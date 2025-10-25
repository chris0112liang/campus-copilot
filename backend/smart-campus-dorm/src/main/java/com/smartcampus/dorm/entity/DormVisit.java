package com.smartcampus.dorm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 宿舍来访登记实体
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 管理宿舍外来人员来访登记，包括访客信息、被访学生、来访事由、进出时间、审批状态等
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("dorm_visit")
public class DormVisit extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 来访单号
     */
    private String visitNo;

    /**
     * 访客姓名
     */
    private String visitorName;

    /**
     * 访客电话
     */
    private String visitorPhone;

    /**
     * 访客身份证号
     */
    private String visitorIdCard;

    /**
     * 访客性别（1-男，2-女）
     */
    private Integer visitorGender;

    /**
     * 来访事由
     */
    private String visitReason;

    /**
     * 被访学生ID
     */
    private Long targetStudentId;

    /**
     * 被访学生姓名
     */
    private String targetStudentName;

    /**
     * 被访学生学号
     */
    private String targetStudentNo;

    /**
     * 楼栋ID
     */
    private Long buildingId;

    /**
     * 楼栋名称（冗余）
     */
    private String buildingName;

    /**
     * 房间ID
     */
    private Long roomId;

    /**
     * 房间号
     */
    private String roomNumber;

    /**
     * 来访日期
     */
    private LocalDate visitDate;

    /**
     * 进入时间
     */
    private LocalDateTime startTime;

    /**
     * 离开时间
     */
    private LocalDateTime endTime;

    /**
     * 来访状态（1-进行中，2-已结束，3-已取消）
     */
    private Integer visitStatus;

    /**
     * 陪同人数
     */
    private Integer companionCount;

    /**
     * 审批人
     */
    private String approvedBy;

    /**
     * 审批时间
     */
    private LocalDateTime approveTime;

    /**
     * 备注
     */
    private String remark;
}
