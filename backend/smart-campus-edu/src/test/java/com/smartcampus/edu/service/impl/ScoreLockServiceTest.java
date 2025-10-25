package com.smartcampus.edu.service.impl;
import com.smartcampus.edu.BaseTest;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.edu.entity.ScoreLock;
import com.smartcampus.edu.mapper.ScoreLockMapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 成绩锁定服务测试
 *
 * @author BaSui
 * @date 2025-10-16
 */
@DisplayName("成绩锁定服务测试")
class ScoreLockServiceTest extends BaseTest {

    @Mock
    private ScoreLockMapper scoreLockMapper;

    @InjectMocks
    private ScoreLockServiceImpl scoreLockService;

    private Long testCourseId;
    private String testSemester;
    private Long testUserId;

    @BeforeEach
    public void setUp() {
        super.setUp();
        testCourseId = 1001L;
        testSemester = "2025-1";
        testUserId = 100L;
    }

    @Test
    @DisplayName("测试成绩锁定 - 成功")
    void testLockScore_Success() {
        // Given
        when(scoreLockMapper.findByCourseAndSemester(testCourseId, testSemester))
                .thenReturn(null); // 未锁定

        ScoreLock newLock = new ScoreLock();
        newLock.setCourseId(testCourseId);
        newLock.setSemester(testSemester);
        newLock.setLockStatus((short) 1);
        newLock.setLockedBy(testUserId);
        newLock.setLockedTime(LocalDateTime.now());

        when(scoreLockMapper.insert(any(ScoreLock.class))).thenReturn(1);

        // When
        scoreLockService.lockScore(testCourseId, testSemester, testUserId);

        // Then
        verify(scoreLockMapper, times(1)).insert(any(ScoreLock.class));
    }

    @Test
    @DisplayName("测试成绩锁定 - 已锁定应抛异常")
    void testLockScore_AlreadyLocked_ShouldThrowException() {
        // Given
        ScoreLock existingLock = new ScoreLock();
        existingLock.setId(1L);
        existingLock.setCourseId(testCourseId);
        existingLock.setSemester(testSemester);
        existingLock.setLockStatus((short) 1);
        existingLock.setLockedBy(999L);
        existingLock.setLockedTime(LocalDateTime.now().minusDays(1));

        when(scoreLockMapper.findByCourseAndSemester(testCourseId, testSemester))
                .thenReturn(existingLock);

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            scoreLockService.lockScore(testCourseId, testSemester, testUserId);
        });

        assertEquals("成绩已锁定，无法重复锁定", exception.getMessage());
        verify(scoreLockMapper, never()).insert(any(ScoreLock.class));
    }

    @Test
    @DisplayName("测试成绩解锁 - 成功")
    void testUnlockScore_Success() {
        // Given
        ScoreLock existingLock = new ScoreLock();
        existingLock.setId(1L);
        existingLock.setCourseId(testCourseId);
        existingLock.setSemester(testSemester);
        existingLock.setLockStatus((short) 1);
        existingLock.setLockedBy(testUserId);

        when(scoreLockMapper.findByCourseAndSemester(testCourseId, testSemester))
                .thenReturn(existingLock);
        when(scoreLockMapper.updateById(any(ScoreLock.class))).thenReturn(1);

        // When
        scoreLockService.unlockScore(testCourseId, testSemester, testUserId);

        // Then
        verify(scoreLockMapper, times(1)).updateById(any(ScoreLock.class));
        assertEquals((short) 0, existingLock.getLockStatus());
    }

    @Test
    @DisplayName("测试成绩解锁 - 未锁定应抛异常")
    void testUnlockScore_NotLocked_ShouldThrowException() {
        // Given
        when(scoreLockMapper.findByCourseAndSemester(testCourseId, testSemester))
                .thenReturn(null);

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            scoreLockService.unlockScore(testCourseId, testSemester, testUserId);
        });

        assertEquals("成绩未锁定，无需解锁", exception.getMessage());
        verify(scoreLockMapper, never()).updateById(any(ScoreLock.class));
    }

    @Test
    @DisplayName("测试成绩解锁 - 非锁定者无权解锁")
    void testUnlockScore_NotLocker_ShouldThrowException() {
        // Given
        ScoreLock existingLock = new ScoreLock();
        existingLock.setId(1L);
        existingLock.setCourseId(testCourseId);
        existingLock.setSemester(testSemester);
        existingLock.setLockStatus((short) 1);
        existingLock.setLockedBy(999L); // 不同的用户

        when(scoreLockMapper.findByCourseAndSemester(testCourseId, testSemester))
                .thenReturn(existingLock);

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            scoreLockService.unlockScore(testCourseId, testSemester, testUserId);
        });

        assertEquals("仅锁定者本人可以解锁成绩", exception.getMessage());
        verify(scoreLockMapper, never()).updateById(any(ScoreLock.class));
    }

    @Test
    @DisplayName("测试检查成绩是否已锁定 - 已锁定")
    void testIsScoreLocked_Locked() {
        // Given
        ScoreLock existingLock = new ScoreLock();
        existingLock.setLockStatus((short) 1);

        when(scoreLockMapper.findByCourseAndSemester(testCourseId, testSemester))
                .thenReturn(existingLock);

        // When
        boolean isLocked = scoreLockService.isScoreLocked(testCourseId, testSemester);

        // Then
        assertTrue(isLocked, "成绩应该已锁定");
    }

    @Test
    @DisplayName("测试检查成绩是否已锁定 - 未锁定")
    void testIsScoreLocked_NotLocked() {
        // Given
        when(scoreLockMapper.findByCourseAndSemester(testCourseId, testSemester))
                .thenReturn(null);

        // When
        boolean isLocked = scoreLockService.isScoreLocked(testCourseId, testSemester);

        // Then
        assertFalse(isLocked, "成绩应该未锁定");
    }

    @Test
    @DisplayName("测试检查成绩是否已锁定 - 锁定状态为0（已解锁）")
    void testIsScoreLocked_UnlockedStatus() {
        // Given
        ScoreLock existingLock = new ScoreLock();
        existingLock.setLockStatus((short) 0); // 已解锁

        when(scoreLockMapper.findByCourseAndSemester(testCourseId, testSemester))
                .thenReturn(existingLock);

        // When
        boolean isLocked = scoreLockService.isScoreLocked(testCourseId, testSemester);

        // Then
        assertFalse(isLocked, "成绩应该未锁定（状态为0）");
    }
}
