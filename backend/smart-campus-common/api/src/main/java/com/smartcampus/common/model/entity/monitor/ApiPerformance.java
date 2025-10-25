package com.smartcampus.common.model.entity.monitor;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 接口性能监控实体类
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 记录每次API调用的性能数据（APM）
 */
@Data
@TableName("sys_api_performance")
public class ApiPerformance {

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
     * API路径
     */
    private String apiUri;

    /**
     * HTTP方法（GET, POST等）
     */
    private String httpMethod;

    /**
     * Controller方法全路径
     */
    private String controllerMethod;

    /**
     * 请求参数（JSON格式）
     */
    private String requestParams;

    /**
     * 执行时长(ms) - 业务逻辑执行时间
     */
    private Integer executionTime;

    /**
     * 响应时长(ms) - 完整响应时间（含网络传输）
     */
    private Integer responseTime;

    /**
     * 响应大小(bytes)
     */
    private Integer responseSize;

    /**
     * HTTP状态码
     */
    private Integer statusCode;

    /**
     * 是否成功
     */
    private Boolean success;

    /**
     * 错误信息
     */
    private String errorMessage;

    /**
     * 请求IP
     */
    private String ipAddress;

    /**
     * 操作人ID
     */
    private Long userId;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
