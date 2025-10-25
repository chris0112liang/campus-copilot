package com.smartcampus.dorm.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;

/**
 * 报修DTO
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Data
public class RepairDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 房间ID
     */
    @NotNull(message = "房间ID不能为空")
    private Long roomId;

    /**
     * 报修标题
     */
    @NotBlank(message = "报修标题不能为空")
    private String title;

    /**
     * 问题描述
     */
    @NotBlank(message = "问题描述不能为空")
    private String description;

    /**
     * 报修类型（电路、水管、家具、网络等）
     */
    private String repairType;

    /**
     * 优先级（1-低，2-中，3-高，4-紧急）
     */
    private Integer priority;
}
