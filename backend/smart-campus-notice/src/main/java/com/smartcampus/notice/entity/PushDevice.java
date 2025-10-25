package com.smartcampus.notice.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.FieldFill;
import com.smartcampus.notice.enums.DeviceType;
import com.smartcampus.notice.enums.PushPlatform;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * App推送设备实体
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@TableName("push_device")
public class PushDevice {

    /**
     * 主键
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 设备注册ID（极光/个推生成）
     */
    private String registrationId;

    /**
     * 设备类型
     */
    private DeviceType deviceType;

    /**
     * APP版本号
     */
    private String appVersion;

    /**
     * 推送平台
     */
    private PushPlatform platform;

    /**
     * 是否启用
     */
    private Boolean enabled;

    /**
     * 最后活跃时间
     */
    private LocalDateTime lastActiveTime;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;
}
