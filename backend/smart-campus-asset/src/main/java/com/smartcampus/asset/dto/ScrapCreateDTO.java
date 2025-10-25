package com.smartcampus.asset.dto;

import lombok.Data;

/**
 * 报废创建DTO
 *
 * @author BaSui
 * @date 2025-10-19
 */
@Data
public class ScrapCreateDTO {
    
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
     * 备注
     */
    private String remark;
}
