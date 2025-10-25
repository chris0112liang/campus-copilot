package com.smartcampus.common.model.entity.monitor;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 慢SQL日志实体类
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 记录执行时长超过阈值的SQL语句
 */
@Data
@TableName("sys_slow_sql_log")
public class SlowSqlLog {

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
     * SQL语句
     */
    private String sqlText;

    /**
     * 执行时长(ms)
     */
    private Integer executionTime;

    /**
     * 慢SQL阈值(ms)
     */
    private Integer threshold;

    /**
     * Mapper方法全路径
     */
    private String mapperMethod;

    /**
     * SQL参数（JSON格式）
     */
    private String params;

    /**
     * 影响行数
     */
    private Integer affectedRows;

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
