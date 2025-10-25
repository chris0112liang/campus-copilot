package com.smartcampus.asset.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.asset.enums.MaintenanceStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 设备维修实体
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@TableName("asset_maintenance")
public class AssetMaintenance {
    
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 资产ID
     */
    private Long assetId;
    
    /**
     * 故障描述
     */
    private String faultDescription;
    
    /**
     * 申请人ID
     */
    private Long applicantId;
    
    /**
     * 申请日期
     */
    private LocalDate applyDate;
    
    /**
     * 维修人ID
     */
    private Long assignedTo;
    
    /**
     * 开始维修日期
     */
    private LocalDate startDate;
    
    /**
     * 完成日期
     */
    private LocalDate completeDate;
    
    /**
     * 维修状态
     */
    private MaintenanceStatus status;
    
    /**
     * 维修费用
     */
    private BigDecimal cost;
    
    /**
     * 维修说明
     */
    private String remark;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
