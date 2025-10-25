package com.smartcampus.feedback.service;

import com.smartcampus.feedback.vo.FeedbackWorkflowLogVO;

import java.util.List;
import java.util.Map;

/**
 * 工单流转Service接口
 *
 * @author BaSui
 * @date 2025-10-17
 */
public interface FeedbackWorkflowService {

    /**
     * 记录工单流转日志
     *
     * @param feedbackType 反馈类型（mailbox/complaint/supervision）
     * @param feedbackId 反馈ID
     * @param action 操作类型（submit/assign/reply/handle/close等）
     * @param operatorId 操作人ID
     * @param remark 备注
     */
    void log(String feedbackType, Long feedbackId, String action,
             Long operatorId, String remark);

    /**
     * 查询工单流转日志
     *
     * @param feedbackType 反馈类型
     * @param feedbackId 反馈ID
     * @return 流转日志列表
     */
    List<FeedbackWorkflowLogVO> getLogs(String feedbackType, Long feedbackId);

    /**
     * 工单转办
     *
     * @param feedbackType 反馈类型
     * @param feedbackId 反馈ID
     * @param fromDeptId 原部门ID
     * @param toDeptId 目标部门ID
     * @param toUserId 目标用户ID
     * @param operatorId 操作人ID
     * @param remark 转办原因
     */
    void transfer(String feedbackType, Long feedbackId,
                  Long fromDeptId, Long toDeptId, Long toUserId,
                  Long operatorId, String remark);

    /**
     * 获取部门工单统计
     *
     * @param deptId 部门ID
     * @return 统计数据（按反馈类型和状态）
     */
    Map<String, Object> getDeptStatistics(Long deptId);

    /**
     * SLA超时预警列表
     *
     * @param hours 超时小时数（默认48小时）
     * @return 超时工单列表
     */
    List<Map<String, Object>> getSlaAlerts(Integer hours);
}
