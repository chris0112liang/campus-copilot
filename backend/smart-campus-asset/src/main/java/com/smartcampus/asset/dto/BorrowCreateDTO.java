package com.smartcampus.asset.dto;

import lombok.Data;

import java.time.LocalDate;

/**
 * 借用创建DTO
 *
 * @author BaSui
 * @date 2025-10-19
 */
@Data
public class BorrowCreateDTO {
    
    /**
     * 资产ID
     */
    private Long assetId;
    
    /**
     * 借用人ID
     */
    private Long borrowerId;
    
    /**
     * 预计归还日期
     */
    private LocalDate expectedReturnDate;
    
    /**
     * 借用用途
     */
    private String purpose;
    
    /**
     * 备注
     */
    private String remark;
}
