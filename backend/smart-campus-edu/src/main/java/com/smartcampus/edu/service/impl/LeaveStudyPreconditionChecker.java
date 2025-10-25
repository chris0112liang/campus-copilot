package com.smartcampus.edu.service.impl;

import com.smartcampus.edu.entity.StudentStatusChangeRecord;
import com.smartcampus.edu.enums.StatusTransitionRule;
import com.smartcampus.edu.mapper.StudentStatusChangeRecordMapper;
import com.smartcampus.edu.service.PreconditionChecker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * 休学/复学前置条件检查器
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 检查休学申请（需附件）、复学申请（休学时长验证）
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LeaveStudyPreconditionChecker implements PreconditionChecker {

    private final StudentStatusChangeRecordMapper changeRecordMapper;

    /**
     * 最大休学时长（月）
     */
    private static final long MAX_LEAVE_MONTHS = 24;  // 2年

    @Override
    public String check(Long studentId, StatusTransitionRule rule) {
        if (!supports(rule)) {
            return null;  // 不需要检查
        }

        if (rule == StatusTransitionRule.LEAVE_TO_ENROLL) {
            // 复学：检查休学时长
            return checkResumeStudy(studentId);
        }

        // 其他规则暂不检查（休学申请的附件验证在Controller层）
        return null;
    }

    @Override
    public boolean supports(StatusTransitionRule rule) {
        return rule == StatusTransitionRule.ENROLL_TO_LEAVE
                || rule == StatusTransitionRule.LEAVE_TO_ENROLL;
    }

    /**
     * 检查复学条件（休学时长）
     *
     * @param studentId 学生ID
     * @return 错误信息或null
     */
    private String checkResumeStudy(Long studentId) {
        log.info("检查复学前置条件，学生ID: {}", studentId);

        // 查询最近一次休学记录
        List<StudentStatusChangeRecord> records = changeRecordMapper.findByStudentId(studentId);
        StudentStatusChangeRecord lastLeaveRecord = null;

        for (StudentStatusChangeRecord record : records) {
            if ("ENROLL_TO_LEAVE".equals(record.getChangeType())
                    && record.getApprovalStatus() == 1  // 已通过
                    && record.getEffectiveTime() != null) {
                lastLeaveRecord = record;
                break;  // 找到最近一次
            }
        }

        if (lastLeaveRecord == null) {
            log.warn("未找到休学记录，学生ID: {}", studentId);
            return "未找到有效的休学记录";
        }

        // 计算休学时长（月）
        LocalDateTime leaveTime = lastLeaveRecord.getEffectiveTime();
        long leaveMonths = ChronoUnit.MONTHS.between(leaveTime, LocalDateTime.now());

        log.info("学生休学时长: {} 个月，学生ID: {}", leaveMonths, studentId);

        if (leaveMonths > MAX_LEAVE_MONTHS) {
            return String.format("休学时长已超过%d个月（当前: %d个月），不能复学",
                    MAX_LEAVE_MONTHS, leaveMonths);
        }

        log.info("复学前置条件检查通过，学生ID: {}", studentId);
        return null;  // 检查通过
    }

    /**
     * 检查休学申请附件（在Controller层验证，此处预留）
     *
     * @param attachmentUrl 附件URL
     * @return 错误信息或null
     */
    public static String checkLeaveAttachment(String attachmentUrl) {
        if (!StringUtils.hasText(attachmentUrl)) {
            return "休学申请需要上传证明材料（如病历、休学申请书等）";
        }
        return null;
    }
}
