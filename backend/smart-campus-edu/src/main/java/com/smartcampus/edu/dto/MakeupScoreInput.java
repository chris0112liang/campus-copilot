package com.smartcampus.edu.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 补考成绩录入输入DTO
 *
 * @author BaSui
 * @date 2025-10-17
 * @description TDD开发 - 批量录入补考成绩时使用
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MakeupScoreInput {

    /**
     * 申请ID
     */
    private Long applicationId;

    /**
     * 补考成绩
     */
    private BigDecimal score;
}
