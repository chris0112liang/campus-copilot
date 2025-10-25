package com.smartcampus.edu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.edu.entity.WarningRule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 预警规则Mapper
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Mapper
public interface WarningRuleMapper extends BaseMapper<WarningRule> {

    /**
     * 查询启用的预警规则（按优先级降序）
     *
     * @param ruleType 规则类型（可选）
     * @return 规则列表
     */
    @Select("<script>" +
            "SELECT * FROM edu_warning_rule " +
            "WHERE is_active = TRUE AND deleted = FALSE " +
            "<if test='ruleType != null'>AND rule_type = #{ruleType}</if> " +
            "ORDER BY priority DESC, warning_level DESC" +
            "</script>")
    List<WarningRule> selectActiveRules(@Param("ruleType") Integer ruleType);
}
