package com.smartcampus.asset.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.asset.enums.BorrowStatus;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 设备借用实体
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@TableName("asset_borrow")
public class AssetBorrow {
    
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
     * 借用人ID
     */
    private Long borrowerId;
    
    /**
     * 借用日期
     */
    private LocalDate borrowDate;
    
    /**
     * 预计归还日期
     */
    private LocalDate expectedReturnDate;
    
    /**
     * 实际归还日期
     */
    private LocalDate actualReturnDate;
    
    /**
     * 借用状态
     */
    private BorrowStatus status;
    
    /**
     * 借用用途
     */
    private String purpose;
    
    /**
     * 备注
     */
    private String remark;
    
    /**
     * 审批备注
     */
    private String approvalRemark;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
