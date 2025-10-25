package com.smartcampus.edu.service.impl;

import com.smartcampus.edu.enums.StatusTransitionRule;
import com.smartcampus.edu.service.GraduationAuditService;
import com.smartcampus.edu.service.PreconditionChecker;
import com.smartcampus.edu.vo.GraduationAuditVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 毕业前置条件检查器
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 检查学生是否满足毕业条件（学分审核）
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class GraduationPreconditionChecker implements PreconditionChecker {

    private final GraduationAuditService graduationAuditService;

    @Override
    public String check(Long studentId, StatusTransitionRule rule) {
        if (!supports(rule)) {
            return null;  // 不需要检查
        }

        log.info("检查毕业前置条件，学生ID: {}", studentId);

        try {
            // 执行毕业资格审查
            GraduationAuditVO audit = graduationAuditService.auditGraduation(studentId);

            // 检查是否合格（auditResult: 0-不通过，1-通过）
            if (audit.getAuditResult() != 1) {
                // 不合格，返回审核意见
                String comment = audit.getAuditComment();
                if (comment != null && !comment.isEmpty()) {
                    return comment;
                }
                
                // 如果没有审核意见，从检查项中提取失败原因
                if (audit.getCheckItems() != null && !audit.getCheckItems().isEmpty()) {
                    StringBuilder failedItems = new StringBuilder("毕业条件不满足：");
                    for (GraduationAuditVO.CheckItem item : audit.getCheckItems()) {
                        if (!item.getPassed()) {
                            failedItems.append(item.getName())
                                      .append("(")
                                      .append(item.getDetail())
                                      .append(")；");
                        }
                    }
                    return failedItems.toString();
                }
                
                return "学分不足，不满足毕业条件";
            }

            log.info("毕业前置条件检查通过，学生ID: {}", studentId);
            return null;  // 检查通过

        } catch (Exception e) {
            log.error("毕业前置条件检查失败，学生ID: {}", studentId, e);
            return "毕业资格审查失败: " + e.getMessage();
        }
    }

    @Override
    public boolean supports(StatusTransitionRule rule) {
        return rule == StatusTransitionRule.ENROLL_TO_GRADUATE;
    }
}
