package com.smartcampus.dorm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 宿舍门禁记录实体
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 记录宿舍门禁进出记录，包括用户信息、楼栋房间、进出类型、验证结果、设备信息等
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("dorm_access_log")
public class DormAccessLog extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 门禁记录ID
     */
    private String accessId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户姓名
     */
    private String userName;

    /**
     * 学号/工号
     */
    private String userNo;

    /**
     * 用户类型（1-学生，2-教师，3-管理员，4-访客）
     */
    private Integer userType;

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
     * 进出类型（1-进入，2-离开）
     */
    private Integer accessType;

    /**
     * 门禁时间
     */
    private LocalDateTime accessTime;

    /**
     * 验证结果（1-成功，2-失败）
     */
    private Integer accessResult;

    /**
     * 失败原因
     */
    private String failureReason;

    /**
     * 卡号
     */
    private String cardNumber;

    /**
     * 设备ID
     */
    private String deviceId;

    /**
     * 设备名称
     */
    private String deviceName;

    /**
     * 设备IP
     */
    private String ipAddress;

    /**
     * 抓拍图片路径
     */
    private String captureImage;

    /**
     * 备注
     */
    private String remark;
}
