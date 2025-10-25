package com.smartcampus.dorm.dto;

import lombok.Data;

import java.time.LocalDate;

/**
 * 访客黑名单DTO
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 用于接收前端传入的黑名单数据，包含新增和更新操作的字段
 */
@Data
public class BlacklistDTO {

    /**
     * 黑名单ID（更新时需要）
     */
    private Long id;

    /**
     * 身份证号（必填）
     */
    private String idCard;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 访客姓名（必填）
     */
    private String visitorName;

    /**
     * 拉黑原因（必填）
     */
    private String blacklistReason;

    /**
     * 拉黑日期（必填）
     */
    private LocalDate blacklistDate;

    /**
     * 到期日期（为空表示永久）
     */
    private LocalDate expiryDate;

    /**
     * 备注
     */
    private String remark;
}
