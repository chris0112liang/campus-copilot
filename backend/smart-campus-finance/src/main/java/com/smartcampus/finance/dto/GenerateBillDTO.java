package com.smartcampus.finance.dto;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

/**
 * 生成账单DTO
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Data
public class GenerateBillDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 学年（如：2024-2025）
     */
    private String academicYear;

    /**
     * 学期（1-第一学期，2-第二学期）
     */
    private Integer semester;

    /**
     * 年级列表（为这些年级生成账单）
     */
    private List<Integer> gradeList;

    /**
     * 专业ID列表（可选，不指定则为所有专业生成）
     */
    private List<Long> majorIdList;

    /**
     * 缴费截止日期
     */
    private LocalDate dueDate;
}
