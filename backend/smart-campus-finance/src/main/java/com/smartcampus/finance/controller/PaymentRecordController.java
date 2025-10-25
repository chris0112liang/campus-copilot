package com.smartcampus.finance.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.finance.dto.PaymentDTO;
import com.smartcampus.finance.service.PaymentRecordService;
import com.smartcampus.finance.vo.PaymentRecordVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 缴费记录管理控制器
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Tag(name = "缴费记录管理", description = "缴费记录管理相关接口")
@RestController
@RequestMapping("/api/finance/payments")
@RequiredArgsConstructor
public class PaymentRecordController {

    private final PaymentRecordService paymentRecordService;

    /**
     * 创建缴费记录
     *
     * @param dto 缴费DTO
     * @return 缴费记录ID
     */
    @Operation(summary = "创建缴费记录", description = "创建学生缴费记录")
    @RequirePermission("finance:paymentRecord:create")
    @PostMapping
    public ApiResult<Long> createPayment(@Valid @RequestBody PaymentDTO dto) {
        Long id = paymentRecordService.createPayment(dto);
        return ApiResult.success(id);
    }

    /**
     * 查询缴费记录详情
     *
     * @param id 缴费记录ID
     * @return 缴费记录详情
     */
    @Operation(summary = "查询缴费记录详情", description = "根据ID查询缴费记录详情")
    @RequirePermission("finance:paymentRecord:query")
    @GetMapping("/{id}")
    public ApiResult<PaymentRecordVO> getById(@Parameter(description = "缴费记录ID") @PathVariable Long id) {
        PaymentRecordVO vo = paymentRecordService.getById(id);
        return ApiResult.success(vo);
    }

    /**
     * 分页查询缴费记录
     *
     * @param current 当前页
     * @param size 每页大小
     * @param studentName 学生姓名（模糊查询）
     * @param studentNo 学号
     * @param paymentMethod 支付方式
     * @param paymentStatus 支付状态
     * @return 分页结果
     */
    @Operation(summary = "分页查询缴费记录", description = "分页查询缴费记录列表，支持多条件筛选")
    @RequirePermission("finance:paymentRecord:query")
    @GetMapping("/page")
    public ApiResult<Page<PaymentRecordVO>> page(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "学生姓名") @RequestParam(required = false) String studentName,
            @Parameter(description = "学号") @RequestParam(required = false) String studentNo,
            @Parameter(description = "支付方式") @RequestParam(required = false) Integer paymentMethod,
            @Parameter(description = "支付状态") @RequestParam(required = false) Integer paymentStatus) {
        Page<PaymentRecordVO> pageResult = paymentRecordService.page(current, size, studentName, studentNo, paymentMethod, paymentStatus);
        return ApiResult.success(pageResult);
    }

    /**
     * 查询账单的缴费记录
     *
     * @param feeId 账单ID
     * @param current 当前页
     * @param size 每页大小
     * @return 分页结果
     */
    @Operation(summary = "查询账单的缴费记录", description = "查询指定账单的所有缴费记录")
    @RequirePermission("finance:paymentRecord:query")
    @GetMapping("/by-fee/{feeId}")
    public ApiResult<Page<PaymentRecordVO>> pageByFeeId(
            @Parameter(description = "账单ID") @PathVariable Long feeId,
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size) {
        Page<PaymentRecordVO> pageResult = paymentRecordService.pageByFeeId(feeId, current, size);
        return ApiResult.success(pageResult);
    }

    /**
     * 生成电子收据
     *
     * @param id 缴费记录ID
     * @return 收据URL
     */
    @Operation(summary = "生成电子收据", description = "为缴费记录生成电子收据")
    @RequirePermission("finance:paymentRecord:receipt")
    @PostMapping("/{id}/generate-receipt")
    public ApiResult<String> generateReceipt(@Parameter(description = "缴费记录ID") @PathVariable Long id) {
        String receiptUrl = paymentRecordService.generateReceipt(id);
        return ApiResult.success(receiptUrl);
    }
}
