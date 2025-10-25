package com.smartcampus.edu.service.impl;
import com.smartcampus.edu.BaseTest;

import com.smartcampus.edu.entity.StudentStatusChangeRecord;
import com.smartcampus.edu.enums.StatusTransitionRule;
import com.smartcampus.edu.gateway.FinanceDebtGateway;
import com.smartcampus.edu.mapper.StudentStatusChangeRecordMapper;
import com.smartcampus.edu.service.GraduationAuditService;
import com.smartcampus.edu.vo.GraduationAuditVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

/**
 * 前置条件检查器测试类（TDD）
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 测试驱动开发 - 前置条件检查逻辑
 */
@DisplayName("前置条件检查测试（TDD）")
class PreconditionCheckerTest extends BaseTest {

    @Mock
    private GraduationAuditService graduationAuditService;

    @Mock
    private StudentStatusChangeRecordMapper changeRecordMapper;

    @InjectMocks
    private GraduationPreconditionChecker graduationChecker;

    @InjectMocks
    private FinancePreconditionChecker financeChecker;

    @InjectMocks
    private LeaveStudyPreconditionChecker leaveStudyChecker;

    private FinanceDebtGateway financeDebtGateway;

    @BeforeEach
    public void setUp() {
        super.setUp();
        financeDebtGateway = org.mockito.Mockito.mock(FinanceDebtGateway.class);
        financeChecker = new FinancePreconditionChecker(financeDebtGateway);
    }

    // ========== 毕业条件检查（4个测试） ==========

    @Test
    @DisplayName("16. 毕业条件检查：学分达标")
    void testGraduationPrecondition_CreditsQualified() {
        // Given: 学生总学分120，必修学分80，均达标
        Long studentId = 16L;
        GraduationAuditVO audit = new GraduationAuditVO();
        audit.setAuditResult(1);  // 1-通过

        when(graduationAuditService.auditGraduation(studentId)).thenReturn(audit);

        // When: 检查毕业条件
        String result = graduationChecker.check(studentId, StatusTransitionRule.ENROLL_TO_GRADUATE);

        // Then: 检查通过
        assertNull(result);
    }

    @Test
    @DisplayName("17. 毕业条件检查：总学分不足")
    void testGraduationPrecondition_TotalCreditsInsufficient() {
        // Given: 学生总学分100，要求120
        Long studentId = 17L;
        GraduationAuditVO audit = new GraduationAuditVO();
        audit.setAuditResult(0);  // 0-不通过
        audit.setAuditComment("总学分不足，当前: 100.0，要求: 120.0");

        when(graduationAuditService.auditGraduation(studentId)).thenReturn(audit);

        // When: 检查毕业条件
        String result = graduationChecker.check(studentId, StatusTransitionRule.ENROLL_TO_GRADUATE);

        // Then: 返回错误信息
        assertNotNull(result);
        assertTrue(result.contains("总学分不足"));
    }

    @Test
    @DisplayName("18. 毕业条件检查：必修学分不足")
    void testGraduationPrecondition_RequiredCreditsInsufficient() {
        // Given: 学生必修学分70，要求80
        Long studentId = 18L;
        GraduationAuditVO audit = new GraduationAuditVO();
        audit.setAuditResult(0);  // 0-不通过
        
        // 使用检查项详细说明失败原因
        List<GraduationAuditVO.CheckItem> checkItems = new ArrayList<>();
        GraduationAuditVO.CheckItem item1 = new GraduationAuditVO.CheckItem();
        item1.setName("必修学分");
        item1.setPassed(false);
        item1.setDetail("当前: 70.0，要求: 80.0");
        checkItems.add(item1);
        
        audit.setCheckItems(checkItems);

        when(graduationAuditService.auditGraduation(studentId)).thenReturn(audit);

        // When: 检查毕业条件
        String result = graduationChecker.check(studentId, StatusTransitionRule.ENROLL_TO_GRADUATE);

        // Then: 返回错误信息
        assertNotNull(result);
        assertTrue(result.contains("必修学分") || result.contains("70.0"));
    }

    @Test
    @DisplayName("19. 毕业条件检查：有欠费")
    void testGraduationPrecondition_HasDebt() {
        // Given: 学生学分达标，但有欠费5000元（学生ID=100模拟有欠费）
        Long studentId = 100L;
        when(financeDebtGateway.hasUnpaidFees(studentId)).thenReturn(true);
        when(financeDebtGateway.getTotalUnpaidAmount(studentId)).thenReturn(new BigDecimal("5000"));
        when(financeDebtGateway.getOverdueCount(studentId)).thenReturn(0);

        // When: 检查毕业的财务条件
        String result = financeChecker.check(studentId, StatusTransitionRule.ENROLL_TO_GRADUATE);

        // Then: 返回欠费提示
        assertNotNull(result);
        assertTrue(result.contains("欠费"));
    }

    // ========== 退学条件检查（2个测试） ==========

    @Test
    @DisplayName("20. 退学条件检查：有欠费")
    void testDropPrecondition_HasDebt() {
        // Given: 学生有欠费（学生ID=100模拟有欠费）
        Long studentId = 100L;
        when(financeDebtGateway.hasUnpaidFees(studentId)).thenReturn(true);
        when(financeDebtGateway.getTotalUnpaidAmount(studentId)).thenReturn(new BigDecimal("5000"));
        when(financeDebtGateway.getOverdueCount(studentId)).thenReturn(0);

        // When: 检查退学条件（需财务清算）
        String result = financeChecker.check(studentId, StatusTransitionRule.ENROLL_TO_DROP);

        // Then: 返回欠费提示
        assertNotNull(result);
        assertTrue(result.contains("欠费"));
    }

    @Test
    @DisplayName("21. 退学条件检查：财务已清算")
    void testDropPrecondition_FinanceCleared() {
        // Given: 学生无欠费
        Long studentId = 21L;
        when(financeDebtGateway.hasUnpaidFees(studentId)).thenReturn(false);

        // When: 检查退学条件
        String result = financeChecker.check(studentId, StatusTransitionRule.ENROLL_TO_DROP);

        // Then: 检查通过
        assertNull(result);
    }

    // ========== 复学条件检查（2个测试） ==========

    @Test
    @DisplayName("22. 复学条件检查：休学时长未超2年")
    void testResumeStudyPrecondition_LeaveTimeValid() {
        // Given: 学生休学1年（12个月）
        Long studentId = 22L;
        
        StudentStatusChangeRecord leaveRecord = new StudentStatusChangeRecord();
        leaveRecord.setChangeType("ENROLL_TO_LEAVE");
        leaveRecord.setApprovalStatus(1);  // 已通过
        leaveRecord.setEffectiveTime(LocalDateTime.now().minusMonths(12));  // 12个月前
        
        List<StudentStatusChangeRecord> records = new ArrayList<>();
        records.add(leaveRecord);

        when(changeRecordMapper.findByStudentId(studentId)).thenReturn(records);

        // When: 检查复学条件
        String result = leaveStudyChecker.check(studentId, StatusTransitionRule.LEAVE_TO_ENROLL);

        // Then: 检查通过
        assertNull(result);
    }

    @Test
    @DisplayName("23. 复学条件检查：休学时长超2年")
    void testResumeStudyPrecondition_LeaveTimeExceeded() {
        // Given: 学生休学2年零1个月（25个月）
        Long studentId = 23L;
        
        StudentStatusChangeRecord leaveRecord = new StudentStatusChangeRecord();
        leaveRecord.setChangeType("ENROLL_TO_LEAVE");
        leaveRecord.setApprovalStatus(1);  // 已通过
        leaveRecord.setEffectiveTime(LocalDateTime.now().minusMonths(25));  // 25个月前
        
        List<StudentStatusChangeRecord> records = new ArrayList<>();
        records.add(leaveRecord);

        when(changeRecordMapper.findByStudentId(studentId)).thenReturn(records);

        // When: 检查复学条件
        String result = leaveStudyChecker.check(studentId, StatusTransitionRule.LEAVE_TO_ENROLL);

        // Then: 返回错误信息
        assertNotNull(result);
        assertTrue(result.contains("休学时长已超过") || result.contains("24"));
    }

    // ========== 休学条件检查（2个测试） ==========

    @Test
    @DisplayName("24. 休学条件检查：无附件")
    void testLeaveStudyPrecondition_NoAttachment() {
        // Given: 学生申请休学，但未上传证明材料
        String attachmentUrl = "";

        // When: 检查休学条件
        String result = LeaveStudyPreconditionChecker.checkLeaveAttachment(attachmentUrl);

        // Then: 返回错误信息
        assertNotNull(result);
        assertTrue(result.contains("证明材料"));
    }

    @Test
    @DisplayName("25. 休学条件检查：有附件")
    void testLeaveStudyPrecondition_HasAttachment() {
        // Given: 学生申请休学，已上传证明材料
        String attachmentUrl = "/files/medical-certificate.pdf";

        // When: 检查休学条件
        String result = LeaveStudyPreconditionChecker.checkLeaveAttachment(attachmentUrl);

        // Then: 检查通过
        assertNull(result);
    }

    // ========== 规则匹配测试（额外验证） ==========

    @Test
    @DisplayName("26. 验证检查器支持的规则")
    void testCheckerSupports() {
        // 毕业检查器
        assertTrue(graduationChecker.supports(StatusTransitionRule.ENROLL_TO_GRADUATE));
        assertFalse(graduationChecker.supports(StatusTransitionRule.ENROLL_TO_LEAVE));

        // 财务检查器
        assertTrue(financeChecker.supports(StatusTransitionRule.ENROLL_TO_DROP));
        assertTrue(financeChecker.supports(StatusTransitionRule.LEAVE_TO_DROP));
        assertTrue(financeChecker.supports(StatusTransitionRule.ENROLL_TO_GRADUATE));
        assertFalse(financeChecker.supports(StatusTransitionRule.ENROLL_TO_LEAVE));

        // 休学/复学检查器
        assertTrue(leaveStudyChecker.supports(StatusTransitionRule.ENROLL_TO_LEAVE));
        assertTrue(leaveStudyChecker.supports(StatusTransitionRule.LEAVE_TO_ENROLL));
        assertFalse(leaveStudyChecker.supports(StatusTransitionRule.ENROLL_TO_DROP));
    }
}
