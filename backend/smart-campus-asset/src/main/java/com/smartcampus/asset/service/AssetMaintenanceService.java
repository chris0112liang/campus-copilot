package com.smartcampus.asset.service;

import com.smartcampus.asset.dto.MaintenanceCreateDTO;
import com.smartcampus.asset.entity.AssetMaintenance;
import com.smartcampus.asset.enums.MaintenanceStatus;

import java.math.BigDecimal;
import java.util.List;

/**
 * 资产维修服务接口
 *
 * @author BaSui
 * @date 2025-10-19
 */
public interface AssetMaintenanceService {
    
    /**
     * 创建维修申请
     *
     * @param dto 维修信息
     * @return 维修ID
     */
    Long createMaintenance(MaintenanceCreateDTO dto);
    
    /**
     * 分配维修任务
     *
     * @param id            维修ID
     * @param technicianId  维修人员ID
     */
    void assignMaintenance(Long id, Long technicianId);
    
    /**
     * 完成维修
     *
     * @param id          维修ID
     * @param cost        维修费用
     * @param description 维修说明
     */
    void completeMaintenance(Long id, BigDecimal cost, String description);
    
    /**
     * 验收维修
     *
     * @param id 维修ID
     */
    void acceptMaintenance(Long id);
    
    /**
     * 查询维修记录（按资产）
     *
     * @param assetId 资产ID
     * @return 维修记录列表
     */
    List<AssetMaintenance> getMaintenanceRecords(Long assetId);
    
    /**
     * 按状态统计维修数量
     *
     * @param status 维修状态
     * @return 数量
     */
    Long countByStatus(MaintenanceStatus status);
    
    /**
     * 月度维修费用统计
     *
     * @param year  年份
     * @param month 月份
     * @return 总费用
     */
    BigDecimal getMonthlyCost(int year, int month);
}
