package com.smartcampus.edu.service;

import com.smartcampus.edu.dto.MakeupScoreInput;
import com.smartcampus.edu.entity.MakeupExamApplication;

import java.math.BigDecimal;
import java.util.List;

/**
 * 补考/缓考管理服务接口
 *
 * @author BaSui
 * @date 2025-10-17
 * @description TDD开发 - 补考/缓考业务逻辑接口
 */
public interface MakeupExamService {

    /**
     * 申请补考
     *
     * @param application 补考申请信息
     * @return 创建的申请记录
     * @throws IllegalArgumentException 参数校验失败
     * @throws com.smartcampus.common.core.exception.BusinessException 业务规则校验失败
     */
    MakeupExamApplication applyMakeup(MakeupExamApplication application);

    /**
     * 系统自动生成补考资格（成绩<60分的学生）
     *
     * @param examId 考试ID
     * @return 生成的补考记录数量
     */
    int generateMakeupEligibility(Long examId);

    /**
     * 查询学生的补考申请记录
     *
     * @param studentId 学生ID
     * @return 补考申请记录列表
     */
    List<MakeupExamApplication> queryMyMakeupRecords(Long studentId);

    /**
     * 申请缓考
     *
     * @param application 缓考申请信息
     * @return 创建的申请记录
     * @throws IllegalArgumentException 参数校验失败
     * @throws com.smartcampus.common.core.exception.BusinessException 业务规则校验失败
     */
    MakeupExamApplication applyDeferred(MakeupExamApplication application);

    /**
     * 上传证明材料
     *
     * @param applicationId  申请ID
     * @param attachmentUrl  附件URL
     */
    void uploadAttachment(Long applicationId, String attachmentUrl);

    /**
     * 查询学生的缓考申请记录
     *
     * @param studentId 学生ID
     * @return 缓考申请记录列表
     */
    List<MakeupExamApplication> queryMyDeferredRecords(Long studentId);

    /**
     * 审批补考/缓考申请
     *
     * @param applicationId   申请ID
     * @param approvalStatus  审批状态（1-通过/2-拒绝）
     * @param approvalComment 审批意见
     * @param approverId      审批人ID
     * @param approverName    审批人姓名
     * @throws com.smartcampus.common.core.exception.BusinessException 审批失败
     */
    void approve(Long applicationId, Integer approvalStatus, String approvalComment, 
                 Long approverId, String approverName);

    /**
     * 查询待审批记录
     *
     * @return 待审批记录列表
     */
    List<MakeupExamApplication> queryPendingApprovals();

    /**
     * 录入补考/缓考成绩
     *
     * @param applicationId 申请ID
     * @param score         成绩
     * @throws IllegalArgumentException 参数校验失败
     * @throws com.smartcampus.common.core.exception.BusinessException 业务规则校验失败
     */
    void submitMakeupScore(Long applicationId, BigDecimal score);

    /**
     * 批量录入补考成绩
     *
     * @param courseId 课程ID
     * @param examId   考试ID
     * @param inputs   成绩输入列表
     * @return 成功录入的数量
     */
    int batchSubmitMakeupScores(Long courseId, Long examId, List<MakeupScoreInput> inputs);

    /**
     * 查询学生的补考记录（仅补考）
     *
     * @param studentId 学生ID
     * @return 补考记录列表
     */
    List<MakeupExamApplication> queryStudentMakeupRecords(Long studentId);

    /**
     * 查询课程的补考记录
     *
     * @param courseId 课程ID
     * @return 补考记录列表
     */
    List<MakeupExamApplication> queryCourseMakeupRecords(Long courseId);

    /**
     * 查询所有补考记录
     *
     * @return 补考记录列表
     */
    List<MakeupExamApplication> queryAllMakeupRecords();
}
