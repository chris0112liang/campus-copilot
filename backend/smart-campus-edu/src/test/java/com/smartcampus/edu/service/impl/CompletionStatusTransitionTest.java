package com.smartcampus.edu.service.impl;
import com.smartcampus.edu.BaseTest;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.edu.entity.StudentProfile;
import com.smartcampus.edu.entity.StudentStatusChangeRecord;
import com.smartcampus.edu.enums.StatusTransitionRule;
import com.smartcampus.edu.enums.StudentStatusEnum;
import com.smartcampus.edu.mapper.StudentProfileMapper;
import com.smartcampus.edu.mapper.StudentStatusChangeRecordMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 肄业状态流转测试类（TDD）
 *
 * @author BaSui
 * @date 2025-10-17
 * @description TDD - 测试肄业状态流转规则
 */
@DisplayName("肄业状态流转规则测试（TDD）")
class CompletionStatusTransitionTest extends BaseTest {

    @Mock
    private StudentProfileMapper profileMapper;

    @Mock
    private StudentStatusChangeRecordMapper changeRecordMapper;

    @InjectMocks
    private StudentStatusServiceImpl studentStatusService;

    @BeforeEach
    public void setUp() {
        super.setUp();
        
        // 注入空的PreconditionChecker列表（避免NPE）
        try {
            var field = StudentStatusServiceImpl.class.getDeclaredField("preconditionCheckers");
            field.setAccessible(true);
            field.set(studentStatusService, Collections.emptyList());
        } catch (Exception e) {
            // Ignore
        }
    }

    // ========== TDD测试用例：肄业状态流转规则 ==========

    @Test
    @DisplayName("TDD-01: 在读→肄业（需审批+学分检查）")
    void testEnrollToCompletion_ShouldPass() {
        // Given: 学生当前状态为"在读"，学分达到肄业要求（>=总学分的60%）
        Long studentId = 1L;
        StudentProfile profile = new StudentProfile();
        profile.setStudentId(studentId);
        profile.setStudentNo("2024001");
        profile.setStatus(StudentStatusEnum.ENROLLED.getCode());  // 在读
        profile.setMajorId(1L);
        profile.setMajorName("计算机科学与技术");

        when(profileMapper.selectByStudentId(studentId)).thenReturn(profile);
        when(changeRecordMapper.countPendingByStudentId(studentId)).thenReturn(0);
        when(changeRecordMapper.insert(any(StudentStatusChangeRecord.class))).thenReturn(1);

        // When: 申请肄业
        StudentStatusChangeRecord record = new StudentStatusChangeRecord();
        record.setStudentId(studentId);
        record.setNewStatus(StudentStatusEnum.COMPLETION.getCode());  // 肄业
        record.setReason("已修满120学分，但未达到毕业要求，申请肄业");
        record.setOperatorId(1L);
        record.setOperatorName("张三");

        StudentStatusChangeRecord result = studentStatusService.requestChange(record);

        // Then: 
        //   - 状态流转验证通过
        //   - 创建待审批记录
        //   - 学生状态暂不变更
        assertNotNull(result, "申请记录不应为null");
        assertEquals(StudentStatusEnum.ENROLLED.getCode(), result.getOldStatus(), "原状态应为在读");
        assertEquals(StudentStatusEnum.COMPLETION.getCode(), result.getNewStatus(), "新状态应为肄业");
        assertEquals("ENROLL_TO_COMPLETION", result.getChangeType(), "变更类型应为ENROLL_TO_COMPLETION");
        assertEquals(0, result.getApprovalStatus(), "应为待审批状态");
        
        verify(changeRecordMapper, times(1)).insert(any(StudentStatusChangeRecord.class));
        verify(profileMapper, never()).updateById(any(StudentProfile.class));  // 状态暂不变更
    }

    @Test
    @DisplayName("TDD-02: 休学→肄业（需先复学）")
    void testLeaveToCompletion_ShouldFail() {
        // Given: 学生当前状态为"休学"
        Long studentId = 2L;
        StudentProfile profile = new StudentProfile();
        profile.setStudentId(studentId);
        profile.setStudentNo("2024002");
        profile.setStatus(StudentStatusEnum.LEAVE.getCode());  // 休学

        when(profileMapper.selectByStudentId(studentId)).thenReturn(profile);

        // When: 尝试直接申请肄业
        StudentStatusChangeRecord record = new StudentStatusChangeRecord();
        record.setStudentId(studentId);
        record.setNewStatus(StudentStatusEnum.COMPLETION.getCode());  // 肄业
        record.setReason("测试休学→肄业");

        // Then: 应抛出BusinessException，提示需要先复学
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            studentStatusService.requestChange(record);
        });
        String message = exception.getMessage();
        assertTrue(message.contains("不支持的状态流转") 
                || message.contains("休学") 
                || message.contains("肄业"),
                "异常信息应包含状态流转错误提示，实际信息: " + message);
    }

    @Test
    @DisplayName("TDD-03: 肄业状态为终态（不可再变更）")
    void testCompletionIsTerminalStatus() {
        // Given: 学生当前状态为"肄业"
        Long studentId = 3L;
        StudentProfile profile = new StudentProfile();
        profile.setStudentId(studentId);
        profile.setStudentNo("2024003");
        profile.setStatus(StudentStatusEnum.COMPLETION.getCode());  // 肄业

        when(profileMapper.selectByStudentId(studentId)).thenReturn(profile);

        // When: 尝试从肄业变更为其他状态（在读/退学/毕业）
        StudentStatusChangeRecord record = new StudentStatusChangeRecord();
        record.setStudentId(studentId);
        record.setNewStatus(StudentStatusEnum.ENROLLED.getCode());  // 在读
        record.setReason("测试肄业→在读");

        // Then: 应抛出BusinessException
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            studentStatusService.requestChange(record);
        });
        assertTrue(exception.getMessage().contains("不支持的状态流转"),
                "异常信息应包含状态流转错误提示");
    }

    @Test
    @DisplayName("TDD-04: 验证StudentStatusEnum枚举的业务规则")
    void testStudentStatusEnum_BusinessRules() {
        // 测试终态判断
        assertTrue(StudentStatusEnum.GRADUATED.isTerminalStatus(), "毕业应为终态");
        assertTrue(StudentStatusEnum.DROPOUT.isTerminalStatus(), "退学应为终态");
        assertTrue(StudentStatusEnum.COMPLETION.isTerminalStatus(), "肄业应为终态");
        assertFalse(StudentStatusEnum.ENROLLED.isTerminalStatus(), "在读不是终态");
        assertFalse(StudentStatusEnum.LEAVE.isTerminalStatus(), "休学不是终态");
        
        // 测试毕业申请资格
        assertTrue(StudentStatusEnum.ENROLLED.canApplyForGraduation(), "在读状态可以申请毕业");
        assertFalse(StudentStatusEnum.LEAVE.canApplyForGraduation(), "休学状态不能申请毕业");
        assertFalse(StudentStatusEnum.DROPOUT.canApplyForGraduation(), "退学状态不能申请毕业");
        
        // 测试肄业申请资格
        assertTrue(StudentStatusEnum.ENROLLED.canApplyForCompletion(), "在读状态可以申请肄业");
        assertFalse(StudentStatusEnum.LEAVE.canApplyForCompletion(), "休学状态不能申请肄业");
        assertFalse(StudentStatusEnum.GRADUATED.canApplyForCompletion(), "毕业状态不能申请肄业");
    }

    @Test
    @DisplayName("TDD-05: 验证StatusTransitionRule支持肄业流转")
    void testStatusTransitionRule_SupportCompletion() {
        // 测试 在读→肄业 的规则是否存在
        StatusTransitionRule rule = StatusTransitionRule.findRule(
            StudentStatusEnum.ENROLLED.getCode(), 
            StudentStatusEnum.COMPLETION.getCode()
        );
        
        assertNotNull(rule, "应存在 在读→肄业 的流转规则");
        assertEquals(StudentStatusEnum.ENROLLED.getCode(), rule.getFromStatus(), "原状态应为在读");
        assertEquals(StudentStatusEnum.COMPLETION.getCode(), rule.getToStatus(), "目标状态应为肄业");
        assertTrue(rule.isNeedApproval(), "肄业应需要审批");
        assertTrue(rule.isNeedPreconditionCheck(), "肄业应需要前置条件检查（学分）");
        
        // 测试枚举名称
        String changeType = StatusTransitionRule.getChangeType(
            StudentStatusEnum.ENROLLED.getCode(), 
            StudentStatusEnum.COMPLETION.getCode()
        );
        assertEquals("ENROLL_TO_COMPLETION", changeType, "变更类型应为ENROLL_TO_COMPLETION");
    }

    @Test
    @DisplayName("TDD-06: 肄业状态码验证")
    void testCompletionStatusCode() {
        // 验证StudentStatusEnum.COMPLETION的状态码为5
        assertEquals(5, StudentStatusEnum.COMPLETION.getCode(), "肄业状态码应为5");
        
        // 验证fromCode方法
        StudentStatusEnum status = StudentStatusEnum.fromCode(5);
        assertNotNull(status, "状态码5应对应肄业状态");
        assertEquals(StudentStatusEnum.COMPLETION, status, "状态码5应解析为COMPLETION");
        
        // 验证isValidCode方法
        assertTrue(StudentStatusEnum.isValidCode(5), "状态码5应为合法状态码");
        assertFalse(StudentStatusEnum.isValidCode(99), "状态码99应为非法状态码");
    }
}
