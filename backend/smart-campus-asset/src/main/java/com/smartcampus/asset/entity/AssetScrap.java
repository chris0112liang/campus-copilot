package com.smartcampus.asset.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.asset.enums.ScrapStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 资产报废实体
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@TableName("asset_scrap")
public class AssetScrap {
    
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
     * 报废原因
     */
    private String scrapReason;
    
    /**
     * 申请人ID
     */
    private Long applicantId;
    
    /**
     * 申请日期
     */
    private LocalDate applyDate;
    
    /**
     * 审批状态
     */
    private ScrapStatus status;
    
    /**
     * 审批日期
     */
    private LocalDate approveDate;
    
    /**
     * 处置方式
     */
    private String disposeMethod;
    
    /**
     * 处置日期
     */
    private LocalDate disposeDate;
    
    /**
     * 残值收入
     */
    private BigDecimal residualValue;
    
    /**
     * 备注
     */
    private String remark;
    
    /**
     * 审批备注
     */
    private String approvalRemark;
    
    /**
     * 工作流实例ID
     */
    private String workflowInstanceId;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
