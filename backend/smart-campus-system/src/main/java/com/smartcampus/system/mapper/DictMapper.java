package com.smartcampus.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.system.entity.Dict;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 数据字典Mapper接口
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Mapper
public interface DictMapper extends BaseMapper<Dict> {

    /**
     * 根据字典编码查询字典
     *
     * @param dictCode 字典编码
     * @return 字典对象
     */
    @Select("SELECT * FROM sys_dict WHERE dict_code = #{dictCode} AND status = 1 LIMIT 1")
    Dict selectByCode(@Param("dictCode") String dictCode);

    /**
     * 查询所有启用的字典数据
     *
     * <p>
     * 采用显式 SQL，避免在 PostgreSQL 中出现不存在的 deleted_at 字段过滤条件。
     * 仅加载未被逻辑删除并处于启用状态的字典。
     * </p>
     *
     * @return 字典列表
     */
    @Select("SELECT dict_id, dict_code, dict_name, remark, sort, status, created_by, create_time, updated_by, update_time " +
            "FROM sys_dict WHERE deleted = 0 AND (status = '1' OR UPPER(status) = 'ACTIVE')")
    List<Dict> selectAllEnabled();
}
