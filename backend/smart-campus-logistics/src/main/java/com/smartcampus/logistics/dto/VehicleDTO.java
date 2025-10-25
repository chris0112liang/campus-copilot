package com.smartcampus.logistics.dto;

import com.smartcampus.logistics.enums.VehicleStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 车辆DTO
 *
 * @author BaSui
 * @date 2025-10-19
 */
@Data
public class VehicleDTO {
    private String vehicleNo;
    private String vehicleType;
    private String brand;
    private String model;
    private Integer seats;
    private LocalDate purchaseDate;
    private VehicleStatus status;
    private BigDecimal mileage;
    private String remark;
}
