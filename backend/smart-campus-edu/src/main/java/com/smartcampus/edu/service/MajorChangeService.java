package com.smartcampus.edu.service;

import com.smartcampus.edu.entity.MajorChangeRecord;

import java.util.List;

/**
 * 转专业服务接口
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 转专业功能服务接口
 */
public interface MajorChangeService {

    /**
     * 申请转专业
     *
     * @param record 转专业记录
     * @return 创建的转专业记录
     * @throws IllegalArgumentException 参数校验失败
     * @throws com.smartcampus.common.core.exception.BusinessException 业务规则校验失败
     */
    MajorChangeRecord requestMajorChange(MajorChangeRecord record);

    /**
     * 审批转专业
     *
     * @param recordId        记录ID
     * @param approvalStatus  审批状态（1-通过/2-拒绝）
     * @param approvalComment 审批意见
     * @throws com.smartcampus.common.core.exception.BusinessException 审批失败
     */
    void approveMajorChange(Long recordId, Integer approvalStatus, String approvalComment);

    /**
     * 查询学生的转专业记录
     *
     * @param studentId 学生ID
     * @return 转专业记录列表
     */
    List<MajorChangeRecord> getRecordsByStudentId(Long studentId);

    /**
     * 查询待审批记录列表
     *
     * @return 待审批记录列表
     */
    List<MajorChangeRecord> getPendingApprovals();
}
