package com.smartcampus.card.dto;

import lombok.Data;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 消费DTO
 *
 * @author BaSui
 * @date 2025-10-12
 */
@Data

public class ConsumeDTO implements Serializable {

    /**
     * 卡号
     */
    @NotBlank(message = "卡号不能为空")
    private String cardNumber;

    /**
     * 消费金额
     */
    @NotNull(message = "消费金额不能为空")
    @DecimalMin(value = "0.01", message = "消费金额必须大于0")
    private BigDecimal amount;

    /**
     * 商户类型
     */
    @NotBlank(message = "商户类型不能为空")
    private String merchantType;

    /**
     * 商户ID
     */
    @NotNull(message = "商户ID不能为空")
    private Long merchantId;

    /**
     * 商户名称
     */
    private String merchantName;

    /**
     * 卡片ID
     */
    private Long cardId;

    /**
     * 业务类型
     */
    private String businessType;

    /**
     * 终端号
     */
    private String terminalNo;

    /**
     * POS机编号
     */
    private String posNo;

    /**
     * 操作员ID
     */
    private Long operatorId;

    /**
     * 操作员姓名
     */
    private String operatorName;

    /**
     * 设备编号
     */
    private String deviceNo;

    /**
     * 密码（某些场景需要）
     */
    private String password;

    /**
     * 备注
     */
    private String remark;
}