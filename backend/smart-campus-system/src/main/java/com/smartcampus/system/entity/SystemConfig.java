package com.smartcampus.system.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.Version;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 系统配置实体
 * 
 * <p>动态配置中心核心表，支持：
 * <ul>
 *   <li>热更新配置（无需重启）</li>
 *   <li>多环境隔离（dev/test/prod）</li>
 *   <li>敏感配置加密（AES-256）</li>
 *   <li>配置版本管理</li>
 * </ul>
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@TableName("sys_config")
public class SystemConfig implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 配置ID
     */
    @TableId(type = IdType.AUTO)
    private Long configId;

    /**
     * 配置键（如：db.connection.timeout）
     */
    private String configKey;

    /**
     * 配置值（可能加密）
     */
    private String configValue;

    /**
     * 配置描述
     */
    private String configDesc;

    /**
     * 环境：dev-开发、test-测试、prod-生产
     */
    private String environment;

    /**
     * 是否加密存储（敏感信息）
     */
    private Boolean isEncrypted;

    /**
     * 是否支持热更新（false需重启）
     */
    private Boolean isHotReload;

    /**
     * 配置类型：string/int/boolean/json
     */
    private String configType;

    /**
     * 当前版本号
     */
    @Version
    private Integer version;

    /**
     * 状态：1-启用、0-禁用
     */
    private Short status;

    /**
     * 创建者ID
     */
    private Long createdBy;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新者ID
     */
    private Long updatedBy;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
