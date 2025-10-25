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



/**
 * AI降级事件实体
 *
 * <p>BaSui我设计这个类来记录所有AI模型降级事件！
 * 主模型挂了自动切备用模型，这个过程必须记录下来，方便后续分析和优化降级策略！
 *
 * @author BaSui 
 * @date 2025-10-10
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("ai_fallback_event")
public class AiFallbackEvent extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 事件ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 事件唯一标识（UUID）
     */
    private String eventId;

    /**
     * 原始模型ID
     */
    private String originalModel;

    /**
     * 降级后的模型ID
     */
    private String fallbackModel;

    /**
     * 降级原因
     */
    private String reason;

    /**
     * 错误类型：TIMEOUT-超时、RATE_LIMIT-限流、AUTH_ERROR-认证失败、MODEL_ERROR-模型错误
     */
    private String errorType;

    /**
     * 错误消息
     */
    private String errorMessage;

    /**
     * 请求类型：chat-对话、homework-作业批改、agent-智能代理
     */
    private String requestType;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 尝试次数
     */
    private Integer attemptCount;

    /**
     * 是否成功：0-失败 1-成功
     */
    private Short success;

    /**
     * 响应时间（毫秒）
     */
    private Long responseTime;

    /**
     * 降级耗时（毫秒）
     */
    private Long fallbackDuration;

    /**
     * 事件时间戳
     */
    private Long timestamp;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)    /**
     * IP地址
     */
    private String ipAddress;

    /**
     * 用户代理
     */
    private String userAgent;

    /**
     * 附加信息（JSON格式）
     */
    private String extra;

    /**
     * 备注
     */
    private String remark;

    /**
     * 是否降级成功
     */
    public boolean isSuccess() {
        return success != null && success == 1;
    }

    /**
     * 是否超时错误
     */
    public boolean isTimeoutError() {
        return "TIMEOUT".equalsIgnoreCase(errorType);
    }

    /**
     * 是否限流错误
     */
    public boolean isRateLimitError() {
        return "RATE_LIMIT".equalsIgnoreCase(errorType);
    }

    /**
     * 是否认证错误
     */
    public boolean isAuthError() {
        return "AUTH_ERROR".equalsIgnoreCase(errorType);
    }
}
