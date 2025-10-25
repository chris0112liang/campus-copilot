package com.smartcampus.card.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 一卡通批量导入DTO
 *
 * @author BaSui
 * @date 2025-10-15
 */
@Data

public class CardImportDTO {

    @ExcelProperty("学号")
    private String studentNo;

    @ExcelProperty("姓名")
    private String studentName;

    @ExcelProperty("卡号")
    private String cardNo;

    @ExcelProperty("初始余额")
    private BigDecimal initialBalance;

    @ExcelProperty("卡片类型")
    private String cardType;
}
