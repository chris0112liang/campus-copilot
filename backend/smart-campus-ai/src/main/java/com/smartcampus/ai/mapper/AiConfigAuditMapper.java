package com.smartcampus.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.ai.entity.AiConfigAudit;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface AiConfigAuditMapper extends BaseMapper<AiConfigAudit> {
    List<AiConfigAudit> selectByConfigKey(String configKey, Integer limit);
}