package com.smartcampus.edu.service.impl;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.edu.entity.ScoreLock;
import com.smartcampus.edu.mapper.ScoreLockMapper;
import com.smartcampus.edu.service.ScoreLockService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 成绩锁定服务实现
 *
 * @author BaSui
 * @date 2025-10-16
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ScoreLockServiceImpl implements ScoreLockService {

    private final ScoreLockMapper scoreLockMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void lockScore(Long courseId, String semester, Long userId) {
        log.info("锁定成绩: courseId={}, semester={}, userId={}", courseId, semester, userId);

        // 检查是否已锁定
        ScoreLock existingLock = scoreLockMapper.findByCourseAndSemester(courseId, semester);
        if (existingLock != null && existingLock.getLockStatus() == 1) {
            throw new BusinessException("成绩已锁定，无法重复锁定");
        }

        // 创建锁定记录
        ScoreLock lock = new ScoreLock();
        lock.setCourseId(courseId);
        lock.setSemester(semester);
        lock.setLockStatus((short) 1);
        lock.setLockedBy(userId);
        lock.setLockedTime(LocalDateTime.now());
        lock.setCreateTime(LocalDateTime.now());
        lock.setUpdateTime(LocalDateTime.now());

        scoreLockMapper.insert(lock);
        log.info("成绩锁定成功: lockId={}", lock.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unlockScore(Long courseId, String semester, Long userId) {
        log.info("解锁成绩: courseId={}, semester={}, userId={}", courseId, semester, userId);

        // 查找锁定记录
        ScoreLock existingLock = scoreLockMapper.findByCourseAndSemester(courseId, semester);
        if (existingLock == null || existingLock.getLockStatus() == 0) {
            throw new BusinessException("成绩未锁定，无需解锁");
        }

        // 权限检查：仅锁定者本人可解锁（超级管理员可扩展）
        if (!existingLock.getLockedBy().equals(userId)) {
            throw new BusinessException("仅锁定者本人可以解锁成绩");
        }

        // 更新锁定状态
        existingLock.setLockStatus((short) 0);
        existingLock.setUnlockedBy(userId);
        existingLock.setUnlockedTime(LocalDateTime.now());
        existingLock.setUpdateTime(LocalDateTime.now());

        scoreLockMapper.updateById(existingLock);
        log.info("成绩解锁成功: lockId={}", existingLock.getId());
    }

    @Override
    public boolean isScoreLocked(Long courseId, String semester) {
        ScoreLock lock = scoreLockMapper.findByCourseAndSemester(courseId, semester);
        return lock != null && lock.getLockStatus() == 1;
    }
}
