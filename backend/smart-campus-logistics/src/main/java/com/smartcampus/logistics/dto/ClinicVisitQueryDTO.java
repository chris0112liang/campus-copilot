package com.smartcampus.logistics.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 就诊记录查询DTO
 *
 * @author BaSui
 * @date 2025-10-19
 */
@Data
public class ClinicVisitQueryDTO {
    private Long patientId;
    private String patientType;
    private Long doctorId;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
}
