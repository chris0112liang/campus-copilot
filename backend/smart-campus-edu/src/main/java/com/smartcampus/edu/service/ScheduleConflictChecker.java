package com.smartcampus.edu.service;

import com.smartcampus.edu.entity.CourseSchedule;

import java.util.List;

/**
 * 排课冲突检测器接口
 *
 * @author BaSui
 * @date 2025-10-23
 * @description 负责检测各类排课冲突（教室冲突、教师冲突、学生冲突、容量冲突等）
 */
public interface ScheduleConflictChecker {

    /**
     * 冲突检测结果
     */
    class ConflictResult {
        private final boolean hasConflict;
        private final List<String> conflictMessages;

        public ConflictResult(boolean hasConflict, List<String> conflictMessages) {
            this.hasConflict = hasConflict;
            this.conflictMessages = conflictMessages;
        }

        public boolean hasConflict() {
            return hasConflict;
        }

        public List<String> getConflictMessages() {
            return conflictMessages;
        }

        public String getFirstMessage() {
            return conflictMessages.isEmpty() ? "" : conflictMessages.get(0);
        }
    }

    /**
     * 全面检测排课冲突
     *
     * @param schedule 待检测的课程安排
     * @return 冲突检测结果
     */
    ConflictResult checkAllConflicts(CourseSchedule schedule);

    /**
     * 检测并抛出异常（如有冲突）
     *
     * @param schedule 待检测的课程安排
     */
    void checkAndThrow(CourseSchedule schedule);
}
