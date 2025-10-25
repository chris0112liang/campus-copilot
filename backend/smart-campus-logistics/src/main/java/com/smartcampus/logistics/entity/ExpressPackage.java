package com.smartcampus.logistics.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.logistics.enums.ExpressStatus;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 快递包裹实体
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@TableName("express_package")
public class ExpressPackage {
    
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 快递单号
     */
    private String trackingNo;
    
    /**
     * 快递公司
     */
    private String courier;
    
    /**
     * 收件人ID
     */
    private Long recipientId;
    
    /**
     * 收件人姓名
     */
    private String recipientName;
    
    /**
     * 收件人电话
     */
    private String recipientPhone;
    
    /**
     * 取件码（6位）
     */
    private String pickupCode;
    
    /**
     * 到件时间
     */
    private LocalDateTime arrivalTime;
    
    /**
     * 取件时间
     */
    private LocalDateTime pickupTime;
    
    /**
     * 快递状态
     */
    private ExpressStatus status;
    
    /**
     * 货架号
     */
    private String shelfNo;
    
    /**
     * 备注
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
