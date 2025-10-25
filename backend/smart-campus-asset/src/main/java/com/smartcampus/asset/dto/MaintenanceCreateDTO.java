package com.smartcampus.asset.dto;

import lombok.Data;

/**
 * 维修创建DTO
 *
 * @author BaSui
 * @date 2025-10-19
 */
@Data
public class MaintenanceCreateDTO {
    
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
     * 备注
     */
    private String remark;
}
