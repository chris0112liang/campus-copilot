package com.smartcampus.library.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 罚款导出DTO
 *
 * @author BaSui
 * @date 2025-10-15
 */
@Data
public class FineExportDTO {

    @ExcelProperty("用户ID")
    private String userId;

    @ExcelProperty("用户姓名")
    private String userName;

    @ExcelProperty("借阅记录ID")
    private String borrowId;

    @ExcelProperty("罚款金额")
    private BigDecimal amount;

    @ExcelProperty("原始金额")
    private BigDecimal originalAmount;

    @ExcelProperty("减免金额")
    private BigDecimal reductionAmount;

    @ExcelProperty("罚款原因")
    private String reason;

    @ExcelProperty("状态")
    private String statusName;

    @ExcelProperty("支付时间")
    private String payTime;

    @ExcelProperty("支付方式")
    private String paymentMethod;

    @ExcelProperty("应缴日期")
    private String dueDate;

    @ExcelProperty("备注")
    private String remark;
}
