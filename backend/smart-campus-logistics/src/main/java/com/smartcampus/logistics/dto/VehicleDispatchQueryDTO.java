package com.smartcampus.logistics.dto;

import com.smartcampus.logistics.enums.DispatchStatus;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 车辆调度查询DTO
 *
 * @author BaSui
 * @date 2025-10-19
 */
@Data
public class VehicleDispatchQueryDTO {
    private Long vehicleId;
    private Long applicantId;
    private DispatchStatus status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
}
