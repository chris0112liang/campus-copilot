package com.smartcampus.ai.entity;

import com.smartcampus.common.model.entity.base.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.FieldFill;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * AI配置变更历史实体
 *
 * <p>BaSui我设计这个类来记录所有配置变更，审计追溯不可少！
 * 这样出了问题可以快速定位，谁改的、改了啥、啥时候改的，一清二楚！
 *
 * @author BaSui 
 * @date 2025-10-10
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("ai_config_change_history")
public class AiConfigChangeHistory extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 历史记录ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 配置ID
     */
    private Long configId;

    /**
     * 配置键
     */
    private String configKey;

    /**
     * 旧值（已脱敏）
     */
    private String oldValue;

    /**
     * 新值（已脱敏）
     */
    private String newValue;

    /**
     * 变更原因
     */
    private String changeReason;

    /**
     * 变更类型：CREATE-创建、UPDATE-更新、DELETE-删除、ENCRYPT-加密、DECRYPT-解密
     */
    private String changeType;

    /**
     * 操作用户ID
     */
    private Long userId;

    /**
     * 操作用户名
     */
    private String username;

    /**
     * 操作IP地址
     */
    private String ipAddress;

    /**
     * 用户代理（User-Agent）
     */
    private String userAgent;

    /**
     * 配置版本号（变更后的版本）
     */
    private Integer configVersion;

    /**
     * 变更时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime changeTime;

    /**
     * 备注
     */
    private String remark;

    /**
     * 是否敏感配置：0-否 1-是
     */
    private Short isSensitive;

    /**
     * 脱敏后的预览值
     */
    public String getMaskedValue(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }

        // 敏感配置只显示前3位和后3位
        if (value.length() <= 6) {
            return "***";
        }

        return value.substring(0, 3) + "***" + value.substring(value.length() - 3);
    }

    /**
     * 获取脱敏后的旧值
     */
    public String getMaskedOldValue() {
        return getMaskedValue(oldValue);
    }

    /**
     * 获取脱敏后的新值
     */
    public String getMaskedNewValue() {
        return getMaskedValue(newValue);
    }
}
