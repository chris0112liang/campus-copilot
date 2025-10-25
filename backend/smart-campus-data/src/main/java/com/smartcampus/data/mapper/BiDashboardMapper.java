package com.smartcampus.data.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.data.entity.BiDashboard;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * BI看板Mapper
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Mapper
public interface BiDashboardMapper extends BaseMapper<BiDashboard> {

    /**
     * 根据看板编码查询
     *
     * @param dashboardCode 看板编码
     * @return 看板配置
     */
    BiDashboard selectByCode(@Param("dashboardCode") String dashboardCode);
}
