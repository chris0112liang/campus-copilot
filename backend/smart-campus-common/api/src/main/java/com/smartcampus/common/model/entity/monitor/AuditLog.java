package com.smartcampus.common.model.entity.monitor;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 审计日志实体类（不可篡改）
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 使用数字签名保证日志完整性，防止篡改
 */
@Data
@TableName("sys_audit_log")
public class AuditLog {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 链路追踪ID
     */
    private String traceId;

    /**
     * 模块名称（system, edu, auth等）
     */
    private String module;

    /**
     * 操作类型（INSERT, UPDATE, DELETE, SELECT）
     */
    private String operationType;

    /**
     * 实体类型（User, StudentScore等）
     */
    private String entityType;

    /**
     * 实体ID
     */
    private Long entityId;

    /**
     * 操作描述
     */
    private String operationDesc;

    /**
     * 操作人ID
     */
    private Long operatorId;

    /**
     * 操作人姓名
     */
    private String operatorName;

    /**
     * IP地址
     */
    private String ipAddress;

    /**
     * 请求URI
     */
    private String requestUri;

    /**
     * 变更前数据（JSON格式）
     */
    private String oldValue;

    /**
     * 变更后数据（JSON格式）
     */
    private String newValue;

    /**
     * 执行时长(ms)
     */
    private Integer executionTime;

    /**
     * 执行状态（SUCCESS, FAIL）
     */
    private String status;

    /**
     * 错误信息
     */
    private String errorMessage;

    /**
     * 数字签名（HMAC-SHA256）
     * 基于所有字段计算，保证数据完整性
     */
    private String signature;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
