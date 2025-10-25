package com.smartcampus.enrollment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.enrollment.entity.DormPreallocation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 宿舍预分配Mapper接口
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Mapper
public interface DormPreallocationMapper extends BaseMapper<DormPreallocation> {

    /**
     * 根据新生ID查询宿舍预分配
     *
     * @param freshmanId 新生ID
     * @return 宿舍预分配
     */
    DormPreallocation selectByFreshmanId(@Param("freshmanId") Long freshmanId);
}
