package com.smartcampus.asset.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.asset.entity.AssetMaintenance;
import com.smartcampus.asset.enums.MaintenanceStatus;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 资产维修Mapper
 *
 * @author BaSui
 * @date 2025-10-19
 */
@Mapper
public interface AssetMaintenanceMapper extends BaseMapper<AssetMaintenance> {
    
    /**
     * 按资产ID查询维修记录
     *
     * @param assetId 资产ID
     * @return 维修记录列表
     */
    @Select("SELECT * FROM asset_maintenance WHERE asset_id = #{assetId} ORDER BY create_time DESC")
    List<AssetMaintenance> selectByAssetId(Long assetId);
    
    /**
     * 按状态统计维修数量
     *
     * @param status 维修状态
     * @return 数量
     */
    @Select("SELECT COUNT(*) FROM asset_maintenance WHERE status = #{status}")
    Long countByStatus(MaintenanceStatus status);
    
    /**
     * 按月份查询维修记录
     *
     * @param year  年份
     * @param month 月份
     * @return 维修记录列表
     */
    @Select("SELECT * FROM asset_maintenance WHERE EXTRACT(YEAR FROM maintenance_date) = #{year} AND EXTRACT(MONTH FROM maintenance_date) = #{month}")
    List<AssetMaintenance> selectByMonth(int year, int month);
}
