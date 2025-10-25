package com.smartcampus.logistics.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.logistics.dto.VehicleDispatchDTO;
import com.smartcampus.logistics.dto.VehicleQueryDTO;
import com.smartcampus.logistics.entity.Vehicle;
import com.smartcampus.logistics.entity.VehicleDispatch;
import com.smartcampus.logistics.enums.DispatchStatus;
import com.smartcampus.logistics.enums.VehicleStatus;
import com.smartcampus.logistics.mapper.VehicleDispatchMapper;
import com.smartcampus.logistics.mapper.VehicleMapper;
import com.smartcampus.logistics.service.VehicleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 车辆管理服务实现
 *
 * @author BaSui
 * @date 2025-10-19
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class VehicleServiceImpl implements VehicleService {
    
    private final VehicleMapper vehicleMapper;
    private final VehicleDispatchMapper vehicleDispatchMapper;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Vehicle createVehicle(Vehicle vehicle) {
        vehicleMapper.insert(vehicle);
        return vehicle;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Vehicle updateVehicle(Vehicle vehicle) {
        Vehicle existing = getVehicleById(vehicle.getId());
        
        // 记录关键字段变更（用于审计日志）
        boolean statusChanged = !existing.getStatus().equals(vehicle.getStatus());
        if (statusChanged) {
            log.info("车辆状态变更 - 车牌: {}, 旧状态: {}, 新状态: {}", 
                existing.getVehicleNo(), existing.getStatus(), vehicle.getStatus());
        }
        
        vehicleMapper.updateById(vehicle);
        return vehicleMapper.selectById(vehicle.getId());
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteVehicle(Long id) {
        Vehicle vehicle = getVehicleById(id);
        
        // 检查车辆是否正在使用中
        if (VehicleStatus.IN_USE.equals(vehicle.getStatus())) {
            throw new BusinessException("车辆正在使用中，无法删除");
        }
        
        vehicleMapper.deleteById(id);
    }
    
    @Override
    public Vehicle getVehicleById(Long id) {
        Vehicle vehicle = vehicleMapper.selectById(id);
        if (vehicle == null) {
            throw new BusinessException("车辆不存在");
        }
        return vehicle;
    }
    
    @Override
    public IPage<Vehicle> listVehicles(Page<Vehicle> page, VehicleQueryDTO queryDTO) {
        LambdaQueryWrapper<Vehicle> wrapper = new LambdaQueryWrapper<>();
        
        if (queryDTO != null) {
            wrapper.eq(queryDTO.getVehicleNo() != null, Vehicle::getVehicleNo, queryDTO.getVehicleNo())
                   .eq(queryDTO.getVehicleType() != null, Vehicle::getVehicleType, queryDTO.getVehicleType())
                   .eq(queryDTO.getStatus() != null, Vehicle::getStatus, queryDTO.getStatus())
                   .and(queryDTO.getKeyword() != null, w -> w
                       .like(Vehicle::getVehicleNo, queryDTO.getKeyword())
                       .or()
                       .like(Vehicle::getBrand, queryDTO.getKeyword())
                   );
        }
        
        return vehicleMapper.selectPage(page, wrapper);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public VehicleDispatch applyForVehicle(VehicleDispatchDTO dispatchDTO) {
        // 验证时间范围
        if (dispatchDTO.getStartTime() == null || dispatchDTO.getEndTime() == null) {
            throw new BusinessException("时间范围无效");
        }

        if (dispatchDTO.getStartTime().isAfter(dispatchDTO.getEndTime()) ||
            dispatchDTO.getStartTime().isEqual(dispatchDTO.getEndTime())) {
            throw new BusinessException("时间范围无效");
        }
        
        // 检查车辆是否存在
        Vehicle vehicle = getVehicleById(dispatchDTO.getVehicleId());
        
        // 检查车辆状态
        if (!(VehicleStatus.AVAILABLE.equals(vehicle.getStatus()) || VehicleStatus.IDLE.equals(vehicle.getStatus()))) {
            throw new BusinessException("车辆不可用");
        }
        
        // 检查时间冲突
        checkTimeConflict(dispatchDTO.getVehicleId(), dispatchDTO.getStartTime(), dispatchDTO.getEndTime(), null);
        
        // 创建调度记录
        VehicleDispatch dispatch = new VehicleDispatch();
        BeanUtils.copyProperties(dispatchDTO, dispatch);
        dispatch.setStatus(DispatchStatus.PENDING);
        vehicleDispatchMapper.insert(dispatch);
        return vehicleDispatchMapper.selectById(dispatch.getId());
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public VehicleDispatch approveDispatch(Long id, String approvalRemark, Long driverId, String driverName) {
        VehicleDispatch dispatch = getDispatchById(id);
        
        if (!DispatchStatus.PENDING.equals(dispatch.getStatus())) {
            throw new BusinessException("只能审批待审核的申请");
        }
        
        // 更新调度状态
        dispatch.setStatus(DispatchStatus.APPROVED);
        dispatch.setApprovalRemark(approvalRemark);
        dispatch.setDriverId(driverId);
        dispatch.setDriverName(driverName);
        vehicleDispatchMapper.updateById(dispatch);
        
        // 更新车辆状态为使用中
        Vehicle vehicle = getVehicleById(dispatch.getVehicleId());
        vehicle.setStatus(VehicleStatus.IN_USE);
        vehicleMapper.updateById(vehicle);
        
        return dispatch;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public VehicleDispatch rejectDispatch(Long id, String approvalRemark) {
        VehicleDispatch dispatch = getDispatchById(id);
        
        if (!DispatchStatus.PENDING.equals(dispatch.getStatus())) {
            throw new BusinessException("只能审批待审核的申请");
        }
        
        dispatch.setStatus(DispatchStatus.REJECTED);
        dispatch.setApprovalRemark(approvalRemark);
        vehicleDispatchMapper.updateById(dispatch);
        
        return dispatch;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public VehicleDispatch completeDispatch(Long id, BigDecimal startMileage, BigDecimal endMileage) {
        VehicleDispatch dispatch = getDispatchById(id);
        
        if (!DispatchStatus.APPROVED.equals(dispatch.getStatus())) {
            throw new BusinessException("只能完成已审批的用车");
        }
        
        // 更新调度记录
        dispatch.setStatus(DispatchStatus.COMPLETED);
        dispatch.setStartMileage(startMileage);
        dispatch.setEndMileage(endMileage);
        dispatch.setActualEndTime(LocalDateTime.now());
        vehicleDispatchMapper.updateById(dispatch);
        
        // 更新车辆里程和状态
        Vehicle vehicle = getVehicleById(dispatch.getVehicleId());
        vehicle.setMileage(endMileage);
        vehicle.setStatus(VehicleStatus.AVAILABLE);
        vehicleMapper.updateById(vehicle);
        
        return dispatch;
    }
    
    @Override
    public Long countByStatus(VehicleStatus status) {
        return vehicleMapper.countByStatus(status != null ? status.name() : null);
    }
    
    /**
     * 检查时间冲突
     */
    private void checkTimeConflict(Long vehicleId, LocalDateTime startTime, LocalDateTime endTime, Long excludeId) {
        LambdaQueryWrapper<VehicleDispatch> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VehicleDispatch::getVehicleId, vehicleId)
               .in(VehicleDispatch::getStatus, DispatchStatus.PENDING, DispatchStatus.APPROVED)
               .ne(excludeId != null, VehicleDispatch::getId, excludeId);
        
        List<VehicleDispatch> existingDispatches = vehicleDispatchMapper.selectList(wrapper);
        
        for (VehicleDispatch existing : existingDispatches) {
            // 区间重叠检测：(newStart < existingEnd) && (newEnd > existingStart)
            if (startTime.isBefore(existing.getEndTime()) && endTime.isAfter(existing.getStartTime())) {
                throw new BusinessException("车辆在该时间段已被预约，存在时间冲突");
            }
        }
    }
    
    /**
     * 获取调度记录
     */
    private VehicleDispatch getDispatchById(Long id) {
        VehicleDispatch dispatch = vehicleDispatchMapper.selectById(id);
        if (dispatch == null) {
            throw new BusinessException("调度记录不存在");
        }
        return dispatch;
    }
}
