package com.smartcampus.ai.entity;

import com.smartcampus.common.model.entity.base.BaseEntity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * AI操作确认记录实体
 *
 * 记录需要用户二次确认的敏感操作
 * BaSui强调：涉及钱的、改数据的都得二次确认，安全第一！
 *
 * @author BaSui
 * @date 2025-10-10
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = "ai_operation_confirmation", autoResultMap = true)
public class AiOperationConfirmation extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 对话会话ID
     */
    private Long sessionId;

    /**
     * 工具名称
     */
    private String toolName;

    /**
     * 操作类型
     */
    private String operation;

    /**
     * 操作参数（JSON格式）
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private transient Map<String, Object> params;

    /**
     * 确认Token（唯一）
     */
    private String confirmToken;

    /**
     * 状态（pending/confirmed/expired/cancelled）
     */
    private String status;

    /**
     * 操作描述
     */
    private String description;

    /**
     * 风险等级（low/medium/high）
     */
    private String riskLevel;

    /**
     * 过期时间
     */
    private LocalDateTime expireTime;

    /**
     * 确认时间
     */
    private LocalDateTime confirmTime;

    /**
     * 取消时间
     */
    private LocalDateTime cancelTime;

    /**
     * 取消原因
     */
    private String cancelReason;

    /**
     * 请求IP
     */
    private String ipAddress;

    /**
     * 创建时间
     */    /**
     * 更新时间
     */    /**
     * 判断是否已过期
     *
     * @return true-已过期，false-未过期
     */
    public boolean isExpired() {
        return expireTime != null && expireTime.isBefore(LocalDateTime.now());
    }

    /**
     * 判断是否待确认
     *
     * @return true-待确认，false-不是待确认状态
     */
    public boolean isPending() {
        return "pending".equals(status) && !isExpired();
    }

    /**
     * 判断是否已确认
     *
     * @return true-已确认，false-未确认
     */
    public boolean isConfirmed() {
        return "confirmed".equals(status);
    }

    /**
     * 判断是否已取消
     *
     * @return true-已取消，false-未取消
     */
    public boolean isCancelled() {
        return "cancelled".equals(status);
    }
}
