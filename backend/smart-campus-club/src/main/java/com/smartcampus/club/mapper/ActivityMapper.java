package com.smartcampus.club.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.club.entity.Activity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 活动Mapper接口
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 活动数据访问层
 */
@Mapper
public interface ActivityMapper extends BaseMapper<Activity> {

}
