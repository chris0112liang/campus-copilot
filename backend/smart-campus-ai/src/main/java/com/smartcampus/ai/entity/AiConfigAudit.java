package com.smartcampus.ai.entity;

import com.smartcampus.common.model.entity.base.BaseEntity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.EqualsAndHashCode;
import lombok.Data;


@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ai_config_audit")
public class AiConfigAudit extends BaseEntity {
    private static final long serialVersionUID = 1L;
    @TableId(type = IdType.AUTO)
    private Long id;
    private String configKey;
    private String oldValue;
    private String newValue;
    private String changeReason;
    private Long userId;
    private String ipAddress;
}