package com.smartcampus.card.dto;

import lombok.Data;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 商户更新DTO
 *
 * @author BaSui
 * @date 2025-10-12
 */
@Data

public class MerchantUpdateDTO implements Serializable {

    /**
     * 商户ID
     */
    @NotNull(message = "商户ID不能为空")
    private Long id;

    /**
     * 商户名称
     */
    private String merchantName;

    /**
     * 商户类型
     */
    @Pattern(regexp = "^(CANTEEN|SUPERMARKET|PRINT|LAUNDRY|OTHER)$", message = "商户类型无效")
    private String merchantType;

    /**
     * 联系人
     */
    private String contactPerson;

    /**
     * 联系电话
     */
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String contactPhone;

    /**
     * 地址
     */
    private String address;

    /**
     * 手续费率
     */
    private BigDecimal commissionRate;

    /**
     * 结算账号
     */
    private String settlementAccount;

    /**
     * 开户银行
     */
    private String bank;

    /**
     * 状态
     */
    @Pattern(regexp = "^(ACTIVE|INACTIVE|SUSPENDED)$", message = "状态无效")
    private String status;
}
