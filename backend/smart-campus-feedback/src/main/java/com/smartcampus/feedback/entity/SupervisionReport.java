package com.smartcampus.feedback.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 纪检举报实体（高度敏感，内容加密存储）
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("supervision_report")
public class SupervisionReport extends BaseEntity {

    /**
     * 查询码（唯一，用于匿名查询进度）
     */
    @TableField("query_code")
    private String queryCode;

    /**
     * 举报内容（AES加密存储）
     */
    @TableField("content_encrypted")
    private String contentEncrypted;

    /**
     * 类别（违纪/违法/其他）
     */
    @TableField("category")
    private String category;

    /**
     * 证据文件URL（加密存储，逗号分隔）
     */
    @TableField("evidence_urls")
    private String evidenceUrls;

    /**
     * 是否匿名（默认匿名）
     */
    @TableField("is_anonymous")
    private Boolean isAnonymous;

    /**
     * 状态（待处理/调查中/已办结/已关闭）
     */
    @TableField("status")
    private String status;

    /**
     * 分配监察人员ID
     */
    @TableField("assigned_supervisor_id")
    private Long assignedSupervisorId;

    /**
     * IP地址（加密存储）
     */
    @TableField("ip_address_encrypted")
    private String ipAddressEncrypted;
}
