package com.smartcampus.finance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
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
import com.smartcampus.finance.service.RefundService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * 退费服务实现类
 * TDD开发 - 实现使测试通过
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RefundServiceImpl implements RefundService {

    private final RefundMapper refundMapper;
    private final StudentFeeMapper studentFeeMapper;
    private final PaymentRecordMapper paymentRecordMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Refund applyRefund(RefundRequestDTO request) {
        log.info("申请退费, 学生ID: {}, 退费金额: {}", request.getStudentId(), request.getRefundAmount());

        // 1. 查询学生缴费记录
        List<StudentFee> studentFees = studentFeeMapper.selectList(
                new LambdaQueryWrapper<StudentFee>()
                        .eq(StudentFee::getStudentId, request.getStudentId())
                        .orderByDesc(StudentFee::getCreateTime)
        );

        if (studentFees.isEmpty()) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "未找到该学生的缴费记录");
        }

        // 2. 计算已缴总金额
        BigDecimal totalPaidAmount = studentFees.stream()
                .map(StudentFee::getPaidAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 3. 验证退费金额
        if (request.getRefundAmount().compareTo(totalPaidAmount) > 0) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, 
                    "退费金额不能超过已缴金额，已缴总额: " + totalPaidAmount);
        }

        // 4. 查询缴费记录
        List<PaymentRecord> paymentRecords = paymentRecordMapper.selectList(
                new LambdaQueryWrapper<PaymentRecord>()
                        .eq(PaymentRecord::getStudentId, request.getStudentId())
        );

        if (paymentRecords.isEmpty()) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "未找到该学生的缴费记录");
        }

        // 5. 创建退费记录
        Refund refund = new Refund();
        refund.setRefundNo(generateRefundNo());
        refund.setStudentId(request.getStudentId());
        refund.setStudentName(request.getStudentName());
        refund.setStudentNo(request.getStudentNo());
        
        if (request.getFeeId() != null) {
            StudentFee studentFee = studentFees.stream()
                    .filter(f -> f.getId().equals(request.getFeeId()))
                    .findFirst()
                    .orElse(null);
            if (studentFee != null) {
                refund.setFeeId(studentFee.getId());
                refund.setBillNo(studentFee.getBillNo());
            }
        }
        
        refund.setRefundReason(request.getRefundReason());
        refund.setRefundAmount(request.getRefundAmount());
        refund.setApplyRemark(request.getApplyRemark());
        refund.setRefundStatus(RefundStatus.PENDING.getCode());
        refund.setApplyTime(LocalDateTime.now());
        refund.setExpectedRefundDate(request.getExpectedRefundDate());
        refund.setContactPhone(request.getContactPhone());
        refund.setBankAccount(request.getBankAccount());
        refund.setBankName(request.getBankName());
        refund.setAccountName(request.getAccountName());

        refundMapper.insert(refund);
        
        log.info("退费申请成功, 退费编号: {}", refund.getRefundNo());
        return refund;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean approveRefund(RefundApprovalDTO approval) {
        log.info("审批退费, 退费单ID: {}, 审批状态: {}", approval.getRefundId(), approval.getApprovalStatus());

        // 1. 查询退费记录
        Refund refund = refundMapper.selectById(approval.getRefundId());
        if (refund == null) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "退费单不存在");
        }

        // 2. 验证状态
        if (!refund.getRefundStatus().equals(RefundStatus.PENDING.getCode())) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "该退费单已审批，当前状态: " 
                    + RefundStatus.fromCode(refund.getRefundStatus()).getName());
        }

        // 3. 更新审批信息
        refund.setRefundStatus(approval.getApprovalStatus());
        refund.setApproverId(approval.getApproverId());
        refund.setApproverName(approval.getApproverName());
        refund.setApprovalTime(LocalDateTime.now());
        refund.setApprovalRemark(approval.getApprovalRemark());

        int result = refundMapper.updateById(refund);
        
        log.info("退费审批完成, 退费编号: {}, 审批结果: {}", 
                refund.getRefundNo(), RefundStatus.fromCode(approval.getApprovalStatus()).getName());
        
        return result > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean executeRefund(Long refundId, Long executorId, String executorName) {
        log.info("执行退费, 退费单ID: {}, 执行人: {}", refundId, executorName);

        // 1. 查询退费记录
        Refund refund = refundMapper.selectById(refundId);
        if (refund == null) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "退费单不存在");
        }

        // 2. 验证状态（只有审批通过的才能执行）
        if (!refund.getRefundStatus().equals(RefundStatus.APPROVED.getCode())) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, 
                    "只有审批通过的退费单才能执行退费，当前状态: " 
                    + RefundStatus.fromCode(refund.getRefundStatus()).getName());
        }

        // 3. 更新退费状态
        refund.setRefundStatus(RefundStatus.REFUNDED.getCode());
        refund.setExecutorId(executorId);
        refund.setExecutorName(executorName);
        refund.setRefundTime(LocalDateTime.now());

        int result = refundMapper.updateById(refund);

        // 4. 更新学生账单的已缴金额（扣减退费金额）
        if (refund.getFeeId() != null) {
            StudentFee studentFee = studentFeeMapper.selectById(refund.getFeeId());
            if (studentFee != null) {
                BigDecimal newPaidAmount = studentFee.getPaidAmount().subtract(refund.getRefundAmount());
                studentFee.setPaidAmount(newPaidAmount);
                
                // 重新计算缴费状态
                if (newPaidAmount.compareTo(BigDecimal.ZERO) == 0) {
                    studentFee.setPaymentStatus(0); // 未缴费
                } else if (newPaidAmount.compareTo(studentFee.getTotalAmount()) < 0) {
                    studentFee.setPaymentStatus(1); // 部分缴费
                } else {
                    studentFee.setPaymentStatus(2); // 已缴清
                }
                
                studentFeeMapper.updateById(studentFee);
            }
        }

        log.info("退费执行成功, 退费编号: {}, 退费金额: {}", refund.getRefundNo(), refund.getRefundAmount());
        return result > 0;
    }

    @Override
    public Page<Refund> getRefundPage(Integer current, Integer size, Long studentId, 
                                       Integer refundStatus, LocalDate startDate) {
        Page<Refund> page = new Page<>(current, size);
        
        LambdaQueryWrapper<Refund> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(studentId != null, Refund::getStudentId, studentId)
                .eq(refundStatus != null, Refund::getRefundStatus, refundStatus)
                .ge(startDate != null, Refund::getApplyTime, startDate)
                .orderByDesc(Refund::getApplyTime);
        
        return refundMapper.selectPage(page, wrapper);
    }

    @Override
    public Refund getRefundById(Long refundId) {
        return refundMapper.selectById(refundId);
    }

    @Override
    public List<Refund> getRefundsByStudentId(Long studentId) {
        return refundMapper.selectList(
                new LambdaQueryWrapper<Refund>()
                        .eq(Refund::getStudentId, studentId)
                        .orderByDesc(Refund::getApplyTime)
        );
    }

    @Override
    public String generateRefundNo() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        
        // 查询今天已有的退费单数量
        long count = refundMapper.selectCount(
                new LambdaQueryWrapper<Refund>()
                        .likeRight(Refund::getRefundNo, "REFUND" + dateStr)
        );
        
        // 生成6位序号
        String sequence = String.format("%06d", count + 1);
        
        return "REFUND" + dateStr + sequence;
    }

    @Override
    public BigDecimal calculateRefundAmount(StudentFee studentFee, Integer refundReason, LocalDate refundDate) {
        BigDecimal paidAmount = studentFee.getPaidAmount();
        RefundReason reason = RefundReason.fromCode(refundReason);
        
        switch (reason) {
            case WITHDRAW_FROM_SCHOOL:
                // 退学退费：按学期进度比例计算
                return calculateWithdrawRefund(studentFee, refundDate);
                
            case SUSPENSION_OF_STUDY:
                // 休学退费：按50%计算
                return paidAmount.multiply(new BigDecimal("0.5"))
                        .setScale(2, RoundingMode.HALF_UP);
                
            case TRANSFER_SCHOOL:
                // 转学退费：按学期进度比例计算
                return calculateWithdrawRefund(studentFee, refundDate);
                
            case OVERPAYMENT:
                // 多缴费用：退还多余部分
                BigDecimal overpaid = paidAmount.subtract(studentFee.getTotalAmount());
                return overpaid.max(BigDecimal.ZERO);
                
            case SCHOLARSHIP_REFUND:
                // 奖学金抵扣：按奖学金金额退费
                return studentFee.getScholarshipDeduction() != null 
                        ? studentFee.getScholarshipDeduction() 
                        : BigDecimal.ZERO;
                
            default:
                // 其他情况：不自动计算，需手动指定
                return BigDecimal.ZERO;
        }
    }

    /**
     * 计算退学退费金额（按学期进度比例）
     */
    private BigDecimal calculateWithdrawRefund(StudentFee studentFee, LocalDate refundDate) {
        // 定义学期时间配置（标准学期）
        int semesterDays = 150; // 5个月（150天）
        
        // 计算学期开始日期（基于学年和学期计算）
        // 第1学期: 9月1日开始
        // 第2学期: 3月1日开始
        // ✅ 解析学年格式：支持 "2024" 或 "2024-2025" 格式
        int academicYear;
        String academicYearStr = studentFee.getAcademicYear();
        if (academicYearStr.contains("-")) {
            // 格式为 "2024-2025"，取起始年份
            academicYear = Integer.parseInt(academicYearStr.split("-")[0]);
        } else {
            // 格式为 "2024"
            academicYear = Integer.parseInt(academicYearStr);
        }
        
        LocalDate semesterStart;
        if (studentFee.getSemester() == 1) {
            // 第1学期: 当前学年的9月1日
            semesterStart = LocalDate.of(academicYear, 9, 1);
        } else {
            // 第2学期: 下一年的3月1日
            semesterStart = LocalDate.of(academicYear + 1, 3, 1);
        }
        
        // 计算已使用天数
        long usedDays = ChronoUnit.DAYS.between(semesterStart, refundDate);
        if (usedDays < 0) usedDays = 0;
        if (usedDays > semesterDays) usedDays = semesterDays;
        
        // 计算退费比例（剩余天数/总天数）
        BigDecimal refundRatio = BigDecimal.valueOf(semesterDays - usedDays)
                .divide(BigDecimal.valueOf(semesterDays), 4, RoundingMode.HALF_UP);
        
        // 计算退费金额
        return studentFee.getPaidAmount()
                .multiply(refundRatio)
                .setScale(2, RoundingMode.HALF_UP);
    }
}
