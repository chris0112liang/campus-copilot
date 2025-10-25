package com.smartcampus.asset.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.asset.entity.AssetInventoryDetail;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 资产盘点明细Mapper接口
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Mapper
public interface AssetInventoryDetailMapper extends BaseMapper<AssetInventoryDetail> {
    
    /**
     * 根据盘点任务ID查询明细列表
     *
     * @param inventoryId 盘点任务ID
     * @return 明细列表
     */
    List<AssetInventoryDetail> selectByInventoryId(@Param("inventoryId") Long inventoryId);
}
