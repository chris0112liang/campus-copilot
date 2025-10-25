package com.smartcampus.dorm.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;

/**
 * 处理报修DTO
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Data
public class HandleRepairDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 报修ID
     */
    @NotNull(message = "报修ID不能为空")
    private Long repairId;

    /**
     * 操作类型（start-开始处理，complete-完成）
     */
    @NotNull(message = "操作类型不能为空")
    private String action;
    @Schema(description = "处理人ID（开始处理时必填）")
    private Long handlerId;


    /**
     * 处理反馈
     */
    private String feedback;

    /**
     * 学生评分（1-5星，仅完成时填写）
     */
    private Integer rating;
}
