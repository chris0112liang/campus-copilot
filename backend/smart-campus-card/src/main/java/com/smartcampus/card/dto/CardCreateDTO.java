package com.smartcampus.card.dto;

import lombok.Data;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 发卡DTO
 *
 * @author BaSui
 * @date 2025-10-12
 */
@Data

public class CardCreateDTO implements Serializable {

    /**
     * 学生ID
     */
    @NotNull(message = "学生ID不能为空")
    private Long studentId;

    /**
     * 卡类型
     */
    @Pattern(regexp = "^(STUDENT|TEACHER|STAFF)$", message = "卡类型必须是STUDENT/TEACHER/STAFF")
    private String cardType = "STUDENT";

    /**
     * 初始余额
     */
    private BigDecimal balance = BigDecimal.ZERO;

    /**
     * 押金
     */
    private BigDecimal deposit = new BigDecimal("30");

    /**
     * 日消费限额
     */
    private BigDecimal dailyLimit = new BigDecimal("100");

    /**
     * 初始密码（建议使用随机生成或学号后6位，不要使用固定值）
     * 如果为null，系统将自动生成随机密码
     */
    @Pattern(regexp = "^\\d{6}$", message = "密码必须是6位数字")
    private String password; // 不设置默认值，由Service层处理
}