package com.smartcampus.edu.service;

import com.smartcampus.edu.dto.EnrollmentSupplementRequestDTO;
import com.smartcampus.edu.entity.EnrollmentSupplementRecord;
import com.smartcampus.edu.enums.SupplementStatus;

import java.util.List;
import java.util.Map;

/**
 * 补退选管理服务接口
 *
 * @author BaSui
 * @date 2025-10-18
 * @description Phase 3: 补退选管理
 */
public interface EnrollmentSupplementService {

    /**
     * 提交补选申请
     */
    EnrollmentSupplementRecord applySupplement(EnrollmentSupplementRequestDTO request);

    /**
     * 提交退选申请
     */
    EnrollmentSupplementRecord applyWithdrawal(EnrollmentSupplementRequestDTO request);

    /**
     * 审批补选申请
     */
    EnrollmentSupplementRecord approveSupplement(Long recordId, boolean approved, String comment);

    /**
     * 审批退选申请
     */
    EnrollmentSupplementRecord approveWithdrawal(Long recordId, boolean approved, String comment);

    /**
     * 获取补选统计数据
     */
    Map<String, Object> getSupplementStatistics(String semester);

    /**
     * 获取退选统计数据
     */
    Map<String, Object> getWithdrawalStatistics(String semester);

    /**
     * 根据学生ID查询补退选记录
     */
    List<EnrollmentSupplementRecord> getRecordsByStudent(Long studentId, String semester);

    /**
     * 根据课程ID查询补退选记录
     */
    List<EnrollmentSupplementRecord> getRecordsByCourse(Long courseId, String semester);

    /**
     * 根据状态查询补退选记录
     */
    List<EnrollmentSupplementRecord> getRecordsByStatus(SupplementStatus status, String semester);

    /**
     * 根据ID查询补退选记录
     */
    EnrollmentSupplementRecord getRecordById(Long recordId);

    /**
     * 查询补退选记录详情
     */
    EnrollmentSupplementRecord getRecordDetail(Long recordId);

    /**
     * 批量审批
     */
    int batchApprove(List<Long> recordIds, boolean approved, String comment);
}
