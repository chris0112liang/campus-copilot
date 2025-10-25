package com.smartcampus.publicinfo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.publicinfo.entity.FinancePublic;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 财务公开Mapper接口
 * 
 * @author BaSui
 * @date 2025-10-17
 */
@Mapper
public interface FinancePublicMapper extends BaseMapper<FinancePublic> {

    /**
     * 原子性增加浏览次数
     * 
     * @param id 信息ID
     * @return 更新行数
     */
    @Update("UPDATE finance_public SET views = views + 1 WHERE id = #{id}")
    int incrementViews(@Param("id") Long id);

    /**
     * 查询可用的财务年度列表
     * 
     * @return 年度列表（降序）
     */
    @Select("SELECT DISTINCT year FROM finance_public WHERE status = 'published' ORDER BY year DESC")
    List<Integer> selectAvailableYears();
}
