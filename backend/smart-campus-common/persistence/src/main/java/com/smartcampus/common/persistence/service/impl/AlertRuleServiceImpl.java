package com.smartcampus.common.persistence.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartcampus.common.model.entity.monitor.AlertRule;
import com.smartcampus.common.persistence.mapper.AlertRuleMapper;
import com.smartcampus.common.persistence.service.AlertRuleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 告警规则服务实现类
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AlertRuleServiceImpl implements AlertRuleService {

    private final AlertRuleMapper alertRuleMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(AlertRule rule) {
        if (rule.getCreateTime() == null) {
            rule.setCreateTime(LocalDateTime.now());
        }
        rule.setUpdateTime(LocalDateTime.now());
        alertRuleMapper.insert(rule);
    }

    @Override
    public AlertRule getById(Long id) {
        return alertRuleMapper.selectById(id);
    }

    @Override
    public List<AlertRule> findByType(String ruleType) {
        return alertRuleMapper.selectList(
                new LambdaQueryWrapper<AlertRule>()
                        .eq(AlertRule::getRuleType, ruleType)
                        .eq(AlertRule::getEnabled, true)
        );
    }

    @Override
    public List<AlertRule> findEnabledRules() {
        return alertRuleMapper.selectList(
                new LambdaQueryWrapper<AlertRule>()
                        .eq(AlertRule::getEnabled, true)
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(AlertRule rule) {
        rule.setUpdateTime(LocalDateTime.now());
        alertRuleMapper.updateById(rule);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        alertRuleMapper.deleteById(id);
    }
}
