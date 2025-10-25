package com.smartcampus.asset.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.asset.entity.AssetInventory;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 资产盘点Mapper接口
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Mapper
public interface AssetInventoryMapper extends BaseMapper<AssetInventory> {
    
    /**
     * 查询进行中的盘点任务列表
     *
     * @return 盘点任务列表
     */
    List<AssetInventory> selectInProgressInventories();
}
