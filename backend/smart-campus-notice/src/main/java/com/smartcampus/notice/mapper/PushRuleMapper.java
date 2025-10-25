package com.smartcampus.notice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.notice.entity.PushRule;
import org.apache.ibatis.annotations.Mapper;

/**
 * 推送规则Mapper接口
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Mapper
public interface PushRuleMapper extends BaseMapper<PushRule> {
}
