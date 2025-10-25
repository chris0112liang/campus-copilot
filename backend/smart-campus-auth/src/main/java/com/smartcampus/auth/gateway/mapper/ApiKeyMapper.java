package com.smartcampus.auth.gateway.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.auth.gateway.entity.ApiKeyEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ApiKeyMapper extends BaseMapper<ApiKeyEntity> {
}
