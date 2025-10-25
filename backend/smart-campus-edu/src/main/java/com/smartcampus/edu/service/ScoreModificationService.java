package com.smartcampus.edu.service;

import com.smartcampus.edu.entity.ScoreModificationRequest;

import java.util.List;

/**
 * 成绩修改审批服务接口
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 成绩修改审批流程服务
 */
public interface ScoreModificationService {

    /**
     * 创建成绩修改申请
     *
     * @param request 申请对象
     * @return 创建的申请记录
     * @throws com.smartcampus.common.core.exception.BusinessException 业务规则校验失败
     */
    ScoreModificationRequest createRequest(ScoreModificationRequest request);

    /**
     * 审批成绩修改申请
     *
     * @param requestId       申请ID
     * @param approverId      审批人ID
     * @param approvalComment 审批意见
     * @param approved        是否通过
     * @param approvalLevel   审批级别（1-系主任/2-教务处）
     * @throws com.smartcampus.common.core.exception.BusinessException 审批失败
     */
    void approve(Long requestId, Long approverId, String approvalComment, 
                 boolean approved, Integer approvalLevel);

    /**
     * 查询我的申请记录
     *
     * @param applicantId 申请人ID
     * @return 申请记录列表
     */
    List<ScoreModificationRequest> queryMyRequests(Long applicantId);

    /**
     * 查询待我审批的申请
     *
     * @param approverId    审批人ID
     * @param approvalLevel 审批级别
     * @return 待审批申请列表
     */
    List<ScoreModificationRequest> queryPendingApprovals(Long approverId, Integer approvalLevel);

    /**
     * 查询申请详情
     *
     * @param requestId 申请ID
     * @return 申请详情
     */
    ScoreModificationRequest queryRequestDetail(Long requestId);
}
