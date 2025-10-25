package com.smartcampus.data.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * BI看板配置实体
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 配置BI报表看板的元数据和查询条件
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("data_bi_dashboard")
public class BiDashboard extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 看板编码
     */
    private String dashboardCode;

    /**
     * 看板名称
     */
    private String dashboardName;

    /**
     * 看板类型（ENROLLMENT-招生，TEACHING-教学质量，EMPLOYMENT-就业，FINANCE-财务）
     */
    private String dashboardType;

    /**
     * 看板描述
     */
    private String description;

    /**
     * 数据源配置（JSON格式）
     */
    private String dataSource;

    /**
     * 图表配置（JSON格式，包含图表类型、样式等）
     */
    private String chartConfig;

    /**
     * 刷新频率（分钟）
     */
    private Integer refreshInterval;

    /**
     * 是否启用缓存
     */
    private Boolean cacheEnabled;

    /**
     * 缓存时长（分钟）
     */
    private Integer cacheDuration;

    /**
     * 是否公开（是否对所有用户可见）
     */
    private Boolean isPublic;

    /**
     * 创建人ID
     */
    private Long creatorId;

    /**
     * 排序号
     */
    private Integer sortOrder;

    /**
     * 是否启用
     */
    private Boolean enabled;
}
