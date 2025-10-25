package com.smartcampus.logistics.dto;

import lombok.Data;

/**
 * 食堂满意度调查DTO
 *
 * @author BaSui
 * @date 2025-10-19
 */
@Data
public class CanteenSurveyDTO {
    private Long userId;
    private Integer foodRating;
    private Integer serviceRating;
    private Integer hygieneRating;
    private Integer overallRating;
    private String suggestion;
}
