package com.smartcampus.asset.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.asset.entity.AssetPurchase;
import com.smartcampus.asset.enums.PurchaseStatus;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 采购申请Mapper接口
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Mapper
public interface AssetPurchaseMapper extends BaseMapper<AssetPurchase> {
    
    /**
     * 根据状态查询采购申请列表
     *
     * @param status 状态
     * @return 采购申请列表
     */
    List<AssetPurchase> selectByStatus(@Param("status") PurchaseStatus status);
    
    /**
     * 根据部门ID查询采购申请列表
     *
     * @param departmentId 部门ID
     * @return 采购申请列表
     */
    List<AssetPurchase> selectByDepartmentId(@Param("departmentId") Long departmentId);
    
    /**
     * 根据状态统计采购申请数量
     *
     * @param status 状态
     * @return 数量
     */
    Long countByStatus(@Param("status") PurchaseStatus status);
    
    /**
     * 分页查询采购申请列表
     *
     * @param page     分页对象
     * @param queryDTO 查询条件
     * @return 采购申请分页列表
     */
    com.baomidou.mybatisplus.extension.plugins.pagination.Page<AssetPurchase> selectByPage(
            com.baomidou.mybatisplus.extension.plugins.pagination.Page<AssetPurchase> page,
            @Param("query") Object queryDTO);
}
