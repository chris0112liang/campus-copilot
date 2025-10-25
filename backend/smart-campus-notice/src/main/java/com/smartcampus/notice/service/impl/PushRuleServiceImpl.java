package com.smartcampus.notice.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.notice.engine.RuleEngine;
import com.smartcampus.notice.entity.PushRule;
import com.smartcampus.notice.mapper.PushRuleMapper;
import com.smartcampus.notice.service.PushRuleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * 推送规则服务实现类
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PushRuleServiceImpl implements PushRuleService {

    private final PushRuleMapper pushRuleMapper;
    private final RuleEngine ruleEngine;

    @Override
    public Page<PushRule> pageRules(Page<PushRule> page, String ruleCode, String ruleName, Integer status) {
        LambdaQueryWrapper<PushRule> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(ruleCode), PushRule::getRuleCode, ruleCode)
                .like(StrUtil.isNotBlank(ruleName), PushRule::getRuleName, ruleName)
                .eq(status != null, PushRule::getStatus, status)
                .orderByDesc(PushRule::getPriority)
                .orderByAsc(PushRule::getExecuteOrder)
                .orderByDesc(PushRule::getCreateTime);

        return pushRuleMapper.selectPage(page, wrapper);
    }

    @Override
    public PushRule getRuleById(Long id) {
        PushRule rule = pushRuleMapper.selectById(id);
        if (rule == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "推送规则不存在");
        }
        return rule;
    }

    @Override
    public PushRule getRuleByCode(String ruleCode) {
        LambdaQueryWrapper<PushRule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PushRule::getRuleCode, ruleCode);
        PushRule rule = pushRuleMapper.selectOne(wrapper);
        if (rule == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "规则编码不存在: " + ruleCode);
        }
        return rule;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PushRule createRule(PushRule rule) {
        // 检查规则编码唯一性
        LambdaQueryWrapper<PushRule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PushRule::getRuleCode, rule.getRuleCode());
        if (pushRuleMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "规则编码已存在");
        }

        // 默认状态为启用
        if (rule.getStatus() == null) {
            rule.setStatus(1);
        }

        // 默认优先级为5
        if (rule.getPriority() == null) {
            rule.setPriority(5);
        }

        // 默认执行顺序为1
        if (rule.getExecuteOrder() == null) {
            rule.setExecuteOrder(1);
        }

        pushRuleMapper.insert(rule);
        log.info("创建推送规则成功，ID: {}, 编码: {}", rule.getId(), rule.getRuleCode());
        return rule;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PushRule updateRule(Long id, PushRule rule) {
        PushRule existingRule = getRuleById(id);

        // 如果修改了规则编码，检查唯一性
        if (StrUtil.isNotBlank(rule.getRuleCode())
                && !rule.getRuleCode().equals(existingRule.getRuleCode())) {
            LambdaQueryWrapper<PushRule> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(PushRule::getRuleCode, rule.getRuleCode());
            if (pushRuleMapper.selectCount(wrapper) > 0) {
                throw new BusinessException(ErrorCode.PARAM_ERROR, "规则编码已存在");
            }
            existingRule.setRuleCode(rule.getRuleCode());
        }

        // 更新字段
        if (StrUtil.isNotBlank(rule.getRuleName())) {
            existingRule.setRuleName(rule.getRuleName());
        }
        if (StrUtil.isNotBlank(rule.getDescription())) {
            existingRule.setDescription(rule.getDescription());
        }
        if (StrUtil.isNotBlank(rule.getConditions())) {
            existingRule.setConditions(rule.getConditions());
        }
        if (StrUtil.isNotBlank(rule.getTargetChannels())) {
            existingRule.setTargetChannels(rule.getTargetChannels());
        }
        if (rule.getPriority() != null) {
            existingRule.setPriority(rule.getPriority());
        }
        if (rule.getExecuteOrder() != null) {
            existingRule.setExecuteOrder(rule.getExecuteOrder());
        }

        pushRuleMapper.updateById(existingRule);
        log.info("更新推送规则成功，ID: {}", id);
        return existingRule;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRule(Long id) {
        PushRule rule = getRuleById(id);
        pushRuleMapper.deleteById(id);
        log.info("删除推送规则成功，ID: {}, 编码: {}", id, rule.getRuleCode());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRuleStatus(Long id, Integer status) {
        PushRule rule = getRuleById(id);
        rule.setStatus(status);
        pushRuleMapper.updateById(rule);
        log.info("更新规则状态成功，ID: {}, 状态: {}", id, status == 1 ? "启用" : "禁用");
    }

    @Override
    public List<PushRule> getEnabledRules() {
        LambdaQueryWrapper<PushRule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PushRule::getStatus, 1)
                .orderByDesc(PushRule::getPriority)
                .orderByAsc(PushRule::getExecuteOrder);

        return pushRuleMapper.selectList(wrapper);
    }

    @Override
    public boolean evaluateRule(String ruleCode, Map<String, Object> context) {
        PushRule rule = getRuleByCode(ruleCode);
        return ruleEngine.evaluateRule(rule, context);
    }

    @Override
    public List<PushRule> findMatchingRules(Map<String, Object> context) {
        List<PushRule> enabledRules = getEnabledRules();
        return ruleEngine.findMatchingRules(enabledRules, context);
    }
}
