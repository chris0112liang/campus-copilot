package com.smartcampus.feedback.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartcampus.feedback.entity.Complaint;
import com.smartcampus.feedback.entity.FeedbackWorkflowLog;
import com.smartcampus.feedback.entity.LeaderMailbox;
import com.smartcampus.feedback.entity.SupervisionReport;
import com.smartcampus.feedback.mapper.ComplaintMapper;
import com.smartcampus.feedback.mapper.FeedbackWorkflowLogMapper;
import com.smartcampus.feedback.mapper.LeaderMailboxMapper;
import com.smartcampus.feedback.mapper.SupervisionReportMapper;
import com.smartcampus.feedback.service.FeedbackWorkflowService;
import com.smartcampus.feedback.vo.FeedbackWorkflowLogVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 工单流转Service实现
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FeedbackWorkflowServiceImpl implements FeedbackWorkflowService {

    private final FeedbackWorkflowLogMapper workflowLogMapper;
    private final LeaderMailboxMapper leaderMailboxMapper;
    private final ComplaintMapper complaintMapper;
    private final SupervisionReportMapper supervisionReportMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void log(String feedbackType, Long feedbackId, String action,
                    Long operatorId, String remark) {
        FeedbackWorkflowLog workflowLog = new FeedbackWorkflowLog();
        workflowLog.setFeedbackType(feedbackType);
        workflowLog.setFeedbackId(feedbackId);
        workflowLog.setAction(action);
        workflowLog.setOperatorId(operatorId);
        workflowLog.setRemark(remark);

        workflowLogMapper.insert(workflowLog);
        
        log.info("工单流转日志记录成功，类型: {}, ID: {}, 操作: {}", 
                feedbackType, feedbackId, action);
    }

    @Override
    public List<FeedbackWorkflowLogVO> getLogs(String feedbackType, Long feedbackId) {
        LambdaQueryWrapper<FeedbackWorkflowLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FeedbackWorkflowLog::getFeedbackType, feedbackType)
               .eq(FeedbackWorkflowLog::getFeedbackId, feedbackId)
               .orderByAsc(FeedbackWorkflowLog::getCreateTime);

        List<FeedbackWorkflowLog> logs = workflowLogMapper.selectList(wrapper);

        return logs.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void transfer(String feedbackType, Long feedbackId,
                        Long fromDeptId, Long toDeptId, Long toUserId,
                        Long operatorId, String remark) {
        // 记录转办日志
        String logRemark = String.format("从部门%d转办到部门%d，处理人%d。原因：%s",
                fromDeptId, toDeptId, toUserId, remark);
        log(feedbackType, feedbackId, "transfer", operatorId, logRemark);

        log.info("工单转办成功，类型: {}, ID: {}, 从部门{} -> 部门{}", 
                feedbackType, feedbackId, fromDeptId, toDeptId);
    }

    @Override
    public Map<String, Object> getDeptStatistics(Long deptId) {
        Map<String, Object> stats = new HashMap<>();
        stats.put("deptId", deptId);
        
        // 1. 统计领导信箱
        LambdaQueryWrapper<LeaderMailbox> mailboxWrapper = new LambdaQueryWrapper<>();
        mailboxWrapper.eq(LeaderMailbox::getAssignedDeptId, deptId);
        Long mailboxTotal = leaderMailboxMapper.selectCount(mailboxWrapper);
        
        mailboxWrapper.clear();
        mailboxWrapper.eq(LeaderMailbox::getAssignedDeptId, deptId)
                     .eq(LeaderMailbox::getStatus, "PENDING");
        Long mailboxPending = leaderMailboxMapper.selectCount(mailboxWrapper);
        
        mailboxWrapper.clear();
        mailboxWrapper.eq(LeaderMailbox::getAssignedDeptId, deptId)
                     .eq(LeaderMailbox::getStatus, "PROCESSING");
        Long mailboxProcessing = leaderMailboxMapper.selectCount(mailboxWrapper);
        
        mailboxWrapper.clear();
        mailboxWrapper.eq(LeaderMailbox::getAssignedDeptId, deptId)
                     .eq(LeaderMailbox::getStatus, "COMPLETED");
        Long mailboxCompleted = leaderMailboxMapper.selectCount(mailboxWrapper);
        
        // 2. 统计投诉建议
        LambdaQueryWrapper<Complaint> complaintWrapper = new LambdaQueryWrapper<>();
        complaintWrapper.eq(Complaint::getAssignedDeptId, deptId);
        Long complaintTotal = complaintMapper.selectCount(complaintWrapper);
        
        complaintWrapper.clear();
        complaintWrapper.eq(Complaint::getAssignedDeptId, deptId)
                       .eq(Complaint::getStatus, "PENDING");
        Long complaintPending = complaintMapper.selectCount(complaintWrapper);
        
        complaintWrapper.clear();
        complaintWrapper.eq(Complaint::getAssignedDeptId, deptId)
                       .eq(Complaint::getStatus, "PROCESSING");
        Long complaintProcessing = complaintMapper.selectCount(complaintWrapper);
        
        complaintWrapper.clear();
        complaintWrapper.eq(Complaint::getAssignedDeptId, deptId)
                       .eq(Complaint::getStatus, "COMPLETED");
        Long complaintCompleted = complaintMapper.selectCount(complaintWrapper);
        
        // 3. 统计纪检举报（SupervisionReport没有部门字段，使用总数）
        Long reportTotal = supervisionReportMapper.selectCount(null);
        
        LambdaQueryWrapper<SupervisionReport> reportWrapper = new LambdaQueryWrapper<>();
        reportWrapper.eq(SupervisionReport::getStatus, "PENDING");
        Long reportPending = supervisionReportMapper.selectCount(reportWrapper);
        
        reportWrapper.clear();
        reportWrapper.eq(SupervisionReport::getStatus, "PROCESSING");
        Long reportProcessing = supervisionReportMapper.selectCount(reportWrapper);
        
        reportWrapper.clear();
        reportWrapper.eq(SupervisionReport::getStatus, "COMPLETED");
        Long reportCompleted = supervisionReportMapper.selectCount(reportWrapper);
        
        // 4. 汇总统计
        stats.put("totalCount", mailboxTotal + complaintTotal + reportTotal);
        stats.put("pendingCount", mailboxPending + complaintPending + reportPending);
        stats.put("processingCount", mailboxProcessing + complaintProcessing + reportProcessing);
        stats.put("completedCount", mailboxCompleted + complaintCompleted + reportCompleted);
        
        // 5. 分类统计
        stats.put("mailboxCount", mailboxTotal);
        stats.put("complaintCount", complaintTotal);
        stats.put("reportCount", reportTotal);
        
        log.info("查询部门工单统计，部门ID: {}, 总数: {}", deptId, stats.get("totalCount"));
        return stats;
    }

    @Override
    public List<Map<String, Object>> getSlaAlerts(Integer hours) {
        // 简化实现，实际应该查询超时的工单
        if (hours == null) {
            hours = 48; // 默认48小时
        }

        log.info("查询SLA超时预警，超时小时数: {}", hours);
        return List.of(); // 返回空列表
    }

    private FeedbackWorkflowLogVO convertToVO(FeedbackWorkflowLog log) {
        FeedbackWorkflowLogVO vo = new FeedbackWorkflowLogVO();
        BeanUtils.copyProperties(log, vo);
        return vo;
    }
}
