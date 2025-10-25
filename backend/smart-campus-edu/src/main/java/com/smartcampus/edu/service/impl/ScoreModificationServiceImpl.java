package com.smartcampus.edu.service.impl;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.edu.entity.ApproverConfig;
import com.smartcampus.edu.entity.CourseSchedule;
import com.smartcampus.edu.entity.Major;
import com.smartcampus.edu.entity.Score;
import com.smartcampus.edu.entity.ScoreModificationRequest;
import com.smartcampus.edu.entity.StudentProfile;
import com.smartcampus.edu.mapper.ApproverConfigMapper;
import com.smartcampus.edu.mapper.CourseScheduleMapper;
import com.smartcampus.edu.mapper.MajorMapper;
import com.smartcampus.edu.mapper.ScoreMapper;
import com.smartcampus.edu.mapper.ScoreModificationRequestMapper;
import com.smartcampus.edu.mapper.StudentProfileMapper;
import com.smartcampus.edu.service.ScoreModificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 成绩修改审批服务实现类
 *
 * @author BaSui
 * @date 2025-10-17
 * @description TDD实现 - 成绩修改审批流程
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ScoreModificationServiceImpl implements ScoreModificationService {

    private final ScoreModificationRequestMapper requestMapper;
    private final ScoreMapper scoreMapper;
    private final CourseScheduleMapper courseScheduleMapper;
    private final ApproverConfigMapper approverConfigMapper;
    private final StudentProfileMapper studentProfileMapper;
    private final MajorMapper majorMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ScoreModificationRequest createRequest(ScoreModificationRequest request) {
        log.info("创建成绩修改申请，成绩ID: {}, 申请人ID: {}", request.getScoreId(), request.getApplicantId());

        // 1. 查询成绩记录
        Score score = scoreMapper.selectById(request.getScoreId());
        if (score == null) {
            throw new BusinessException("成绩记录不存在");
        }

        // 2. 检查成绩是否已锁定
        if (score.getIsLocked() != null && score.getIsLocked() == 1) {
            throw new BusinessException("成绩已锁定，无法申请修改。如需修改，请联系教务处解锁");
        }

        // 3. 验证申请人是否为授课教师
        List<CourseSchedule> schedules = courseScheduleMapper.selectByCourseId(score.getCourseId());
        boolean isTeacher = schedules.stream()
                .anyMatch(s -> s.getTeacherId().equals(request.getApplicantId()));
        
        if (!isTeacher) {
            throw new BusinessException("无权修改该成绩，只有授课教师可以申请");
        }

        // 4. 检查是否有待审批的申请
        int pendingCount = requestMapper.countPendingByScoreId(request.getScoreId());
        if (pendingCount > 0) {
            throw new BusinessException("该成绩已有待审批的修改申请，请勿重复提交");
        }

        // 5. 填充申请信息
        request.setRequestNo(generateRequestNo());
        request.setOldScore(score.getTotalScore());
        request.setStudentId(score.getStudentId());
        request.setCourseId(score.getCourseId());
        request.setStatus(0);  // 待审批
        request.setApprovalLevel(0);  // 待系主任审批
        request.setRequestTime(LocalDateTime.now());

        // 6. 保存申请
        requestMapper.insert(request);

        log.info("成绩修改申请创建成功，申请编号: {}", request.getRequestNo());
        return request;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(Long requestId, Long approverId, String approvalComment, 
                       boolean approved, Integer approvalLevel) {
        log.info("审批成绩修改申请，申请ID: {}, 审批人ID: {}, 审批级别: {}, 审批结果: {}", 
                requestId, approverId, approvalLevel, approved);

        // 1. 查询申请记录
        ScoreModificationRequest request = requestMapper.selectById(requestId);
        if (request == null) {
            throw new BusinessException("申请记录不存在");
        }

        // 2. 检查状态
        if (request.getStatus() != 0) {
            throw new BusinessException("该申请已审批，不能重复审批");
        }

        // 3. 如果拒绝，直接结束流程
        if (!approved) {
            request.setStatus(2);  // 已拒绝
            request.setCompletedTime(LocalDateTime.now());
            requestMapper.updateById(request);
            log.info("申请已拒绝，申请ID: {}", requestId);
            return;
        }

        // 4. 如果通过
        if (approvalLevel == 1) {
            // 系主任审批通过，流转到教务处
            request.setApprovalLevel(1);  // 待教务处审批
            requestMapper.updateById(request);
            log.info("系主任审批通过，流转到教务处，申请ID: {}", requestId);
            
        } else if (approvalLevel == 2) {
            // 教务处审批通过，自动修改成绩
            Score score = scoreMapper.selectById(request.getScoreId());
            if (score != null) {
                score.setTotalScore(request.getNewScore());
                scoreMapper.updateById(score);
                log.info("成绩已自动修改，成绩ID: {}, 原成绩: {}, 新成绩: {}", 
                        score.getId(), request.getOldScore(), request.getNewScore());
            }

            request.setStatus(1);  // 已通过
            request.setApprovalLevel(2);  // 已完成
            request.setCompletedTime(LocalDateTime.now());
            requestMapper.updateById(request);
            log.info("教务处审批通过，流程结束，申请ID: {}", requestId);
        }
    }

    @Override
    public List<ScoreModificationRequest> queryMyRequests(Long applicantId) {
        return requestMapper.selectByApplicantId(applicantId);
    }

    @Override
    public List<ScoreModificationRequest> queryPendingApprovals(Long approverId, Integer approvalLevel) {
        log.info("查询审批人待办事项，approverId: {}, approvalLevel: {}", approverId, approvalLevel);

        // 1. 参数验证
        if (approverId == null || approverId <= 0) {
            throw new BusinessException(ErrorCode.INVALID_PARAM, "审批人ID不能为空");
        }
        if (approvalLevel == null || approvalLevel < 1 || approvalLevel > 2) {
            throw new BusinessException(ErrorCode.INVALID_PARAM, "审批级别必须是1(系主任)或2(教务处)");
        }

        // 2. 转换审批级别：前端传递 1=系主任/2=教务处，数据库存储 0=待系主任/1=待教务处
        Integer dbApprovalLevel = approvalLevel - 1;

        // 3. 查询审批人配置，获取权限范围
        List<ApproverConfig> configs = approverConfigMapper.selectByUserIdAndLevel(approverId, approvalLevel);
        if (configs == null || configs.isEmpty()) {
            log.warn("审批人{}没有配置审批权限，级别: {}", approverId, approvalLevel);
            return List.of(); // 返回空列表
        }

        // 4. 查询所有待审批的申请
        List<ScoreModificationRequest> allRequests = requestMapper.selectPendingByLevel(dbApprovalLevel);

        // 5. 根据审批人权限范围过滤申请
        List<ScoreModificationRequest> filteredRequests = filterRequestsByApproverScope(allRequests, configs);

        log.info("查询到{}条待审批申请（过滤前{}条）", filteredRequests.size(), allRequests.size());
        return filteredRequests;
    }

    /**
     * 根据审批人权限范围过滤申请
     *
     * @param requests 所有待审批申请
     * @param configs 审批人配置列表
     * @return 过滤后的申请列表
     * @description 这个方法就像个"申请筛选器"，只留下审批人有权限看的申请！🔍
     */
    private List<ScoreModificationRequest> filterRequestsByApproverScope(
            List<ScoreModificationRequest> requests,
            List<ApproverConfig> configs) {

        // 1. 检查是否有ALL权限（全局权限）
        boolean hasAllPermission = configs.stream()
                .anyMatch(config -> "ALL".equals(config.getScopeType()));

        if (hasAllPermission) {
            log.debug("✅ 审批人拥有ALL权限，返回所有{}条申请", requests.size());
            return requests;
        }

        // 2. 收集所有允许的部门ID和专业ID
        List<Long> allowedDepartmentIds = configs.stream()
                .filter(config -> "DEPARTMENT".equals(config.getScopeType()))
                .map(ApproverConfig::getScopeValue)
                .map(Long::parseLong)
                .toList();

        List<Long> allowedMajorIds = configs.stream()
                .filter(config -> "MAJOR".equals(config.getScopeType()))
                .map(ApproverConfig::getScopeValue)
                .map(Long::parseLong)
                .toList();

        log.debug("🔍 审批人权限范围 - 部门ID: {}, 专业ID: {}", allowedDepartmentIds, allowedMajorIds);

        // 3. 如果没有任何权限配置，返回空列表
        if (allowedDepartmentIds.isEmpty() && allowedMajorIds.isEmpty()) {
            log.warn("⚠️ 审批人没有配置任何部门或专业权限，返回空列表");
            return List.of();
        }

        // 4. 过滤申请：根据学生的部门/专业信息
        List<ScoreModificationRequest> filteredRequests = requests.stream()
                .filter(request -> {
                    try {
                        // 4.1 查询学生档案
                        StudentProfile studentProfile = studentProfileMapper.selectByStudentId(request.getStudentId());
                        if (studentProfile == null) {
                            log.warn("⚠️ 学生档案不存在，studentId: {}", request.getStudentId());
                            return false;
                        }

                        // 4.2 检查专业权限
                        if (!allowedMajorIds.isEmpty()) {
                            Long studentMajorId = studentProfile.getMajorId();
                            if (studentMajorId != null && allowedMajorIds.contains(studentMajorId)) {
                                log.debug("✅ 学生专业匹配，studentId: {}, majorId: {}", request.getStudentId(), studentMajorId);
                                return true;
                            }
                        }

                        // 4.3 检查部门权限（通过专业的departmentId）
                        if (!allowedDepartmentIds.isEmpty()) {
                            Long studentMajorId = studentProfile.getMajorId();
                            if (studentMajorId != null) {
                                Major major = majorMapper.selectById(studentMajorId);
                                if (major != null && major.getDepartmentId() != null) {
                                    if (allowedDepartmentIds.contains(major.getDepartmentId())) {
                                        log.debug("✅ 学生部门匹配，studentId: {}, departmentId: {}",
                                                request.getStudentId(), major.getDepartmentId());
                                        return true;
                                    }
                                }
                            }
                        }

                        // 4.4 不匹配任何权限
                        log.debug("❌ 学生不在审批人权限范围内，studentId: {}", request.getStudentId());
                        return false;

                    } catch (Exception e) {
                        log.error("❌ 过滤申请时发生异常，requestId: {}", request.getId(), e);
                        return false;
                    }
                })
                .toList();

        log.info("✅ 过滤完成，原始{}条申请，过滤后{}条申请", requests.size(), filteredRequests.size());
        return filteredRequests;
    }

    @Override
    public ScoreModificationRequest queryRequestDetail(Long requestId) {
        return requestMapper.selectById(requestId);
    }

    /**
     * 生成申请编号
     * 格式：SM{yyyyMMdd}{4位序号}
     */
    private String generateRequestNo() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String sequence = String.format("%04d", (int) (Math.random() * 10000));
        return "SM" + date + sequence;
    }
}
