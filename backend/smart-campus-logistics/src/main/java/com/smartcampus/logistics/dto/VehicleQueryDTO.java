package com.smartcampus.logistics.dto;

import com.smartcampus.logistics.enums.VehicleStatus;
import lombok.Data;

/**
 * 车辆查询DTO
 *
 * @author BaSui
 * @date 2025-10-19
 */
@Data
public class VehicleQueryDTO {
    private String vehicleNo;
    private String vehicleType;
    private VehicleStatus status;
    private String keyword;
}
