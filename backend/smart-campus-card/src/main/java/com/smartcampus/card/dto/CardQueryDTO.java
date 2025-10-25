package com.smartcampus.card.dto;

import com.smartcampus.common.model.dto.request.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 一卡通查询DTO
 *
 * @author BaSui
 * @date 2025-10-12
 */
@Data
@EqualsAndHashCode(callSuper = true)

public class CardQueryDTO extends PageQuery {

    /**
     * 卡号
     */
    private String cardNumber;

    /**
     * 持卡人姓名
     */
    private String holderName;

    /**
     * 持卡人类型
     */
    private String holderType;

    /**
     * 学号/工号
     */
    private String holderCode;

    /**
     * 卡片状态
     */
    private String status;

    /**
     * 用户ID
     */
    private Long userId;
}