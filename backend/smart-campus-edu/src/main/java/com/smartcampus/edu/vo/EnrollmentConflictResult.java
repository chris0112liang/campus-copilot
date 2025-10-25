package com.smartcampus.edu.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 选课冲突检测结果VO
 *
 * @author BaSui
 * @date 2025-10-18
 * @description Phase 1: 选课冲突检测增强 - 冲突检测结果封装
 */
@Data
@SuppressWarnings("serial")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnrollmentConflictResult implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 是否有冲突
     */
    private Boolean hasConflict;

    /**
     * 冲突类型
     * - TIME_CONFLICT: 时间冲突
     * - CAPACITY_FULL: 容量已满
     * - PREREQUISITE_NOT_COMPLETED: 前置课程未完成
     * - MUTUAL_EXCLUSION: 互斥课程
     * - SAME_TEACHER_CONFLICT: 同教师课程冲突
     */
    private String conflictType;

    /**
     * 冲突消息
     */
    private String conflictMessage;

    /**
     * 冲突详情（可选，用于前端展示详细信息）
     */
    private List<ConflictDetail> conflictDetails;

    /**
     * 冲突课程ID（可选）
     */
    private Long conflictCourseId;

    /**
     * 冲突课程名称（可选）
     */
    private String conflictCourseName;

    /**
     * 创建无冲突的结果
     *
     * @return 无冲突结果
     */
    public static EnrollmentConflictResult noConflict() {
        return EnrollmentConflictResult.builder()
                .hasConflict(false)
                .build();
    }

    /**
     * 创建有冲突的结果
     *
     * @param conflictType    冲突类型
     * @param conflictMessage 冲突消息
     * @return 冲突结果
     */
    public static EnrollmentConflictResult conflict(String conflictType, String conflictMessage) {
        return EnrollmentConflictResult.builder()
                .hasConflict(true)
                .conflictType(conflictType)
                .conflictMessage(conflictMessage)
                .build();
    }

    /**
     * 创建有冲突的结果（带课程信息）
     *
     * @param conflictType       冲突类型
     * @param conflictMessage    冲突消息
     * @param conflictCourseId   冲突课程ID
     * @param conflictCourseName 冲突课程名称
     * @return 冲突结果
     */
    public static EnrollmentConflictResult conflict(String conflictType, String conflictMessage,
                                                    Long conflictCourseId, String conflictCourseName) {
        return EnrollmentConflictResult.builder()
                .hasConflict(true)
                .conflictType(conflictType)
                .conflictMessage(conflictMessage)
                .conflictCourseId(conflictCourseId)
                .conflictCourseName(conflictCourseName)
                .build();
    }

    /**
     * 添加冲突详情
     *
     * @param detail 冲突详情
     */
    public void addDetail(ConflictDetail detail) {
        if (this.conflictDetails == null) {
            this.conflictDetails = new ArrayList<>();
        }
        this.conflictDetails.add(detail);
    }

    /**
     * 冲突详情内部类
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ConflictDetail implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * 详情类型（如：time_conflict_detail）
         */
        private String detailType;

        /**
         * 详情消息
         */
        private String detailMessage;

        /**
         * 星期几（1-7，用于时间冲突）
         */
        private Integer weekDay;

        /**
         * 开始周次（用于时间冲突）
         */
        private Integer startWeek;

        /**
         * 结束周次（用于时间冲突）
         */
        private Integer endWeek;

        /**
         * 开始时间（用于时间冲突）
         */
        private String startTime;

        /**
         * 结束时间（用于时间冲突）
         */
        private String endTime;

        /**
         * 相关课程ID
         */
        private Long relatedCourseId;

        /**
         * 相关课程名称
         */
        private String relatedCourseName;
    }
}
