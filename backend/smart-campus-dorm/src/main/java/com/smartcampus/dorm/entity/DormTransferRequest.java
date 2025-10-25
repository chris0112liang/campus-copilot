package com.smartcampus.dorm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 宿舍调换申请实体
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 管理学生宿舍调换申请，包括申请人、原宿舍、目标宿舍、调换原因、审批流程等
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("dorm_transfer_request")
public class DormTransferRequest extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 申请单号
     */
    private String requestNo;

    /**
     * 申请学生ID
     */
    private Long studentId;

    /**
     * 申请学生姓名
     */
    private String studentName;

    /**
     * 学号
     */
    private String studentNo;

    /**
     * 原房间ID
     */
    private Long fromRoomId;

    /**
     * 原房间号
     */
    private String fromRoomNumber;

    /**
     * 原楼栋名称
     */
    private String fromBuildingName;

    /**
     * 目标房间ID
     */
    private Long toRoomId;

    /**
     * 目标房间号
     */
    private String toRoomNumber;

    /**
     * 目标楼栋名称
     */
    private String toBuildingName;

    /**
     * 调换原因
     */
    private String transferReason;

    /**
     * 申请状态（0-待审批，1-已通过，2-已拒绝，3-已取消）
     */
    private Integer requestStatus;

    /**
     * 审批人ID
     */
    private Long approverId;

    /**
     * 审批人姓名
     */
    private String approverName;

    /**
     * 审批时间
     */
    private LocalDateTime approveTime;

    /**
     * 审批意见
     */
    private String approveComment;

    /**
     * 执行时间（调换完成时间）
     */
    private LocalDateTime executeTime;

    /**
     * 备注
     */
    private String remark;
}
