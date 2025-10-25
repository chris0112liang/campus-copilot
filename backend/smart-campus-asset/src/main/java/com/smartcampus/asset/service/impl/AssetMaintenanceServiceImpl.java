package com.smartcampus.asset.service.impl;

import com.smartcampus.asset.dto.MaintenanceCreateDTO;
import com.smartcampus.asset.entity.Asset;
import com.smartcampus.asset.entity.AssetMaintenance;
import com.smartcampus.asset.enums.AssetStatus;
import com.smartcampus.asset.enums.MaintenanceStatus;
import com.smartcampus.asset.mapper.AssetMaintenanceMapper;
import com.smartcampus.asset.mapper.AssetMapper;
import com.smartcampus.asset.service.AssetMaintenanceService;
import com.smartcampus.common.core.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 资产维修服务实现
 *
 * @author BaSui
 * @date 2025-10-19
 */
@Service
@RequiredArgsConstructor
public class AssetMaintenanceServiceImpl implements AssetMaintenanceService {
    
    private final AssetMaintenanceMapper maintenanceMapper;
    private final AssetMapper assetMapper;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createMaintenance(MaintenanceCreateDTO dto) {
        Asset asset = assetMapper.selectById(dto.getAssetId());
        if (asset == null) {
            throw new BusinessException("资产不存在");
        }
        
        AssetMaintenance maintenance = new AssetMaintenance();
        maintenance.setAssetId(dto.getAssetId());
        maintenance.setFaultDescription(dto.getFaultDescription());
        maintenance.setApplicantId(dto.getApplicantId());
        maintenance.setApplyDate(LocalDate.now());
        maintenance.setStatus(MaintenanceStatus.PENDING);
        maintenance.setRemark(dto.getRemark());
        
        maintenanceMapper.insert(maintenance);
        
        // 更新资产状态为维修中
        asset.setStatus(AssetStatus.MAINTENANCE);
        assetMapper.updateById(asset);
        
        return maintenance.getId();
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignMaintenance(Long id, Long technicianId) {
        AssetMaintenance maintenance = maintenanceMapper.selectById(id);
        if (maintenance == null) {
            throw new BusinessException("维修记录不存在");
        }
        if (maintenance.getStatus() != MaintenanceStatus.PENDING) {
            throw new BusinessException("当前状态不允许派单");
        }
        
        maintenance.setAssignedTo(technicianId);
        maintenance.setStatus(MaintenanceStatus.IN_PROGRESS);
        maintenance.setStartDate(LocalDate.now());
        maintenanceMapper.updateById(maintenance);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeMaintenance(Long id, BigDecimal cost, String description) {
        AssetMaintenance maintenance = maintenanceMapper.selectById(id);
        if (maintenance == null) {
            throw new BusinessException("维修记录不存在");
        }
        if (maintenance.getStatus() != MaintenanceStatus.IN_PROGRESS) {
            throw new BusinessException("维修记录不是进行中状态");
        }
        
        maintenance.setStatus(MaintenanceStatus.COMPLETED);
        maintenance.setCost(cost);
        // maintenance_description存储在remark中（Entity设计如此）
        // 如果需要单独字段，应在Entity中添加maintenanceDescription
        maintenance.setRemark(maintenance.getRemark() + "\n维修说明: " + description);
        maintenance.setCompleteDate(LocalDate.now());
        maintenanceMapper.updateById(maintenance);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void acceptMaintenance(Long id) {
        AssetMaintenance maintenance = maintenanceMapper.selectById(id);
        if (maintenance == null) {
            throw new BusinessException("维修记录不存在");
        }
        if (maintenance.getStatus() != MaintenanceStatus.COMPLETED) {
            throw new BusinessException("只能验收已完成的维修");
        }
        
        maintenance.setStatus(MaintenanceStatus.ACCEPTED);
        maintenanceMapper.updateById(maintenance);
        
        // 恢复资产为空闲状态
        Asset asset = assetMapper.selectById(maintenance.getAssetId());
        asset.setStatus(AssetStatus.IDLE);
        assetMapper.updateById(asset);
    }
    
    @Override
    public List<AssetMaintenance> getMaintenanceRecords(Long assetId) {
        return maintenanceMapper.selectByAssetId(assetId);
    }
    
    @Override
    public Long countByStatus(MaintenanceStatus status) {
        return maintenanceMapper.countByStatus(status);
    }
    
    @Override
    public BigDecimal getMonthlyCost(int year, int month) {
        List<AssetMaintenance> records = maintenanceMapper.selectByMonth(year, month);
        return records.stream()
                .map(AssetMaintenance::getCost)
                .filter(cost -> cost != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
