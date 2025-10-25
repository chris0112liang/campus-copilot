package com.smartcampus.logistics.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 车辆调度DTO
 *
 * @author BaSui
 * @date 2025-10-19
 */
@Data
public class VehicleDispatchDTO {
    private Long vehicleId;
    private Long applicantId;
    private String applicantName;
    private String department;
    private String usePurpose;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String destination;
    private Integer passengerCount;
}
