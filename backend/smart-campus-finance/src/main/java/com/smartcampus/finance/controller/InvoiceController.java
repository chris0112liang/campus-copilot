package com.smartcampus.finance.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.finance.dto.InvoiceRequestDTO;
import com.smartcampus.finance.entity.Invoice;
import com.smartcampus.finance.service.InvoiceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 电子发票Controller
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Tag(name = "电子发票管理", description = "发票开具、作废、查询、下载")
@RestController
@RequestMapping("/api/finance/invoices")
@RequiredArgsConstructor
public class InvoiceController {

    private final InvoiceService invoiceService;

    @Operation(summary = "开具电子发票", description = "根据缴费记录开具电子发票")
    @PostMapping("/issue")
    @PreAuthorize("hasAuthority('finance:invoice:issue')")
    public ApiResult<Invoice> issueInvoice(@Valid @RequestBody InvoiceRequestDTO request) {
        Invoice invoice = invoiceService.issueInvoice(request);
        return ApiResult.success(invoice);
    }

    @Operation(summary = "作废发票", description = "作废已开具的发票")
    @PostMapping("/void/{invoiceId}")
    @PreAuthorize("hasAuthority('finance:invoice:void')")
    public ApiResult<Boolean> voidInvoice(
            @Parameter(description = "发票ID") @PathVariable Long invoiceId,
            @Parameter(description = "作废原因") @RequestParam String reason) {
        boolean result = invoiceService.voidInvoice(invoiceId, reason);
        return ApiResult.success(result);
    }

    @Operation(summary = "重新开具发票", description = "作废旧发票并重新开具新发票")
    @PostMapping("/reissue/{oldInvoiceId}")
    @PreAuthorize("hasAuthority('finance:invoice:issue')")
    public ApiResult<Invoice> reissueInvoice(
            @Parameter(description = "原发票ID") @PathVariable Long oldInvoiceId,
            @Valid @RequestBody InvoiceRequestDTO request) {
        Invoice invoice = invoiceService.reissueInvoice(oldInvoiceId, request);
        return ApiResult.success(invoice);
    }

    @Operation(summary = "查询发票列表", description = "分页查询发票记录")
    @GetMapping("/page")
    @PreAuthorize("hasAuthority('finance:invoice:query')")
    public ApiResult<Page<Invoice>> getInvoicePage(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "学生ID") @RequestParam(required = false) Long studentId,
            @Parameter(description = "发票状态") @RequestParam(required = false) Integer status) {
        Page<Invoice> page = invoiceService.getInvoicePage(current, size, studentId, status);
        return ApiResult.success(page);
    }

    @Operation(summary = "查询发票详情", description = "根据ID查询发票详情")
    @GetMapping("/{invoiceId}")
    @PreAuthorize("hasAuthority('finance:invoice:query')")
    public ApiResult<Invoice> getInvoiceById(
            @Parameter(description = "发票ID") @PathVariable Long invoiceId) {
        Invoice invoice = invoiceService.getInvoiceById(invoiceId);
        return ApiResult.success(invoice);
    }

    @Operation(summary = "查询学生发票", description = "查询指定学生的所有发票")
    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAuthority('finance:invoice:query')")
    public ApiResult<List<Invoice>> getInvoicesByStudentId(
            @Parameter(description = "学生ID") @PathVariable Long studentId) {
        List<Invoice> invoices = invoiceService.getInvoicesByStudentId(studentId);
        return ApiResult.success(invoices);
    }

    @Operation(summary = "查询缴费记录的发票", description = "根据缴费记录ID查询发票")
    @GetMapping("/payment/{paymentId}")
    @PreAuthorize("hasAuthority('finance:invoice:query')")
    public ApiResult<Invoice> getInvoiceByPaymentId(
            @Parameter(description = "缴费记录ID") @PathVariable Long paymentId) {
        Invoice invoice = invoiceService.getInvoiceByPaymentId(paymentId);
        return ApiResult.success(invoice);
    }

    @Operation(summary = "下载发票", description = "获取发票PDF文件下载地址")
    @GetMapping("/download/{invoiceId}")
    @PreAuthorize("hasAuthority('finance:invoice:download')")
    public ApiResult<String> downloadInvoice(
            @Parameter(description = "发票ID") @PathVariable Long invoiceId) {
        String fileUrl = invoiceService.downloadInvoice(invoiceId);
        return ApiResult.success(fileUrl);
    }
}
