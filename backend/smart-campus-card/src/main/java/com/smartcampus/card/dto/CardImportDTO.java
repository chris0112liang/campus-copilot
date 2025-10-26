package com.smartcampus.card.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 一卡通批量导入DTO
 */
@Data
public class CardImportDTO {

    // 测试Excel列顺序：0-卡号，1-持卡人姓名，2-持卡人类型，3-学号/工号
    @ExcelProperty(index = 3)
    private String studentNo;

    @ExcelProperty(index = 1)
    private String studentName;

    @ExcelProperty(index = 0)
    private String cardNo;

    @ExcelProperty(index = 4)
    private BigDecimal initialBalance;

    @ExcelProperty(index = 2)
    private String cardType;
}
