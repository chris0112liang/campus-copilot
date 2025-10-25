package com.smartcampus.edu.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.edu.entity.StudentStatusChangeRecord;

import java.util.List;

/**
 * 学籍状态服务接口
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 学籍状态机核心服务，管理状态流转、审批流程
 */
public interface StudentStatusService {

    /**
     * 申请状态变更
     *
     * @param record 状态变更记录
     * @return 创建的状态变更记录
     * @throws IllegalArgumentException 参数校验失败
     * @throws com.smartcampus.common.core.exception.BusinessException 业务规则校验失败
     */
    StudentStatusChangeRecord requestChange(StudentStatusChangeRecord record);

    /**
     * 审批状态变更
     *
     * @param recordId        记录ID
     * @param approvalStatus  审批状态（1-通过/2-拒绝）
     * @param approvalComment 审批意见
     * @throws com.smartcampus.common.core.exception.BusinessException 审批失败
     */
    void approve(Long recordId, Integer approvalStatus, String approvalComment);

    /**
     * 查询学生的状态变更记录
     *
     * @param studentId 学生ID
     * @return 状态变更记录列表
     */
    List<StudentStatusChangeRecord> getRecordsByStudentId(Long studentId);

    /**
     * 查询待审批记录列表
     *
     * @return 待审批记录列表
     */
    List<StudentStatusChangeRecord> getPendingApprovals();

    /**
     * 分页查询状态变更记录
     *
     * @param current 当前页码
     * @param size 每页大小
     * @param studentId 学生ID（可选）
     * @param approvalStatus 审批状态（可选）
     * @return 分页结果
     */
    Page<StudentStatusChangeRecord> pageRecords(Long current, Long size, Long studentId, Integer approvalStatus);
}
