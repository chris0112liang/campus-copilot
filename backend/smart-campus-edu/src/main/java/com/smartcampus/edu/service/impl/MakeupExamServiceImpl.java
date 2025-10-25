package com.smartcampus.edu.service.impl;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.edu.dto.MakeupScoreInput;
import com.smartcampus.edu.entity.Exam;
import com.smartcampus.edu.entity.MakeupExamApplication;
import com.smartcampus.edu.entity.Score;
import com.smartcampus.edu.mapper.ExamMapper;
import com.smartcampus.edu.mapper.MakeupExamApplicationMapper;
import com.smartcampus.edu.mapper.ScoreMapper;
import com.smartcampus.edu.service.MakeupExamService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 补考/缓考管理服务实现类
 *
 * @author BaSui
 * @date 2025-10-17
 * @description TDD实现 - 补考/缓考业务逻辑
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MakeupExamServiceImpl implements MakeupExamService {

    private final MakeupExamApplicationMapper makeupExamMapper;
    private final ScoreMapper scoreMapper;
    private final ExamMapper examMapper;

    /**
     * 补考成绩上限（60分）
     */
    private static final BigDecimal MAKEUP_SCORE_CAP = BigDecimal.valueOf(60.0);

    /**
     * 及格分数线（60分）
     */
    private static final BigDecimal PASS_SCORE = BigDecimal.valueOf(60.0);

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MakeupExamApplication applyMakeup(MakeupExamApplication application) {
        log.info("学生申请补考，学生ID: {}, 考试ID: {}", application.getStudentId(), application.getExamId());

        // 1. 参数校验
        validateMakeupApplication(application);

        // 2. 查询原始成绩
        Score originalScore = scoreMapper.findByStudentAndExam(
            application.getStudentId(), 
            application.getExamId()
        );
        
        if (originalScore == null) {
            throw new BusinessException("未找到原始成绩记录");
        }

        // 3. 检查成绩是否及格
        if (originalScore.getScore().compareTo(PASS_SCORE) >= 0) {
            throw new BusinessException("成绩已及格（" + originalScore.getScore() + "分），不能申请补考");
        }

        // 4. 检查是否已申请过补考
        int existingCount = makeupExamMapper.countByStudentAndExam(
            application.getStudentId(), 
            application.getExamId(), 
            1  // 1-补考
        );
        
        if (existingCount > 0) {
            throw new BusinessException("已存在补考申请记录，不能重复申请");
        }

        // 5. 填充申请信息
        application.setOriginalScore(originalScore.getScore());
        application.setExamType(1);  // 1-补考
        application.setApprovalStatus(0);  // 0-待审批
        application.setCreatedTime(LocalDateTime.now());
        application.setUpdatedTime(LocalDateTime.now());

        // 6. 保存申请记录
        makeupExamMapper.insert(application);

        log.info("补考申请成功，申请ID: {}", application.getId());
        return application;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int generateMakeupEligibility(Long examId) {
        log.info("系统自动生成补考资格，考试ID: {}", examId);

        // 1. 查询该考试的所有成绩
        List<Score> scores = scoreMapper.findByExamId(examId);

        int count = 0;
        for (Score score : scores) {
            // 2. 只为不及格的学生生成补考资格
            if (score.getScore().compareTo(PASS_SCORE) < 0) {
                // 3. 检查是否已存在补考申请
                int existingCount = makeupExamMapper.countByStudentAndExam(
                    score.getStudentId(), 
                    examId, 
                    1  // 1-补考
                );
                
                if (existingCount == 0) {
                    // 4. 创建补考申请记录
                    MakeupExamApplication application = new MakeupExamApplication();
                    application.setStudentId(score.getStudentId());
                    application.setStudentNo(score.getStudentNo());
                    application.setCourseId(score.getCourseId());
                    application.setExamId(examId);
                    application.setOriginalScore(score.getScore());
                    application.setExamType(1);  // 1-补考
                    application.setReason("系统自动生成（成绩不及格）");
                    application.setApprovalStatus(0);  // 0-待审批
                    application.setCreatedTime(LocalDateTime.now());
                    application.setUpdatedTime(LocalDateTime.now());

                    makeupExamMapper.insert(application);
                    count++;
                }
            }
        }

        log.info("补考资格生成完成，生成数量: {}", count);
        return count;
    }

    @Override
    public List<MakeupExamApplication> queryMyMakeupRecords(Long studentId) {
        return makeupExamMapper.findByStudentId(studentId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MakeupExamApplication applyDeferred(MakeupExamApplication application) {
        log.info("学生申请缓考，学生ID: {}, 考试ID: {}", application.getStudentId(), application.getExamId());

        // 1. 参数校验
        validateDeferredApplication(application);

        // 2. 查询考试信息
        Exam exam = examMapper.selectById(application.getExamId());
        if (exam == null) {
            throw new BusinessException("考试不存在");
        }

        // 3. 检查考试是否已结束
        if (exam.getExamTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException("考试已结束，不能申请缓考");
        }

        // 4. 检查是否已参加过考试
        Score existingScore = scoreMapper.findByStudentAndExam(
            application.getStudentId(), 
            application.getExamId()
        );
        
        if (existingScore != null) {
            throw new BusinessException("已参加考试，不能申请缓考");
        }

        // 5. 检查是否已申请过缓考
        int existingCount = makeupExamMapper.countByStudentAndExam(
            application.getStudentId(), 
            application.getExamId(), 
            2  // 2-缓考
        );
        
        if (existingCount > 0) {
            throw new BusinessException("已存在缓考申请记录，不能重复申请");
        }

        // 6. 填充申请信息
        application.setExamType(2);  // 2-缓考
        application.setApprovalStatus(0);  // 0-待审批
        application.setCreatedTime(LocalDateTime.now());
        application.setUpdatedTime(LocalDateTime.now());

        // 7. 保存申请记录
        makeupExamMapper.insert(application);

        log.info("缓考申请成功，申请ID: {}", application.getId());
        return application;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void uploadAttachment(Long applicationId, String attachmentUrl) {
        log.info("上传证明材料，申请ID: {}, 附件URL: {}", applicationId, attachmentUrl);

        // 1. 查询申请记录
        MakeupExamApplication application = makeupExamMapper.selectById(applicationId);
        if (application == null) {
            throw new BusinessException("申请记录不存在");
        }

        // 2. 检查是否为缓考申请
        if (application.getExamType() != 2) {
            throw new BusinessException("只有缓考申请才能上传证明材料");
        }

        // 3. 检查审批状态
        if (application.getApprovalStatus() != 0) {
            throw new BusinessException("申请已审批，不能上传附件");
        }

        // 4. 更新附件URL
        application.setAttachmentUrl(attachmentUrl);
        application.setUpdatedTime(LocalDateTime.now());
        makeupExamMapper.updateById(application);

        log.info("证明材料上传成功");
    }

    @Override
    public List<MakeupExamApplication> queryMyDeferredRecords(Long studentId) {
        return makeupExamMapper.findByStudentIdAndType(studentId, 2);  // 2-缓考
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(Long applicationId, Integer approvalStatus, String approvalComment,
                        Long approverId, String approverName) {
        log.info("审批补考/缓考申请，申请ID: {}, 审批状态: {}", applicationId, approvalStatus);

        // 1. 参数校验
        validateApprovalRequest(approvalStatus, approvalComment);

        // 2. 查询申请记录
        MakeupExamApplication application = makeupExamMapper.selectById(applicationId);
        if (application == null) {
            throw new BusinessException("申请记录不存在");
        }

        // 3. 检查是否已审批（幂等性）
        if (application.getApprovalStatus() != 0) {
            throw new BusinessException("记录已审批，不能重复审批");
        }

        // 4. 检查审批人权限
        if (application.getApproverId() != null && !application.getApproverId().equals(approverId)) {
            throw new BusinessException("无权审批该记录，请联系指定的审批人");
        }

        // 5. 更新审批信息
        application.setApprovalStatus(approvalStatus);
        application.setApprovalComment(approvalComment);
        application.setApproverId(approverId);
        application.setApproverName(approverName);
        application.setApprovalTime(LocalDateTime.now());
        application.setUpdatedTime(LocalDateTime.now());

        makeupExamMapper.updateById(application);

        log.info("审批完成，申请ID: {}, 审批结果: {}", applicationId, 
                approvalStatus == 1 ? "通过" : "拒绝");
    }

    @Override
    public List<MakeupExamApplication> queryPendingApprovals() {
        return makeupExamMapper.findByApprovalStatus(0);  // 0-待审批
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitMakeupScore(Long applicationId, BigDecimal score) {
        log.info("录入补考/缓考成绩，申请ID: {}, 成绩: {}", applicationId, score);

        // 1. 参数校验
        validateScore(score);

        // 2. 查询申请记录
        MakeupExamApplication application = makeupExamMapper.selectById(applicationId);
        if (application == null) {
            throw new BusinessException("申请记录不存在");
        }

        // 3. 检查审批状态
        if (application.getApprovalStatus() != 1) {
            throw new BusinessException("申请未审批通过，不能录入成绩");
        }

        // 4. 计算最终成绩
        BigDecimal finalScore;
        if (application.getExamType() == 1) {
            // 补考：最高60分
            finalScore = score.compareTo(MAKEUP_SCORE_CAP) > 0 ? MAKEUP_SCORE_CAP : score;
        } else {
            // 缓考：按实际成绩计算
            finalScore = score;
        }

        // 5. 更新申请记录
        application.setMakeupScore(score);
        application.setFinalScore(finalScore);
        application.setUpdatedTime(LocalDateTime.now());
        makeupExamMapper.updateById(application);

        // 6. 更新原始成绩记录
        Score originalScore = scoreMapper.findByStudentAndExam(
            application.getStudentId(), 
            application.getExamId()
        );

        if (originalScore != null) {
            // 更新现有成绩
            originalScore.setScore(finalScore);
            originalScore.setUpdateTime(LocalDateTime.now());
            scoreMapper.updateById(originalScore);
        } else {
            // 创建新成绩（缓考场景）
            Score newScore = new Score();
            newScore.setStudentId(application.getStudentId());
            newScore.setStudentNo(application.getStudentNo());
            newScore.setCourseId(application.getCourseId());
            newScore.setExamId(application.getExamId());
            newScore.setScore(finalScore);
            newScore.setCreateTime(LocalDateTime.now());
            newScore.setUpdateTime(LocalDateTime.now());
            scoreMapper.insert(newScore);
        }

        log.info("成绩录入成功，最终成绩: {}", finalScore);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchSubmitMakeupScores(Long courseId, Long examId, List<MakeupScoreInput> inputs) {
        log.info("批量录入补考成绩，课程ID: {}, 考试ID: {}, 数量: {}", courseId, examId, inputs.size());

        int count = 0;
        for (MakeupScoreInput input : inputs) {
            try {
                submitMakeupScore(input.getApplicationId(), input.getScore());
                count++;
            } catch (Exception e) {
                log.error("录入失败，申请ID: {}, 错误: {}", input.getApplicationId(), e.getMessage());
            }
        }

        log.info("批量录入完成，成功数量: {}", count);
        return count;
    }

    @Override
    public List<MakeupExamApplication> queryStudentMakeupRecords(Long studentId) {
        return makeupExamMapper.findByStudentIdAndType(studentId, 1);  // 1-补考
    }

    @Override
    public List<MakeupExamApplication> queryCourseMakeupRecords(Long courseId) {
        return makeupExamMapper.findByCourseId(courseId);
    }

    @Override
    public List<MakeupExamApplication> queryAllMakeupRecords() {
        return makeupExamMapper.findAll();
    }

    // ========== 私有辅助方法 ==========

    /**
     * 验证补考申请参数
     */
    private void validateMakeupApplication(MakeupExamApplication application) {
        if (application.getStudentId() == null) {
            throw new IllegalArgumentException("学生ID不能为空");
        }
        if (application.getCourseId() == null) {
            throw new IllegalArgumentException("课程ID不能为空");
        }
        if (application.getExamId() == null) {
            throw new IllegalArgumentException("考试ID不能为空");
        }
    }

    /**
     * 验证缓考申请参数
     */
    private void validateDeferredApplication(MakeupExamApplication application) {
        if (application.getStudentId() == null) {
            throw new IllegalArgumentException("学生ID不能为空");
        }
        if (application.getCourseId() == null) {
            throw new IllegalArgumentException("课程ID不能为空");
        }
        if (application.getExamId() == null) {
            throw new IllegalArgumentException("考试ID不能为空");
        }
        if (!StringUtils.hasText(application.getReason())) {
            throw new IllegalArgumentException("缓考原因不能为空");
        }
    }

    /**
     * 验证审批参数
     */
    private void validateApprovalRequest(Integer approvalStatus, String approvalComment) {
        if (approvalStatus == null || (approvalStatus != 1 && approvalStatus != 2)) {
            throw new IllegalArgumentException("审批状态值非法，只能是1（通过）或2（拒绝）");
        }
        if (approvalStatus == 2 && !StringUtils.hasText(approvalComment)) {
            throw new IllegalArgumentException("拒绝时必须填写审批意见");
        }
    }

    /**
     * 验证成绩参数
     */
    private void validateScore(BigDecimal score) {
        if (score == null) {
            throw new IllegalArgumentException("成绩不能为空");
        }
        if (score.compareTo(BigDecimal.ZERO) < 0 || score.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("成绩必须在0-100之间");
        }
    }
}
