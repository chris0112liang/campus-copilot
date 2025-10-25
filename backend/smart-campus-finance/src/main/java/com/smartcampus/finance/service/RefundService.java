package com.smartcampus.finance.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.finance.dto.RefundApprovalDTO;
import com.smartcampus.finance.dto.RefundRequestDTO;
import com.smartcampus.finance.entity.Refund;
import com.smartcampus.finance.entity.StudentFee;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 退费服务接口
 *
 * @author BaSui
 * @date 2025-10-17
 */
public interface RefundService {

    /**
     * 申请退费
     *
     * @param request 退费申请
     * @return 退费记录
     */
    Refund applyRefund(RefundRequestDTO request);

    /**
     * 审批退费
     *
     * @param approval 审批信息
     * @return 是否成功
     */
    boolean approveRefund(RefundApprovalDTO approval);

    /**
     * 执行退费
     *
     * @param refundId 退费单ID
     * @param executorId 执行人ID
     * @param executorName 执行人姓名
     * @return 是否成功
     */
    boolean executeRefund(Long refundId, Long executorId, String executorName);

    /**
     * 查询退费列表（分页）
     *
     * @param current 当前页
     * @param size 每页大小
     * @param studentId 学生ID（可选）
     * @param refundStatus 退费状态（可选）
     * @param startDate 开始日期（可选）
     * @return 分页结果
     */
    Page<Refund> getRefundPage(Integer current, Integer size, Long studentId, 
                                Integer refundStatus, LocalDate startDate);

    /**
     * 查询退费详情
     *
     * @param refundId 退费单ID
     * @return 退费记录
     */
    Refund getRefundById(Long refundId);

    /**
     * 查询学生的退费记录
     *
     * @param studentId 学生ID
     * @return 退费记录列表
     */
    List<Refund> getRefundsByStudentId(Long studentId);

    /**
     * 生成退费编号
     *
     * @return 退费编号
     */
    String generateRefundNo();

    /**
     * 计算退费金额（根据退费原因和时间比例）
     *
     * @param studentFee 学生账单
     * @param refundReason 退费原因
     * @param refundDate 退费日期
     * @return 计算后的退费金额
     */
    BigDecimal calculateRefundAmount(StudentFee studentFee, Integer refundReason, LocalDate refundDate);
}
