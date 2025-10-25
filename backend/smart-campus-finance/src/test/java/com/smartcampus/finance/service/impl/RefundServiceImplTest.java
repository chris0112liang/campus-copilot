package com.smartcampus.finance.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.finance.BaseTest;
import com.smartcampus.finance.dto.RefundApprovalDTO;
import com.smartcampus.finance.dto.RefundRequestDTO;
import com.smartcampus.finance.entity.PaymentRecord;
import com.smartcampus.finance.entity.Refund;
import com.smartcampus.finance.entity.StudentFee;
import com.smartcampus.finance.enums.RefundReason;
import com.smartcampus.finance.enums.RefundStatus;
import com.smartcampus.finance.mapper.PaymentRecordMapper;
import com.smartcampus.finance.mapper.RefundMapper;
import com.smartcampus.finance.mapper.StudentFeeMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 退费服务测试类
 * TDD开发 - 测试优先
 *
 * @author BaSui
 * @date 2025-10-17
 */
@DisplayName("退费服务测试")
class RefundServiceImplTest extends BaseTest {

    @InjectMocks
    private RefundServiceImpl refundService;

    @Mock
    private RefundMapper refundMapper;

    @Mock
    private StudentFeeMapper studentFeeMapper;

    @Mock
    private PaymentRecordMapper paymentRecordMapper;

    @Test
    @DisplayName("申请退费-退学退费-成功")
    void testApplyRefund_WithdrawFromSchool_Success() {
        // Given: 准备测试数据
        RefundRequestDTO request = new RefundRequestDTO();
        request.setStudentId(1001L);
        request.setStudentName("张三");
        request.setStudentNo("2024001");
        request.setRefundReason(RefundReason.WITHDRAW_FROM_SCHOOL.getCode());
        request.setRefundAmount(new BigDecimal("5000.00"));
        request.setApplyRemark("退学申请已批准，申请全额退费");

        // Mock: 学生账单存在且已缴费
        StudentFee studentFee = new StudentFee();
        studentFee.setId(1L);
        studentFee.setStudentId(1001L);
        studentFee.setTotalAmount(new BigDecimal("10000.00"));
        studentFee.setPaidAmount(new BigDecimal("10000.00"));
        studentFee.setPaymentStatus(2); // 已缴清
        when(studentFeeMapper.selectList(any())).thenReturn(Arrays.asList(studentFee));

        // Mock: 缴费记录存在
        PaymentRecord payment = new PaymentRecord();
        payment.setId(1L);
        payment.setPaymentAmount(new BigDecimal("10000.00"));
        when(paymentRecordMapper.selectList(any())).thenReturn(Arrays.asList(payment));

        when(refundMapper.insert(any(Refund.class))).thenReturn(1);

        // When: 申请退费
        Refund refund = refundService.applyRefund(request);

        // Then: 验证结果
        assertThat(refund).isNotNull();
        assertThat(refund.getRefundNo()).startsWith("REFUND");
        assertThat(refund.getStudentId()).isEqualTo(1001L);
        assertThat(refund.getRefundAmount()).isEqualByComparingTo(new BigDecimal("5000.00"));
        assertThat(refund.getRefundStatus()).isEqualTo(RefundStatus.PENDING.getCode());
        
        verify(refundMapper, times(1)).insert(any(Refund.class));
    }

    @Test
    @DisplayName("申请退费-休学退费-成功")
    void testApplyRefund_SuspensionOfStudy_Success() {
        // Given
        RefundRequestDTO request = new RefundRequestDTO();
        request.setStudentId(1002L);
        request.setStudentName("李四");
        request.setStudentNo("2024002");
        request.setRefundReason(RefundReason.SUSPENSION_OF_STUDY.getCode());
        request.setRefundAmount(new BigDecimal("3000.00"));
        request.setApplyRemark("休学一年，申请部分退费");

        StudentFee studentFee = new StudentFee();
        studentFee.setId(2L);
        studentFee.setStudentId(1002L);
        studentFee.setPaidAmount(new BigDecimal("8000.00"));
        when(studentFeeMapper.selectList(any())).thenReturn(Arrays.asList(studentFee));

        PaymentRecord payment = new PaymentRecord();
        payment.setId(2L);
        payment.setPaymentAmount(new BigDecimal("8000.00"));
        when(paymentRecordMapper.selectList(any())).thenReturn(Arrays.asList(payment));

        when(refundMapper.insert(any(Refund.class))).thenReturn(1);

        // When
        Refund refund = refundService.applyRefund(request);

        // Then
        assertThat(refund).isNotNull();
        assertThat(refund.getRefundReason()).isEqualTo(RefundReason.SUSPENSION_OF_STUDY.getCode());
        assertThat(refund.getRefundAmount()).isEqualByComparingTo(new BigDecimal("3000.00"));
    }

    @Test
    @DisplayName("申请退费-失败-退费金额超过已缴金额")
    void testApplyRefund_Fail_ExceedPaidAmount() {
        // Given
        RefundRequestDTO request = new RefundRequestDTO();
        request.setStudentId(1003L);
        request.setRefundAmount(new BigDecimal("15000.00"));
        request.setRefundReason(RefundReason.WITHDRAW_FROM_SCHOOL.getCode());

        StudentFee studentFee = new StudentFee();
        studentFee.setPaidAmount(new BigDecimal("10000.00"));
        when(studentFeeMapper.selectList(any())).thenReturn(Arrays.asList(studentFee));

        // When & Then
        assertThatThrownBy(() -> refundService.applyRefund(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("退费金额不能超过已缴金额");
    }

    @Test
    @DisplayName("申请退费-失败-未找到缴费记录")
    void testApplyRefund_Fail_NoPaidRecord() {
        // Given
        RefundRequestDTO request = new RefundRequestDTO();
        request.setStudentId(1004L);
        request.setRefundAmount(new BigDecimal("5000.00"));

        when(studentFeeMapper.selectList(any())).thenReturn(Arrays.asList());

        // When & Then
        assertThatThrownBy(() -> refundService.applyRefund(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("未找到该学生的缴费记录");
    }

    @Test
    @DisplayName("审批退费-通过")
    void testApproveRefund_Approve_Success() {
        // Given
        RefundApprovalDTO approval = new RefundApprovalDTO();
        approval.setRefundId(1L);
        approval.setApprovalStatus(RefundStatus.APPROVED.getCode());
        approval.setApprovalRemark("退学手续齐全，同意退费");
        approval.setApproverId(2001L);
        approval.setApproverName("财务主管");

        Refund refund = new Refund();
        refund.setId(1L);
        refund.setRefundStatus(RefundStatus.PENDING.getCode());
        refund.setRefundAmount(new BigDecimal("5000.00"));
        refund.setStudentId(1001L);
        when(refundMapper.selectById(1L)).thenReturn(refund);
        when(refundMapper.updateById(any(Refund.class))).thenReturn(1);

        // When
        boolean result = refundService.approveRefund(approval);

        // Then
        assertThat(result).isTrue();
        verify(refundMapper, times(1)).updateById(any(Refund.class));
    }

    @Test
    @DisplayName("审批退费-拒绝")
    void testApproveRefund_Reject_Success() {
        // Given
        RefundApprovalDTO approval = new RefundApprovalDTO();
        approval.setRefundId(2L);
        approval.setApprovalStatus(RefundStatus.REJECTED.getCode());
        approval.setApprovalRemark("退学手续不全，暂不予退费");
        approval.setApproverId(2001L);

        Refund refund = new Refund();
        refund.setId(2L);
        refund.setRefundStatus(RefundStatus.PENDING.getCode());
        when(refundMapper.selectById(2L)).thenReturn(refund);
        when(refundMapper.updateById(any(Refund.class))).thenReturn(1);

        // When
        boolean result = refundService.approveRefund(approval);

        // Then
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("审批退费-失败-退费单不存在")
    void testApproveRefund_Fail_RefundNotExist() {
        // Given
        RefundApprovalDTO approval = new RefundApprovalDTO();
        approval.setRefundId(999L);
        approval.setApprovalStatus(RefundStatus.APPROVED.getCode());

        when(refundMapper.selectById(999L)).thenReturn(null);

        // When & Then
        assertThatThrownBy(() -> refundService.approveRefund(approval))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("退费单不存在");
    }

    @Test
    @DisplayName("审批退费-失败-已审批的退费单不能重复审批")
    void testApproveRefund_Fail_AlreadyApproved() {
        // Given
        RefundApprovalDTO approval = new RefundApprovalDTO();
        approval.setRefundId(3L);
        approval.setApprovalStatus(RefundStatus.APPROVED.getCode());

        Refund refund = new Refund();
        refund.setId(3L);
        refund.setRefundStatus(RefundStatus.APPROVED.getCode()); // 已审批
        when(refundMapper.selectById(3L)).thenReturn(refund);

        // When & Then
        assertThatThrownBy(() -> refundService.approveRefund(approval))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("该退费单已审批");
    }

    @Test
    @DisplayName("执行退费-成功")
    void testExecuteRefund_Success() {
        // Given
        Long refundId = 1L;
        Refund refund = new Refund();
        refund.setId(refundId);
        refund.setRefundStatus(RefundStatus.APPROVED.getCode());
        refund.setRefundAmount(new BigDecimal("5000.00"));
        refund.setStudentId(1001L);
        refund.setFeeId(1L);
        when(refundMapper.selectById(refundId)).thenReturn(refund);
        when(refundMapper.updateById(any(Refund.class))).thenReturn(1);

        StudentFee studentFee = new StudentFee();
        studentFee.setId(1L);
        studentFee.setPaidAmount(new BigDecimal("10000.00"));
        studentFee.setTotalAmount(new BigDecimal("15000.00")); // 设置总金额，避免 NullPointerException
        when(studentFeeMapper.selectById(1L)).thenReturn(studentFee);
        when(studentFeeMapper.updateById(any(StudentFee.class))).thenReturn(1);

        // When
        boolean result = refundService.executeRefund(refundId, 2002L, "财务出纳");

        // Then
        assertThat(result).isTrue();
        verify(refundMapper, times(1)).updateById(any(Refund.class));
        verify(studentFeeMapper, times(1)).updateById(any(StudentFee.class));
    }

    @Test
    @DisplayName("执行退费-失败-未审批的退费单不能执行")
    void testExecuteRefund_Fail_NotApproved() {
        // Given
        Long refundId = 4L;
        Refund refund = new Refund();
        refund.setId(refundId);
        refund.setRefundStatus(RefundStatus.PENDING.getCode()); // 待审批
        when(refundMapper.selectById(refundId)).thenReturn(refund);

        // When & Then
        assertThatThrownBy(() -> refundService.executeRefund(refundId, 2002L, "财务出纳"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("只有审批通过的退费单才能执行退费");
    }

    @Test
    @DisplayName("查询退费列表-分页")
    void testGetRefundPage() {
        // Given
        Page<Refund> page = new Page<>(1, 10);
        when(refundMapper.selectPage(any(), any())).thenReturn(page);

        // When
        Page<Refund> result = refundService.getRefundPage(1, 10, null, null, null);

        // Then
        assertThat(result).isNotNull();
        verify(refundMapper, times(1)).selectPage(any(), any());
    }

    @Test
    @DisplayName("查询退费详情")
    void testGetRefundById() {
        // Given
        Long refundId = 1L;
        Refund refund = new Refund();
        refund.setId(refundId);
        refund.setRefundNo("REFUND20250117000001");
        when(refundMapper.selectById(refundId)).thenReturn(refund);

        // When
        Refund result = refundService.getRefundById(refundId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getRefundNo()).isEqualTo("REFUND20250117000001");
    }

    @Test
    @DisplayName("查询学生的退费记录")
    void testGetRefundsByStudentId() {
        // Given
        Long studentId = 1001L;
        when(refundMapper.selectList(any())).thenReturn(Arrays.asList(new Refund(), new Refund()));

        // When
        var result = refundService.getRefundsByStudentId(studentId);

        // Then
        assertThat(result).hasSize(2);
        verify(refundMapper, times(1)).selectList(any());
    }

    @Test
    @DisplayName("生成退费编号-格式正确")
    void testGenerateRefundNo() {
        // Given
        when(refundMapper.selectCount(any())).thenReturn(5L);

        // When
        String refundNo = refundService.generateRefundNo();

        // Then
        assertThat(refundNo).startsWith("REFUND");
        assertThat(refundNo).hasSize(20); // REFUND + 8位日期 + 6位序号
    }

    @Test
    @DisplayName("计算退费金额-退学全额退费")
    void testCalculateRefundAmount_WithdrawFromSchool() {
        // Given
        StudentFee studentFee = new StudentFee();
        studentFee.setPaidAmount(new BigDecimal("10000.00"));
        studentFee.setAcademicYear("2024-2025");
        studentFee.setSemester(1);

        // When: ✅ 使用学期内的固定日期（2024-10-01），而不是 LocalDate.now()
        // 学期: 2024-09-01 到 2025-01-29 (150天)
        // 退费日期: 2024-10-01 (学期开始后30天，已使用20%)
        LocalDate refundDate = LocalDate.of(2024, 10, 1);
        BigDecimal refundAmount = refundService.calculateRefundAmount(
                studentFee, RefundReason.WITHDRAW_FROM_SCHOOL.getCode(), refundDate);

        // Then: 退学退费按时间比例计算（已使用30天/150天=20%，应退80%）
        assertThat(refundAmount).isGreaterThan(BigDecimal.ZERO);
        assertThat(refundAmount).isLessThanOrEqualTo(new BigDecimal("10000.00"));
        // 期望退费约 10000 * 80% = 8000
        assertThat(refundAmount).isGreaterThan(new BigDecimal("7000.00"));
    }

    @Test
    @DisplayName("计算退费金额-休学按比例退费")
    void testCalculateRefundAmount_SuspensionOfStudy() {
        // Given
        StudentFee studentFee = new StudentFee();
        studentFee.setPaidAmount(new BigDecimal("8000.00"));

        // When
        BigDecimal refundAmount = refundService.calculateRefundAmount(
                studentFee, RefundReason.SUSPENSION_OF_STUDY.getCode(), LocalDate.now());

        // Then: 休学退费按50%计算
        assertThat(refundAmount).isGreaterThan(BigDecimal.ZERO);
        assertThat(refundAmount).isLessThanOrEqualTo(new BigDecimal("8000.00"));
    }
}
