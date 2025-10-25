package com.smartcampus.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.common.model.entity.monitor.OperationLog;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.common.persistence.service.OperationLogService;
import com.smartcampus.common.model.vo.OperationLogVO;
import com.smartcampus.system.mapper.OperationLogMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 操作日志业务实现类
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 实现操作日志的业务逻辑
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class OperationLogServiceImpl extends ServiceImpl<OperationLogMapper, OperationLog> 
        implements OperationLogService {

    @Override
    public PageResult<OperationLogVO> pageQuery(Page<OperationLog> page, String module, 
                                                String operator, String status) {
        LambdaQueryWrapper<OperationLog> queryWrapper = new LambdaQueryWrapper<>();
        
        // 动态查询条件
        if (StringUtils.hasText(module)) {
            queryWrapper.eq(OperationLog::getModule, module);
        }
        if (StringUtils.hasText(operator)) {
            queryWrapper.like(OperationLog::getOperator, operator);
        }
        if (StringUtils.hasText(status)) {
            queryWrapper.eq(OperationLog::getStatus, status);
        }
        
        // 按创建时间倒序
        queryWrapper.orderByDesc(OperationLog::getCreateTime);
        
        Page<OperationLog> logPage = baseMapper.selectPage(page, queryWrapper);
        List<OperationLogVO> voList = logPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return PageResult.of(voList, logPage.getTotal());
    }

    @Async
    @Override
    public void saveAsync(OperationLog operationLog) {
        try {
            baseMapper.insert(operationLog);
            log.debug("操作日志保存成功，模块：{}，操作：{}，用户：{}", 
                    operationLog.getModule(), 
                    operationLog.getOperationType(), 
                    operationLog.getOperator());
        } catch (Exception e) {
            log.error("操作日志保存失败", e);
        }
    }

    /**
     * 转换为VO对象
     */
    private OperationLogVO convertToVO(OperationLog log) {
        OperationLogVO vo = new OperationLogVO();
        BeanUtils.copyProperties(log, vo);
        return vo;
    }
}
