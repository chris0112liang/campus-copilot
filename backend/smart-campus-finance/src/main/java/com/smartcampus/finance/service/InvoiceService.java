package com.smartcampus.finance.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.finance.dto.InvoiceRequestDTO;
import com.smartcampus.finance.entity.Invoice;

import java.util.List;

/**
 * 电子发票服务接口
 *
 * @author BaSui
 * @date 2025-10-17
 */
public interface InvoiceService {

    /**
     * 开具电子发票
     *
     * @param request 发票申请
     * @return 发票记录
     */
    Invoice issueInvoice(InvoiceRequestDTO request);

    /**
     * 作废发票
     *
     * @param invoiceId 发票ID
     * @param reason 作废原因
     * @return 是否成功
     */
    boolean voidInvoice(Long invoiceId, String reason);

    /**
     * 查询发票列表（分页）
     *
     * @param current 当前页
     * @param size 每页大小
     * @param studentId 学生ID（可选）
     * @param status 发票状态（可选）
     * @return 分页结果
     */
    Page<Invoice> getInvoicePage(Integer current, Integer size, Long studentId, Integer status);

    /**
     * 查询发票详情
     *
     * @param invoiceId 发票ID
     * @return 发票记录
     */
    Invoice getInvoiceById(Long invoiceId);

    /**
     * 下载发票
     *
     * @param invoiceId 发票ID
     * @return 发票文件URL
     */
    String downloadInvoice(Long invoiceId);

    /**
     * 生成发票编号
     *
     * @return 发票编号
     */
    String generateInvoiceNo();

    /**
     * 生成发票代码
     *
     * @return 发票代码
     */
    String generateInvoiceCode();

    /**
     * 查询学生的所有发票
     *
     * @param studentId 学生ID
     * @return 发票列表
     */
    List<Invoice> getInvoicesByStudentId(Long studentId);

    /**
     * 查询缴费记录的发票
     *
     * @param paymentId 缴费记录ID
     * @return 发票记录
     */
    Invoice getInvoiceByPaymentId(Long paymentId);

    /**
     * 重新开具发票（作废旧发票后重开）
     *
     * @param oldInvoiceId 原发票ID
     * @param request 新发票申请
     * @return 新发票记录
     */
    Invoice reissueInvoice(Long oldInvoiceId, InvoiceRequestDTO request);
}
