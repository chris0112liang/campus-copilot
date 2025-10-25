package com.smartcampus.edu.service;

import com.smartcampus.edu.vo.GraduationAuditVO;

import java.util.List;

/**
 * 毕业审核服务接口
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供毕业条件审核、审核报告生成等功能
 */
public interface GraduationAuditService {

    /**
     * 执行毕业审核
     *
     * @param studentId 学生ID
     * @return 审核结果
     */
    GraduationAuditVO auditGraduation(Long studentId);

    /**
     * 查询学生的审核记录
     *
     * @param studentId 学生ID
     * @return 审核记录列表
     */
    List<GraduationAuditVO> getAuditHistory(Long studentId);

    /**
     * 查询学生最新的审核记录
     *
     * @param studentId 学生ID
     * @return 最新审核记录
     */
    GraduationAuditVO getLatestAudit(Long studentId);

    /**
     * 查询我的审核报告
     *
     * @return 审核报告
     */
    GraduationAuditVO getMyAuditReport();

    /**
     * 人工复核
     *
     * @param auditId   审核ID
     * @param auditorId 审核人ID
     * @param passed    是否通过
     * @param comment   审核意见
     * @return 是否成功
     */
    boolean manualReview(Long auditId, Long auditorId, boolean passed, String comment);
}
