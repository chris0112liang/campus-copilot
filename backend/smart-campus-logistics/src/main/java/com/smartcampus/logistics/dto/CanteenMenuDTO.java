package com.smartcampus.logistics.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 食堂菜品DTO
 *
 * @author BaSui
 * @date 2025-10-19
 */
@Data
public class CanteenMenuDTO {
    private String dishName;
    private String category;
    private BigDecimal price;
    private String imageUrl;
    private String nutritionInfo;
    private String allergenInfo;
    private String status;
}
