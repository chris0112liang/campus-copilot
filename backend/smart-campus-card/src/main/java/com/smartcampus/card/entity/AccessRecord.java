package com.smartcampus.card.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * 门禁记录实体
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 记录一卡通的门禁进出记录
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("card_access_record")
public class AccessRecord extends BaseEntity {


    /**
     * 卡片ID
     */
    @TableField("card_id")
    private Long cardId;

    /**
     * 卡号
     */
    @TableField("card_no")
    private String cardNo;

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
     * 门禁点ID
     */
    @TableField("access_point_id")
    private Long accessPointId;

    /**
     * 门禁点名称
     */
    @TableField("access_point_name")
    private String accessPointName;

    /**
     * 门禁类型：DORMITORY宿舍，LIBRARY图书馆，LABORATORY实验室，BUILDING教学楼，OFFICE办公楼
     */
    @TableField("access_type")
    private String accessType;

    /**
     * 进出方向：IN进入，OUT离开
     */
    @TableField("direction")
    private String direction;

    /**
     * 验证结果：SUCCESS成功，DENIED拒绝
     */
    @TableField("access_result")
    private String accessResult;

    /**
     * 拒绝原因
     */
    @TableField("deny_reason")
    private String denyReason;

    /**
     * 设备编号
     */
    @TableField("device_no")
    private String deviceNo;

    /**
     * 访问时间
     */
    @TableField("access_time")
    private LocalDateTime accessTime;

    /**
     * 体温（如有）
     */
    @TableField("temperature")
    private Double temperature;

    /**
     * 照片URL
     */
    @TableField("photo_url")
    private String photoUrl;

    /**
     * 状态：1-正常，2-异常，3-警报
     */
    @TableField("status")
    private Integer status;

    /**
     * 备注信息
     */
    @TableField("remark")
    private String remark;
}