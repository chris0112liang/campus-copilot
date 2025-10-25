package com.smartcampus.card.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 一卡通DTO
 *
 * @author BaSui
 * @date 2025-10-12
 */
@Data

public class CardDTO implements Serializable {

    /**
     * 用户ID
     */
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    /**
     * 持卡人姓名
     */
    @NotBlank(message = "持卡人姓名不能为空")
    private String holderName;

    /**
     * 持卡人类型（STUDENT/TEACHER/STAFF/TEMP）
     */
    @NotBlank(message = "持卡人类型不能为空")
    private String holderType;

    /**
     * 学号/工号
     */
    private String holderCode;

    /**
     * 身份证号（加密存储）
     */
    @NotBlank(message = "身份证号不能为空")
    private String idCard;

    /**
     * 手机号（加密存储）
     */
    private String phone;

    /**
     * 密码（可选，不填则使用身份证后6位）
     */
    private String password;

    /**
     * 日消费限额
     */
    private BigDecimal dailyLimit = new BigDecimal("200.00");

    /**
     * 单次消费限额
     */
    private BigDecimal singleLimit = new BigDecimal("50.00");

    /**
     * 备注
     */
    private String remark;
}