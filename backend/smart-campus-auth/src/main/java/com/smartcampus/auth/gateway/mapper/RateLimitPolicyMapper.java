package com.smartcampus.auth.gateway.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.auth.gateway.entity.RateLimitPolicyEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface RateLimitPolicyMapper extends BaseMapper<RateLimitPolicyEntity> {
}
