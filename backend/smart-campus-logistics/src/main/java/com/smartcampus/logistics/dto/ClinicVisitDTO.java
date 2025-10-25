package com.smartcampus.logistics.dto;

import lombok.Data;

/**
 * 就诊记录DTO
 *
 * @author BaSui
 * @date 2025-10-19
 */
@Data
public class ClinicVisitDTO {
    private Long patientId;
    private String patientName;
    private String patientType;
    private String symptoms;
    private String diagnosis;
    private String prescription;
    private Long doctorId;
    private String doctorName;
    private String remark;
}
