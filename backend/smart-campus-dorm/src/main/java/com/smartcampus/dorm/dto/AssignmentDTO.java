package com.smartcampus.dorm.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * 宿舍分配DTO
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Data
public class AssignmentDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 房间ID
     */
    @NotNull(message = "房间ID不能为空")
    private Long roomId;

    /**
     * 学生ID
     */
    @NotNull(message = "学生ID不能为空")
    private Long studentId;

    /**
     * 床位号
     */
    private String bedNumber;

    /**
     * 入住日期
     */
    private LocalDate checkInDate;

    /**
     * 备注
     */
    private String remark;
}
