package com.smartcampus.dorm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.dorm.entity.DormUtilityBill;
import com.smartcampus.dorm.entity.DormUtilityReading;
import com.smartcampus.dorm.service.DormUtilityBillService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

/**
 * 水电费管理控制器
 *
 * @author BaSui
 * @date 2025-10-17
 */
@RestController
@RequestMapping("/api/dorm/utilities")
@RequiredArgsConstructor
@Tag(name = "水电费管理", description = "水电费相关接口")
public class DormUtilityBillController {

    private final DormUtilityBillService utilityBillService;

    @PostMapping("/readings")
    @PreAuthorize("hasAuthority('dorm:utility:create')")
    @Operation(summary = "创建抄表记录")
    public ApiResult<Boolean> createReading(@RequestBody DormUtilityReading reading) {
        boolean result = utilityBillService.createReading(reading);
        return ApiResult.success(result);
    }

    @PostMapping("/bills")
    @PreAuthorize("hasAuthority('dorm:utility:create')")
    @Operation(summary = "生成账单")
    public ApiResult<Boolean> generateBill(@RequestBody DormUtilityBill bill) {
        boolean result = utilityBillService.generateBill(bill);
        return ApiResult.success(result);
    }

    @PostMapping("/bills/{id}/pay")
    @PreAuthorize("hasAuthority('dorm:utility:pay')")
    @Operation(summary = "缴费")
    public ApiResult<Boolean> payBill(
            @PathVariable Long id,
            @RequestParam BigDecimal amount,
            @RequestParam String paymentMethod) {
        boolean result = utilityBillService.payBill(id, amount, paymentMethod);
        return ApiResult.success(result);
    }

    @GetMapping("/readings/room/{roomId}")
    @PreAuthorize("hasAuthority('dorm:utility:query')")
    @Operation(summary = "查询房间抄表记录")
    public ApiResult<List<DormUtilityReading>> getRoomReadings(@PathVariable Long roomId) {
        List<DormUtilityReading> result = utilityBillService.getRoomReadings(roomId);
        return ApiResult.success(result);
    }

    @GetMapping("/bills/room/{roomId}")
    @PreAuthorize("hasAuthority('dorm:utility:query')")
    @Operation(summary = "查询房间账单")
    public ApiResult<List<DormUtilityBill>> getRoomBills(@PathVariable Long roomId) {
        List<DormUtilityBill> result = utilityBillService.getRoomBills(roomId);
        return ApiResult.success(result);
    }

    @GetMapping("/bills/unpaid")
    @PreAuthorize("hasAuthority('dorm:utility:query')")
    @Operation(summary = "查询欠费账单")
    public ApiResult<Page<DormUtilityBill>> getUnpaidBills(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<DormUtilityBill> page = new Page<>(current, size);
        Page<DormUtilityBill> result = utilityBillService.getUnpaidBills(page);
        return ApiResult.success(result);
    }

    @GetMapping("/bills/room/{roomId}/total")
    @PreAuthorize("hasAuthority('dorm:utility:query')")
    @Operation(summary = "计算总费用")
    public ApiResult<BigDecimal> calculateTotalAmount(
            @PathVariable Long roomId,
            @RequestParam YearMonth month) {
        BigDecimal result = utilityBillService.calculateTotalAmount(roomId, month);
        return ApiResult.success(result);
    }
}
