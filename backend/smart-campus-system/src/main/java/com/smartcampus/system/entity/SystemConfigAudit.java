package com.smartcampus.system.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.FieldFill;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 配置审计实体
 * 
 * <p>记录配置的所有变更操作，包括谁在什么时候改了什么
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@TableName("sys_config_audit")
public class SystemConfigAudit implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 审计ID
     */
    @TableId(type = IdType.AUTO)
    private Long auditId;

    /**
     * 关联配置ID
     */
    private Long configId;

    /**
     * 操作类型：CREATE/UPDATE/DELETE/ROLLBACK
     */
    private String operationType;

    /**
     * 旧值
     */
    private String oldValue;

    /**
     * 新值
     */
    private String newValue;

    /**
     * 变更摘要
     */
    private String changeSummary;

    /**
     * 操作人ID
     */
    private Long operatorId;

    /**
     * 操作人姓名
     */
    private String operatorName;

    /**
     * 操作IP地址
     */
    private String ipAddress;

    /**
     * 用户代理（浏览器信息）
     */
    private String userAgent;

    /**
     * 操作时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime operateTime;
}
