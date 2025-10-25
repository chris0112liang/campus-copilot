package com.smartcampus.logistics.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.logistics.dto.VehicleDispatchDTO;
import com.smartcampus.logistics.dto.VehicleQueryDTO;
import com.smartcampus.logistics.entity.Vehicle;
import com.smartcampus.logistics.entity.VehicleDispatch;
import com.smartcampus.logistics.service.VehicleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.math.BigDecimal;

/**
 * 车辆管理控制器
 *
 * @author BaSui
 * @date 2025-10-19
 */
@RestController
@RequestMapping("/api/logistics/vehicle")
@RequiredArgsConstructor
@Tag(name = "车辆管理", description = "车辆档案与调度管理")
public class VehicleController {
    
    private final VehicleService vehicleService;
    
    @PostMapping
    @Operation(summary = "新增车辆")
    public ApiResult<Vehicle> createVehicle(@Validated @RequestBody Vehicle vehicle) {
        Vehicle created = vehicleService.createVehicle(vehicle);
        return ApiResult.success(created);
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "更新车辆信息")
    public ApiResult<Vehicle> updateVehicle(@PathVariable Long id, @Validated @RequestBody Vehicle vehicle) {
        vehicle.setId(id);
        Vehicle updated = vehicleService.updateVehicle(vehicle);
        return ApiResult.success(updated);
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "删除车辆")
    public ApiResult<Void> deleteVehicle(@PathVariable Long id) {
        vehicleService.deleteVehicle(id);
        return ApiResult.success();
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "查询车辆详情")
    public ApiResult<Vehicle> getVehicleById(@PathVariable Long id) {
        Vehicle vehicle = vehicleService.getVehicleById(id);
        return ApiResult.success(vehicle);
    }
    
    @GetMapping
    @Operation(summary = "分页查询车辆列表")
    public ApiResult<IPage<Vehicle>> listVehicles(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            VehicleQueryDTO queryDTO) {
        Page<Vehicle> page = new Page<>(current, size);
        IPage<Vehicle> result = vehicleService.listVehicles(page, queryDTO);
        return ApiResult.success(result);
    }
    
    @PostMapping("/dispatch")
    @Operation(summary = "申请用车")
    public ApiResult<VehicleDispatch> applyForVehicle(@Validated @RequestBody VehicleDispatchDTO dispatchDTO) {
        VehicleDispatch dispatch = vehicleService.applyForVehicle(dispatchDTO);
        return ApiResult.success(dispatch);
    }
    
    @PutMapping("/dispatch/{id}/approve")
    @Operation(summary = "审批用车申请（通过）")
    public ApiResult<VehicleDispatch> approveDispatch(
            @PathVariable Long id,
            @RequestParam String approvalRemark,
            @RequestParam Long driverId,
            @RequestParam String driverName) {
        VehicleDispatch dispatch = vehicleService.approveDispatch(id, approvalRemark, driverId, driverName);
        return ApiResult.success(dispatch);
    }
    
    @PutMapping("/dispatch/{id}/reject")
    @Operation(summary = "审批用车申请（拒绝）")
    public ApiResult<VehicleDispatch> rejectDispatch(
            @PathVariable Long id,
            @RequestParam String approvalRemark) {
        VehicleDispatch dispatch = vehicleService.rejectDispatch(id, approvalRemark);
        return ApiResult.success(dispatch);
    }
    
    @PutMapping("/dispatch/{id}/complete")
    @Operation(summary = "完成用车")
    public ApiResult<VehicleDispatch> completeDispatch(
            @PathVariable Long id,
            @RequestParam BigDecimal startMileage,
            @RequestParam BigDecimal endMileage) {
        VehicleDispatch dispatch = vehicleService.completeDispatch(id, startMileage, endMileage);
        return ApiResult.success(dispatch);
    }
}
