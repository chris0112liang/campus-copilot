package com.smartcampus.edu.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 选课结果VO
 *
 * @author BaSui
 * @date 2025-10-18
 * @description Phase 2: 选课策略配置 - 封装选课策略执行结果
 */
@Data
@SuppressWarnings("serial")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnrollmentResult implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 已选中的学生ID列表
     */
    @Builder.Default
    private List<Long> selectedStudents = new ArrayList<>();

    /**
     * 候补学生ID列表
     */
    @Builder.Default
    private List<Long> waitlistStudents = new ArrayList<>();

    /**
     * 是否启用候补机制
     */
    private Boolean waitlistEnabled;

    /**
     * 当前策略阶段（用于混合策略）
     */
    private String currentPhase;

    /**
     * 执行的策略类型
     */
    private String strategyType;

    /**
     * 结果消息
     */
    private String message;

    /**
     * 添加选中学生
     *
     * @param studentId 学生ID
     */
    public void addSelectedStudent(Long studentId) {
        if (this.selectedStudents == null) {
            this.selectedStudents = new ArrayList<>();
        }
        this.selectedStudents.add(studentId);
    }

    /**
     * 添加候补学生
     *
     * @param studentId 学生ID
     */
    public void addWaitlistStudent(Long studentId) {
        if (this.waitlistStudents == null) {
            this.waitlistStudents = new ArrayList<>();
        }
        this.waitlistStudents.add(studentId);
    }
}
