package com.smartcampus.common.model.entity.monitor;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 操作日志实体类
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 记录系统所有重要操作的日志信息
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_operation_log")
public class OperationLog extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 操作模块（如：用户管理、课程管理）
     */
    private String module;

    /**
     * 操作类型（QUERY/INSERT/UPDATE/DELETE/IMPORT/EXPORT/OTHER）
     */
    private String operationType;

    /**
     * 操作描述
     */
    private String description;

    /**
     * 操作人用户名
     */
    private String operator;

    /**
     * HTTP请求方法（GET/POST/PUT/DELETE）
     */
    private String requestMethod;

    /**
     * 请求URL
     */
    private String requestUrl;

    /**
     * 请求参数（JSON格式）
     */
    private String requestParams;

    /**
     * 响应结果（JSON格式）
     */
    private String responseData;

    /**
     * 操作IP地址
     */
    private String ip;

    /**
     * 执行状态（SUCCESS/FAIL）
     */
    private String status;

    /**
     * 错误信息（失败时记录）
     */
    private String errorMessage;

    /**
     * 执行时长（毫秒）
     */
    private Long executionTime;
}