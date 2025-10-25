package com.smartcampus.card.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;

/**
 * 商户创建DTO
 * 
 * @author Smart Campus Team
 * @date 2025-10-12
 */
@Data

public class MerchantCreateDTO {
    
    /**
     * 商户名称
     */
    @NotBlank(message = "商户名称不能为空")
    private String merchantName;
    
    /**
     * 商户编号
     */
    @NotBlank(message = "商户编号不能为空")
    private String merchantCode;
    
    /**
     * 商户类型
     */
    private String merchantType;
    
    /**
     * 负责人
     */
    private String contactPerson;
    
    /**
     * 联系电话
     */
    private String contactPhone;
    
    /**
     * 商户地址
     */
    private String address;
    
    /**
     * 结算比例
     */
    private BigDecimal settlementRatio;
    
    /**
     * 状态 (0-禁用, 1-启用)
     */
    private Integer status;
    
    /**
     * 备注
     */
    private String remark;
}