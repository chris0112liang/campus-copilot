package com.smartcampus.workflow.scheduled;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartcampus.workflow.entity.ProcessSla;
import com.smartcampus.workflow.mapper.ProcessSlaMapper;
import com.smartcampus.workflow.service.ProcessSlaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 工作流SLA定时任务
 * 定时扫描超时任务并发送通知
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WorkflowSlaScheduledTask {

    private final ProcessSlaMapper processSlaMapper;
    private final ProcessSlaService processSlaService;

    /**
     * 扫描超时任务
     * 每10分钟执行一次
     */
    @Scheduled(cron = "0 0/10 * * * ?")
    public void scanTimeoutTasks() {
        log.info("开始扫描工作流超时任务...");
        
        try {
            // 查询所有启用的SLA配置
            LambdaQueryWrapper<ProcessSla> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(ProcessSla::getEnabled, true);
            List<ProcessSla> slaConfigs = processSlaMapper.selectList(queryWrapper);
            
            if (slaConfigs.isEmpty()) {
                log.debug("未找到启用的SLA配置");
                return;
            }
            
            // 遍历每个SLA配置，检查并发送通知
            for (ProcessSla slaConfig : slaConfigs) {
                try {
                    processSlaService.checkAndNotify(slaConfig);
                } catch (Exception e) {
                    log.error("处理SLA配置失败: processDefinitionKey={}", 
                        slaConfig.getProcessDefinitionKey(), e);
                }
            }
            
            log.info("工作流超时任务扫描完成，处理了{}个SLA配置", slaConfigs.size());
            
        } catch (Exception e) {
            log.error("扫描工作流超时任务失败", e);
        }
    }

    /**
     * 统计SLA指标
     * 每小时执行一次
     */
    @Scheduled(cron = "0 0 * * * ?")
    public void statisticsSlaMetrics() {
        log.info("开始统计工作流SLA指标...");
        
        try {
            // 查询所有启用的SLA配置
            LambdaQueryWrapper<ProcessSla> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(ProcessSla::getEnabled, true);
            List<ProcessSla> slaConfigs = processSlaMapper.selectList(queryWrapper);
            
            for (ProcessSla slaConfig : slaConfigs) {
                try {
                    // 统计预警任务数量
                    int warningCount = processSlaService.findWarningTasks(slaConfig).size();
                    // 统计超时任务数量
                    int timeoutCount = processSlaService.findTimeoutTasks(slaConfig).size();
                    
                    log.info("SLA统计 - processDefinitionKey={}, 预警任务数={}, 超时任务数={}", 
                        slaConfig.getProcessDefinitionKey(), warningCount, timeoutCount);
                    
                } catch (Exception e) {
                    log.error("统计SLA指标失败: processDefinitionKey={}", 
                        slaConfig.getProcessDefinitionKey(), e);
                }
            }
            
            log.info("工作流SLA指标统计完成");
            
        } catch (Exception e) {
            log.error("统计工作流SLA指标失败", e);
        }
    }
}
