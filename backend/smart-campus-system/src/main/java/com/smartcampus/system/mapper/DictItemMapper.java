package com.smartcampus.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.system.entity.DictItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 数据字典项Mapper接口
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Mapper
public interface DictItemMapper extends BaseMapper<DictItem> {

    /**
     * 根据字典ID查询字典项列表
     *
     * @param dictId 字典ID
     * @return 字典项列表
     */
    @Select("SELECT * FROM sys_dict_item WHERE dict_id = #{dictId} AND status = 1 ORDER BY sort ASC, item_id ASC")
    List<DictItem> selectByDictId(@Param("dictId") Long dictId);

    /**
     * 根据字典编码查询字典项列表
     *
     * @param dictCode 字典编码
     * @return 字典项列表
     */
    @Select("SELECT di.* FROM sys_dict_item di " +
            "INNER JOIN sys_dict d ON di.dict_id = d.dict_id " +
            "WHERE d.dict_code = #{dictCode} AND di.status = 1 AND d.status = 1 " +
            "ORDER BY di.sort ASC, di.item_id ASC")
    List<DictItem> selectByDictCode(@Param("dictCode") String dictCode);
}
