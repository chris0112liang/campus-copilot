package com.smartcampus.logistics.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.logistics.dto.VehicleDispatchDTO;
import com.smartcampus.logistics.dto.VehicleQueryDTO;
import com.smartcampus.logistics.entity.Vehicle;
import com.smartcampus.logistics.entity.VehicleDispatch;
import com.smartcampus.logistics.enums.VehicleStatus;

import java.math.BigDecimal;

/**
 * 车辆管理服务接口
 *
 * @author BaSui
 * @date 2025-10-19
 */
public interface VehicleService {
    
    /**
     * 创建车辆
     */
    Vehicle createVehicle(Vehicle vehicle);
    
    /**
     * 更新车辆
     */
    Vehicle updateVehicle(Vehicle vehicle);
    
    /**
     * 删除车辆
     */
    void deleteVehicle(Long id);
    
    /**
     * 根据ID查询车辆
     */
    Vehicle getVehicleById(Long id);
    
    /**
     * 分页查询车辆列表
     */
    IPage<Vehicle> listVehicles(Page<Vehicle> page, VehicleQueryDTO queryDTO);
    
    /**
     * 申请用车
     */
    VehicleDispatch applyForVehicle(VehicleDispatchDTO dispatchDTO);
    
    /**
     * 审批用车（通过）
     */
    VehicleDispatch approveDispatch(Long id, String approvalRemark, Long driverId, String driverName);
    
    /**
     * 审批用车（拒绝）
     */
    VehicleDispatch rejectDispatch(Long id, String approvalRemark);
    
    /**
     * 完成用车
     */
    VehicleDispatch completeDispatch(Long id, BigDecimal startMileage, BigDecimal endMileage);

    /**
     * 统计车辆状态数量
     */
    Long countByStatus(VehicleStatus status);
}
