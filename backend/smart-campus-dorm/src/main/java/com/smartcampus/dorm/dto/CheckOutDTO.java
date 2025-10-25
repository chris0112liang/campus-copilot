package com.smartcampus.dorm.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * 退宿DTO
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Data
public class CheckOutDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 分配记录ID
     */
    @NotNull(message = "分配记录ID不能为空")
    private Long assignmentId;

    /**
     * 退住日期
     */
    private LocalDate checkOutDate;

    /**
     * 备注
     */
    private String remark;
}
