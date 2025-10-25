package com.smartcampus.logistics.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import com.smartcampus.logistics.enums.DispatchStatus;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 车辆调度实体
 *
 * @author BaSui
 * @date 2025-10-19
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("vehicle_dispatch")
public class VehicleDispatch extends BaseEntity {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long vehicleId;
    private Long applicantId;
    private String applicantName;
    private String department;
    private String usePurpose;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String destination;
    private Integer passengerCount;
    private Long driverId;
    private String driverName;
    private DispatchStatus status;
    private String approvalRemark;
    private BigDecimal startMileage;
    private BigDecimal endMileage;
    private LocalDateTime actualStartTime;
    private LocalDateTime actualEndTime;

    public void setPurpose(String purpose) {
        this.usePurpose = purpose;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }
}
