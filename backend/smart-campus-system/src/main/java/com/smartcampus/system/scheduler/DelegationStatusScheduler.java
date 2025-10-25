package com.smartcampus.system.scheduler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartcampus.system.entity.PermissionDelegation;
import com.smartcampus.system.enums.DelegationStatus;
import com.smartcampus.system.mapper.PermissionDelegationMapper;
import com.smartcampus.system.service.PermissionCacheService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 权限委派状态调度器
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 定时任务 - 自动更新权限委派状态（PENDING→ACTIVE，ACTIVE→EXPIRED）
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DelegationStatusScheduler {

    private final PermissionDelegationMapper delegationMapper;
    private final PermissionCacheService permissionCacheService;

    /**
     * 每5分钟检查一次委派状态
     * 
     * Cron表达式: "0 *\/5 * * * ?" 表示每5分钟的第0秒执行
     */
    @Scheduled(cron = "0 */5 * * * ?")
    public void updateDelegationStatus() {
        log.info("【定时任务】开始更新权限委派状态...");
        
        LocalDateTime now = LocalDateTime.now();
        int activatedCount = 0;
        int expiredCount = 0;

        try {
            // 1. 激活待生效的委派 (PENDING → ACTIVE)
            LambdaQueryWrapper<PermissionDelegation> pendingWrapper = new LambdaQueryWrapper<>();
            pendingWrapper.eq(PermissionDelegation::getStatus, DelegationStatus.PENDING.getCode())
                          .le(PermissionDelegation::getStartTime, now)
                          .eq(PermissionDelegation::getDeleted, 0);
            
            List<PermissionDelegation> pendingList = delegationMapper.selectList(pendingWrapper);

            for (PermissionDelegation delegation : pendingList) {
                delegation.setStatus(DelegationStatus.ACTIVE.getCode());
                delegation.setUpdateTime(now);
                delegationMapper.updateById(delegation);

                // 刷新受委派人的权限缓存
                permissionCacheService.refreshUserPermissions(delegation.getDelegateeId());
                
                log.info("权限委派已激活: id={}, delegatorId={}, delegateeId={}", 
                        delegation.getId(), delegation.getDelegatorId(), delegation.getDelegateeId());
                activatedCount++;
            }

            // 2. 过期生效中的委派 (ACTIVE → EXPIRED)
            LambdaQueryWrapper<PermissionDelegation> activeWrapper = new LambdaQueryWrapper<>();
            activeWrapper.eq(PermissionDelegation::getStatus, DelegationStatus.ACTIVE.getCode())
                         .le(PermissionDelegation::getEndTime, now)
                         .eq(PermissionDelegation::getDeleted, 0);
            
            List<PermissionDelegation> activeList = delegationMapper.selectList(activeWrapper);

            for (PermissionDelegation delegation : activeList) {
                delegation.setStatus(DelegationStatus.EXPIRED.getCode());
                delegation.setUpdateTime(now);
                delegationMapper.updateById(delegation);

                // 刷新受委派人的权限缓存
                permissionCacheService.refreshUserPermissions(delegation.getDelegateeId());
                
                log.info("权限委派已过期: id={}, delegatorId={}, delegateeId={}", 
                        delegation.getId(), delegation.getDelegatorId(), delegation.getDelegateeId());
                expiredCount++;
            }

            log.info("【定时任务】权限委派状态更新完成: 激活 {} 个, 过期 {} 个", activatedCount, expiredCount);

        } catch (Exception e) {
            log.error("【定时任务】权限委派状态更新失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 每天凌晨2点清理已过期30天以上的委派记录（可选功能）
     * 
     * Cron表达式: "0 0 2 * * ?" 表示每天凌晨2点执行
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void cleanupExpiredDelegations() {
        log.info("【定时任务】开始清理过期权限委派记录...");

        try {
            LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);

            LambdaQueryWrapper<PermissionDelegation> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(PermissionDelegation::getStatus, DelegationStatus.EXPIRED.getCode())
                   .le(PermissionDelegation::getEndTime, thirtyDaysAgo)
                   .eq(PermissionDelegation::getDeleted, 0);

            List<PermissionDelegation> expiredList = delegationMapper.selectList(wrapper);

            int cleanedCount = 0;
            for (PermissionDelegation delegation : expiredList) {
                // 逻辑删除
                delegation.setDeleted(1);
                delegation.setUpdateTime(LocalDateTime.now());
                delegationMapper.updateById(delegation);
                cleanedCount++;
            }

            log.info("【定时任务】过期权限委派记录清理完成: 清理 {} 个（过期30天以上）", cleanedCount);

        } catch (Exception e) {
            log.error("【定时任务】清理过期权限委派记录失败: {}", e.getMessage(), e);
        }
    }
}
