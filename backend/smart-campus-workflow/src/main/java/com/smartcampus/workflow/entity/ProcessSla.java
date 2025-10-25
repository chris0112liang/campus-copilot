package com.smartcampus.workflow.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 流程SLA配置实体
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wf_process_sla")
public class ProcessSla extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 流程定义Key
     */
    private String processDefinitionKey;

    /**
     * 流程定义名称
     */
    private String processDefinitionName;

    /**
     * 任务节点Key（为空表示整个流程）
     */
    private String taskDefinitionKey;

    /**
     * 任务节点名称
     */
    private String taskDefinitionName;

    /**
     * 预警时长（小时）
     */
    private Integer warningHours;

    /**
     * 超时时长（小时）
     */
    private Integer timeoutHours;

    /**
     * 是否启用
     */
    private Boolean enabled;

    /**
     * 是否发送邮件通知
     */
    private Boolean emailNotification;

    /**
     * 是否发送站内信
     */
    private Boolean messageNotification;

    /**
     * 备注
     */
    private String remark;
}
