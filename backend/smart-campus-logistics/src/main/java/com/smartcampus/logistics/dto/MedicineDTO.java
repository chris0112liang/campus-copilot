package com.smartcampus.logistics.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 药品DTO
 *
 * @author BaSui
 * @date 2025-10-19
 */
@Data
public class MedicineDTO {
    private String medicineName;
    private String medicineCode;
    private String specification;
    private String unit;
    private Integer quantity;
    private Integer safetyStock;
    private BigDecimal unitPrice;
    private LocalDate expiryDate;
    private String supplier;
}
