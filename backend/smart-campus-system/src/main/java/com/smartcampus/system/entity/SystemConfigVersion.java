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
 * 配置版本实体
 * 
 * <p>记录配置的历史版本，支持回滚到任意版本
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@TableName("sys_config_version")
public class SystemConfigVersion implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 版本ID
     */
    @TableId(type = IdType.AUTO)
    private Long versionId;

    /**
     * 关联配置ID
     */
    private Long configId;

    /**
     * 版本号
     */
    private Integer versionNumber;

    /**
     * 历史配置值
     */
    private String configValue;

    /**
     * 变更原因
     */
    private String changeReason;

    /**
     * 创建者ID
     */
    private Long createdBy;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
