package com.smartcampus.card.dto;

import com.smartcampus.common.model.dto.request.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 商户查询DTO
 *
 * @author BaSui
 * @date 2025-10-12
 */
@Data
@EqualsAndHashCode(callSuper = true)

public class MerchantQueryDTO extends PageQuery {

    /**
     * 商户编号
     */
    private String merchantCode;

    /**
     * 商户名称
     */
    private String merchantName;

    /**
     * 商户类型
     */
    private String merchantType;

    /**
     * 状态
     */
    private String status;

    /**
     * 结算周期
     */
    private String settlementCycle;

    /**
     * 所在楼栋
     */
    private String building;
}