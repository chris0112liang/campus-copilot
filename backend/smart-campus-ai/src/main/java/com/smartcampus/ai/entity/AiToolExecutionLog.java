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

import java.util.Map;

/**
 * AI工具执行日志实体
 *
 * 记录所有AI工具的执行情况，用于审计和统计
 * BaSui说：所有工具执行都得记录，出了问题好查！
 *
 * @author BaSui
 * @date 2025-10-10
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = "ai_tool_execution_log", autoResultMap = true)
public class AiToolExecutionLog extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 执行用户ID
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
     * 工具分类（edu/dorm/finance/attendance/notice）
     */
    private String toolCategory;

    /**
     * 操作类型（query/create/update/delete）
     */
    private String operation;

    /**
     * 工具参数（JSON格式）
     * BaSui提醒：这里用Map存储，MyBatis-Plus会自动序列化！
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private transient Map<String, Object> params;

    /**
     * 执行结果
     */
    private String result;

    /**
     * 执行状态（success/failed/denied/pending）
     */
    private String status;

    /**
     * 是否需要确认
     */
    private Boolean needConfirm;

    /**
     * 是否已确认
     */
    private Boolean confirmed;

    /**
     * 确认Token
     */
    private String confirmToken;

    /**
     * 错误信息
     */
    private String errorMessage;

    /**
     * 执行耗时（毫秒）
     */
    private Integer executionTime;

    /**
     * 请求IP地址
     */
    private String ipAddress;

    /**
     * 用户Agent
     */
    private String userAgent;

    /**
     * 创建时间
     */
}
