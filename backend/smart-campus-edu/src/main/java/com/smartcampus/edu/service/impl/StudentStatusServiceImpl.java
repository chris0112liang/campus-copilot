package com.smartcampus.edu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.edu.entity.StudentProfile;
import com.smartcampus.edu.entity.StudentStatusChangeRecord;
import com.smartcampus.edu.enums.StatusTransitionRule;
import com.smartcampus.edu.mapper.StudentProfileMapper;
import com.smartcampus.edu.mapper.StudentStatusChangeRecordMapper;
import com.smartcampus.edu.service.PreconditionChecker;
import com.smartcampus.edu.service.StudentStatusService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 学籍状态服务实现类
 *
 * @author BaSui
 * @date 2025-10-17
 * @description TDD实现 - 学籍状态机核心逻辑
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StudentStatusServiceImpl implements StudentStatusService {

    private final StudentProfileMapper profileMapper;
    private final StudentStatusChangeRecordMapper changeRecordMapper;
    private final List<PreconditionChecker> preconditionCheckers;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public StudentStatusChangeRecord requestChange(StudentStatusChangeRecord record) {
        log.info("申请状态变更，学生ID: {}, 目标状态: {}", record.getStudentId(), record.getNewStatus());

        // 1. 参数校验
        validateRequest(record);

        // 2. 查询学生档案
        StudentProfile profile = profileMapper.selectByStudentId(record.getStudentId());
        if (profile == null) {
            throw new BusinessException("学生档案不存在");
        }

        // 3. 检查是否尝试变更为相同状态
        if (profile.getStatus().equals(record.getNewStatus())) {
            throw new BusinessException("不能变更为相同状态");
        }

        // 4. 检查是否有待审批记录（防止重复提交）
        int pendingCount = changeRecordMapper.countPendingByStudentId(record.getStudentId());
        if (pendingCount > 0) {
            throw new BusinessException("已有待审批的记录，请勿重复提交");
        }

        // 5. 验证状态流转是否合法
        StatusTransitionRule rule = StatusTransitionRule.findRule(profile.getStatus(), record.getNewStatus());
        if (rule == null) {
            throw new BusinessException("不支持的状态流转：" 
                + getStatusName(profile.getStatus()) + "→" + getStatusName(record.getNewStatus()));
        }

        // 5.1 执行前置条件检查
        if (rule.isNeedPreconditionCheck()) {
            String checkResult = checkPreconditions(record.getStudentId(), rule, record.getAttachmentUrl());
            if (checkResult != null) {
                throw new BusinessException(checkResult);
            }
        }

        // 6. 填充记录信息
        record.setOldStatus(profile.getStatus());
        record.setChangeType(rule.name());
        record.setStudentNo(profile.getStudentNo());
        record.setChangeTime(LocalDateTime.now());

        // 7. 设置审批状态
        if (rule.isNeedApproval()) {
            // 需要审批
            record.setApprovalStatus(0);  // 0-待审批
        } else {
            // 无需审批（如毕业）
            record.setApprovalStatus(3);  // 3-无需审批
            record.setEffectiveTime(LocalDateTime.now());
            
            // 立即变更学生状态
            profile.setStatus(record.getNewStatus());
            profileMapper.updateById(profile);
        }

        // 8. 保存状态变更记录
        changeRecordMapper.insert(record);

        log.info("状态变更申请成功，记录ID: {}, 审批状态: {}", record.getId(), record.getApprovalStatus());
        return record;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(Long recordId, Integer approvalStatus, String approvalComment) {
        log.info("审批状态变更记录，记录ID: {}, 审批状态: {}", recordId, approvalStatus);

        // 1. 参数校验
        validateApprovalRequest(approvalStatus, approvalComment);

        // 2. 查询记录
        StudentStatusChangeRecord record = changeRecordMapper.selectById(recordId);
        if (record == null) {
            throw new BusinessException("状态变更记录不存在");
        }

        // 3. 检查是否已审批（幂等性）
        if (record.getApprovalStatus() != 0) {
            throw new BusinessException("该记录已审批，不能重复审批");
        }

        // 4. 权限验证（如果指定了审批人）
        if (record.getApproverId() != null) {
            Long currentUserId = com.smartcampus.common.util.security.SecurityUtils.getCurrentUserId();
            if (!record.getApproverId().equals(currentUserId)) {
                throw new BusinessException("无权审批该记录，请联系指定的审批人");
            }
        }

        // 5. 更新审批信息
        record.setApprovalStatus(approvalStatus);
        record.setApprovalComment(approvalComment);
        record.setApprovalTime(LocalDateTime.now());
        
        // 6. 如果审批通过，更新学生状态
        if (approvalStatus == 1) {
            // 设置生效时间
            record.setEffectiveTime(LocalDateTime.now());
            
            // 更新学生档案状态
            StudentProfile profile = profileMapper.selectByStudentId(record.getStudentId());
            if (profile != null) {
                profile.setStatus(record.getNewStatus());
                profileMapper.updateById(profile);
                log.info("学生状态已变更，学生ID: {}, 原状态: {}, 新状态: {}", 
                        record.getStudentId(), record.getOldStatus(), record.getNewStatus());
            }
        }
        
        // 7. 保存审批记录
        changeRecordMapper.updateById(record);
        
        log.info("审批完成，记录ID: {}, 审批结果: {}", recordId, 
                approvalStatus == 1 ? "通过" : "拒绝");
    }

    /**
     * 验证审批请求参数
     */
    private void validateApprovalRequest(Integer approvalStatus, String approvalComment) {
        // 审批状态只能是1（通过）或2（拒绝）
        if (approvalStatus == null || (approvalStatus != 1 && approvalStatus != 2)) {
            throw new IllegalArgumentException("审批状态值非法，只能是1（通过）或2（拒绝）");
        }
        
        // 拒绝时必须填写审批意见
        if (approvalStatus == 2 && !StringUtils.hasText(approvalComment)) {
            throw new IllegalArgumentException("拒绝时必须填写审批意见");
        }
    }

    @Override
    public List<StudentStatusChangeRecord> getRecordsByStudentId(Long studentId) {
        return changeRecordMapper.findByStudentId(studentId);
    }

    @Override
    public List<StudentStatusChangeRecord> getPendingApprovals() {
        return changeRecordMapper.findPendingApprovals();
    }

    /**
     * 参数校验
     */
    private void validateRequest(StudentStatusChangeRecord record) {
        if (record.getStudentId() == null) {
            throw new IllegalArgumentException("学生ID不能为空");
        }
        if (record.getNewStatus() == null) {
            throw new IllegalArgumentException("目标状态不能为空");
        }
        if (!StringUtils.hasText(record.getReason())) {
            throw new IllegalArgumentException("变更原因不能为空");
        }
        
        // 验证状态值是否合法（1-5：在读/休学/退学/毕业/肄业）
        if (record.getNewStatus() < 1 || record.getNewStatus() > 5) {
            throw new BusinessException("非法的状态值：" + record.getNewStatus());
        }
    }

    /**
     * 获取状态名称
     */
    private String getStatusName(Integer status) {
        return switch (status) {
            case 1 -> "在读";
            case 2 -> "休学";
            case 3 -> "退学";
            case 4 -> "毕业";
            case 5 -> "肄业";
            default -> "未知";
        };
    }

    /**
     * 执行前置条件检查
     *
     * @param studentId     学生ID
     * @param rule          流转规则
     * @param attachmentUrl 附件URL（可选）
     * @return 检查结果（通过返回null，失败返回错误信息）
     */
    private String checkPreconditions(Long studentId, StatusTransitionRule rule, String attachmentUrl) {
        log.info("执行前置条件检查，学生ID: {}, 规则: {}", studentId, rule.name());

        // 1. 特殊检查：休学申请需要附件
        if (rule == StatusTransitionRule.ENROLL_TO_LEAVE) {
            String attachmentCheck = LeaveStudyPreconditionChecker.checkLeaveAttachment(attachmentUrl);
            if (attachmentCheck != null) {
                return attachmentCheck;
            }
        }

        // 2. 执行所有支持该规则的检查器
        for (PreconditionChecker checker : preconditionCheckers) {
            if (checker.supports(rule)) {
                String result = checker.check(studentId, rule);
                if (result != null) {
                    log.warn("前置条件检查失败：{}, 学生ID: {}, 检查器: {}",
                            result, studentId, checker.getClass().getSimpleName());
                    return result;
                }
            }
        }

        log.info("前置条件检查通过，学生ID: {}", studentId);
        return null;
    }

    @Override
    public Page<StudentStatusChangeRecord> pageRecords(Long current, Long size, Long studentId, Integer approvalStatus) {
        log.info("分页查询状态变更记录，页码: {}, 大小: {}, 学生ID: {}, 审批状态: {}", 
                current, size, studentId, approvalStatus);

        // 构建查询条件
        LambdaQueryWrapper<StudentStatusChangeRecord> wrapper = new LambdaQueryWrapper<>();
        
        // 如果指定了学生ID，添加条件
        if (studentId != null) {
            wrapper.eq(StudentStatusChangeRecord::getStudentId, studentId);
        }
        
        // 如果指定了审批状态，添加条件
        if (approvalStatus != null) {
            wrapper.eq(StudentStatusChangeRecord::getApprovalStatus, approvalStatus);
        }
        
        // 按创建时间倒序排序
        wrapper.orderByDesc(StudentStatusChangeRecord::getCreateTime);

        // 执行分页查询
        Page<StudentStatusChangeRecord> page = new Page<>(current, size);
        return changeRecordMapper.selectPage(page, wrapper);
    }
}
