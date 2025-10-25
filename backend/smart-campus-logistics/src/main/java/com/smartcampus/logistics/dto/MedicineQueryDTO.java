package com.smartcampus.logistics.dto;

import lombok.Data;

/**
 * 药品查询DTO
 *
 * @author BaSui
 * @date 2025-10-19
 */
@Data
public class MedicineQueryDTO {
    private String keyword;
    private String medicineCode;
    private Boolean lowStock;
    private Integer expiringDays;
}
