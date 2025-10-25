package com.smartcampus.logistics.dto;

import lombok.Data;

import java.time.LocalDate;

/**
 * 保洁任务DTO
 *
 * @author BaSui
 * @date 2025-10-19
 */
@Data
public class CleaningTaskDTO {
    private String taskName;
    private String area;
    private String taskType;
    private Long assignedTo;
    private String assignedName;
    private LocalDate scheduledDate;
}
