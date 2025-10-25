package com.smartcampus.asset.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.asset.enums.PurchaseStatus;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 采购申请实体
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("asset_purchase")
public class AssetPurchase extends BaseEntity {
    
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 采购单号
     */
    private String purchaseNo;
    
    /**
     * 采购名称
     */
    private String purchaseName;
    
    /**
     * 申请部门ID
     */
    private Long departmentId;
    
    /**
     * 申请人ID
     */
    private Long applicantId;
    
    /**
     * 总金额
     */
    private BigDecimal totalAmount;
    
    /**
     * 审批状态
     */
    private PurchaseStatus status;
    
    /**
     * 申请日期
     */
    private LocalDate applyDate;
    
    /**
     * 审批日期
     */
    private LocalDate approveDate;
    
    /**
     * 备注
     */
    private String remark;
    
    /**
     * 工作流实例ID
     */
    private String workflowInstanceId;
}
