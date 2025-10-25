package com.smartcampus.data.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.data.entity.WarningRule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 预警规则Mapper
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Mapper
public interface WarningRuleMapper extends BaseMapper<WarningRule> {

    /**
     * 根据预警类型查询启用的规则
     *
     * @param warningType 预警类型
     * @return 规则列表
     */
    List<WarningRule> selectEnabledByType(@Param("warningType") String warningType);

    /**
     * 根据预警类型和适用范围查询规则
     *
     * @param warningType 预警类型
     * @param scope       适用范围
     * @param scopeId     适用对象ID
     * @return 规则列表
     */
    List<WarningRule> selectByTypeAndScope(@Param("warningType") String warningType,
                                            @Param("scope") String scope,
                                            @Param("scopeId") Long scopeId);
}
